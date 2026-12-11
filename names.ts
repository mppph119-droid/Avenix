import { useQuery } from "@tanstack/react-query";
import { supabase } from "@/integrations/supabase/client";

export type NameMap = Record<string, string>;

export async function fetchDisplayNames(ids: string[]): Promise<NameMap> {
  const unique = [...new Set(ids.filter(Boolean))];
  if (unique.length === 0) return {};
  const { data, error } = await supabase.rpc("public_display_names" as any, { _ids: unique });
  if (error) throw error;
  const map: NameMap = {};
  ((data ?? []) as any[]).forEach((p) => {
    map[p.id] = p.username || p.ff_ign || "Player";
  });
  return map;
}

/** Resolves user ids to their FireEdgeX usernames (falls back to in-game name). */
export function useDisplayNames(ids: string[], keyPrefix = "names") {
  const unique = [...new Set(ids.filter(Boolean))].sort();
  return useQuery({
    queryKey: [keyPrefix, unique.join(",")],
    enabled: unique.length > 0,
    staleTime: 60_000,
    queryFn: () => fetchDisplayNames(unique),
  });
}

/** Current user's own username — used to gate Clans / PvP. */
export function useMyUsername(userId?: string) {
  return useQuery({
    queryKey: ["my-username", userId],
    enabled: !!userId,
    staleTime: 30_000,
    queryFn: async () => {
      const { data, error } = await supabase
        .from("profiles")
        .select("username")
        .eq("id", userId!)
        .maybeSingle();
      if (error) throw error;
      return (data?.username ?? "") as string;
    },
  });
}
