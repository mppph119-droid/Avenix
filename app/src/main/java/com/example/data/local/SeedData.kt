package com.example.data.local

object SeedData {
    suspend fun seedIfEmpty(dao: FireEdgeXDao) {
        if (dao.countProfiles() > 0) return

        val now = System.currentTimeMillis()
        val hour = 3_600_000L
        val min = 60_000L

        // Settings
        dao.upsertSettings(AppSettingsEntity())

        // Demo accounts (Player, Staff, Admin + Top Leaderboard Rivals)
        val profiles = listOf(
            UserProfileEntity(
                id = "u_player",
                email = "player@fireedgex.gg",
                passwordHash = "player123",
                username = "BlazeStriker",
                ffIgn = "FX•BLAZE99",
                ffUid = "2489104431",
                phone = "9876543210",
                role = "USER",
                walletBalance = 850.0,
                wagerRequired = 50.0,
                referralCode = "BLAZE99",
                currentStreak = 3,
                longestStreak = 7,
                kycStatus = "none",
                totalWins = 14,
                totalKills = 89,
                totalEarnings = 4250.0,
                matchesJoined = 28
            ),
            UserProfileEntity(
                id = "u_staff",
                email = "staff@fireedgex.gg",
                passwordHash = "staff123",
                username = "ModVortex",
                ffIgn = "FX•VORTEX",
                ffUid = "1983320112",
                phone = "9811223344",
                role = "STAFF",
                walletBalance = 1420.0,
                referralCode = "VORTEX7",
                currentStreak = 5,
                longestStreak = 12,
                kycStatus = "approved",
                totalWins = 21,
                totalKills = 132,
                totalEarnings = 6840.0,
                matchesJoined = 40
            ),
            UserProfileEntity(
                id = "u_admin",
                email = "admin@fireedgex.gg",
                passwordHash = "admin123",
                username = "EdgeCommander",
                ffIgn = "FX•ADMIN",
                ffUid = "1000000001",
                phone = "9999900001",
                role = "ADMIN",
                walletBalance = 5000.0,
                referralCode = "EDGEADMIN",
                currentStreak = 10,
                longestStreak = 30,
                kycStatus = "approved",
                totalWins = 34,
                totalKills = 210,
                totalEarnings = 12400.0,
                matchesJoined = 55
            ),
            UserProfileEntity(
                id = "u_rival1",
                email = "raistar@fireedgex.gg",
                passwordHash = "demo",
                username = "CrimsonPhantom",
                ffIgn = "PHANTOM•OP",
                ffUid = "3301928471",
                role = "USER",
                walletBalance = 2200.0,
                referralCode = "PHANTOM1",
                kycStatus = "approved",
                totalWins = 42,
                totalKills = 294,
                totalEarnings = 18650.0,
                matchesJoined = 71
            ),
            UserProfileEntity(
                id = "u_rival2",
                email = "shadow@fireedgex.gg",
                passwordHash = "demo",
                username = "ShadowRush",
                ffIgn = "SHADOW•FF",
                ffUid = "4410293847",
                role = "USER",
                walletBalance = 1640.0,
                referralCode = "SHADOW22",
                kycStatus = "approved",
                totalWins = 31,
                totalKills = 240,
                totalEarnings = 14920.0,
                matchesJoined = 58
            ),
            UserProfileEntity(
                id = "u_rival3",
                email = "kobra@fireedgex.gg",
                passwordHash = "demo",
                username = "KobraSniper",
                ffIgn = "KOBRA•AWM",
                ffUid = "5520193844",
                role = "USER",
                walletBalance = 940.0,
                referralCode = "KOBRA44",
                totalWins = 19,
                totalKills = 168,
                totalEarnings = 9350.0,
                matchesJoined = 44
            )
        )
        profiles.forEach { dao.upsertProfile(it) }

        // Tournaments
        val tournaments = listOf(
            TournamentEntity(
                id = "t_bermuda_booyah",
                title = "Bermuda Booyah Rush #42",
                description = "Full-map Battle Royale solo showdown. High per-kill bounty plus top-3 placement payouts. No teaming or emulator allowed.",
                gameMode = "BR",
                mode = "solo",
                map = "Bermuda",
                teamSize = 1,
                revealMinutes = 15,
                matchTime = now + 22 * min,
                entryFee = 30.0,
                totalPrize = 1200.0,
                perKillBonus = 15.0,
                placementSummary = "1st ₹500 • 2nd ₹250 • 3rd ₹150",
                status = "upcoming",
                maxSlots = 48,
                filledSlots = 39,
                roomId = "48291044",
                roomPassword = "FX42",
                roomRevealed = false,
                hostId = "u_staff"
            ),
            TournamentEntity(
                id = "t_cs_knockout",
                title = "Clash Squad Pro Cup",
                description = "4v4 Clash Squad tournament on Kalahari. Unlimited gloo walls disabled, pure aim & squad coordination.",
                gameMode = "CS",
                mode = "squad",
                map = "Kalahari",
                teamSize = 4,
                revealMinutes = 15,
                matchTime = now + 10 * min,
                entryFee = 100.0,
                totalPrize = 2000.0,
                perKillBonus = 20.0,
                placementSummary = "Winner ₹1,400 • Runner-up ₹600",
                status = "live",
                maxSlots = 16,
                filledSlots = 14,
                roomId = "99012455",
                roomPassword = "CSPRO",
                roomRevealed = true,
                hostId = "u_staff"
            ),
            TournamentEntity(
                id = "t_lone_wolf_duel",
                title = "Lone Wolf Headshot Arena",
                description = "Fast-paced Iron Cage 1v1 bracket. Desert Eagle & Woodpecker rounds. Instant verification.",
                gameMode = "Lone Wolf",
                mode = "solo",
                map = "Iron Cage",
                teamSize = 1,
                revealMinutes = 10,
                matchTime = now + 2 * hour,
                entryFee = 50.0,
                totalPrize = 800.0,
                perKillBonus = 25.0,
                placementSummary = "Champion ₹550 • Finalist ₹250",
                status = "upcoming",
                maxSlots = 24,
                filledSlots = 18,
                roomId = "77412008",
                roomPassword = "LW88",
                roomRevealed = false,
                hostId = "u_admin"
            ),
            TournamentEntity(
                id = "t_purgatory_duo",
                title = "Purgatory Twilight Duo",
                description = "Classic duo rotation across Brazilia & Forge. Bring your best fragger.",
                gameMode = "BR",
                mode = "duo",
                map = "Purgatory",
                teamSize = 2,
                revealMinutes = 15,
                matchTime = now + 5 * hour,
                entryFee = 60.0,
                totalPrize = 1500.0,
                perKillBonus = 20.0,
                placementSummary = "1st ₹700 • 2nd ₹350 • 3rd ₹150",
                status = "upcoming",
                maxSlots = 24,
                filledSlots = 11,
                roomId = "66310982",
                roomPassword = "DUO55",
                roomRevealed = false,
                hostId = "u_staff"
            ),
            TournamentEntity(
                id = "t_free_entry_warmup",
                title = "Nexterra Free Warmup Scrim",
                description = "Zero entry fee community scrimmage! Win real wallet bonus for Booyah & high kills.",
                gameMode = "BR",
                mode = "solo",
                map = "Nexterra",
                teamSize = 1,
                revealMinutes = 15,
                matchTime = now + 3 * hour,
                entryFee = 0.0,
                totalPrize = 300.0,
                perKillBonus = 5.0,
                placementSummary = "1st ₹150 • 2nd ₹75 • 3rd ₹40",
                status = "upcoming",
                maxSlots = 48,
                filledSlots = 31,
                roomId = "55001928",
                roomPassword = "FREE",
                roomRevealed = false,
                hostId = "u_admin"
            ),
            TournamentEntity(
                id = "t_alpine_completed",
                title = "Alpine Grand Slam #41",
                description = "Completed evening Battle Royale event. All payouts settled.",
                gameMode = "BR",
                mode = "squad",
                map = "Alpine",
                teamSize = 4,
                revealMinutes = 15,
                matchTime = now - 4 * hour,
                entryFee = 80.0,
                totalPrize = 2400.0,
                perKillBonus = 25.0,
                placementSummary = "1st ₹1,200 • 2nd ₹600 • 3rd ₹300",
                status = "completed",
                maxSlots = 12,
                filledSlots = 12,
                roomId = "31209944",
                roomPassword = "DONE",
                roomRevealed = true,
                hostId = "u_staff"
            )
        )
        tournaments.forEach { dao.upsertTournament(it) }

        // Seed Participants (Player joined CS Pro Cup & Alpine Completed)
        dao.upsertParticipant(
            ParticipantEntity(
                id = "part_1",
                tournamentId = "t_cs_knockout",
                userId = "u_player",
                ffIgn = "FX•BLAZE99",
                ffUid = "2489104431",
                teamNumber = 4,
                status = "joined"
            )
        )
        dao.upsertParticipant(
            ParticipantEntity(
                id = "part_2",
                tournamentId = "t_cs_knockout",
                userId = "u_rival1",
                ffIgn = "PHANTOM•OP",
                ffUid = "3301928471",
                teamNumber = 1,
                status = "joined"
            )
        )
        dao.upsertParticipant(
            ParticipantEntity(
                id = "part_3",
                tournamentId = "t_alpine_completed",
                userId = "u_rival1",
                ffIgn = "PHANTOM•OP",
                ffUid = "3301928471",
                teamNumber = 1,
                killsConfirmed = 9,
                placement = 1,
                winningsEarned = 1425.0,
                status = "joined"
            )
        )
        dao.upsertParticipant(
            ParticipantEntity(
                id = "part_4",
                tournamentId = "t_alpine_completed",
                userId = "u_player",
                ffIgn = "FX•BLAZE99",
                ffUid = "2489104431",
                teamNumber = 3,
                killsConfirmed = 4,
                placement = 2,
                winningsEarned = 700.0,
                status = "joined"
            )
        )

        // PvP Challenges
        val pvps = listOf(
            PvpChallengeEntity(
                id = "pvp_1",
                title = "Desert Eagle Only — 1v1",
                matchType = "1v1",
                map = "Iron Cage",
                rules = listOf("Desert Eagle Only", "No Grenades", "No Character Skills"),
                description = "Best of 7 rounds. Strictly one-tap Desert Eagle.",
                betAmount = 100.0,
                prizeAmount = 180.0,
                status = "open",
                challengerId = "u_rival1",
                challengerIgn = "PHANTOM•OP",
                scheduledAt = now + 25 * min
            ),
            PvpChallengeEntity(
                id = "pvp_2",
                title = "Bermuda Custom 1v1 High Stakes",
                matchType = "1v1",
                map = "Bermuda",
                rules = listOf("No Grenades", "No Camping", "Headshot Only"),
                description = "Fast rush at Clock Tower. Screenshot required.",
                betAmount = 250.0,
                prizeAmount = 450.0,
                status = "open",
                challengerId = "u_rival2",
                challengerIgn = "SHADOW•FF",
                scheduledAt = now + 40 * min
            ),
            PvpChallengeEntity(
                id = "pvp_3",
                title = "Blaze vs Kobra 1v1 Live Room",
                matchType = "1v1",
                map = "Bermuda Remastered",
                rules = listOf("No Grenades", "No Healing"),
                description = "Room created by Blaze. Join fast!",
                betAmount = 150.0,
                prizeAmount = 270.0,
                status = "accepted",
                challengerId = "u_player",
                challengerIgn = "FX•BLAZE99",
                opponentId = "u_rival3",
                opponentIgn = "KOBRA•AWM",
                roomId = "71829304",
                roomPassword = "PVP99",
                roomSetAt = now - 2 * min,
                scheduledAt = now - 1 * min
            ),
            PvpChallengeEntity(
                id = "pvp_4",
                title = "4v4 Guild War Clash",
                matchType = "4v4",
                map = "Nexterra",
                rules = listOf("No Grenades", "No Vehicles"),
                description = "Squad vs Squad custom room.",
                betAmount = 500.0,
                prizeAmount = 900.0,
                status = "submitted",
                challengerId = "u_rival1",
                challengerIgn = "PHANTOM•OP",
                opponentId = "u_rival2",
                opponentIgn = "SHADOW•FF",
                claimedWinnerId = "u_rival1",
                claimedBy = "u_rival1",
                roomId = "61239874",
                roomPassword = "WAR4",
                roomSetAt = now - 30 * min,
                scheduledAt = now - 25 * min,
                disputed = true,
                disputeReason = "Opponent claimed round 4 win with character skill active."
            )
        )
        pvps.forEach { dao.upsertPvpChallenge(it) }

        // Clans
        val clans = listOf(
            ClanEntity(
                id = "clan_1",
                name = "Obsidian Reapers",
                tag = "OBSD",
                description = "Competitive BR & CS squad grinding daily room scrims. Level 4 guild.",
                isPublic = true,
                maxMembers = 50,
                leaderId = "u_rival1",
                xp = 1820,
                totalWins = 64,
                totalMatches = 110
            ),
            ClanEntity(
                id = "clan_2",
                name = "Solar Flare Esports",
                tag = "FLRE",
                description = "One-tap specialists & Lone Wolf grinders. Open for 2.5+ KD players.",
                isPublic = true,
                maxMembers = 25,
                leaderId = "u_player",
                xp = 920,
                totalWins = 29,
                totalMatches = 54
            ),
            ClanEntity(
                id = "clan_3",
                name = "Crimson Vanguard",
                tag = "CRMS",
                description = "Evening tournament roster and clan wars.",
                isPublic = true,
                maxMembers = 25,
                leaderId = "u_rival2",
                xp = 610,
                totalWins = 18,
                totalMatches = 41
            )
        )
        clans.forEach { dao.upsertClan(it) }

        dao.upsertClanMember(ClanMemberEntity("cm_1", "clan_1", "u_rival1", "CrimsonPhantom", "PHANTOM•OP", "leader"))
        dao.upsertClanMember(ClanMemberEntity("cm_2", "clan_1", "u_rival3", "KobraSniper", "KOBRA•AWM", "co_leader"))
        dao.upsertClanMember(ClanMemberEntity("cm_3", "clan_2", "u_player", "BlazeStriker", "FX•BLAZE99", "leader"))
        dao.upsertClanMember(ClanMemberEntity("cm_4", "clan_2", "u_staff", "ModVortex", "FX•VORTEX", "co_leader"))
        dao.upsertClanMember(ClanMemberEntity("cm_5", "clan_3", "u_rival2", "ShadowRush", "SHADOW•FF", "leader"))

        dao.insertClanMessage(ClanMessageEntity("msg_1", "clan_2", "u_staff", "ModVortex", "Who is ready for tonight's 9 PM Clash Squad Pro Cup?", now - 20 * min))
        dao.insertClanMessage(ClanMessageEntity("msg_2", "clan_2", "u_player", "BlazeStriker", "Slot 4 locked in! Room ID drops 15m before start.", now - 12 * min))

        // Squads
        dao.upsertSquad(
            SquadEntity(
                id = "sq_1",
                name = "Solar Alpha 4",
                leaderId = "u_player",
                memberIgns = listOf("FX•BLAZE99", "FX•VORTEX", "KOBRA•AWM", "NEXUS•FF")
            )
        )

        // FF ID Store Listings
        val listings = listOf(
            FfIdListingEntity(
                id = "ff_1",
                title = "Grandmaster LV74 — Max Evo Draco AK & Cobra MP40",
                description = "Full-access verified Indian server account. Clean login, 420+ vault items, 6-year veteran badge.",
                price = 2499.0,
                level = 74,
                rank = "Grandmaster",
                server = "India",
                loginType = "Google",
                elitePass = true,
                firstOwner = true,
                featured = true,
                evoGuns = listOf("AK47 Blue Flame Draco (Lv.7)", "MP40 Predatory Cobra (Lv.7)", "M1887 Tropical Parrot"),
                bundles = listOf("Criminal Red", "Arctic Blue", "Sakura Season 1"),
                emotes = listOf("Throne", "Flag", "Lol", "Pirate's Flag")
            ),
            FfIdListingEntity(
                id = "ff_2",
                title = "Heroic LV67 — Evo M1014 Green Flame & Bunny MP40",
                description = "Balanced CS rank pusher ID with maxed character presets and rare gloo wall skins.",
                price = 1299.0,
                level = 67,
                rank = "Heroic IV",
                server = "India",
                loginType = "Facebook",
                elitePass = true,
                firstOwner = false,
                featured = true,
                evoGuns = listOf("M1014 Green Flame Draco (Lv.6)", "Scar Megalodon Alpha (Lv.5)"),
                bundles = listOf("Breakdancer", "Hip Hop Cap", "Night Clown"),
                emotes = listOf("Tea Time", "Booyah!", "Money Throw")
            ),
            FfIdListingEntity(
                id = "ff_3",
                title = "Diamond IV Starter — LV58 Custom Room Ready",
                description = "Budget tournament account with Alok, Tatsuya, Orion & 12 room cards.",
                price = 549.0,
                level = 58,
                rank = "Diamond IV",
                server = "India",
                loginType = "Google",
                elitePass = false,
                firstOwner = true,
                featured = false,
                evoGuns = listOf("UMP Booyah Day (Lv.4)"),
                bundles = listOf("Golden Shade", "Street Boy"),
                emotes = listOf("Dab", "Wiggle Walk")
            )
        )
        listings.forEach { dao.upsertStoreListing(it) }

        // Promo Codes
        dao.upsertPromoCode(PromoCodeEntity("FIRE50", "flat", 50.0, maxUses = 500, usedCount = 41))
        dao.upsertPromoCode(PromoCodeEntity("EDGE100", "flat", 100.0, maxUses = 100, usedCount = 12))

        // Transactions for Demo Player
        val txns = listOf(
            TransactionEntity("tx_1", "u_player", "deposit", 500.0, 500.0, "UPI Deposit Approved (#UTR882190)", createdAt = now - 24 * hour),
            TransactionEntity("tx_2", "u_player", "bonus", 25.0, 525.0, "5% Instant Deposit Cashback", createdAt = now - 24 * hour),
            TransactionEntity("tx_3", "u_player", "entry", -80.0, 445.0, "Joined Alpine Grand Slam #41", refId = "t_alpine_completed", createdAt = now - 6 * hour),
            TransactionEntity("tx_4", "u_player", "winning", 700.0, 1145.0, "2nd Place + 4 Kills • Alpine Grand Slam #41", refId = "t_alpine_completed", createdAt = now - 3 * hour),
            TransactionEntity("tx_5", "u_player", "entry", -100.0, 1045.0, "Joined Clash Squad Pro Cup", refId = "t_cs_knockout", createdAt = now - 45 * min),
            TransactionEntity("tx_6", "u_player", "entry", -150.0, 895.0, "PvP Stake • Blaze vs Kobra 1v1", refId = "pvp_3", createdAt = now - 15 * min),
            TransactionEntity("tx_7", "u_player", "withdrawal", -45.0, 850.0, "UPI Withdrawal Settled", createdAt = now - 10 * min)
        )
        txns.forEach { dao.insertTransaction(it) }

        // Pending Deposit & Withdrawal for Admin Review Demo
        dao.upsertDepositRequest(
            DepositRequestEntity(
                id = "dep_1",
                userId = "u_rival3",
                username = "KobraSniper",
                baseAmount = 300.0,
                uniqueAmount = 300.42,
                uniqueCode = "FX42",
                transactionId = "UTR4192837465",
                status = "pending",
                createdAt = now - 18 * min
            )
        )
        dao.upsertWithdrawalRequest(
            WithdrawalRequestEntity(
                id = "wd_1",
                userId = "u_rival2",
                username = "ShadowRush",
                amount = 400.0,
                method = "upi",
                destinationLabel = "shadowff@okaxis",
                status = "pending",
                createdAt = now - 22 * min
            )
        )

        // Notifications
        dao.insertNotification(
            NotificationEntity(
                id = "n_1",
                userId = "ALL",
                title = "Clash Squad Pro Cup Room Live!",
                body = "Room ID & Password have been revealed for joined squads. Join lobby before timer ends.",
                type = "match",
                read = false,
                createdAt = now - 8 * min
            )
        )
        dao.insertNotification(
            NotificationEntity(
                id = "n_2",
                userId = "u_player",
                title = "Winnings Credited: ₹700",
                body = "Congrats on #2 + 4 Kills in Alpine Grand Slam #41!",
                type = "win",
                read = false,
                createdAt = now - 3 * hour
            )
        )
        dao.insertNotification(
            NotificationEntity(
                id = "n_3",
                userId = "ALL",
                title = "5% Deposit Bonus Active",
                body = "Use promo code FIRE50 in Wallet for ₹50 instant arena bonus.",
                type = "promo",
                read = true,
                createdAt = now - 12 * hour
            )
        )

        // Support Chat
        dao.insertSupportMessage(
            SupportMessageEntity(
                id = "sup_1",
                userId = "u_player",
                senderName = "FireEdgeX Support",
                senderRole = "admin",
                body = "Welcome to FireEdgeX Support! Need help with a match room, UPI deposit, or FF ID delivery? Message us here.",
                createdAt = now - 30 * min
            )
        )
    }
}
