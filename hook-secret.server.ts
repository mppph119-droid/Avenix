// Server-only helper: verifies the x-hook-secret header against the value
// stored in app_settings.hook_secret. Keeping the secret in the DB means
// rotating it is a single UPDATE — no env redeploy needed — and the value
// never appears in migration files or client bundles.
export async function verifyHookSecret(request: Request): Promise<boolean> {
  const provided = request.headers.get("x-hook-secret") ?? "";
  if (!provided) return false;
  const { supabaseAdmin } = await import("@/integrations/supabase/client.server");
  const { data } = await supabaseAdmin
    .from("app_settings" as any)
    .select("hook_secret")
    .eq("id", 1)
    .maybeSingle();
  const expected = (data as any)?.hook_secret as string | undefined;
  if (!expected || expected.length !== provided.length) return false;
  let diff = 0;
  for (let i = 0; i < expected.length; i++) {
    diff |= expected.charCodeAt(i) ^ provided.charCodeAt(i);
  }
  return diff === 0;
}
