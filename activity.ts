import { useEffect } from "react";
import { supabase } from "@/integrations/supabase/client";
import { useAuth } from "@/lib/auth";

function isPWA(): boolean {
  if (typeof window === "undefined") return false;
  return (
    window.matchMedia?.("(display-mode: standalone)").matches ||
    // @ts-ignore iOS Safari
    window.navigator.standalone === true
  );
}

function detectPlatform(): string {
  if (typeof navigator === "undefined") return "unknown";
  const ua = navigator.userAgent || "";
  let base = "web";
  if (/android/i.test(ua)) base = "android";
  else if (/iphone|ipad|ipod/i.test(ua)) base = "ios";
  else if (/windows/i.test(ua)) base = "windows";
  else if (/mac/i.test(ua)) base = "mac";
  else if (/linux/i.test(ua)) base = "linux";
  return isPWA() ? `${base}-pwa` : base;
}


const APP_VERSION = "1.0.0";

/** Tracks app opens + periodic heartbeat so admins get last_active_at. */
export function useActivityTracker() {
  const { user } = useAuth();

  useEffect(() => {
    if (!user) return;

    // Fire app open once per tab session
    const key = `app_opened_v2_${user.id}`;
    if (!sessionStorage.getItem(key)) {
      supabase.rpc("track_app_open" as any, {
        _platform: detectPlatform(),
        _version: APP_VERSION,
      }).then(() => sessionStorage.setItem(key, "1"));
    }

    // Heartbeat every 90s while tab is visible
    const beat = () => {
      if (document.visibilityState === "visible") {
        supabase.rpc("track_activity" as any);
      }
    };
    beat();
    const iv = setInterval(beat, 90_000);
    const onVis = () => { if (document.visibilityState === "visible") beat(); };
    document.addEventListener("visibilitychange", onVis);
    return () => { clearInterval(iv); document.removeEventListener("visibilitychange", onVis); };
  }, [user?.id]);
}
