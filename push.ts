import { supabase } from "@/integrations/supabase/client";
import { getMessagingSafe, getToken, onMessage, VAPID_KEY } from "./firebase";

const SW_URL = "/firebase-messaging-sw.js";
// Dedicated scope so the FCM worker can coexist with the PWA worker at "/".
// Two registrations cannot share the same scope — the second one replaces the first.
const SW_SCOPE = "/firebase-cloud-messaging-push-scope";
const PROMPT_KEY = "fe.push.prompted";

async function ensureSW(): Promise<ServiceWorkerRegistration | null> {
  if (typeof window === "undefined" || !("serviceWorker" in navigator)) return null;
  try {
    const regs = await navigator.serviceWorker.getRegistrations();
    const existing = regs.find((r) => {
      const url = r.active?.scriptURL || r.waiting?.scriptURL || r.installing?.scriptURL || "";
      return url.includes("firebase-messaging-sw");
    });
    if (existing) return existing;
    return await navigator.serviceWorker.register(SW_URL, { scope: SW_SCOPE });
  } catch (e) {
    console.warn("[push] SW register failed", e);
    return null;
  }
}

export async function registerPushForUser(userId: string): Promise<string | null> {
  try {
    if (typeof window === "undefined" || !("Notification" in window)) return null;
    if (Notification.permission === "denied") return null;
    const messaging = await getMessagingSafe();
    if (!messaging) return null;
    const swReg = await ensureSW();
    if (!swReg) return null;
    const token = await getToken(messaging, {
      vapidKey: VAPID_KEY,
      serviceWorkerRegistration: swReg,
    });
    if (!token) return null;
    await supabase
      .from("user_fcm_tokens" as any)
      .upsert(
        {
          user_id: userId,
          token,
          platform: navigator.platform || "web",
          user_agent: navigator.userAgent.slice(0, 300),
          last_seen_at: new Date().toISOString(),
        },
        { onConflict: "token" },
      );
    return token;
  } catch (e) {
    console.warn("[push] register failed", e);
    return null;
  }
}

export async function requestAndRegisterPush(userId: string, opts: { silent?: boolean } = {}): Promise<boolean> {
  if (typeof window === "undefined" || !("Notification" in window)) return false;
  let perm = Notification.permission;
  if (perm === "default") {
    if (opts.silent) return false;
    perm = await Notification.requestPermission();
  }
  if (perm !== "granted") return false;
  const token = await registerPushForUser(userId);
  return !!token;
}

export async function maybePromptPush(userId: string): Promise<void> {
  if (typeof window === "undefined" || !("Notification" in window)) return;
  // Already prompted this browser
  if (localStorage.getItem(PROMPT_KEY) === "1") {
    // still refresh token if already granted
    if (Notification.permission === "granted") await registerPushForUser(userId);
    return;
  }
  if (Notification.permission === "granted") {
    await registerPushForUser(userId);
    localStorage.setItem(PROMPT_KEY, "1");
    return;
  }
  if (Notification.permission === "denied") {
    localStorage.setItem(PROMPT_KEY, "1");
    return;
  }
  // Delay by 3s so it doesn't fire during splash / auth flash
  setTimeout(async () => {
    const perm = await Notification.requestPermission();
    localStorage.setItem(PROMPT_KEY, "1");
    if (perm === "granted") await registerPushForUser(userId);
  }, 3000);
}

export function attachForegroundListener(onNav: (link: string) => void) {
  if (typeof window === "undefined") return () => {};
  const handler = (e: MessageEvent) => {
    if (e.data && e.data.type === "FCM_NAV" && e.data.link) onNav(e.data.link);
  };
  navigator.serviceWorker?.addEventListener("message", handler);

  let unsubFg = () => {};
  (async () => {
    const messaging = await getMessagingSafe();
    if (!messaging) return;
    unsubFg = onMessage(messaging, (payload) => {
      const data: any = payload.data || {};
      const title = data.title || payload.notification?.title || "FireEdgeX";
      const body = data.body || payload.notification?.body || "";
      // Show a lightweight toast in-app via CustomEvent (Toaster handled elsewhere)
      window.dispatchEvent(new CustomEvent("fe:push", { detail: { title, body, link: data.link } }));
    });
  })();

  return () => {
    navigator.serviceWorker?.removeEventListener("message", handler);
    unsubFg();
  };
}
