// Lightweight DOM confetti — no deps, GPU-friendly, self-cleans.
const COLORS = ["#F5A623", "#E94560", "#4CC38A", "#7C3AED", "#F97316", "#FDE68A"];

export function fireConfetti(count = 60) {
  if (typeof window === "undefined") return;
  if (window.matchMedia?.("(prefers-reduced-motion: reduce)").matches) return;

  const frag = document.createDocumentFragment();
  const pieces: HTMLElement[] = [];
  const w = window.innerWidth;

  for (let i = 0; i < count; i++) {
    const el = document.createElement("span");
    el.className = "confetti-piece";
    el.style.left = `${Math.random() * w}px`;
    el.style.setProperty("--dx", `${(Math.random() - 0.5) * 220}px`);
    el.style.background = COLORS[i % COLORS.length];
    el.style.animationDuration = `${1600 + Math.random() * 1400}ms`;
    el.style.animationDelay = `${Math.random() * 200}ms`;
    el.style.borderRadius = Math.random() > 0.6 ? "50%" : "2px";
    frag.appendChild(el);
    pieces.push(el);
  }

  document.body.appendChild(frag);
  setTimeout(() => pieces.forEach((p) => p.remove()), 3400);
}
