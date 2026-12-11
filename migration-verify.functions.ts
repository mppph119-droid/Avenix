import { createServerFn } from "@tanstack/react-start";
import { requireSupabaseAuth } from "@/integrations/supabase/auth-middleware";

// Both endpoints expose database metadata and platform configuration, so they are
// restricted to authenticated Super Admins and verified server-side (the caller's
// role is checked with the user-scoped client, never with the service-role client).
async function assertSuperAdmin(context: { supabase: any; userId: string }) {
  const { data, error } = await context.supabase
    .from("user_roles")
    .select("role")
    .eq("user_id", context.userId)
    .eq("role", "super_admin")
    .maybeSingle();
  if (error) throw new Error(error.message);
  if (!data) throw new Error("Forbidden: Super Admin only");
}

export const runAuditQueries = createServerFn({ method: "POST" })
  .middleware([requireSupabaseAuth])
  .handler(async ({ context }) => {
    await assertSuperAdmin(context as any);
    const { supabaseAdmin } = await import("@/integrations/supabase/client.server");
    try {
      const results: any = {};

      const { data: tables, error: tablesErr } = await supabaseAdmin.rpc("get_tables_audit" as any);
      results.tables = tables || { error: tablesErr?.message };

      const { data: buckets, error: bucketsErr } = await supabaseAdmin.storage.listBuckets();
      results.buckets = buckets?.map((b) => b.name) || { error: bucketsErr?.message };

      const { data: functions, error: functionsErr } = await supabaseAdmin.rpc("get_functions_audit" as any);
      results.functions = functions || { error: functionsErr?.message };

      const { data: cronJobs, error: cronErr } = await supabaseAdmin.rpc("get_cron_audit" as any);
      results.cron = cronJobs || { error: cronErr?.message };

      // Never return secrets (hook_secret, gmail history cursor) to the client.
      const { data: settings, error: settingsErr } = await supabaseAdmin
        .from("app_settings")
        .select("id, upi_id, upi_payee_name, payout_mode, maintenance_mode, commission_enabled, commission_percent, auto_cancel_enabled, pvp_enabled, updated_at")
        .eq("id", 1)
        .maybeSingle();
      results.settings = settings || { error: settingsErr?.message };

      return results;
    } catch (e: any) {
      return { error: e.message };
    }
  });

export const runManualAudit = createServerFn({ method: "POST" })
  .middleware([requireSupabaseAuth])
  .handler(async ({ context }) => {
    await assertSuperAdmin(context as any);
    const { supabaseAdmin } = await import("@/integrations/supabase/client.server");
    const { data: tables } = await supabaseAdmin.rpc("get_tables_audit" as any);
    const { data: functions } = await supabaseAdmin.rpc("get_functions_audit" as any);
    const { data: cron } = await supabaseAdmin.rpc("get_cron_audit" as any);
    const { data: buckets } = await supabaseAdmin.storage.listBuckets();

    return {
      tables: tables || {},
      functions: functions || {},
      cron: cron || [],
      buckets: buckets?.map((b) => b.name) || [],
    };
  });
