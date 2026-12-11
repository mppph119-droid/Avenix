# Project Documentation: FireEdgeX

## 1. Database Overview

### 1.1 Database ER Diagram
The project uses a normalized relational schema on Supabase.
- **Core Entities**: `profiles`, `tournaments`, `match_rooms`, `participants`, `clans`, `wallets`, `transactions`.
- **Relationships**:
  - `profiles` (1:1) `wallets`
  - `tournaments` (1:N) `match_rooms`
  - `profiles` (1:N) `participants` (linking to tournaments/matches)
  - `profiles` (N:M via `clan_members`) `clans`
  - `profiles` (1:N) `transactions`

### 1.2 All Tables
Major tables in the `public` schema:
- `profiles`: User information, game IDs (Free Fire UID/IGN).
- `tournaments`: Event details, status, prize pools.
- `match_rooms`: Specific match instances within a tournament.
- `participants`: Links users to matches/tournaments with status.
- `wallets`: Virtual currency balances for each user.
- `transactions`: Log of all deposits, withdrawals, and tournament fees.
- `clans`: Team-based organization.
- `user_roles`: RBAC storage (`admin`, `staff`, `user`).
- `app_settings`: Global configuration (e.g., `hook_base_url`).

### 1.3 RPC Functions
The database includes ~110 security-definer functions for business logic:
- `has_role(uid, role)`: Role check.
- `reveal_scheduled_rooms()`: Automated room reveal logic.
- `dispatch_due_broadcasts()`: Push notification dispatcher.
- `handle_new_user()`: Auth trigger to create profile/wallet.
- `process_tournament_join()`: Atomic joining logic with balance checks.

### 1.4 Storage Buckets
The system uses 8 dedicated storage buckets:
- `avatars`: User profile pictures.
- `clan-assets`: Clan logos and banners.
- `ff-id-images`: KYC/Identity verification images.
- `kyc-docs`: Legal documentation.
- `landing-assets`: UI/Marketing assets.
- `posters`: Tournament promotional images.
- `pvp-proofs`: User-submitted match results.
- `screenshots`: General app screenshots.

---

## 2. Infrastructure & Logic

### 2.1 Authentication Flow
- **Provider**: Supabase Auth (Email/Password).
- **Middleware**: `src/integrations/supabase/auth-middleware.ts` handles session injection for SSR.
- **Persistence**: Managed via `localStorage` on client and cookies for server-side route guards.

### 2.2 User Roles & Permissions
- **System**: RBAC via `public.user_roles` table.
- **Roles**:
  - `user`: Default. Can participate in matches.
  - `staff`: Can manage match rooms and verify proofs.
  - `admin`: Full access to admin dashboard and system settings.
- **Security**: enforced via RLS (Row Level Security) on every table using `has_role()` helper.

### 2.3 API Routes & Server Functions
- **Internal (Server Functions)**:
  - `src/lib/staff.functions.ts`: Admin/Staff operations.
  - `src/lib/push.functions.ts`: Firebase push notifications.
- **Public (Webhooks/Hooks)**:
  - `/api/public/hooks/gmail-poll`: UPI deposit reconciliation.
  - `/api/public/hooks/dispatch-push`: Cron-triggered notification sender.

### 2.4 Cron Jobs
Automated tasks scheduled via `pg_cron`:
- `reveal-scheduled-rooms`: Runs every minute to unlock match room details.
- `dispatch-due-broadcasts`: Runs every minute for scheduled notifications.
- `gmail-poll`: Polls Gmail API for transaction emails.
- `fireedge-dispatch-push`: Triggers the push notification webhook.

### 2.5 External Services
- **Supabase**: Primary database, auth, and storage.
- **Firebase (FCM)**: Push notification delivery.
- **Gmail API**: Monitoring transaction confirmation emails.
- **Lovable AI Gateway**: Used for email parsing and logic helpers.

---

## 3. Environment Variables
Required variables for both development and production:
- `VITE_SUPABASE_URL`: Supabase project endpoint.
- `VITE_SUPABASE_PUBLISHABLE_KEY`: Public client key.
- `SUPABASE_SERVICE_ROLE_KEY`: Admin key for server functions (SECRET).
- `LOVABLE_API_KEY`: Authentication for Lovable AI Gateway (SECRET).
- `GOOGLE_MAIL_API_KEY`: API access for transaction polling (SECRET).
- `FIREBASE_SERVICE_ACCOUNT_JSON`: FCM configuration (SECRET).

---

## 4. Operational Instructions

### 4.1 Setup & Deployment
1. **Database**: Apply migrations in `supabase/migrations/` to a fresh project.
2. **Extensions**: Ensure `pg_net` and `pg_cron` are enabled.
3. **Storage**: Create the 8 buckets listed in section 1.4.
4. **Environment**: Set all required secrets in the hosting environment (Cloudflare/Vercel).
5. **Hook URL**: Update the `hook_base_url` in `app_settings` after deployment.

### 4.2 Backup & Restore
- **Schema**: Keep the `supabase/migrations/` folder version-controlled.
- **Data**: Use `supabase db dump --data-only` for regular backups.
- **Auth**: Export auth users separately via Supabase CLI to preserve UUIDs.
- **Restore**: Run migrations first, then import data dumps.

### 4.3 Developer Notes
- **UI Architecture**: TanStack Start v1 (React 19 + TanStack Router).
- **Styling**: Tailwind CSS v4.
- **Type Safety**: All database interactions use generated TypeScript types.
- **Safety Rule**: Never modify `supabase/migrations/` directly once applied; create new migration files for schema changes.
