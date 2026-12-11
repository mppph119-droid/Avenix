import { createServerFn } from "@tanstack/react-start";
import { supabaseAdmin } from "@/integrations/supabase/client.server";

export const getLiveTableCount = createServerFn({ method: "GET" })
  .handler(async () => {
    const { data, error } = await supabaseAdmin.rpc('get_table_count' as any);
    if (error) {
      // If RPC doesn't exist, try a raw query via postgrest if possible (unlikely without RPC)
      // Since we can't run raw SQL easily without RPC, we'll try to list buckets as a proxy for 'is it empty'
      const { data: buckets } = await supabaseAdmin.storage.listBuckets();
      return { error: error.message, buckets: buckets?.length };
    }
    return { count: data };
  });

export const listPublicTables = createServerFn({ method: "GET" })
  .handler(async () => {
    // Attempting to query the information_schema via standard select if permitted or RPC
    const { data, error } = await supabaseAdmin.from('profiles').select('id').limit(1);
    return { profiles_exists: !error, error: error?.message };
  });
