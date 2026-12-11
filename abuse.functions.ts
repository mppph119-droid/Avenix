import { createServerFn } from "@tanstack/react-start";
import { getRequestHeader } from "@tanstack/react-start/server";
import { requireSupabaseAuth } from "@/integrations/supabase/auth-middleware";

type SignalInput = {
  event_type: "login" | "signup" | "promo_redeem";
  device_id?: string | null;
  promo_code_id?: string | null;
};

function callerIp(): string | null {
  const candidates = [
    getRequestHeader("cf-connecting-ip"),
    getRequestHeader("x-real-ip"),
    (getRequestHeader("x-forwarded-for") ?? "").split(",")[0]?.trim(),
  ];
  for (const c of candidates) if (c) return c;
  return null;
}

/**
 * Records minimal abuse-detection metadata. The raw IP never leaves the server:
 * it is hashed in the database and only a coarse network prefix hash is kept
 * for grouping. The device id is a random first-party installation id.
 */
export const recordAuthSignal = createServerFn({ method: "POST" })
  .middleware([requireSupabaseAuth])
  .inputValidator((input: SignalInput) => input)
  .handler(async ({ data, context }) => {
    const { error } = await context.supabase.rpc("record_auth_signal" as never, {
      _event_type: data.event_type,
      _ip: callerIp(),
      _device_id: data.device_id ?? null,
      _promo_code_id: data.promo_code_id ?? null,
    } as never);
    if (error) return { ok: false };
    return { ok: true };
  });
