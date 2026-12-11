import { createServerFn } from "@tanstack/react-start";
import { requireSupabaseAuth } from "@/integrations/supabase/auth-middleware";
import { z } from "zod";

// ---------- FCM v1 access token (OAuth2 JWT) ----------
let cachedToken: { value: string; exp: number } | null = null;

async function getFcmAccessToken(): Promise<{ token: string; projectId: string }> {
  const raw = process.env.FIREBASE_SERVICE_ACCOUNT_JSON;
  if (!raw) throw new Error("FIREBASE_SERVICE_ACCOUNT_JSON not configured. Paste the full service-account JSON file downloaded from Firebase Console → Project Settings → Service Accounts → Generate new private key.");
  // Strip common paste artefacts: BOM, surrounding quotes/backticks, trailing commas
  let cleaned = raw.trim().replace(/^\uFEFF/, "");
  if ((cleaned.startsWith('"') && cleaned.endsWith('"')) || (cleaned.startsWith("'") && cleaned.endsWith("'")) || (cleaned.startsWith("`") && cleaned.endsWith("`"))) {
    cleaned = cleaned.slice(1, -1);
  }
  let sa: any;
  try {
    sa = JSON.parse(cleaned);
  } catch {
    throw new Error("FIREBASE_SERVICE_ACCOUNT_JSON is not valid JSON. Open the .json file Firebase gave you in a text editor, copy the ENTIRE contents (including the outer { and }), and paste it into the secret — no extra quotes, no PEM key alone.");
  }
  if (!sa.project_id || !sa.client_email || !sa.private_key) {
    throw new Error("FIREBASE_SERVICE_ACCOUNT_JSON is missing project_id / client_email / private_key. Use the full service-account JSON file, not just the private key.");
  }
  const projectId: string = sa.project_id;

  if (cachedToken && cachedToken.exp - 60 > Math.floor(Date.now() / 1000)) {
    return { token: cachedToken.value, projectId };
  }

  const now = Math.floor(Date.now() / 1000);
  const header = { alg: "RS256", typ: "JWT" };
  const payload = {
    iss: sa.client_email,
    scope: "https://www.googleapis.com/auth/firebase.messaging",
    aud: "https://oauth2.googleapis.com/token",
    exp: now + 3600,
    iat: now,
  };
  const b64url = (buf: ArrayBuffer | Uint8Array | string) => {
    const bytes =
      typeof buf === "string" ? new TextEncoder().encode(buf) : buf instanceof Uint8Array ? buf : new Uint8Array(buf);
    let s = "";
    for (let i = 0; i < bytes.length; i++) s += String.fromCharCode(bytes[i]);
    return btoa(s).replace(/=+$/g, "").replace(/\+/g, "-").replace(/\//g, "_");
  };
  const unsigned = `${b64url(JSON.stringify(header))}.${b64url(JSON.stringify(payload))}`;

  // Import PEM private key
  const pem: string = sa.private_key.replace(/\\n/g, "\n");
  const pemBody = pem
    .replace(/-----BEGIN PRIVATE KEY-----/, "")
    .replace(/-----END PRIVATE KEY-----/, "")
    .replace(/\s+/g, "");
  const der = Uint8Array.from(atob(pemBody), (c) => c.charCodeAt(0));
  const key = await crypto.subtle.importKey(
    "pkcs8",
    der.buffer as ArrayBuffer,
    { name: "RSASSA-PKCS1-v1_5", hash: "SHA-256" },
    false,
    ["sign"],
  );
  const sig = await crypto.subtle.sign("RSASSA-PKCS1-v1_5", key, new TextEncoder().encode(unsigned));
  const jwt = `${unsigned}.${b64url(sig)}`;

  const res = await fetch("https://oauth2.googleapis.com/token", {
    method: "POST",
    headers: { "Content-Type": "application/x-www-form-urlencoded" },
    body: `grant_type=${encodeURIComponent("urn:ietf:params:oauth:grant-type:jwt-bearer")}&assertion=${jwt}`,
  });
  if (!res.ok) throw new Error(`OAuth token error: ${res.status} ${await res.text()}`);
  const j = (await res.json()) as { access_token: string; expires_in: number };
  cachedToken = { value: j.access_token, exp: now + j.expires_in };
  return { token: j.access_token, projectId };
}

interface PushMsg {
  title: string;
  body: string;
  image?: string | null;
  link?: string | null;
  priority?: "normal" | "high";
  tag?: string;
}

async function sendToTokens(tokens: string[], msg: PushMsg) {
  if (tokens.length === 0) return { success: 0, failure: 0, invalid: [] as string[] };
  const { token: access, projectId } = await getFcmAccessToken();
  const url = `https://fcm.googleapis.com/v1/projects/${projectId}/messages:send`;
  let success = 0;
  let failure = 0;
  const invalid: string[] = [];

  // Parallel with a small concurrency cap
  const CONC = 10;
  let idx = 0;
  const worker = async () => {
    while (idx < tokens.length) {
      const i = idx++;
      const t = tokens[i];
      const body = {
        message: {
          token: t,
          data: {
            title: msg.title,
            body: msg.body,
            link: msg.link || "/",
            image: msg.image || "",
            priority: msg.priority || "normal",
            tag: msg.tag || "",
          },
          webpush: {
            headers: { Urgency: msg.priority === "high" ? "high" : "normal", TTL: "86400" },
            fcm_options: msg.link ? { link: msg.link } : undefined,
          },
        },
      };
      try {
        const r = await fetch(url, {
          method: "POST",
          headers: { Authorization: `Bearer ${access}`, "Content-Type": "application/json" },
          body: JSON.stringify(body),
        });
        if (r.ok) {
          success++;
        } else {
          failure++;
          const text = await r.text();
          if (r.status === 404 || /UNREGISTERED|INVALID_ARGUMENT/i.test(text)) invalid.push(t);
        }
      } catch {
        failure++;
      }
    }
  };
  await Promise.all(Array.from({ length: Math.min(CONC, tokens.length) }, worker));
  return { success, failure, invalid };
}

async function pruneInvalid(admin: any, invalid: string[]) {
  if (invalid.length === 0) return;
  await admin.from("user_fcm_tokens").delete().in("token", invalid);
}

// ---------- Server functions ----------
const targetSchema = z.object({
  title: z.string().min(1).max(120),
  body: z.string().max(500).default(""),
  image: z.string().url().optional().nullable(),
  link: z.string().max(300).optional().nullable(),
  priority: z.enum(["normal", "high"]).default("normal"),
  target_type: z.enum(["all", "users", "tournament"]),
  user_ids: z.array(z.string().uuid()).optional(),
  tournament_id: z.string().uuid().optional(),
  target_ref: z.string().optional().nullable(),
});

async function assertAdmin(context: any) {
  const { data, error } = await context.supabase.rpc("has_role", {
    _user_id: context.userId,
    _role: "admin",
  });
  if (error || !data) throw new Error("Forbidden");
}

export const sendPushNow = createServerFn({ method: "POST" })
  .middleware([requireSupabaseAuth])
  .inputValidator((d: unknown) => targetSchema.parse(d))
  .handler(async ({ data, context }) => {
    await assertAdmin(context);
    const { supabaseAdmin } = await import("@/integrations/supabase/client.server");

    let tokens: string[] = [];
    let recipients = 0;
    if (data.target_type === "all") {
      const { data: rows } = await supabaseAdmin.from("user_fcm_tokens").select("token");
      tokens = (rows || []).map((r: any) => r.token);
      recipients = tokens.length;
    } else if (data.target_type === "users") {
      if (!data.user_ids?.length) throw new Error("No users selected");
      const { data: rows } = await supabaseAdmin
        .from("user_fcm_tokens")
        .select("token")
        .in("user_id", data.user_ids);
      tokens = (rows || []).map((r: any) => r.token);
      recipients = tokens.length;
    } else if (data.target_type === "tournament") {
      if (!data.tournament_id) throw new Error("tournament_id required");
      const { data: parts } = await supabaseAdmin
        .from("participants")
        .select("user_id")
        .eq("tournament_id", data.tournament_id);
      const uids = Array.from(new Set((parts || []).map((p: any) => p.user_id)));
      if (uids.length === 0) return { success: 0, failure: 0, recipients: 0 };
      const { data: rows } = await supabaseAdmin.from("user_fcm_tokens").select("token").in("user_id", uids);
      tokens = (rows || []).map((r: any) => r.token);
      recipients = tokens.length;
    }

    const res = await sendToTokens(tokens, {
      title: data.title,
      body: data.body,
      image: data.image ?? undefined,
      link: data.link ?? undefined,
      priority: data.priority,
    });
    await pruneInvalid(supabaseAdmin, res.invalid);

    await supabaseAdmin.from("push_history").insert({
      title: data.title,
      body: data.body,
      image_url: data.image ?? null,
      link: data.link ?? null,
      priority: data.priority,
      target_type: data.target_type,
      target_ref: data.target_ref ?? data.tournament_id ?? null,
      recipients_count: recipients,
      success_count: res.success,
      failure_count: res.failure,
      sent_by: context.userId,
    });

    return { success: res.success, failure: res.failure, recipients };
  });

// Auto-push after room details published (called by admin UI post-broadcast_room RPC)
export const pushRoomToParticipants = createServerFn({ method: "POST" })
  .middleware([requireSupabaseAuth])
  .inputValidator((d: unknown) => z.object({ tournament_id: z.string().uuid() }).parse(d))
  .handler(async ({ data, context }) => {
    await assertAdmin(context);
    const { supabaseAdmin } = await import("@/integrations/supabase/client.server");
    const { data: t } = await supabaseAdmin
      .from("tournaments")
      .select("id,title,room_id,room_password")
      .eq("id", data.tournament_id)
      .single();
    if (!t) throw new Error("Tournament not found");
    const { data: parts } = await supabaseAdmin
      .from("participants")
      .select("user_id")
      .eq("tournament_id", data.tournament_id);
    const uids = Array.from(new Set((parts || []).map((p: any) => p.user_id)));
    if (uids.length === 0) return { success: 0, failure: 0, recipients: 0 };
    const { data: rows } = await supabaseAdmin
      .from("user_fcm_tokens")
      .select("token")
      .in("user_id", uids);
    const tokens = (rows || []).map((r: any) => r.token);
    const link = `/match/${t.id}`;
    const res = await sendToTokens(tokens, {
      title: "🎮 Room Details Available",
      body: `Your Room ID and Password for "${t.title}" are now available. Tap to view and join the match.`,
      link,
      priority: "high",
      tag: `room-${t.id}`,
    });
    await pruneInvalid(supabaseAdmin, res.invalid);
    await supabaseAdmin.from("push_history").insert({
      title: "🎮 Room Details Available",
      body: `Room details published for ${t.title}`,
      link,
      priority: "high",
      target_type: "auto_room",
      target_ref: t.id,
      recipients_count: tokens.length,
      success_count: res.success,
      failure_count: res.failure,
      sent_by: context.userId,
    });
    return { success: res.success, failure: res.failure, recipients: tokens.length };
  });

// Dispatch scheduled pushes (called by cron)
export async function dispatchDuePushes() {
  const { supabaseAdmin } = await import("@/integrations/supabase/client.server");
  const { data: due } = await supabaseAdmin
    .from("scheduled_push")
    .select("*")
    .eq("status", "pending")
    .lte("scheduled_at", new Date().toISOString())
    .limit(20);
  if (!due || due.length === 0) return { processed: 0 };
  let processed = 0;
  for (const s of due as any[]) {
    await supabaseAdmin.from("scheduled_push").update({ status: "sending" }).eq("id", s.id);
    let tokens: string[] = [];
    let recipients = 0;
    if (s.target_type === "all") {
      const { data: rows } = await supabaseAdmin.from("user_fcm_tokens").select("token");
      tokens = (rows || []).map((r: any) => r.token);
    } else if (s.target_type === "users" && s.target_users?.length) {
      const { data: rows } = await supabaseAdmin
        .from("user_fcm_tokens")
        .select("token")
        .in("user_id", s.target_users);
      tokens = (rows || []).map((r: any) => r.token);
    } else if (s.target_type === "tournament" && s.target_tournament) {
      const { data: parts } = await supabaseAdmin
        .from("participants")
        .select("user_id")
        .eq("tournament_id", s.target_tournament);
      const uids = Array.from(new Set((parts || []).map((p: any) => p.user_id)));
      if (uids.length) {
        const { data: rows } = await supabaseAdmin
          .from("user_fcm_tokens")
          .select("token")
          .in("user_id", uids);
        tokens = (rows || []).map((r: any) => r.token);
      }
    }
    recipients = tokens.length;
    const res = await sendToTokens(tokens, {
      title: s.title,
      body: s.body,
      image: s.image_url,
      link: s.link,
      priority: s.priority,
    });
    await pruneInvalid(supabaseAdmin, res.invalid);
    await supabaseAdmin
      .from("scheduled_push")
      .update({ status: "sent", sent_at: new Date().toISOString() })
      .eq("id", s.id);
    await supabaseAdmin.from("push_history").insert({
      title: s.title,
      body: s.body,
      image_url: s.image_url,
      link: s.link,
      priority: s.priority,
      target_type: s.target_type,
      target_ref: s.target_tournament || null,
      recipients_count: recipients,
      success_count: res.success,
      failure_count: res.failure,
      sent_by: s.created_by,
    });
    processed++;
  }
  return { processed };
}
