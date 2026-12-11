import { createFileRoute } from "@tanstack/react-router";
import { dispatchDuePushes } from "@/lib/push.functions";
import { verifyHookSecret } from "@/lib/hook-secret.server";

export const Route = createFileRoute("/api/public/hooks/dispatch-push")({
  server: {
    handlers: {
      POST: async ({ request }) => {
        if (!(await verifyHookSecret(request))) {
          return new Response("Unauthorized", { status: 401 });
        }
        try {
          const res = await dispatchDuePushes();
          return Response.json({ ok: true, ...res });
        } catch (e: any) {
          return Response.json({ ok: false, error: e?.message || "error" }, { status: 500 });
        }
      },
      GET: async () => new Response("Unauthorized", { status: 401 }),
    },
  },
});
