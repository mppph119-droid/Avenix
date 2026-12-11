// Current build version — bump when publishing a new release so clients
// running an older version see the update dialog.
export const APP_VERSION = "1.0.0";

// Compare two semver-ish strings. Returns 1 if a > b, -1 if a < b, 0 if equal.
// Non-numeric segments are compared lexicographically as a fallback.
export function compareVersions(a: string, b: string): number {
  const pa = String(a || "0").split(".");
  const pb = String(b || "0").split(".");
  const len = Math.max(pa.length, pb.length);
  for (let i = 0; i < len; i++) {
    const na = parseInt(pa[i] ?? "0", 10);
    const nb = parseInt(pb[i] ?? "0", 10);
    if (!isNaN(na) && !isNaN(nb)) {
      if (na > nb) return 1;
      if (na < nb) return -1;
    } else {
      const sa = pa[i] ?? "";
      const sb = pb[i] ?? "";
      if (sa > sb) return 1;
      if (sa < sb) return -1;
    }
  }
  return 0;
}

export function isNewerVersion(remote: string, local: string): boolean {
  return compareVersions(remote, local) > 0;
}
