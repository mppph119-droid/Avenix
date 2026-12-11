/**
 * Rewrites a Supabase Storage public-object URL to the on-the-fly image
 * render endpoint so we can serve a properly sized/compressed variant.
 * Non-Supabase URLs (CDN pointers, local /banners/*, etc.) pass through.
 */
export function resizedUrl(
  url: string | null | undefined,
  opts: { w?: number; h?: number; q?: number; resize?: "cover" | "contain" | "fill" } = {}
): string {
  if (!url) return "";
  const { w, h, q = 70, resize = "cover" } = opts;
  // Only rewrite Supabase storage public object URLs
  const marker = "/storage/v1/object/public/";
  const i = url.indexOf(marker);
  if (i === -1) return url;
  const base = url.slice(0, i);
  const rest = url.slice(i + marker.length);
  const params = new URLSearchParams();
  if (w) params.set("width", String(w));
  if (h) params.set("height", String(h));
  params.set("quality", String(q));
  params.set("resize", resize);
  return `${base}/storage/v1/render/image/public/${rest}?${params.toString()}`;
}
