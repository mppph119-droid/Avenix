import { createServerFn } from "@tanstack/react-start";
import { requireSupabaseAuth } from "@/integrations/supabase/auth-middleware";
import { z } from "zod";

async function assertSuperAdmin(ctx: { supabase: any; userId: string }) {
  const { data, error } = await ctx.supabase
    .from("user_roles")
    .select("role")
    .eq("user_id", ctx.userId)
    .eq("role", "super_admin")
    .maybeSingle();
  if (error) throw new Error(error.message);
  if (!data) throw new Error("Forbidden: Super Admin only");
}

// Create a new staff account with email/password. Super Admin only.
export const createStaffAccount = createServerFn({ method: "POST" })
  .middleware([requireSupabaseAuth])
  .inputValidator((d: { email: string; password: string; username?: string }) =>
    z
      .object({
        email: z.string().email(),
        password: z.string().min(8).max(200),
        username: z.string().min(2).max(50).optional(),
      })
      .parse(d),
  )
  .handler(async ({ data, context }) => {
    await assertSuperAdmin(context as any);
    const { supabaseAdmin } = await import("@/integrations/supabase/client.server");
    const { data: created, error } = await supabaseAdmin.auth.admin.createUser({
      email: data.email,
      password: data.password,
      email_confirm: true,
      user_metadata: { username: data.username ?? data.email.split("@")[0] },
    });
    if (error || !created.user) throw new Error(error?.message ?? "Create failed");
    const uid = created.user.id;
    // handle_new_user trigger creates profile + 'user' role
    const { error: rErr } = await supabaseAdmin
      .from("user_roles")
      .insert({ user_id: uid, role: "staff" });
    if (rErr && !rErr.message.includes("duplicate")) throw new Error(rErr.message);
    await supabaseAdmin.from("audit_log").insert({
      actor_id: (context as any).userId,
      action: "create_staff",
      target_type: "profiles",
      target_id: uid,
      payload: { email: data.email },
    });
    return { ok: true, id: uid };
  });

// Reset a staff or user password. Super Admin only.
export const resetUserPassword = createServerFn({ method: "POST" })
  .middleware([requireSupabaseAuth])
  .inputValidator((d: { userId: string; password: string }) =>
    z.object({ userId: z.string().uuid(), password: z.string().min(8).max(200) }).parse(d),
  )
  .handler(async ({ data, context }) => {
    await assertSuperAdmin(context as any);
    const { supabaseAdmin } = await import("@/integrations/supabase/client.server");
    const { error } = await supabaseAdmin.auth.admin.updateUserById(data.userId, {
      password: data.password,
    });
    if (error) throw new Error(error.message);
    await supabaseAdmin.from("audit_log").insert({
      actor_id: (context as any).userId,
      action: "reset_password",
      target_type: "profiles",
      target_id: data.userId,
      payload: {},
    });
    return { ok: true };
  });

// Fully delete a staff/user account. Super Admin only.
export const deleteUserAccount = createServerFn({ method: "POST" })
  .middleware([requireSupabaseAuth])
  .inputValidator((d: { userId: string }) => z.object({ userId: z.string().uuid() }).parse(d))
  .handler(async ({ data, context }) => {
    await assertSuperAdmin(context as any);
    if (data.userId === (context as any).userId) throw new Error("Cannot delete yourself");
    const { supabaseAdmin } = await import("@/integrations/supabase/client.server");
    const { error } = await supabaseAdmin.auth.admin.deleteUser(data.userId);
    if (error) throw new Error(error.message);
    await supabaseAdmin.from("audit_log").insert({
      actor_id: (context as any).userId,
      action: "delete_account",
      target_type: "profiles",
      target_id: data.userId,
      payload: {},
    });
    return { ok: true };
  });
