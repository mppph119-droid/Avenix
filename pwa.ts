const SW_URL = "/sw.js";

function isRefusedContext(): string | null {
  if (!import.meta.env.PROD) return null; 
  if (typeof window === "undefined") return "ssr";
  try {
    if (window.top !== window.self) return "iframe";
  } catch {
    return "iframe";
  }
  const host = window.location.hostname;
  if (host.startsWith("id-preview--") || host.startsWith("preview--")) return "preview";
  if (host === "lovableproject.com" || host.endsWith(".lovableproject.com")) return "lovable";
  return null;
}

export async function registerPWA() {
  const refused = isRefusedContext();
  if (refused) return;
  
  if (!("serviceWorker" in navigator)) return;

  try {
    const registration = await navigator.serviceWorker.register(SW_URL, { scope: "/" });
    console.log("[pwa] sw registered:", registration.scope);
  } catch (err) {
    console.warn("[pwa] sw register failed", err);
  }
}
