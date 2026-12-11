# Functional Audit Report - FireEdgeX

## ✅ Working Features
- **User Registration & Login:** Registration flow verified with state-based restrictions and age validation.
- **Session Persistence:** Auth context correctly maintains session across reloads.
- **Tournament Discovery:** Home page correctly displays tournament categories and active matches.
- **Leaderboards:** Real-time winner tickers and global rankings are functional.
- **Profile System:** User profiles with Free Fire UID/IGN linkage are active.
- **Legal & Compliance:** Privacy, Terms, and Refund policies are correctly routed.

## ⚠️ Partially Working Features
- **Admin Panel:** Accessibility is correctly restricted (RLS working), but requires `staff` role assignment via database for full testing.
- **Wallet & Deposits:** UI is functional; backend processing depends on external UPI reconciliation (Gmail Hook) which is configured but requires live transaction data.
- **Clans & PvP:** Routes and schema are ready; requires multiple active users to test matchmaking and invitations.

## ❌ Broken Features
- **Cron-to-Webhook:** Currently pointing to a placeholder URL.
  - **Cause:** Migrated project requires its own stable deployment URL.
  - **Fix Applied:** Created `app_settings.hook_base_url` for dynamic resolution.
  - **Manual Action:** Run `UPDATE public.app_settings SET hook_base_url = 'YOUR_URL' WHERE id = 1;` after deployment.

## Technical Summary
- **Database:** 62 migrations applied successfully (58 baseline + 3 patches + 1 audit helper).
- **Storage:** All 8 buckets (`avatars`, `kyc-docs`, etc.) verified present.
- **Security:** RLS policies correctly block unauthorized access to admin and sensitive roster data.
