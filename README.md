# FireEdgeX (Android)

Native Kotlin & Jetpack Compose rewrite of the **FireEdgeX** Free Fire esports tournament, PvP challenge, clan, wallet, and FF ID marketplace application.

## Features
- **Tournaments Arena**: Filter by Battle Royale (`BR`), Clash Squad (`CS`), and `Lone Wolf`, view slot capacity, join matches with atomic wallet balance checks, unlock Room ID & Password credentials, submit match results with screenshot proof (Android Photo Picker), and raise disputes.
- **1v1 / 2v2 / 4v4 PvP Arena**: Create and accept custom challenges with map & rule presets, `1.8x` prize calculation, room credential sharing, result claims, and dispute resolution.
- **Clans & Squads**: Create/join clans with XP level progression, manage Leader/Co-Leader/Member rosters, clan chat, and saved 4-player squads.
- **FF ID Store**: Browse verified Free Fire account listings (Evo Guns, Bundles, Emotes) and purchase via wallet escrow.
- **Wallet & Ledger**: Balance overview, daily login streak rewards, promo code redemption (`FIRE50`, `EDGE100`), UPI deposit requests, withdrawals with KYC threshold checks, and full transaction history.
- **Staff & Admin Console**: Host tournaments, broadcast room credentials, settle match payouts, approve/reject deposits, withdrawals & KYC, resolve PvP disputes, deliver FF ID orders, and toggle platform kill switches.

## Tech Stack
- **Language**: Kotlin
- **UI**: Jetpack Compose + Material 3 (Dark Obsidian & Amber Gold theme, bundled Rajdhani & Inter typography)
- **Persistence**: Room Database (`AppDatabase`) with reactive `Flow` / `StateFlow` MVVM architecture
- **Navigation**: Type-safe Navigation Compose (`@Serializable` routes) with adaptive `NavigationBar` / `NavigationRail`
