export const MATCH_TYPES = ["1v1", "2v2", "4v4"] as const;
export type MatchType = (typeof MATCH_TYPES)[number];

export const PVP_MAPS = ["Bermuda", "Purgatory", "Kalahari", "Alpine", "Nexterra", "Solara", "Iron Cage", "Bermuda Remastered"];

export const RULE_PRESETS = [
  "No Grenades",
  "Desert Eagle Only",
  "No Character Skills",
  "No Healing",
  "No Camping",
  "No Gloo Walls",
  "Headshot Only",
  "No Vehicles",
];

export const PAYOUT_MULTIPLIER = 1.8;

export function prizeFor(stake: number) {
  const s = Number(stake) || 0;
  return Math.round(s * PAYOUT_MULTIPLIER * 100) / 100;
}

export type PvpMatch = {
  id: string;
  title: string | null;
  match_type: string;
  mode: string | null;
  map: string | null;
  scheduled_at: string | null;
  rules: string[] | null;
  description: string | null;
  bet_amount: number;
  prize_amount: number;
  status: string;
  challenger_id: string;
  opponent_id: string | null;
  winner_id: string | null;
  claimed_winner_id: string | null;
  claimed_by: string | null;
  challenger_screenshot: string | null;
  opponent_screenshot: string | null;
  room_set_at: string | null;
  room_deadline_at?: string | null;
  cancel_reason?: string | null;
  disputed: boolean;
  dispute_reason: string | null;
  admin_note: string | null;
  result_accepted_at: string | null;
  resolved_at: string | null;
  created_at: string;
};

/** Server-authoritative deadline is enforced in the DB; this is display-only. */
export function roomDeadline(
  m: Pick<PvpMatch, "scheduled_at" | "room_deadline_at">,
  graceMinutes = 5,
): Date | null {
  if (m.room_deadline_at) return new Date(m.room_deadline_at);
  if (!m.scheduled_at) return null;
  return new Date(new Date(m.scheduled_at).getTime() + graceMinutes * 60_000);
}

export type LifecycleNotice = { tone: "info" | "warn" | "danger"; text: string };

/** User-facing lifecycle status line for a match. */
export function lifecycleNotice(
  m: Pick<PvpMatch, "status" | "scheduled_at" | "room_set_at" | "room_deadline_at" | "cancel_reason" | "opponent_id">,
  graceMinutes = 5,
): LifecycleNotice | null {
  if (m.status === "cancelled" || m.status === "refunded") {
    const slots = (m.cancel_reason ?? "").toLowerCase().includes("slots");
    return {
      tone: "danger",
      text: slots ? "Match Cancelled — Required Slots Not Filled" : "Match Cancelled — Full Refund",
    };
  }
  if (m.status !== "open" && m.status !== "accepted") return null;
  if (m.room_set_at) return null;
  const start = m.scheduled_at ? new Date(m.scheduled_at).getTime() : null;
  const now = Date.now();
  if (start !== null && now < start) return { tone: "info", text: "Waiting for Match Start" };
  const dl = roomDeadline(m, graceMinutes);
  if (!m.opponent_id) return { tone: "warn", text: "Waiting for an opponent to join" };
  if (dl && now >= dl.getTime() - 60_000) {
    return { tone: "danger", text: "⚠️ Room details not received yet. Match may be cancelled." };
  }
  return { tone: "warn", text: "Waiting for Room Details" };
}


export type PvpStage =
  | "waiting"
  | "full"
  | "room"
  | "live"
  | "submitted"
  | "completed"
  | "cancelled"
  | "refunded"
  | "disputed";

export function pvpStage(m: Pick<PvpMatch, "status" | "room_set_at" | "disputed" | "scheduled_at">): PvpStage {
  if (m.status === "cancelled") return "cancelled";
  if (m.status === "refunded") return "refunded";
  if (m.status === "resolved") return "completed";
  if (m.disputed) return "disputed";
  if (m.status === "submitted") return "submitted";
  if (m.status === "accepted") {
    if (!m.room_set_at) return "full";
    if (m.scheduled_at && new Date(m.scheduled_at).getTime() <= Date.now()) return "live";
    return "room";
  }
  return "waiting";
}

export const STAGE_META: Record<PvpStage, { label: string; className: string }> = {
  waiting: { label: "Waiting for Opponent", className: "bg-warning/15 text-warning ring-warning/40" },
  full: { label: "Full", className: "bg-primary/15 text-primary ring-primary/40" },
  room: { label: "Room Created", className: "bg-accent/15 text-accent ring-accent/40" },
  live: { label: "Live", className: "bg-success/15 text-success ring-success/40" },
  submitted: { label: "Proof Submitted", className: "bg-primary/15 text-primary ring-primary/40" },
  completed: { label: "Completed", className: "bg-success/15 text-success ring-success/40" },
  cancelled: { label: "Cancelled", className: "bg-muted text-muted-foreground ring-border" },
  refunded: { label: "Refunded", className: "bg-muted text-muted-foreground ring-border" },
  disputed: { label: "Disputed", className: "bg-destructive/15 text-destructive ring-destructive/40" },
};

export function errMsg(e: unknown, fallback = "Something went wrong") {
  const m = (e as { message?: string } | null)?.message;
  if (!m) return fallback;
  return m.replace(/^.*?:\s*/, "").slice(0, 160) || fallback;
}
