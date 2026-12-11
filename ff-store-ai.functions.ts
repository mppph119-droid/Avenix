import { createServerFn } from "@tanstack/react-start";
import { requireSupabaseAuth } from "@/integrations/supabase/auth-middleware";

export type DetectedField = {
  value: string | null;
  confidence: "high" | "medium" | "low" | "none";
  conflicting?: boolean;
  note?: string | null;
};

export type AnalysisResult = {
  ok: boolean;
  error?: string;
  analyzed?: number;
  fields?: Record<string, DetectedField>;
  suggested_title?: string | null;
};

const FIELDS = [
  "uid",
  "nickname",
  "level",
  "rank",
  "tier",
  "diamonds",
  "guild",
  "region",
  "login_type",
] as const;

const MAX_ANALYZE = 8;
const MAX_BYTES = 5 * 1024 * 1024;

const PROMPT = `You are an assistant that reads Free Fire account screenshots for a marketplace admin.
Extract ONLY information that is clearly legible in the provided screenshots.
Never guess, never infer, never invent. If a value is not clearly visible, return null.

Return STRICT JSON only, no markdown, matching:
{
  "fields": {
    "uid": {"value": string|null, "confidence": "high"|"medium"|"low"|"none", "conflicting": boolean},
    "nickname": {...}, "level": {...}, "rank": {...}, "tier": {...},
    "diamonds": {...}, "guild": {...}, "region": {...}, "login_type": {...}
  },
  "suggested_title": string|null
}
Rules:
- confidence "none" whenever value is null.
- Set "conflicting": true when different screenshots show different values for the same field.
- suggested_title must be factual, e.g. "Diamond IV Account — LV67". Never use words like OG, Rare, First Owner, Oldest, Cheapest.
- login_type only if a platform (Facebook/Google/VK/Guest/X) is explicitly shown.`;

async function toDataUrl(url: string): Promise<string | null> {
  try {
    const res = await fetch(url);
    if (!res.ok) return null;
    const type = res.headers.get("content-type") ?? "image/jpeg";
    if (!type.startsWith("image/")) return null;
    const buf = await res.arrayBuffer();
    if (buf.byteLength > MAX_BYTES) return null;
    return `data:${type};base64,${Buffer.from(buf).toString("base64")}`;
  } catch {
    return null;
  }
}

function normalise(raw: unknown): Record<string, DetectedField> {
  const src = (raw ?? {}) as Record<string, unknown>;
  const out: Record<string, DetectedField> = {};
  for (const key of FIELDS) {
    const f = (src[key] ?? {}) as Record<string, unknown>;
    const value =
      f.value === null || f.value === undefined || f.value === "" ? null : String(f.value).slice(0, 120);
    const conf = String(f.confidence ?? "none").toLowerCase();
    out[key] = {
      value,
      confidence: value === null ? "none" : (["high", "medium", "low"].includes(conf) ? conf : "low") as DetectedField["confidence"],
      conflicting: Boolean(f.conflicting) && value !== null,
    };
  }
  return out;
}

/**
 * Admin-only OCR/vision analysis of uploaded ID screenshots.
 * The AI key never leaves the server, and the result is only ever a suggestion:
 * the admin reviews and edits every field before publishing.
 */
export const analyzeFfIdImages = createServerFn({ method: "POST" })
  .middleware([requireSupabaseAuth])
  .inputValidator((input: { images: string[] }) => ({
    images: (input?.images ?? []).filter((u) => typeof u === "string").slice(0, 20),
  }))
  .handler(async ({ data, context }): Promise<AnalysisResult> => {
    const { data: isAdmin, error: roleErr } = await context.supabase.rpc("is_admin_or_above" as never, { _uid: context.userId } as never);
    if (roleErr || !isAdmin) return { ok: false, error: "Not authorised" };

    if (!data.images.length) return { ok: false, error: "No images to analyse" };

    const key = process.env["LOVABLE_API_KEY"];
    if (!key) return { ok: false, error: "AI is not configured" };

    const parts: { type: "image_url"; image_url: { url: string } }[] = [];
    for (const url of data.images.slice(0, MAX_ANALYZE)) {
      const dataUrl = await toDataUrl(url);
      if (dataUrl) parts.push({ type: "image_url", image_url: { url: dataUrl } });
    }
    if (!parts.length) return { ok: false, error: "Could not read any of the uploaded images" };

    let res: Response;
    try {
      res = await fetch("https://ai.gateway.lovable.dev/v1/chat/completions", {
        method: "POST",
        headers: { Authorization: `Bearer ${key}`, "Content-Type": "application/json" },
        body: JSON.stringify({
          model: "google/gemini-3-flash",
          messages: [
            { role: "system", content: PROMPT },
            {
              role: "user",
              content: [
                { type: "text", text: `Analyse these ${parts.length} screenshot(s) and return the JSON.` },
                ...parts,
              ],
            },
          ],
        }),
      });
    } catch {
      return { ok: false, error: "AI service unreachable — enter details manually" };
    }

    if (res.status === 429) return { ok: false, error: "AI is rate limited, try again shortly" };
    if (res.status === 402) return { ok: false, error: "AI credits exhausted — add credits or enter details manually" };
    if (!res.ok) return { ok: false, error: `AI analysis failed (${res.status})` };

    const json = (await res.json()) as { choices?: { message?: { content?: string } }[] };
    const text = json.choices?.[0]?.message?.content ?? "";
    const match = text.match(/\{[\s\S]*\}/);
    if (!match) return { ok: false, error: "AI could not read the screenshots" };

    let parsed: { fields?: unknown; suggested_title?: unknown };
    try {
      parsed = JSON.parse(match[0]);
    } catch {
      return { ok: false, error: "AI returned an unreadable result" };
    }

    const banned = /\b(og|rare|first owner|oldest|legendary owner)\b/i;
    const title =
      typeof parsed.suggested_title === "string" && parsed.suggested_title.trim() && !banned.test(parsed.suggested_title)
        ? parsed.suggested_title.trim().slice(0, 120)
        : null;

    await context.supabase.rpc("log_audit" as never, {
      _action: "ff_store.ai_analyze",
      _ttype: "ff_id_listing",
      _tid: null,
      _payload: { images: data.images.length, analyzed: parts.length },
    } as never);

    return { ok: true, analyzed: parts.length, fields: normalise(parsed.fields), suggested_title: title };
  });
