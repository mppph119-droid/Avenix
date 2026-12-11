// Safe column list for client reads of `app_settings`.
// `hook_secret` is intentionally omitted — SELECT on it is revoked for anon/authenticated
// in the database and it is only read by server-side privileged code.
export const SETTINGS_COLS =
  "id,upi_id,upi_payee_name,upi_qr_url,auth_methods,payout_mode,updated_at," +
  "feature_leaderboard,feature_referrals,feature_streaks,feature_squads,feature_promo," +
  "feature_kyc_required,feature_sounds,maintenance_mode,maintenance_message," +
  "referral_bonus,streak_reward,theme_accent,withdrawal_min,withdrawal_max," +
  "withdrawal_daily_cap,kyc_threshold,min_deposit,max_deposit,announcement_text," +
  "rules_html,gmail_last_history_id,min_fund_deposit,fund_bonus_percent," +
  "famapp_sender_filter,commission_enabled,commission_percent,staff_withdrawal_min," +
  "block_deposits,block_withdrawals,block_joins,kill_switch_message," +
  "deposit_playthrough_multiplier,pvp_min_bet,pvp_enabled,pvp_payout_multiplier," +
  "pvp_max_bet,deposit_cashback_percent,deposit_cashback_max," +
  "pvp_auto_cancel_enabled,pvp_join_deadline_minutes,pvp_room_grace_minutes," +
  "auto_cancel_enabled,auto_cancel_grace_minutes";

