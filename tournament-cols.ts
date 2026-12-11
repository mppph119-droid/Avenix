// Safe column list for public/authenticated reads of the `tournaments` table.
// `room_id` and `room_password` are intentionally omitted — clients must fetch
// them via the `get_tournament_room` RPC which enforces reveal-time + participation.
export const TOURNAMENT_COLS =
  "id,title,description,game_mode,mode,map,team_size,reveal_minutes,match_time," +
  "entry_fee,total_prize,per_kill_bonus,placement_prizes,status,max_slots,filled_slots," +
  "room_reveal_at,room_revealed,host_id,total_collection,platform_profit,commission_settled," +
  "created_at,updated_at";
