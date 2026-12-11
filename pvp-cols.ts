// Safe column list for client reads of `pvp_challenges`.
// `room_id` and `room_password` are intentionally omitted — SELECT on those columns
// is revoked for anon/authenticated in the database, and clients must fetch them via
// the `pvp_get_room` RPC which enforces participation / opponent-joined rules.
export const PVP_COLS =
  "id,title,match_type,mode,map,note,description,rules,scheduled_at," +
  "bet_amount,prize_amount,status,challenger_id,opponent_id,winner_id," +
  "claimed_winner_id,claimed_by,challenger_screenshot,opponent_screenshot," +
  "challenger_submitted_at,opponent_submitted_at,room_set_at,disputed,dispute_reason," +
  "room_deadline_at,cancel_reason," +
  "admin_note,result_accepted_at,resolved_at,resolved_by,created_at,updated_at";

