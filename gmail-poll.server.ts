// Server-only: FamApp/Gmail deposit poller. Shared by the public cron hook
// route and the admin "Sync Gmail Now" server function.
const GATEWAY = "https://connector-gateway.lovable.dev/google_mail/gmail/v1";

function decodeBase64Url(s: string) {
  s = s.replace(/-/g, "+").replace(/_/g, "/");
  while (s.length % 4) s += "=";
  try { return Buffer.from(s, "base64").toString("utf-8"); } catch { return ""; }
}
function extractBody(payload: any): string {
  if (!payload) return "";
  if (payload.body?.data) return decodeBase64Url(payload.body.data);
  if (payload.parts) for (const p of payload.parts) { const b = extractBody(p); if (b) return b; }
  return "";
}
function header(headers: any[], name: string) {
  return headers?.find((h: any) => h.name?.toLowerCase() === name.toLowerCase())?.value ?? "";
}
function parseAmount(text: string): number | null {
  const m = text.match(/Amount[:\s]*(?:₹|Rs\.?|INR)?\s*([0-9]+(?:\.[0-9]{1,2})?)/i) ||
            text.match(/(?:₹|Rs\.?|INR)\s*([0-9]+(?:\.[0-9]{1,2})?)/i) ||
            text.match(/([0-9]+\.[0-9]{2})\s*(?:received|credited|added)/i);
  if (!m) return null;
  const n = parseFloat(m[1]);
  return isFinite(n) ? n : null;
}
function parseSender(text: string): string | null {
  const m = text.match(/from\s+([A-Z][A-Za-z0-9 .'-]{1,40})/) ||
            text.match(/by\s+([A-Z][A-Za-z0-9 .'-]{1,40})/) ||
            text.match(/sender[:\s]+([A-Za-z0-9 .'-]{2,40})/i);
  return m ? m[1].trim() : null;
}
// QR purpose is generated as `FireEdge/XXXXXXX`. Some UPI providers remove the
// slash before placing the purpose in the settlement email, so canonicalize
// that transport-only variation while preserving an exact code-suffix match.
function parseCode(text: string): string | null {
  const m = text.match(/\bFireEdge(?:[\/\\_\-\s]?)([A-Z0-9]{7})\b/i);
  return m ? `FireEdge/${m[1].toUpperCase()}` : null;
}
// FamApp transaction reference, e.g. FMPIB6374572934
function parseTxnId(text: string): string | null {
  const m = text.match(/Transaction\s*ID[:\s]*([A-Z0-9]{6,40})/i) ||
            text.match(/\b(FMPIB[A-Z0-9]{4,30})\b/i) ||
            text.match(/\b(?:UTR|RRN|Ref(?:erence)?\s*(?:No\.?|ID)?)[:\s]*([A-Z0-9]{6,30})\b/i);
  return m ? m[1].toUpperCase() : null;
}
function amountsEqual(a: number, b: number) {
  return Math.round(a * 100) === Math.round(b * 100);
}

async function gmailFetch(path: string, key: string, lovKey: string) {
  const r = await fetch(`${GATEWAY}${path}`, {
    headers: { Authorization: `Bearer ${lovKey}`, "X-Connection-Api-Key": key },
  });
  if (!r.ok) throw new Error(`Gmail ${path} ${r.status}: ${await r.text()}`);
  return r.json();
}

export type PollSummary = {
  ok: true; scanned: number; matched: number; logged: number;
  skipped: number; duplicate: number; unmatched: number;
};

export async function runGmailPoll(): Promise<PollSummary> {
  const lovKey = process.env['LOVABLE_API_KEY'];
  const gKey = process.env['GOOGLE_MAIL_API_KEY'];
  if (!lovKey || !gKey) throw new Error("Gmail connector not configured");
  const { supabaseAdmin } = await import("@/integrations/supabase/client.server");

  await supabaseAdmin.from("fund_requests").update({ status: "expired" })
    .eq("status", "pending").lt("expires_at", new Date().toISOString());

  const { data: settings } = await supabaseAdmin.from("app_settings")
    .select("famapp_sender_filter").eq("id", 1).maybeSingle();
  const sender = settings?.famapp_sender_filter || "FamApp";

  // Only incoming credits can satisfy a deposit request. Excluding outgoing
  // "Your payment" messages avoids recording unrelated spending as deposits.
  const q = encodeURIComponent(`from:${sender} subject:received newer_than:1d`);
  const list = await gmailFetch(`/users/me/messages?maxResults=20&q=${q}`, gKey, lovKey);
  const messages: any[] = list.messages ?? [];
  const summary = { scanned: messages.length, matched: 0, logged: 0, skipped: 0, duplicate: 0, unmatched: 0 };

  for (const m of messages) {
    const { data: existing } = await supabaseAdmin.from("payments")
      .select("id").eq("gmail_message_id", m.id).maybeSingle();
    if (existing) { summary.skipped++; continue; }

    let full: any;
    try { full = await gmailFetch(`/users/me/messages/${m.id}?format=full`, gKey, lovKey); }
    catch (e: any) {
      await supabaseAdmin.from("payments").insert({
        gmail_message_id: m.id, status: "error", error_message: String(e?.message ?? e),
      });
      continue;
    }

    const headers = full.payload?.headers ?? [];
    const subject = header(headers, "Subject");
    const fromHdr = header(headers, "From");
    const body = extractBody(full.payload) || full.snippet || "";
    const combined = `${subject}\n${body}`;
    const amount = parseAmount(combined);
    const senderName = parseSender(combined) || fromHdr;
    const code = parseCode(combined);
    const txnId = parseTxnId(combined);

    const base: any = {
      gmail_message_id: m.id, sender_name: senderName, amount,
      parsed_code: code, txn_id: txnId,
      raw_subject: subject, raw_body: body.slice(0, 4000),
    };

    // Hard dedupe on the bank/FamApp transaction reference.
    if (txnId) {
      const { data: dupe } = await supabaseAdmin.from("payments")
        .select("id").eq("txn_id", txnId).maybeSingle();
      if (dupe) {
        await supabaseAdmin.from("payments").insert({
          ...base, txn_id: null, status: "duplicate",
          error_message: `Transaction ${txnId} already processed`,
        });
        summary.duplicate++; summary.logged++;
        continue;
      }
    }

    // Auto-approval requires: exact FireEdge code + exact base_amount + pending + not expired.
    let fr: any = null;
    let reason: string | null = null;
    if (!code) {
      reason = "No FireEdge/ code found in email — manual review required";
    } else {
      const { data: byCode } = await supabaseAdmin.from("fund_requests")
        .select("id, user_id, base_amount, status, expires_at")
        .eq("unique_code", code).maybeSingle();
      if (!byCode) {
        reason = `Code ${code} does not match any request`;
      } else if (byCode.status !== "pending") {
        reason = `Code ${code} request is ${byCode.status}`;
      } else if (new Date(byCode.expires_at).getTime() < Date.now()) {
        reason = `Code ${code} request expired`;
      } else if (amount === null || !amountsEqual(amount, Number(byCode.base_amount))) {
        reason = `Amount mismatch: email ₹${amount ?? "?"} vs request ₹${byCode.base_amount}`;
      } else {
        fr = byCode;
      }
    }

    const { data: payment, error: payErr } = await supabaseAdmin.from("payments").insert({
      ...base,
      fund_request_id: fr?.id ?? null,
      suggested_user_id: null,
      suggested_reason: reason,
      status: fr ? "matched" : "unmatched",
      error_message: fr ? null : reason,
    }).select("id").single();
    if (payErr) continue;
    summary.logged++;

    if (fr) {
      const { error: rpcErr } = await supabaseAdmin.rpc("approve_fund_request", {
        _request_id: fr.id, _payment_id: payment.id,
      });
      if (rpcErr) {
        await supabaseAdmin.from("payments").update({
          status: "error", error_message: rpcErr.message,
        }).eq("id", payment.id);
      } else summary.matched++;
    } else {
      summary.unmatched++;
    }
  }

  return { ok: true, ...summary };
}
