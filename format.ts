export const inr = (n: number | string | null | undefined) => {
  const v = Number(n ?? 0);
  return "₹" + v.toLocaleString("en-IN", { maximumFractionDigits: 2 });
};

export const fmtDate = (s: string | null | undefined) => {
  if (!s) return "";
  const d = new Date(s);
  return d.toLocaleString("en-IN", { day: "2-digit", month: "short", hour: "2-digit", minute: "2-digit" });
};

export const fmtRel = (s: string | null | undefined) => {
  if (!s) return "";
  const ms = new Date(s).getTime() - Date.now();
  const abs = Math.abs(ms);
  const m = Math.round(abs / 60000);
  if (m < 60) return ms >= 0 ? `in ${m}m` : `${m}m ago`;
  const h = Math.round(m / 60);
  if (h < 24) return ms >= 0 ? `in ${h}h` : `${h}h ago`;
  const d = Math.round(h / 24);
  return ms >= 0 ? `in ${d}d` : `${d}d ago`;
};
