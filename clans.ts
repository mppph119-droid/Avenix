export const XP_PER_LEVEL = 500;

export type ClanRole = "leader" | "co_leader" | "member";

export type Clan = {
  id: string;
  name: string;
  tag: string;
  description: string | null;
  logo_url: string | null;
  banner_url: string | null;
  is_public: boolean;
  max_members: number;
  leader_id: string;
  xp: number;
  total_wins: number;
  total_matches: number;
  created_at: string;
};

export type ClanMember = {
  id: string;
  clan_id: string;
  user_id: string;
  role: ClanRole;
  joined_at: string;
};

export const MAX_MEMBER_OPTIONS = [10, 25, 50, 100] as const;

export function clanLevel(xp: number) {
  return Math.floor((xp || 0) / XP_PER_LEVEL) + 1;
}

export function clanXpProgress(xp: number) {
  const into = (xp || 0) % XP_PER_LEVEL;
  return { into, need: XP_PER_LEVEL, percent: Math.round((into / XP_PER_LEVEL) * 100) };
}

export function roleLabel(r: ClanRole | string) {
  return r === "leader" ? "Leader" : r === "co_leader" ? "Co-Leader" : "Member";
}

export function roleTone(r: ClanRole | string) {
  return r === "leader"
    ? "bg-primary/15 text-primary ring-primary/40"
    : r === "co_leader"
      ? "bg-accent/15 text-accent ring-accent/40"
      : "bg-secondary text-muted-foreground ring-border";
}
