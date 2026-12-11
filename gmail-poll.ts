import { createFileRoute } from "@tanstack/react-router";
import { verifyHookSecret } from "@/lib/hook-secret.server";

export const Route = createFileRoute("/api/public/hooks/gmail-poll")({
  server: {
    handlers: {
      POST: async ({ request }) => {
        if (!(await verifyHookSecret(request))) {
          return new Response("Unauthorized", { status: 401 });
        }
        const { runGmailPoll } = await import("@/lib/gmail-poll.server");
        try {
          return Response.json(await runGmailPoll());
        } catch (e: any) {
          return Response.json({ error: String(e?.message ?? e) }, { status: 500 });
        }
      },
    },
  },
});
