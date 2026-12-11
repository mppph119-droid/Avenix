// Random first-party device/installation identifier.
// NOTE: this is NOT a hardware id. It is a random value stored in this app's
// localStorage and it changes when browser data is cleared, on a different
// browser, or after a reinstall. Treat matches as a weak signal only.
const KEY = "fex_install_id";

export function getInstallationId(): string | null {
  if (typeof window === "undefined") return null;
  try {
    let v = window.localStorage.getItem(KEY);
    if (!v) {
      v = (crypto.randomUUID?.() ?? Math.random().toString(36).slice(2) + Date.now().toString(36));
      window.localStorage.setItem(KEY, v);
    }
    return v;
  } catch {
    return null;
  }
}
