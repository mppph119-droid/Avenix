import { useQuery } from "@tanstack/react-query";
import { supabase } from "@/integrations/supabase/client";

export function useSettings() {
  return useQuery({
    queryKey: ["app_settings"],
    queryFn: async () =>
      (await supabase.from("public_app_settings" as any).select("*").eq("id", 1).maybeSingle()).data ?? null,
    staleTime: 60_000,
    gcTime: 5 * 60_000,
  });
}
