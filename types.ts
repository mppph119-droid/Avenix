export type Json =
  | string
  | number
  | boolean
  | null
  | { [key: string]: Json | undefined }
  | Json[]

export type Database = {
  // Allows to automatically instantiate createClient with right options
  // instead of createClient<Database, { PostgrestVersion: 'XX' }>(URL, KEY)
  __InternalSupabase: {
    PostgrestVersion: "14.5"
  }
  public: {
    Tables: {
      abuse_flags: {
        Row: {
          created_at: string
          note: string | null
          promo_blocked: boolean
          reasons: Json
          status: string
          updated_at: string
          updated_by: string | null
          user_id: string
        }
        Insert: {
          created_at?: string
          note?: string | null
          promo_blocked?: boolean
          reasons?: Json
          status?: string
          updated_at?: string
          updated_by?: string | null
          user_id: string
        }
        Update: {
          created_at?: string
          note?: string | null
          promo_blocked?: boolean
          reasons?: Json
          status?: string
          updated_at?: string
          updated_by?: string | null
          user_id?: string
        }
        Relationships: [
          {
            foreignKeyName: "abuse_flags_user_id_fkey"
            columns: ["user_id"]
            isOneToOne: true
            referencedRelation: "profiles"
            referencedColumns: ["id"]
          },
        ]
      }
      announcements: {
        Row: {
          active: boolean
          body: string | null
          created_at: string
          cta_label: string | null
          cta_url: string | null
          dismissible: boolean
          ends_at: string | null
          frequency: string
          id: string
          image_url: string | null
          level: string
          show_as_modal: boolean
          starts_at: string | null
          title: string
        }
        Insert: {
          active?: boolean
          body?: string | null
          created_at?: string
          cta_label?: string | null
          cta_url?: string | null
          dismissible?: boolean
          ends_at?: string | null
          frequency?: string
          id?: string
          image_url?: string | null
          level?: string
          show_as_modal?: boolean
          starts_at?: string | null
          title: string
        }
        Update: {
          active?: boolean
          body?: string | null
          created_at?: string
          cta_label?: string | null
          cta_url?: string | null
          dismissible?: boolean
          ends_at?: string | null
          frequency?: string
          id?: string
          image_url?: string | null
          level?: string
          show_as_modal?: boolean
          starts_at?: string | null
          title?: string
        }
        Relationships: []
      }
      app_settings: {
        Row: {
          announcement_text: string | null
          auth_methods: Json
          auto_cancel_enabled: boolean
          auto_cancel_grace_minutes: number
          block_deposits: boolean
          block_joins: boolean
          block_withdrawals: boolean
          commission_enabled: boolean
          commission_percent: number
          deposit_cashback_max: number
          deposit_cashback_percent: number
          deposit_playthrough_multiplier: number
          famapp_sender_filter: string
          feature_kyc_required: boolean
          feature_leaderboard: boolean
          feature_promo: boolean
          feature_referrals: boolean
          feature_sounds: boolean
          feature_squads: boolean
          feature_streaks: boolean
          fund_bonus_percent: number
          gmail_last_history_id: string | null
          hook_secret: string | null
          id: number
          kill_switch_message: string | null
          kyc_threshold: number
          maintenance_message: string
          maintenance_mode: boolean
          max_deposit: number
          min_deposit: number
          min_fund_deposit: number
          payout_mode: Database["public"]["Enums"]["payout_mode"]
          pvp_auto_cancel_enabled: boolean
          pvp_enabled: boolean
          pvp_join_deadline_minutes: number
          pvp_max_bet: number
          pvp_min_bet: number
          pvp_payout_multiplier: number
          pvp_room_grace_minutes: number
          referral_bonus: number
          rules_html: string
          staff_withdrawal_min: number
          streak_reward: number
          theme_accent: string
          updated_at: string
          upi_id: string
          upi_payee_name: string
          upi_qr_url: string | null
          withdrawal_daily_cap: number
          withdrawal_max: number
          withdrawal_min: number
        }
        Insert: {
          announcement_text?: string | null
          auth_methods?: Json
          auto_cancel_enabled?: boolean
          auto_cancel_grace_minutes?: number
          block_deposits?: boolean
          block_joins?: boolean
          block_withdrawals?: boolean
          commission_enabled?: boolean
          commission_percent?: number
          deposit_cashback_max?: number
          deposit_cashback_percent?: number
          deposit_playthrough_multiplier?: number
          famapp_sender_filter?: string
          feature_kyc_required?: boolean
          feature_leaderboard?: boolean
          feature_promo?: boolean
          feature_referrals?: boolean
          feature_sounds?: boolean
          feature_squads?: boolean
          feature_streaks?: boolean
          fund_bonus_percent?: number
          gmail_last_history_id?: string | null
          hook_secret?: string | null
          id?: number
          kill_switch_message?: string | null
          kyc_threshold?: number
          maintenance_message?: string
          maintenance_mode?: boolean
          max_deposit?: number
          min_deposit?: number
          min_fund_deposit?: number
          payout_mode?: Database["public"]["Enums"]["payout_mode"]
          pvp_auto_cancel_enabled?: boolean
          pvp_enabled?: boolean
          pvp_join_deadline_minutes?: number
          pvp_max_bet?: number
          pvp_min_bet?: number
          pvp_payout_multiplier?: number
          pvp_room_grace_minutes?: number
          referral_bonus?: number
          rules_html?: string
          staff_withdrawal_min?: number
          streak_reward?: number
          theme_accent?: string
          updated_at?: string
          upi_id?: string
          upi_payee_name?: string
          upi_qr_url?: string | null
          withdrawal_daily_cap?: number
          withdrawal_max?: number
          withdrawal_min?: number
        }
        Update: {
          announcement_text?: string | null
          auth_methods?: Json
          auto_cancel_enabled?: boolean
          auto_cancel_grace_minutes?: number
          block_deposits?: boolean
          block_joins?: boolean
          block_withdrawals?: boolean
          commission_enabled?: boolean
          commission_percent?: number
          deposit_cashback_max?: number
          deposit_cashback_percent?: number
          deposit_playthrough_multiplier?: number
          famapp_sender_filter?: string
          feature_kyc_required?: boolean
          feature_leaderboard?: boolean
          feature_promo?: boolean
          feature_referrals?: boolean
          feature_sounds?: boolean
          feature_squads?: boolean
          feature_streaks?: boolean
          fund_bonus_percent?: number
          gmail_last_history_id?: string | null
          hook_secret?: string | null
          id?: number
          kill_switch_message?: string | null
          kyc_threshold?: number
          maintenance_message?: string
          maintenance_mode?: boolean
          max_deposit?: number
          min_deposit?: number
          min_fund_deposit?: number
          payout_mode?: Database["public"]["Enums"]["payout_mode"]
          pvp_auto_cancel_enabled?: boolean
          pvp_enabled?: boolean
          pvp_join_deadline_minutes?: number
          pvp_max_bet?: number
          pvp_min_bet?: number
          pvp_payout_multiplier?: number
          pvp_room_grace_minutes?: number
          referral_bonus?: number
          rules_html?: string
          staff_withdrawal_min?: number
          streak_reward?: number
          theme_accent?: string
          updated_at?: string
          upi_id?: string
          upi_payee_name?: string
          upi_qr_url?: string | null
          withdrawal_daily_cap?: number
          withdrawal_max?: number
          withdrawal_min?: number
        }
        Relationships: []
      }
      app_versions: {
        Row: {
          created_at: string
          id: string
          is_current: boolean
          notes: string
          required: boolean
          title: string
          updated_at: string
          version: string
        }
        Insert: {
          created_at?: string
          id?: string
          is_current?: boolean
          notes?: string
          required?: boolean
          title?: string
          updated_at?: string
          version: string
        }
        Update: {
          created_at?: string
          id?: string
          is_current?: boolean
          notes?: string
          required?: boolean
          title?: string
          updated_at?: string
          version?: string
        }
        Relationships: []
      }
      audit_log: {
        Row: {
          action: string
          actor_id: string | null
          created_at: string
          id: string
          ip_address: string | null
          payload: Json | null
          success: boolean
          target_id: string | null
          target_type: string | null
          user_agent: string | null
        }
        Insert: {
          action: string
          actor_id?: string | null
          created_at?: string
          id?: string
          ip_address?: string | null
          payload?: Json | null
          success?: boolean
          target_id?: string | null
          target_type?: string | null
          user_agent?: string | null
        }
        Update: {
          action?: string
          actor_id?: string | null
          created_at?: string
          id?: string
          ip_address?: string | null
          payload?: Json | null
          success?: boolean
          target_id?: string | null
          target_type?: string | null
          user_agent?: string | null
        }
        Relationships: [
          {
            foreignKeyName: "audit_log_actor_id_fkey"
            columns: ["actor_id"]
            isOneToOne: false
            referencedRelation: "profiles"
            referencedColumns: ["id"]
          },
        ]
      }
      auth_signals: {
        Row: {
          created_at: string
          device_id: string | null
          event_type: string
          id: string
          ip_hash: string | null
          ip_prefix_hash: string | null
          promo_code_id: string | null
          user_id: string
        }
        Insert: {
          created_at?: string
          device_id?: string | null
          event_type: string
          id?: string
          ip_hash?: string | null
          ip_prefix_hash?: string | null
          promo_code_id?: string | null
          user_id: string
        }
        Update: {
          created_at?: string
          device_id?: string | null
          event_type?: string
          id?: string
          ip_hash?: string | null
          ip_prefix_hash?: string | null
          promo_code_id?: string | null
          user_id?: string
        }
        Relationships: [
          {
            foreignKeyName: "auth_signals_promo_code_id_fkey"
            columns: ["promo_code_id"]
            isOneToOne: false
            referencedRelation: "promo_codes"
            referencedColumns: ["id"]
          },
          {
            foreignKeyName: "auth_signals_user_id_fkey"
            columns: ["user_id"]
            isOneToOne: false
            referencedRelation: "profiles"
            referencedColumns: ["id"]
          },
        ]
      }
      bans: {
        Row: {
          banned_at: string
          banned_by: string | null
          id: string
          lifted_at: string | null
          reason: string
          user_id: string
        }
        Insert: {
          banned_at?: string
          banned_by?: string | null
          id?: string
          lifted_at?: string | null
          reason: string
          user_id: string
        }
        Update: {
          banned_at?: string
          banned_by?: string | null
          id?: string
          lifted_at?: string | null
          reason?: string
          user_id?: string
        }
        Relationships: [
          {
            foreignKeyName: "bans_banned_by_fkey"
            columns: ["banned_by"]
            isOneToOne: false
            referencedRelation: "profiles"
            referencedColumns: ["id"]
          },
          {
            foreignKeyName: "bans_user_id_fkey"
            columns: ["user_id"]
            isOneToOne: false
            referencedRelation: "profiles"
            referencedColumns: ["id"]
          },
        ]
      }
      broadcasts: {
        Row: {
          body: string
          created_at: string
          created_by: string | null
          id: string
          link: string
          recipients_count: number | null
          scheduled_at: string
          segment: Json
          sent_at: string | null
          status: string
          title: string
        }
        Insert: {
          body?: string
          created_at?: string
          created_by?: string | null
          id?: string
          link?: string
          recipients_count?: number | null
          scheduled_at?: string
          segment?: Json
          sent_at?: string | null
          status?: string
          title: string
        }
        Update: {
          body?: string
          created_at?: string
          created_by?: string | null
          id?: string
          link?: string
          recipients_count?: number | null
          scheduled_at?: string
          segment?: Json
          sent_at?: string | null
          status?: string
          title?: string
        }
        Relationships: [
          {
            foreignKeyName: "broadcasts_created_by_fkey"
            columns: ["created_by"]
            isOneToOne: false
            referencedRelation: "profiles"
            referencedColumns: ["id"]
          },
        ]
      }
      clan_members: {
        Row: {
          clan_id: string
          id: string
          joined_at: string
          role: string
          user_id: string
        }
        Insert: {
          clan_id: string
          id?: string
          joined_at?: string
          role?: string
          user_id: string
        }
        Update: {
          clan_id?: string
          id?: string
          joined_at?: string
          role?: string
          user_id?: string
        }
        Relationships: [
          {
            foreignKeyName: "clan_members_clan_id_fkey"
            columns: ["clan_id"]
            isOneToOne: false
            referencedRelation: "clans"
            referencedColumns: ["id"]
          },
        ]
      }
      clan_messages: {
        Row: {
          body: string
          clan_id: string
          created_at: string
          id: string
          user_id: string
        }
        Insert: {
          body: string
          clan_id: string
          created_at?: string
          id?: string
          user_id: string
        }
        Update: {
          body?: string
          clan_id?: string
          created_at?: string
          id?: string
          user_id?: string
        }
        Relationships: [
          {
            foreignKeyName: "clan_messages_clan_id_fkey"
            columns: ["clan_id"]
            isOneToOne: false
            referencedRelation: "clans"
            referencedColumns: ["id"]
          },
        ]
      }
      clans: {
        Row: {
          banner_url: string | null
          created_at: string
          description: string | null
          id: string
          is_public: boolean
          leader_id: string
          logo_url: string | null
          max_members: number
          name: string
          suspended: boolean
          tag: string
          total_matches: number
          total_wins: number
          updated_at: string
          xp: number
        }
        Insert: {
          banner_url?: string | null
          created_at?: string
          description?: string | null
          id?: string
          is_public?: boolean
          leader_id: string
          logo_url?: string | null
          max_members?: number
          name: string
          suspended?: boolean
          tag: string
          total_matches?: number
          total_wins?: number
          updated_at?: string
          xp?: number
        }
        Update: {
          banner_url?: string | null
          created_at?: string
          description?: string | null
          id?: string
          is_public?: boolean
          leader_id?: string
          logo_url?: string | null
          max_members?: number
          name?: string
          suspended?: boolean
          tag?: string
          total_matches?: number
          total_wins?: number
          updated_at?: string
          xp?: number
        }
        Relationships: []
      }
      deposit_requests: {
        Row: {
          amount: number
          created_at: string
          id: string
          rejection_reason: string | null
          reviewed_at: string | null
          reviewed_by: string | null
          screenshot_url: string | null
          status: Database["public"]["Enums"]["request_status"]
          transaction_id: string
          user_id: string
        }
        Insert: {
          amount: number
          created_at?: string
          id?: string
          rejection_reason?: string | null
          reviewed_at?: string | null
          reviewed_by?: string | null
          screenshot_url?: string | null
          status?: Database["public"]["Enums"]["request_status"]
          transaction_id: string
          user_id: string
        }
        Update: {
          amount?: number
          created_at?: string
          id?: string
          rejection_reason?: string | null
          reviewed_at?: string | null
          reviewed_by?: string | null
          screenshot_url?: string | null
          status?: Database["public"]["Enums"]["request_status"]
          transaction_id?: string
          user_id?: string
        }
        Relationships: [
          {
            foreignKeyName: "deposit_requests_user_id_profiles_fkey"
            columns: ["user_id"]
            isOneToOne: false
            referencedRelation: "profiles"
            referencedColumns: ["id"]
          },
        ]
      }
      disputes: {
        Row: {
          created_at: string
          evidence_url: string | null
          id: string
          participant_id: string
          reason: string
          resolution_note: string | null
          resolved_at: string | null
          status: Database["public"]["Enums"]["dispute_status"]
          user_id: string
        }
        Insert: {
          created_at?: string
          evidence_url?: string | null
          id?: string
          participant_id: string
          reason: string
          resolution_note?: string | null
          resolved_at?: string | null
          status?: Database["public"]["Enums"]["dispute_status"]
          user_id: string
        }
        Update: {
          created_at?: string
          evidence_url?: string | null
          id?: string
          participant_id?: string
          reason?: string
          resolution_note?: string | null
          resolved_at?: string | null
          status?: Database["public"]["Enums"]["dispute_status"]
          user_id?: string
        }
        Relationships: [
          {
            foreignKeyName: "disputes_participant_id_fkey"
            columns: ["participant_id"]
            isOneToOne: false
            referencedRelation: "participants"
            referencedColumns: ["id"]
          },
          {
            foreignKeyName: "disputes_participant_id_fkey"
            columns: ["participant_id"]
            isOneToOne: false
            referencedRelation: "participants_roster"
            referencedColumns: ["id"]
          },
          {
            foreignKeyName: "disputes_user_id_fkey"
            columns: ["user_id"]
            isOneToOne: false
            referencedRelation: "profiles"
            referencedColumns: ["id"]
          },
        ]
      }
      ff_id_listings: {
        Row: {
          availability: string
          bundles: string[]
          created_at: string
          description: string | null
          elite_pass: boolean
          emotes: string[]
          evo_guns: string[]
          featured: boolean
          features: string[]
          first_owner: boolean
          id: string
          images: string[]
          level: number | null
          login_type: string | null
          price: number
          rank: string | null
          server: string | null
          sort_order: number
          title: string
          updated_at: string
        }
        Insert: {
          availability?: string
          bundles?: string[]
          created_at?: string
          description?: string | null
          elite_pass?: boolean
          emotes?: string[]
          evo_guns?: string[]
          featured?: boolean
          features?: string[]
          first_owner?: boolean
          id?: string
          images?: string[]
          level?: number | null
          login_type?: string | null
          price: number
          rank?: string | null
          server?: string | null
          sort_order?: number
          title: string
          updated_at?: string
        }
        Update: {
          availability?: string
          bundles?: string[]
          created_at?: string
          description?: string | null
          elite_pass?: boolean
          emotes?: string[]
          evo_guns?: string[]
          featured?: boolean
          features?: string[]
          first_owner?: boolean
          id?: string
          images?: string[]
          level?: number | null
          login_type?: string | null
          price?: number
          rank?: string | null
          server?: string | null
          sort_order?: number
          title?: string
          updated_at?: string
        }
        Relationships: []
      }
      ff_id_orders: {
        Row: {
          admin_notes: string | null
          buyer_id: string
          created_at: string
          delivered_at: string | null
          id: string
          listing_id: string
          price_paid: number
          status: string
          updated_at: string
        }
        Insert: {
          admin_notes?: string | null
          buyer_id: string
          created_at?: string
          delivered_at?: string | null
          id?: string
          listing_id: string
          price_paid: number
          status?: string
          updated_at?: string
        }
        Update: {
          admin_notes?: string | null
          buyer_id?: string
          created_at?: string
          delivered_at?: string | null
          id?: string
          listing_id?: string
          price_paid?: number
          status?: string
          updated_at?: string
        }
        Relationships: [
          {
            foreignKeyName: "ff_id_orders_listing_id_fkey"
            columns: ["listing_id"]
            isOneToOne: false
            referencedRelation: "ff_id_listings"
            referencedColumns: ["id"]
          },
        ]
      }
      fund_requests: {
        Row: {
          approved_at: string | null
          base_amount: number
          bonus_amount: number | null
          created_at: string
          expires_at: string
          id: string
          matched_payment_id: string | null
          status: string
          unique_amount: number
          unique_code: string | null
          user_id: string
        }
        Insert: {
          approved_at?: string | null
          base_amount: number
          bonus_amount?: number | null
          created_at?: string
          expires_at?: string
          id?: string
          matched_payment_id?: string | null
          status?: string
          unique_amount: number
          unique_code?: string | null
          user_id: string
        }
        Update: {
          approved_at?: string | null
          base_amount?: number
          bonus_amount?: number | null
          created_at?: string
          expires_at?: string
          id?: string
          matched_payment_id?: string | null
          status?: string
          unique_amount?: number
          unique_code?: string | null
          user_id?: string
        }
        Relationships: []
      }
      kyc_submissions: {
        Row: {
          aadhaar_no: string | null
          created_at: string
          doc_url: string | null
          full_name: string
          id: string
          pan_no: string | null
          reason: string | null
          reviewed_at: string | null
          reviewed_by: string | null
          status: Database["public"]["Enums"]["kyc_status"]
          user_id: string
        }
        Insert: {
          aadhaar_no?: string | null
          created_at?: string
          doc_url?: string | null
          full_name: string
          id?: string
          pan_no?: string | null
          reason?: string | null
          reviewed_at?: string | null
          reviewed_by?: string | null
          status?: Database["public"]["Enums"]["kyc_status"]
          user_id: string
        }
        Update: {
          aadhaar_no?: string | null
          created_at?: string
          doc_url?: string | null
          full_name?: string
          id?: string
          pan_no?: string | null
          reason?: string | null
          reviewed_at?: string | null
          reviewed_by?: string | null
          status?: Database["public"]["Enums"]["kyc_status"]
          user_id?: string
        }
        Relationships: [
          {
            foreignKeyName: "kyc_submissions_reviewed_by_fkey"
            columns: ["reviewed_by"]
            isOneToOne: false
            referencedRelation: "profiles"
            referencedColumns: ["id"]
          },
          {
            foreignKeyName: "kyc_submissions_user_id_fkey"
            columns: ["user_id"]
            isOneToOne: true
            referencedRelation: "profiles"
            referencedColumns: ["id"]
          },
        ]
      }
      landing_banners: {
        Row: {
          created_at: string
          cta_link: string | null
          cta_text: string | null
          enabled: boolean
          ends_at: string | null
          id: string
          image_url: string
          sort_order: number
          starts_at: string | null
          subtitle: string | null
          title: string | null
          updated_at: string
        }
        Insert: {
          created_at?: string
          cta_link?: string | null
          cta_text?: string | null
          enabled?: boolean
          ends_at?: string | null
          id?: string
          image_url: string
          sort_order?: number
          starts_at?: string | null
          subtitle?: string | null
          title?: string | null
          updated_at?: string
        }
        Update: {
          created_at?: string
          cta_link?: string | null
          cta_text?: string | null
          enabled?: boolean
          ends_at?: string | null
          id?: string
          image_url?: string
          sort_order?: number
          starts_at?: string | null
          subtitle?: string | null
          title?: string | null
          updated_at?: string
        }
        Relationships: []
      }
      landing_categories: {
        Row: {
          created_at: string
          enabled: boolean
          filter: Json
          id: string
          key: string
          name: string
          sort_order: number
          thumbnail_url: string | null
          updated_at: string
        }
        Insert: {
          created_at?: string
          enabled?: boolean
          filter?: Json
          id?: string
          key: string
          name: string
          sort_order?: number
          thumbnail_url?: string | null
          updated_at?: string
        }
        Update: {
          created_at?: string
          enabled?: boolean
          filter?: Json
          id?: string
          key?: string
          name?: string
          sort_order?: number
          thumbnail_url?: string | null
          updated_at?: string
        }
        Relationships: []
      }
      login_streaks: {
        Row: {
          current_streak: number
          last_login_date: string | null
          longest_streak: number
          updated_at: string
          user_id: string
        }
        Insert: {
          current_streak?: number
          last_login_date?: string | null
          longest_streak?: number
          updated_at?: string
          user_id: string
        }
        Update: {
          current_streak?: number
          last_login_date?: string | null
          longest_streak?: number
          updated_at?: string
          user_id?: string
        }
        Relationships: [
          {
            foreignKeyName: "login_streaks_user_id_fkey"
            columns: ["user_id"]
            isOneToOne: true
            referencedRelation: "profiles"
            referencedColumns: ["id"]
          },
        ]
      }
      notifications: {
        Row: {
          body: string | null
          created_at: string
          id: string
          link: string | null
          read: boolean
          title: string
          type: Database["public"]["Enums"]["notification_type"]
          user_id: string
        }
        Insert: {
          body?: string | null
          created_at?: string
          id?: string
          link?: string | null
          read?: boolean
          title: string
          type?: Database["public"]["Enums"]["notification_type"]
          user_id: string
        }
        Update: {
          body?: string | null
          created_at?: string
          id?: string
          link?: string | null
          read?: boolean
          title?: string
          type?: Database["public"]["Enums"]["notification_type"]
          user_id?: string
        }
        Relationships: [
          {
            foreignKeyName: "notifications_user_id_fkey"
            columns: ["user_id"]
            isOneToOne: false
            referencedRelation: "profiles"
            referencedColumns: ["id"]
          },
        ]
      }
      participants: {
        Row: {
          claimed_kills: number | null
          claimed_placement: number | null
          created_at: string
          ff_ign: string | null
          ff_uid: string | null
          id: string
          kills_confirmed: number
          placement: number | null
          result_screenshot_url: string | null
          result_submitted_at: string | null
          status: Database["public"]["Enums"]["participant_status"]
          team_number: number | null
          tournament_id: string
          user_id: string
          winnings_earned: number
        }
        Insert: {
          claimed_kills?: number | null
          claimed_placement?: number | null
          created_at?: string
          ff_ign?: string | null
          ff_uid?: string | null
          id?: string
          kills_confirmed?: number
          placement?: number | null
          result_screenshot_url?: string | null
          result_submitted_at?: string | null
          status?: Database["public"]["Enums"]["participant_status"]
          team_number?: number | null
          tournament_id: string
          user_id: string
          winnings_earned?: number
        }
        Update: {
          claimed_kills?: number | null
          claimed_placement?: number | null
          created_at?: string
          ff_ign?: string | null
          ff_uid?: string | null
          id?: string
          kills_confirmed?: number
          placement?: number | null
          result_screenshot_url?: string | null
          result_submitted_at?: string | null
          status?: Database["public"]["Enums"]["participant_status"]
          team_number?: number | null
          tournament_id?: string
          user_id?: string
          winnings_earned?: number
        }
        Relationships: [
          {
            foreignKeyName: "participants_tournament_id_fkey"
            columns: ["tournament_id"]
            isOneToOne: false
            referencedRelation: "tournaments"
            referencedColumns: ["id"]
          },
          {
            foreignKeyName: "participants_user_id_profiles_fkey"
            columns: ["user_id"]
            isOneToOne: false
            referencedRelation: "profiles"
            referencedColumns: ["id"]
          },
        ]
      }
      payment_proofs: {
        Row: {
          amount: number
          created_at: string
          fund_request_id: string | null
          id: string
          image_path: string
          note: string | null
          reject_reason: string | null
          reviewed_at: string | null
          reviewed_by: string | null
          status: string
          txn_ref: string | null
          user_id: string
        }
        Insert: {
          amount: number
          created_at?: string
          fund_request_id?: string | null
          id?: string
          image_path: string
          note?: string | null
          reject_reason?: string | null
          reviewed_at?: string | null
          reviewed_by?: string | null
          status?: string
          txn_ref?: string | null
          user_id: string
        }
        Update: {
          amount?: number
          created_at?: string
          fund_request_id?: string | null
          id?: string
          image_path?: string
          note?: string | null
          reject_reason?: string | null
          reviewed_at?: string | null
          reviewed_by?: string | null
          status?: string
          txn_ref?: string | null
          user_id?: string
        }
        Relationships: [
          {
            foreignKeyName: "payment_proofs_fund_request_id_fkey"
            columns: ["fund_request_id"]
            isOneToOne: false
            referencedRelation: "fund_requests"
            referencedColumns: ["id"]
          },
        ]
      }
      payments: {
        Row: {
          amount: number | null
          created_at: string
          error_message: string | null
          fund_request_id: string | null
          gmail_message_id: string | null
          id: string
          parsed_code: string | null
          raw_body: string | null
          raw_subject: string | null
          sender_name: string | null
          source: string
          status: string
          suggested_reason: string | null
          suggested_user_id: string | null
          txn_id: string | null
        }
        Insert: {
          amount?: number | null
          created_at?: string
          error_message?: string | null
          fund_request_id?: string | null
          gmail_message_id?: string | null
          id?: string
          parsed_code?: string | null
          raw_body?: string | null
          raw_subject?: string | null
          sender_name?: string | null
          source?: string
          status?: string
          suggested_reason?: string | null
          suggested_user_id?: string | null
          txn_id?: string | null
        }
        Update: {
          amount?: number | null
          created_at?: string
          error_message?: string | null
          fund_request_id?: string | null
          gmail_message_id?: string | null
          id?: string
          parsed_code?: string | null
          raw_body?: string | null
          raw_subject?: string | null
          sender_name?: string | null
          source?: string
          status?: string
          suggested_reason?: string | null
          suggested_user_id?: string | null
          txn_id?: string | null
        }
        Relationships: [
          {
            foreignKeyName: "payments_fund_request_id_fkey"
            columns: ["fund_request_id"]
            isOneToOne: false
            referencedRelation: "fund_requests"
            referencedColumns: ["id"]
          },
          {
            foreignKeyName: "payments_suggested_user_id_fkey"
            columns: ["suggested_user_id"]
            isOneToOne: false
            referencedRelation: "profiles"
            referencedColumns: ["id"]
          },
        ]
      }
      poster_events: {
        Row: {
          created_at: string
          event_type: string
          id: string
          poster_id: string
          user_id: string | null
        }
        Insert: {
          created_at?: string
          event_type: string
          id?: string
          poster_id: string
          user_id?: string | null
        }
        Update: {
          created_at?: string
          event_type?: string
          id?: string
          poster_id?: string
          user_id?: string | null
        }
        Relationships: [
          {
            foreignKeyName: "poster_events_poster_id_fkey"
            columns: ["poster_id"]
            isOneToOne: false
            referencedRelation: "announcements"
            referencedColumns: ["id"]
          },
        ]
      }
      profile_moderation: {
        Row: {
          admin_notes: string | null
          rate_limit_per_min: number | null
          shadow_banned: boolean
          updated_at: string
          user_id: string
        }
        Insert: {
          admin_notes?: string | null
          rate_limit_per_min?: number | null
          shadow_banned?: boolean
          updated_at?: string
          user_id: string
        }
        Update: {
          admin_notes?: string | null
          rate_limit_per_min?: number | null
          shadow_banned?: boolean
          updated_at?: string
          user_id?: string
        }
        Relationships: [
          {
            foreignKeyName: "profile_moderation_user_id_fkey"
            columns: ["user_id"]
            isOneToOne: true
            referencedRelation: "profiles"
            referencedColumns: ["id"]
          },
        ]
      }
      profiles: {
        Row: {
          app_version: string | null
          avatar_url: string | null
          created_at: string
          device_platform: string | null
          email: string | null
          ff_ign: string | null
          ff_uid: string | null
          id: string
          last_active_at: string | null
          last_app_open_at: string | null
          phone: string | null
          referral_code: string | null
          referred_by: string | null
          suspended: boolean
          theme_accent: string | null
          total_opens: number
          updated_at: string
          username: string | null
          wager_required: number
          wallet_balance: number
        }
        Insert: {
          app_version?: string | null
          avatar_url?: string | null
          created_at?: string
          device_platform?: string | null
          email?: string | null
          ff_ign?: string | null
          ff_uid?: string | null
          id: string
          last_active_at?: string | null
          last_app_open_at?: string | null
          phone?: string | null
          referral_code?: string | null
          referred_by?: string | null
          suspended?: boolean
          theme_accent?: string | null
          total_opens?: number
          updated_at?: string
          username?: string | null
          wager_required?: number
          wallet_balance?: number
        }
        Update: {
          app_version?: string | null
          avatar_url?: string | null
          created_at?: string
          device_platform?: string | null
          email?: string | null
          ff_ign?: string | null
          ff_uid?: string | null
          id?: string
          last_active_at?: string | null
          last_app_open_at?: string | null
          phone?: string | null
          referral_code?: string | null
          referred_by?: string | null
          suspended?: boolean
          theme_accent?: string | null
          total_opens?: number
          updated_at?: string
          username?: string | null
          wager_required?: number
          wallet_balance?: number
        }
        Relationships: [
          {
            foreignKeyName: "profiles_referred_by_fkey"
            columns: ["referred_by"]
            isOneToOne: false
            referencedRelation: "profiles"
            referencedColumns: ["id"]
          },
        ]
      }
      promo_codes: {
        Row: {
          active: boolean
          code: string
          created_at: string
          expires_at: string | null
          id: string
          max_uses: number
          min_amount: number
          type: Database["public"]["Enums"]["promo_type"]
          used_count: number
          value: number
        }
        Insert: {
          active?: boolean
          code: string
          created_at?: string
          expires_at?: string | null
          id?: string
          max_uses?: number
          min_amount?: number
          type: Database["public"]["Enums"]["promo_type"]
          used_count?: number
          value?: number
        }
        Update: {
          active?: boolean
          code?: string
          created_at?: string
          expires_at?: string | null
          id?: string
          max_uses?: number
          min_amount?: number
          type?: Database["public"]["Enums"]["promo_type"]
          used_count?: number
          value?: number
        }
        Relationships: []
      }
      promo_redemptions: {
        Row: {
          amount_credited: number
          code_id: string
          created_at: string
          id: string
          user_id: string
        }
        Insert: {
          amount_credited?: number
          code_id: string
          created_at?: string
          id?: string
          user_id: string
        }
        Update: {
          amount_credited?: number
          code_id?: string
          created_at?: string
          id?: string
          user_id?: string
        }
        Relationships: [
          {
            foreignKeyName: "promo_redemptions_code_id_fkey"
            columns: ["code_id"]
            isOneToOne: false
            referencedRelation: "promo_codes"
            referencedColumns: ["id"]
          },
          {
            foreignKeyName: "promo_redemptions_user_id_fkey"
            columns: ["user_id"]
            isOneToOne: false
            referencedRelation: "profiles"
            referencedColumns: ["id"]
          },
        ]
      }
      push_history: {
        Row: {
          body: string
          created_at: string
          failure_count: number
          id: string
          image_url: string | null
          link: string | null
          priority: string
          recipients_count: number
          sent_by: string | null
          success_count: number
          target_ref: string | null
          target_type: string
          title: string
        }
        Insert: {
          body?: string
          created_at?: string
          failure_count?: number
          id?: string
          image_url?: string | null
          link?: string | null
          priority?: string
          recipients_count?: number
          sent_by?: string | null
          success_count?: number
          target_ref?: string | null
          target_type: string
          title: string
        }
        Update: {
          body?: string
          created_at?: string
          failure_count?: number
          id?: string
          image_url?: string | null
          link?: string | null
          priority?: string
          recipients_count?: number
          sent_by?: string | null
          success_count?: number
          target_ref?: string | null
          target_type?: string
          title?: string
        }
        Relationships: []
      }
      pvp_challenges: {
        Row: {
          admin_note: string | null
          bet_amount: number
          cancel_reason: string | null
          challenger_id: string
          challenger_screenshot: string | null
          challenger_submitted_at: string | null
          claimed_by: string | null
          claimed_winner_id: string | null
          created_at: string
          description: string | null
          dispute_reason: string | null
          disputed: boolean
          id: string
          map: string | null
          match_type: string
          mode: string | null
          note: string | null
          opponent_id: string | null
          opponent_screenshot: string | null
          opponent_submitted_at: string | null
          prize_amount: number
          resolved_at: string | null
          resolved_by: string | null
          result_accepted_at: string | null
          room_deadline_at: string | null
          room_id: string | null
          room_password: string | null
          room_set_at: string | null
          rules: string[]
          scheduled_at: string | null
          start_notified_at: string | null
          status: string
          title: string | null
          updated_at: string
          warn_notified_at: string | null
          winner_id: string | null
        }
        Insert: {
          admin_note?: string | null
          bet_amount?: number
          cancel_reason?: string | null
          challenger_id: string
          challenger_screenshot?: string | null
          challenger_submitted_at?: string | null
          claimed_by?: string | null
          claimed_winner_id?: string | null
          created_at?: string
          description?: string | null
          dispute_reason?: string | null
          disputed?: boolean
          id?: string
          map?: string | null
          match_type?: string
          mode?: string | null
          note?: string | null
          opponent_id?: string | null
          opponent_screenshot?: string | null
          opponent_submitted_at?: string | null
          prize_amount?: number
          resolved_at?: string | null
          resolved_by?: string | null
          result_accepted_at?: string | null
          room_deadline_at?: string | null
          room_id?: string | null
          room_password?: string | null
          room_set_at?: string | null
          rules?: string[]
          scheduled_at?: string | null
          start_notified_at?: string | null
          status?: string
          title?: string | null
          updated_at?: string
          warn_notified_at?: string | null
          winner_id?: string | null
        }
        Update: {
          admin_note?: string | null
          bet_amount?: number
          cancel_reason?: string | null
          challenger_id?: string
          challenger_screenshot?: string | null
          challenger_submitted_at?: string | null
          claimed_by?: string | null
          claimed_winner_id?: string | null
          created_at?: string
          description?: string | null
          dispute_reason?: string | null
          disputed?: boolean
          id?: string
          map?: string | null
          match_type?: string
          mode?: string | null
          note?: string | null
          opponent_id?: string | null
          opponent_screenshot?: string | null
          opponent_submitted_at?: string | null
          prize_amount?: number
          resolved_at?: string | null
          resolved_by?: string | null
          result_accepted_at?: string | null
          room_deadline_at?: string | null
          room_id?: string | null
          room_password?: string | null
          room_set_at?: string | null
          rules?: string[]
          scheduled_at?: string | null
          start_notified_at?: string | null
          status?: string
          title?: string | null
          updated_at?: string
          warn_notified_at?: string | null
          winner_id?: string | null
        }
        Relationships: []
      }
      pvp_reports: {
        Row: {
          admin_note: string | null
          category: string
          created_at: string
          evidence_url: string | null
          id: string
          match_id: string | null
          reason: string
          reporter_id: string
          resolved_at: string | null
          resolved_by: string | null
          status: string
          target_id: string | null
        }
        Insert: {
          admin_note?: string | null
          category?: string
          created_at?: string
          evidence_url?: string | null
          id?: string
          match_id?: string | null
          reason: string
          reporter_id: string
          resolved_at?: string | null
          resolved_by?: string | null
          status?: string
          target_id?: string | null
        }
        Update: {
          admin_note?: string | null
          category?: string
          created_at?: string
          evidence_url?: string | null
          id?: string
          match_id?: string | null
          reason?: string
          reporter_id?: string
          resolved_at?: string | null
          resolved_by?: string | null
          status?: string
          target_id?: string | null
        }
        Relationships: [
          {
            foreignKeyName: "pvp_reports_match_id_fkey"
            columns: ["match_id"]
            isOneToOne: false
            referencedRelation: "pvp_challenges"
            referencedColumns: ["id"]
          },
        ]
      }
      referrals: {
        Row: {
          bonus_paid: boolean
          code: string
          created_at: string
          id: string
          referee_id: string
          referrer_id: string
        }
        Insert: {
          bonus_paid?: boolean
          code: string
          created_at?: string
          id?: string
          referee_id: string
          referrer_id: string
        }
        Update: {
          bonus_paid?: boolean
          code?: string
          created_at?: string
          id?: string
          referee_id?: string
          referrer_id?: string
        }
        Relationships: [
          {
            foreignKeyName: "referrals_referee_id_fkey"
            columns: ["referee_id"]
            isOneToOne: true
            referencedRelation: "profiles"
            referencedColumns: ["id"]
          },
          {
            foreignKeyName: "referrals_referrer_id_fkey"
            columns: ["referrer_id"]
            isOneToOne: false
            referencedRelation: "profiles"
            referencedColumns: ["id"]
          },
        ]
      }
      rpc_calls: {
        Row: {
          count: number
          minute_bucket: string
          user_id: string
        }
        Insert: {
          count?: number
          minute_bucket: string
          user_id: string
        }
        Update: {
          count?: number
          minute_bucket?: string
          user_id?: string
        }
        Relationships: []
      }
      scheduled_push: {
        Row: {
          body: string
          created_at: string
          created_by: string | null
          id: string
          image_url: string | null
          link: string | null
          priority: string
          scheduled_at: string
          sent_at: string | null
          status: string
          target_tournament: string | null
          target_type: string
          target_users: string[] | null
          title: string
          updated_at: string
        }
        Insert: {
          body?: string
          created_at?: string
          created_by?: string | null
          id?: string
          image_url?: string | null
          link?: string | null
          priority?: string
          scheduled_at: string
          sent_at?: string | null
          status?: string
          target_tournament?: string | null
          target_type: string
          target_users?: string[] | null
          title: string
          updated_at?: string
        }
        Update: {
          body?: string
          created_at?: string
          created_by?: string | null
          id?: string
          image_url?: string | null
          link?: string | null
          priority?: string
          scheduled_at?: string
          sent_at?: string | null
          status?: string
          target_tournament?: string | null
          target_type?: string
          target_users?: string[] | null
          title?: string
          updated_at?: string
        }
        Relationships: [
          {
            foreignKeyName: "scheduled_push_target_tournament_fkey"
            columns: ["target_tournament"]
            isOneToOne: false
            referencedRelation: "tournaments"
            referencedColumns: ["id"]
          },
        ]
      }
      secret_registry: {
        Row: {
          category: string
          description: string | null
          key: string
          label: string
          last_rotated_at: string | null
          last_rotated_by: string | null
          managed_by: string
          updated_at: string
        }
        Insert: {
          category?: string
          description?: string | null
          key: string
          label: string
          last_rotated_at?: string | null
          last_rotated_by?: string | null
          managed_by?: string
          updated_at?: string
        }
        Update: {
          category?: string
          description?: string | null
          key?: string
          label?: string
          last_rotated_at?: string | null
          last_rotated_by?: string | null
          managed_by?: string
          updated_at?: string
        }
        Relationships: []
      }
      settings_history: {
        Row: {
          actor_id: string | null
          after_snapshot: Json | null
          before_snapshot: Json | null
          changed_at: string
          changed_keys: string[] | null
          id: string
        }
        Insert: {
          actor_id?: string | null
          after_snapshot?: Json | null
          before_snapshot?: Json | null
          changed_at?: string
          changed_keys?: string[] | null
          id?: string
        }
        Update: {
          actor_id?: string | null
          after_snapshot?: Json | null
          before_snapshot?: Json | null
          changed_at?: string
          changed_keys?: string[] | null
          id?: string
        }
        Relationships: []
      }
      squad_members: {
        Row: {
          id: string
          joined_at: string
          squad_id: string
          user_id: string
        }
        Insert: {
          id?: string
          joined_at?: string
          squad_id: string
          user_id: string
        }
        Update: {
          id?: string
          joined_at?: string
          squad_id?: string
          user_id?: string
        }
        Relationships: [
          {
            foreignKeyName: "squad_members_squad_id_fkey"
            columns: ["squad_id"]
            isOneToOne: false
            referencedRelation: "squads"
            referencedColumns: ["id"]
          },
          {
            foreignKeyName: "squad_members_user_id_fkey"
            columns: ["user_id"]
            isOneToOne: false
            referencedRelation: "profiles"
            referencedColumns: ["id"]
          },
        ]
      }
      squads: {
        Row: {
          created_at: string
          id: string
          leader_id: string
          name: string
        }
        Insert: {
          created_at?: string
          id?: string
          leader_id: string
          name: string
        }
        Update: {
          created_at?: string
          id?: string
          leader_id?: string
          name?: string
        }
        Relationships: [
          {
            foreignKeyName: "squads_leader_id_fkey"
            columns: ["leader_id"]
            isOneToOne: false
            referencedRelation: "profiles"
            referencedColumns: ["id"]
          },
        ]
      }
      staff_commissions: {
        Row: {
          commission_amount: number
          commission_percent: number
          created_at: string
          entry_fee: number
          id: string
          note: string | null
          paid_at: string | null
          platform_profit: number
          players_count: number
          prize_pool: number
          staff_id: string
          status: Database["public"]["Enums"]["commission_status"]
          total_collection: number
          tournament_id: string
        }
        Insert: {
          commission_amount: number
          commission_percent: number
          created_at?: string
          entry_fee: number
          id?: string
          note?: string | null
          paid_at?: string | null
          platform_profit: number
          players_count: number
          prize_pool: number
          staff_id: string
          status?: Database["public"]["Enums"]["commission_status"]
          total_collection: number
          tournament_id: string
        }
        Update: {
          commission_amount?: number
          commission_percent?: number
          created_at?: string
          entry_fee?: number
          id?: string
          note?: string | null
          paid_at?: string | null
          platform_profit?: number
          players_count?: number
          prize_pool?: number
          staff_id?: string
          status?: Database["public"]["Enums"]["commission_status"]
          total_collection?: number
          tournament_id?: string
        }
        Relationships: [
          {
            foreignKeyName: "staff_commissions_tournament_id_fkey"
            columns: ["tournament_id"]
            isOneToOne: true
            referencedRelation: "tournaments"
            referencedColumns: ["id"]
          },
        ]
      }
      staff_wallets: {
        Row: {
          available_balance: number
          staff_id: string
          total_earned: number
          total_withdrawn: number
          updated_at: string
        }
        Insert: {
          available_balance?: number
          staff_id: string
          total_earned?: number
          total_withdrawn?: number
          updated_at?: string
        }
        Update: {
          available_balance?: number
          staff_id?: string
          total_earned?: number
          total_withdrawn?: number
          updated_at?: string
        }
        Relationships: []
      }
      staff_withdrawals: {
        Row: {
          amount: number
          created_at: string
          id: string
          method: string | null
          note: string | null
          payout_details: Json | null
          reviewed_at: string | null
          reviewed_by: string | null
          staff_id: string
          status: Database["public"]["Enums"]["staff_withdrawal_status"]
        }
        Insert: {
          amount: number
          created_at?: string
          id?: string
          method?: string | null
          note?: string | null
          payout_details?: Json | null
          reviewed_at?: string | null
          reviewed_by?: string | null
          staff_id: string
          status?: Database["public"]["Enums"]["staff_withdrawal_status"]
        }
        Update: {
          amount?: number
          created_at?: string
          id?: string
          method?: string | null
          note?: string | null
          payout_details?: Json | null
          reviewed_at?: string | null
          reviewed_by?: string | null
          staff_id?: string
          status?: Database["public"]["Enums"]["staff_withdrawal_status"]
        }
        Relationships: []
      }
      support_messages: {
        Row: {
          body: string
          created_at: string
          id: string
          read_by_admin_at: string | null
          read_by_user_at: string | null
          sender_id: string
          sender_role: string
          user_id: string
        }
        Insert: {
          body: string
          created_at?: string
          id?: string
          read_by_admin_at?: string | null
          read_by_user_at?: string | null
          sender_id: string
          sender_role: string
          user_id: string
        }
        Update: {
          body?: string
          created_at?: string
          id?: string
          read_by_admin_at?: string | null
          read_by_user_at?: string | null
          sender_id?: string
          sender_role?: string
          user_id?: string
        }
        Relationships: []
      }
      tournament_templates: {
        Row: {
          created_at: string
          created_by: string | null
          id: string
          name: string
          payload: Json
          updated_at: string
        }
        Insert: {
          created_at?: string
          created_by?: string | null
          id?: string
          name: string
          payload?: Json
          updated_at?: string
        }
        Update: {
          created_at?: string
          created_by?: string | null
          id?: string
          name?: string
          payload?: Json
          updated_at?: string
        }
        Relationships: []
      }
      tournaments: {
        Row: {
          commission_settled: boolean
          created_at: string
          description: string | null
          entry_fee: number
          filled_slots: number
          game_mode: Database["public"]["Enums"]["game_mode"]
          host_id: string | null
          id: string
          map: string | null
          match_time: string
          max_slots: number
          mode: Database["public"]["Enums"]["tournament_mode"]
          per_kill_bonus: number
          placement_prizes: Json
          platform_profit: number
          reveal_minutes: number
          room_id: string | null
          room_password: string | null
          room_reveal_at: string | null
          room_revealed: boolean
          status: Database["public"]["Enums"]["tournament_status"]
          team_size: number
          title: string
          total_collection: number
          total_prize: number
          updated_at: string
        }
        Insert: {
          commission_settled?: boolean
          created_at?: string
          description?: string | null
          entry_fee?: number
          filled_slots?: number
          game_mode: Database["public"]["Enums"]["game_mode"]
          host_id?: string | null
          id?: string
          map?: string | null
          match_time: string
          max_slots?: number
          mode?: Database["public"]["Enums"]["tournament_mode"]
          per_kill_bonus?: number
          placement_prizes?: Json
          platform_profit?: number
          reveal_minutes?: number
          room_id?: string | null
          room_password?: string | null
          room_reveal_at?: string | null
          room_revealed?: boolean
          status?: Database["public"]["Enums"]["tournament_status"]
          team_size?: number
          title: string
          total_collection?: number
          total_prize?: number
          updated_at?: string
        }
        Update: {
          commission_settled?: boolean
          created_at?: string
          description?: string | null
          entry_fee?: number
          filled_slots?: number
          game_mode?: Database["public"]["Enums"]["game_mode"]
          host_id?: string | null
          id?: string
          map?: string | null
          match_time?: string
          max_slots?: number
          mode?: Database["public"]["Enums"]["tournament_mode"]
          per_kill_bonus?: number
          placement_prizes?: Json
          platform_profit?: number
          reveal_minutes?: number
          room_id?: string | null
          room_password?: string | null
          room_reveal_at?: string | null
          room_revealed?: boolean
          status?: Database["public"]["Enums"]["tournament_status"]
          team_size?: number
          title?: string
          total_collection?: number
          total_prize?: number
          updated_at?: string
        }
        Relationships: []
      }
      transactions: {
        Row: {
          amount: number
          balance_after: number
          created_at: string
          id: string
          note: string | null
          ref_id: string | null
          type: Database["public"]["Enums"]["txn_type"]
          user_id: string
        }
        Insert: {
          amount: number
          balance_after: number
          created_at?: string
          id?: string
          note?: string | null
          ref_id?: string | null
          type: Database["public"]["Enums"]["txn_type"]
          user_id: string
        }
        Update: {
          amount?: number
          balance_after?: number
          created_at?: string
          id?: string
          note?: string | null
          ref_id?: string | null
          type?: Database["public"]["Enums"]["txn_type"]
          user_id?: string
        }
        Relationships: [
          {
            foreignKeyName: "transactions_user_id_fkey"
            columns: ["user_id"]
            isOneToOne: false
            referencedRelation: "profiles"
            referencedColumns: ["id"]
          },
        ]
      }
      upi_accounts: {
        Row: {
          active: boolean
          created_at: string
          display_name: string
          id: string
          qr_url: string | null
          sort_order: number
          upi_id: string
        }
        Insert: {
          active?: boolean
          created_at?: string
          display_name: string
          id?: string
          qr_url?: string | null
          sort_order?: number
          upi_id: string
        }
        Update: {
          active?: boolean
          created_at?: string
          display_name?: string
          id?: string
          qr_url?: string | null
          sort_order?: number
          upi_id?: string
        }
        Relationships: []
      }
      user_activity_days: {
        Row: {
          day: string
          first_at: string
          last_at: string
          opens: number
          user_id: string
        }
        Insert: {
          day: string
          first_at?: string
          last_at?: string
          opens?: number
          user_id: string
        }
        Update: {
          day?: string
          first_at?: string
          last_at?: string
          opens?: number
          user_id?: string
        }
        Relationships: []
      }
      user_fcm_tokens: {
        Row: {
          created_at: string
          id: string
          last_seen_at: string
          platform: string | null
          token: string
          user_agent: string | null
          user_id: string
        }
        Insert: {
          created_at?: string
          id?: string
          last_seen_at?: string
          platform?: string | null
          token: string
          user_agent?: string | null
          user_id: string
        }
        Update: {
          created_at?: string
          id?: string
          last_seen_at?: string
          platform?: string | null
          token?: string
          user_agent?: string | null
          user_id?: string
        }
        Relationships: []
      }
      user_roles: {
        Row: {
          created_at: string
          id: string
          role: Database["public"]["Enums"]["app_role"]
          user_id: string
        }
        Insert: {
          created_at?: string
          id?: string
          role: Database["public"]["Enums"]["app_role"]
          user_id: string
        }
        Update: {
          created_at?: string
          id?: string
          role?: Database["public"]["Enums"]["app_role"]
          user_id?: string
        }
        Relationships: []
      }
      withdrawal_requests: {
        Row: {
          amount: number
          bank_account: string | null
          bank_holder: string | null
          bank_ifsc: string | null
          created_at: string
          gift_card_code: string | null
          gift_card_type: string | null
          id: string
          method: string
          rejection_reason: string | null
          reviewed_at: string | null
          reviewed_by: string | null
          status: Database["public"]["Enums"]["request_status"]
          upi_id: string | null
          user_id: string
        }
        Insert: {
          amount: number
          bank_account?: string | null
          bank_holder?: string | null
          bank_ifsc?: string | null
          created_at?: string
          gift_card_code?: string | null
          gift_card_type?: string | null
          id?: string
          method?: string
          rejection_reason?: string | null
          reviewed_at?: string | null
          reviewed_by?: string | null
          status?: Database["public"]["Enums"]["request_status"]
          upi_id?: string | null
          user_id: string
        }
        Update: {
          amount?: number
          bank_account?: string | null
          bank_holder?: string | null
          bank_ifsc?: string | null
          created_at?: string
          gift_card_code?: string | null
          gift_card_type?: string | null
          id?: string
          method?: string
          rejection_reason?: string | null
          reviewed_at?: string | null
          reviewed_by?: string | null
          status?: Database["public"]["Enums"]["request_status"]
          upi_id?: string | null
          user_id?: string
        }
        Relationships: [
          {
            foreignKeyName: "withdrawal_requests_user_id_profiles_fkey"
            columns: ["user_id"]
            isOneToOne: false
            referencedRelation: "profiles"
            referencedColumns: ["id"]
          },
        ]
      }
    }
    Views: {
      participants_roster: {
        Row: {
          created_at: string | null
          ff_ign: string | null
          id: string | null
          kills_confirmed: number | null
          placement: number | null
          result_submitted_at: string | null
          team_number: number | null
          tournament_id: string | null
          user_id: string | null
          winnings_earned: number | null
        }
        Insert: {
          created_at?: string | null
          ff_ign?: string | null
          id?: string | null
          kills_confirmed?: number | null
          placement?: number | null
          result_submitted_at?: string | null
          team_number?: number | null
          tournament_id?: string | null
          user_id?: string | null
          winnings_earned?: number | null
        }
        Update: {
          created_at?: string | null
          ff_ign?: string | null
          id?: string | null
          kills_confirmed?: number | null
          placement?: number | null
          result_submitted_at?: string | null
          team_number?: number | null
          tournament_id?: string | null
          user_id?: string | null
          winnings_earned?: number | null
        }
        Relationships: [
          {
            foreignKeyName: "participants_tournament_id_fkey"
            columns: ["tournament_id"]
            isOneToOne: false
            referencedRelation: "tournaments"
            referencedColumns: ["id"]
          },
          {
            foreignKeyName: "participants_user_id_profiles_fkey"
            columns: ["user_id"]
            isOneToOne: false
            referencedRelation: "profiles"
            referencedColumns: ["id"]
          },
        ]
      }
      public_app_settings: {
        Row: {
          announcement_text: string | null
          auth_methods: Json | null
          block_deposits: boolean | null
          block_joins: boolean | null
          block_withdrawals: boolean | null
          deposit_cashback_max: number | null
          deposit_cashback_percent: number | null
          feature_kyc_required: boolean | null
          feature_leaderboard: boolean | null
          feature_promo: boolean | null
          feature_referrals: boolean | null
          feature_sounds: boolean | null
          feature_squads: boolean | null
          feature_streaks: boolean | null
          fund_bonus_percent: number | null
          id: number | null
          kill_switch_message: string | null
          kyc_threshold: number | null
          maintenance_message: string | null
          maintenance_mode: boolean | null
          max_deposit: number | null
          min_deposit: number | null
          min_fund_deposit: number | null
          payout_mode: Database["public"]["Enums"]["payout_mode"] | null
          pvp_enabled: boolean | null
          pvp_max_bet: number | null
          pvp_min_bet: number | null
          pvp_payout_multiplier: number | null
          referral_bonus: number | null
          rules_html: string | null
          streak_reward: number | null
          theme_accent: string | null
          updated_at: string | null
          upi_id: string | null
          upi_payee_name: string | null
          upi_qr_url: string | null
          withdrawal_daily_cap: number | null
          withdrawal_max: number | null
          withdrawal_min: number | null
        }
        Insert: {
          announcement_text?: string | null
          auth_methods?: Json | null
          block_deposits?: boolean | null
          block_joins?: boolean | null
          block_withdrawals?: boolean | null
          deposit_cashback_max?: number | null
          deposit_cashback_percent?: number | null
          feature_kyc_required?: boolean | null
          feature_leaderboard?: boolean | null
          feature_promo?: boolean | null
          feature_referrals?: boolean | null
          feature_sounds?: boolean | null
          feature_squads?: boolean | null
          feature_streaks?: boolean | null
          fund_bonus_percent?: number | null
          id?: number | null
          kill_switch_message?: string | null
          kyc_threshold?: number | null
          maintenance_message?: string | null
          maintenance_mode?: boolean | null
          max_deposit?: number | null
          min_deposit?: number | null
          min_fund_deposit?: number | null
          payout_mode?: Database["public"]["Enums"]["payout_mode"] | null
          pvp_enabled?: boolean | null
          pvp_max_bet?: number | null
          pvp_min_bet?: number | null
          pvp_payout_multiplier?: number | null
          referral_bonus?: number | null
          rules_html?: string | null
          streak_reward?: number | null
          theme_accent?: string | null
          updated_at?: string | null
          upi_id?: string | null
          upi_payee_name?: string | null
          upi_qr_url?: string | null
          withdrawal_daily_cap?: number | null
          withdrawal_max?: number | null
          withdrawal_min?: number | null
        }
        Update: {
          announcement_text?: string | null
          auth_methods?: Json | null
          block_deposits?: boolean | null
          block_joins?: boolean | null
          block_withdrawals?: boolean | null
          deposit_cashback_max?: number | null
          deposit_cashback_percent?: number | null
          feature_kyc_required?: boolean | null
          feature_leaderboard?: boolean | null
          feature_promo?: boolean | null
          feature_referrals?: boolean | null
          feature_sounds?: boolean | null
          feature_squads?: boolean | null
          feature_streaks?: boolean | null
          fund_bonus_percent?: number | null
          id?: number | null
          kill_switch_message?: string | null
          kyc_threshold?: number | null
          maintenance_message?: string | null
          maintenance_mode?: boolean | null
          max_deposit?: number | null
          min_deposit?: number | null
          min_fund_deposit?: number | null
          payout_mode?: Database["public"]["Enums"]["payout_mode"] | null
          pvp_enabled?: boolean | null
          pvp_max_bet?: number | null
          pvp_min_bet?: number | null
          pvp_payout_multiplier?: number | null
          referral_bonus?: number | null
          rules_html?: string | null
          streak_reward?: number | null
          theme_accent?: string | null
          updated_at?: string | null
          upi_id?: string | null
          upi_payee_name?: string | null
          upi_qr_url?: string | null
          withdrawal_daily_cap?: number | null
          withdrawal_max?: number | null
          withdrawal_min?: number | null
        }
        Relationships: []
      }
    }
    Functions: {
      abuse_hash: { Args: { _v: string }; Returns: string }
      admin_abuse_related: { Args: { _user_id: string }; Returns: Json }
      admin_abuse_rows: {
        Args: {
          _from?: string
          _promo?: string
          _risk?: string
          _search?: string
          _signal?: string
          _to?: string
        }
        Returns: Json
      }
      admin_abuse_set_status: {
        Args: {
          _note?: string
          _promo_blocked?: boolean
          _reason?: string
          _status?: string
          _user_id: string
        }
        Returns: undefined
      }
      admin_adjust_wallet: {
        Args: { _delta: number; _note: string; _user_id: string }
        Returns: undefined
      }
      admin_analytics_overview: { Args: never; Returns: Json }
      admin_approve_payment_proof: {
        Args: { _proof_id: string }
        Returns: undefined
      }
      admin_broadcast_support_message: {
        Args: { _body: string }
        Returns: number
      }
      admin_clan_set_suspended: {
        Args: { _clan: string; _suspended: boolean }
        Returns: undefined
      }
      admin_clone_tournament: {
        Args: { _new_match_time: string; _tid: string }
        Returns: string
      }
      admin_create_broadcast: {
        Args: {
          _body: string
          _link: string
          _scheduled_at: string
          _segment: Json
          _title: string
        }
        Returns: string
      }
      admin_finance_summary: { Args: never; Returns: Json }
      admin_force_logout: { Args: { _target: string }; Returns: undefined }
      admin_force_logout_all: { Args: never; Returns: number }
      admin_manual_match_payment: {
        Args: { _payment_id: string; _user_id: string }
        Returns: undefined
      }
      admin_panic_mode: { Args: { _message: string }; Returns: undefined }
      admin_pvp_resolve: {
        Args: { _id: string; _note?: string; _winner: string }
        Returns: undefined
      }
      admin_reject_payment_proof: {
        Args: { _proof_id: string; _reason: string }
        Returns: undefined
      }
      admin_report_resolve: {
        Args: { _id: string; _note?: string; _status: string }
        Returns: undefined
      }
      admin_reverse_transaction: {
        Args: { _reason: string; _txn_id: string }
        Returns: undefined
      }
      admin_revert_settings: {
        Args: { _history_id: string }
        Returns: undefined
      }
      admin_rotate_db_secret: {
        Args: { _key: string; _new_value: string }
        Returns: undefined
      }
      admin_send_notification: {
        Args: {
          _body?: string
          _link?: string
          _title: string
          _user_id: string
        }
        Returns: undefined
      }
      admin_set_kill_switch: {
        Args: {
          _block_deposits: boolean
          _block_joins: boolean
          _block_withdrawals: boolean
          _full: boolean
          _message: string
        }
        Returns: undefined
      }
      admin_set_rate_limit: {
        Args: { _per_min: number; _user: string }
        Returns: undefined
      }
      admin_set_shadow_ban: {
        Args: { _on: boolean; _user: string }
        Returns: undefined
      }
      admin_set_suspended: {
        Args: { _on: boolean; _user: string }
        Returns: undefined
      }
      admin_support_threads: {
        Args: never
        Returns: {
          ff_ign: string
          last_at: string
          last_body: string
          unread: number
          user_id: string
          username: string
        }[]
      }
      admin_update_profile: {
        Args: {
          _ff_ign: string
          _ff_uid: string
          _notes: string
          _phone: string
          _user_id: string
          _username: string
        }
        Returns: undefined
      }
      admin_user_analytics: { Args: { _user_id: string }; Returns: Json }
      admin_users_detailed: {
        Args: { _limit?: number; _search?: string }
        Returns: {
          active_days: number
          app_version: string
          created_at: string
          current_streak: number
          deposit_count: number
          device_platform: string
          email: string
          ff_ign: string
          ff_uid: string
          id: string
          is_admin: boolean
          is_banned: boolean
          last_active_at: string
          last_app_open_at: string
          last_deposit_at: string
          last_match_at: string
          longest_streak: number
          matches_joined: number
          matches_won: number
          net_profit: number
          pending_deposits: number
          pending_withdrawals: number
          phone: string
          referral_code: string
          referral_earnings: number
          referred_by: string
          shadow_banned: boolean
          suspended: boolean
          total_deposits: number
          total_entries: number
          total_kills: number
          total_opens: number
          total_winnings: number
          total_withdrawals: number
          username: string
          wager_required: number
          wallet_balance: number
          withdrawal_count: number
        }[]
      }
      apply_login_streak: { Args: never; Returns: Json }
      approve_deposit: { Args: { _req_id: string }; Returns: undefined }
      approve_fund_request: {
        Args: { _payment_id: string; _request_id: string }
        Returns: undefined
      }
      approve_gift_withdrawal: {
        Args: { _code: string; _req_id: string }
        Returns: undefined
      }
      approve_withdrawal: { Args: { _req_id: string }; Returns: undefined }
      assert_flow_allowed: { Args: { _flow: string }; Returns: undefined }
      assign_team_numbers: { Args: { _tid: string }; Returns: number }
      auto_cancel_unfilled_tournaments: { Args: never; Returns: number }
      ban_user: { Args: { _reason: string; _user: string }; Returns: undefined }
      broadcast_notification: {
        Args: { _body: string; _link: string; _title: string }
        Returns: number
      }
      broadcast_room: {
        Args: { _pass: string; _room: string; _tid: string }
        Returns: undefined
      }
      buy_ff_id: { Args: { _listing_id: string }; Returns: string }
      cancel_fund_request: { Args: { _id: string }; Returns: undefined }
      cancel_tournament: {
        Args: { _reason: string; _tid: string }
        Returns: undefined
      }
      check_rate_limit: { Args: { _uid: string }; Returns: undefined }
      clan_create: {
        Args: {
          _banner?: string
          _description?: string
          _is_public?: boolean
          _logo?: string
          _max_members?: number
          _name: string
          _tag: string
        }
        Returns: string
      }
      clan_delete: { Args: { _clan: string }; Returns: undefined }
      clan_join: { Args: { _clan: string }; Returns: undefined }
      clan_kick: {
        Args: { _clan: string; _target: string }
        Returns: undefined
      }
      clan_leave: { Args: { _clan: string }; Returns: undefined }
      clan_role: { Args: { _clan: string; _uid: string }; Returns: string }
      clan_set_role: {
        Args: { _clan: string; _role: string; _target: string }
        Returns: undefined
      }
      clan_transfer_leadership: {
        Args: { _clan: string; _target: string }
        Returns: undefined
      }
      clan_update: {
        Args: {
          _banner: string
          _clan: string
          _description: string
          _is_public: boolean
          _logo: string
          _max_members: number
          _name: string
        }
        Returns: undefined
      }
      complete_tournament: {
        Args: { _payload: Json; _tournament_id: string }
        Returns: undefined
      }
      create_fund_request: { Args: { _amount: number }; Returns: Json }
      cron_call_hook: { Args: { _url: string }; Returns: undefined }
      dispatch_due_broadcasts: { Args: never; Returns: number }
      ensure_profile: { Args: never; Returns: undefined }
      get_kill_switch: { Args: never; Returns: Json }
      get_tournament_room: {
        Args: { _tid: string }
        Returns: {
          room_id: string
          room_password: string
        }[]
      }
      has_role: {
        Args: {
          _role: Database["public"]["Enums"]["app_role"]
          _user_id: string
        }
        Returns: boolean
      }
      is_admin_or_above: { Args: { _uid: string }; Returns: boolean }
      is_banned: { Args: { _uid: string }; Returns: boolean }
      is_clan_member: {
        Args: { _clan: string; _uid: string }
        Returns: boolean
      }
      is_shadow_banned: { Args: { _uid: string }; Returns: boolean }
      is_staff_or_above: { Args: { _uid: string }; Returns: boolean }
      is_super_admin: { Args: { _uid: string }; Returns: boolean }
      is_tournament_participant: {
        Args: { _tid: string; _uid: string }
        Returns: boolean
      }
      join_tournament: { Args: { _tournament_id: string }; Returns: string }
      log_audit: {
        Args: { _action: string; _payload: Json; _tid: string; _ttype: string }
        Returns: undefined
      }
      log_client_event: {
        Args: { _action: string; _meta?: Json; _success?: boolean }
        Returns: undefined
      }
      mark_all_read: { Args: never; Returns: undefined }
      notify: {
        Args: {
          _body: string
          _link?: string
          _title: string
          _type: Database["public"]["Enums"]["notification_type"]
          _user: string
        }
        Returns: undefined
      }
      public_display_names: {
        Args: { _ids: string[] }
        Returns: {
          avatar_url: string
          ff_ign: string
          id: string
          username: string
        }[]
      }
      public_leaderboard_top6: {
        Args: never
        Returns: {
          display_name: string
          winnings: number
        }[]
      }
      public_payout_stats: { Args: never; Returns: Json }
      purge_auth_signals: { Args: never; Returns: undefined }
      pvp_accept_result: { Args: { _id: string }; Returns: undefined }
      pvp_auto_cancel_refund: {
        Args: { _body: string; _id: string; _reason: string; _title: string }
        Returns: boolean
      }
      pvp_award: {
        Args: { _id: string; _note: string; _winner: string }
        Returns: undefined
      }
      pvp_cancel: { Args: { _id: string }; Returns: undefined }
      pvp_create_match: {
        Args: {
          _description?: string
          _map: string
          _match_type: string
          _rules?: string[]
          _scheduled_at: string
          _stake: number
          _title: string
        }
        Returns: string
      }
      pvp_extend_room_deadline: {
        Args: { _id: string; _minutes: number }
        Returns: string
      }
      pvp_get_room: {
        Args: { _id: string }
        Returns: {
          room_id: string
          room_password: string
        }[]
      }
      pvp_join: { Args: { _id: string }; Returns: undefined }
      pvp_leaderboard: {
        Args: { _limit?: number }
        Returns: {
          avatar_url: string
          earnings: number
          matches: number
          user_id: string
          username: string
          win_rate: number
          wins: number
        }[]
      }
      pvp_lifecycle_tick: { Args: never; Returns: Json }
      pvp_multiplier: { Args: never; Returns: number }
      pvp_raise_dispute: {
        Args: { _id: string; _reason: string }
        Returns: undefined
      }
      pvp_report_create: {
        Args: {
          _category: string
          _evidence?: string
          _match: string
          _reason: string
          _target: string
        }
        Returns: string
      }
      pvp_set_room: {
        Args: { _id: string; _password: string; _room: string }
        Returns: undefined
      }
      pvp_submit_result: {
        Args: { _id: string; _path: string; _winner: string }
        Returns: undefined
      }
      raise_dispute: {
        Args: { _evidence: string; _pid: string; _reason: string }
        Returns: string
      }
      recent_winners: {
        Args: { _lim?: number }
        Returns: {
          amount: number
          display_name: string
          tournament_title: string
          won_at: string
        }[]
      }
      record_auth_signal: {
        Args: {
          _device_id?: string
          _event_type: string
          _ip?: string
          _promo_code_id?: string
        }
        Returns: undefined
      }
      redeem_promo: { Args: { _code: string }; Returns: Json }
      reduce_wager_required: {
        Args: { _amt: number; _user: string }
        Returns: undefined
      }
      reject_deposit: {
        Args: { _reason: string; _req_id: string }
        Returns: undefined
      }
      reject_withdrawal: {
        Args: { _reason: string; _req_id: string }
        Returns: undefined
      }
      remove_fcm_token: { Args: { _token: string }; Returns: undefined }
      resolve_dispute: {
        Args: { _adjust: number; _approve: boolean; _id: string; _note: string }
        Returns: undefined
      }
      resolve_segment: { Args: { _seg: Json }; Returns: string[] }
      reveal_scheduled_rooms: { Args: never; Returns: number }
      review_kyc: {
        Args: { _approve: boolean; _id: string; _reason: string }
        Returns: undefined
      }
      sa_adjust_staff_earnings: {
        Args: { _delta: number; _note: string; _staff: string }
        Returns: undefined
      }
      sa_review_staff_withdrawal: {
        Args: { _approve: boolean; _id: string; _note?: string }
        Returns: undefined
      }
      sa_set_role: {
        Args: {
          _grant: boolean
          _role: Database["public"]["Enums"]["app_role"]
          _user_id: string
        }
        Returns: undefined
      }
      sa_set_suspended: {
        Args: { _suspend: boolean; _user_id: string }
        Returns: undefined
      }
      set_user_admin: {
        Args: { _make_admin: boolean; _user_id: string }
        Returns: undefined
      }
      staff_earnings_summary: { Args: { _uid?: string }; Returns: Json }
      staff_request_withdrawal: {
        Args: { _amount: number; _details?: Json; _method?: string }
        Returns: string
      }
      submit_bank_withdrawal: {
        Args: {
          _account: string
          _amount: number
          _holder: string
          _ifsc: string
        }
        Returns: string
      }
      submit_gift_withdrawal: {
        Args: { _amount: number; _gift_type: string }
        Returns: string
      }
      submit_match_result: {
        Args: {
          _kills: number
          _pid: string
          _placement: number
          _screenshot: string
        }
        Returns: undefined
      }
      submit_payment_proof: {
        Args: {
          _amount: number
          _fund_request_id?: string
          _image_path: string
          _note?: string
          _txn_ref?: string
        }
        Returns: string
      }
      submit_referral: { Args: { _code: string }; Returns: undefined }
      submit_withdrawal: {
        Args: { _amount: number; _upi: string }
        Returns: string
      }
      sweep_unmatched_payments: { Args: never; Returns: Json }
      track_activity: { Args: never; Returns: undefined }
      track_app_open: {
        Args: { _platform?: string; _version?: string }
        Returns: undefined
      }
      unban_user: { Args: { _user: string }; Returns: undefined }
      user_stats: { Args: { _uid: string }; Returns: Json }
      waive_playthrough: { Args: { _user: string }; Returns: undefined }
      withdraw_as_code: { Args: { _amount: number }; Returns: Json }
      write_txn: {
        Args: {
          _amt: number
          _note: string
          _ref: string
          _type: Database["public"]["Enums"]["txn_type"]
          _user: string
        }
        Returns: undefined
      }
    }
    Enums: {
      app_role: "admin" | "user" | "super_admin" | "staff"
      commission_status: "pending" | "paid" | "cancelled"
      dispute_status: "open" | "resolved" | "rejected"
      game_mode: "CS" | "BR" | "Lone Wolf"
      kyc_status: "pending" | "approved" | "rejected"
      notification_type:
        | "deposit"
        | "withdrawal"
        | "match"
        | "win"
        | "admin"
        | "system"
        | "referral"
        | "streak"
        | "promo"
      participant_status: "joined" | "eliminated"
      payout_mode: "per_kill" | "per_kill_plus_placement" | "manual"
      promo_type: "flat" | "percent" | "free_entry" | "deposit_bonus"
      pvp_status:
        | "open"
        | "pending"
        | "accepted"
        | "in_progress"
        | "awaiting_result"
        | "resolved"
        | "cancelled"
        | "disputed"
      request_status: "pending" | "approved" | "rejected"
      staff_withdrawal_status: "pending" | "approved" | "rejected"
      tournament_mode: "solo" | "duo" | "squad"
      tournament_status: "upcoming" | "live" | "completed" | "cancelled"
      txn_type:
        | "deposit"
        | "entry"
        | "winning"
        | "withdrawal"
        | "adjust"
        | "referral"
        | "streak"
        | "promo"
        | "refund"
        | "bonus"
    }
    CompositeTypes: {
      [_ in never]: never
    }
  }
}

type DatabaseWithoutInternals = Omit<Database, "__InternalSupabase">

type DefaultSchema = DatabaseWithoutInternals[Extract<keyof Database, "public">]

export type Tables<
  DefaultSchemaTableNameOrOptions extends
    | keyof (DefaultSchema["Tables"] & DefaultSchema["Views"])
    | { schema: keyof DatabaseWithoutInternals },
  TableName extends DefaultSchemaTableNameOrOptions extends {
    schema: keyof DatabaseWithoutInternals
  }
    ? keyof (DatabaseWithoutInternals[DefaultSchemaTableNameOrOptions["schema"]]["Tables"] &
        DatabaseWithoutInternals[DefaultSchemaTableNameOrOptions["schema"]]["Views"])
    : never = never,
> = DefaultSchemaTableNameOrOptions extends {
  schema: keyof DatabaseWithoutInternals
}
  ? (DatabaseWithoutInternals[DefaultSchemaTableNameOrOptions["schema"]]["Tables"] &
      DatabaseWithoutInternals[DefaultSchemaTableNameOrOptions["schema"]]["Views"])[TableName] extends {
      Row: infer R
    }
    ? R
    : never
  : DefaultSchemaTableNameOrOptions extends keyof (DefaultSchema["Tables"] &
        DefaultSchema["Views"])
    ? (DefaultSchema["Tables"] &
        DefaultSchema["Views"])[DefaultSchemaTableNameOrOptions] extends {
        Row: infer R
      }
      ? R
      : never
    : never

export type TablesInsert<
  DefaultSchemaTableNameOrOptions extends
    | keyof DefaultSchema["Tables"]
    | { schema: keyof DatabaseWithoutInternals },
  TableName extends DefaultSchemaTableNameOrOptions extends {
    schema: keyof DatabaseWithoutInternals
  }
    ? keyof DatabaseWithoutInternals[DefaultSchemaTableNameOrOptions["schema"]]["Tables"]
    : never = never,
> = DefaultSchemaTableNameOrOptions extends {
  schema: keyof DatabaseWithoutInternals
}
  ? DatabaseWithoutInternals[DefaultSchemaTableNameOrOptions["schema"]]["Tables"][TableName] extends {
      Insert: infer I
    }
    ? I
    : never
  : DefaultSchemaTableNameOrOptions extends keyof DefaultSchema["Tables"]
    ? DefaultSchema["Tables"][DefaultSchemaTableNameOrOptions] extends {
        Insert: infer I
      }
      ? I
      : never
    : never

export type TablesUpdate<
  DefaultSchemaTableNameOrOptions extends
    | keyof DefaultSchema["Tables"]
    | { schema: keyof DatabaseWithoutInternals },
  TableName extends DefaultSchemaTableNameOrOptions extends {
    schema: keyof DatabaseWithoutInternals
  }
    ? keyof DatabaseWithoutInternals[DefaultSchemaTableNameOrOptions["schema"]]["Tables"]
    : never = never,
> = DefaultSchemaTableNameOrOptions extends {
  schema: keyof DatabaseWithoutInternals
}
  ? DatabaseWithoutInternals[DefaultSchemaTableNameOrOptions["schema"]]["Tables"][TableName] extends {
      Update: infer U
    }
    ? U
    : never
  : DefaultSchemaTableNameOrOptions extends keyof DefaultSchema["Tables"]
    ? DefaultSchema["Tables"][DefaultSchemaTableNameOrOptions] extends {
        Update: infer U
      }
      ? U
      : never
    : never

export type Enums<
  DefaultSchemaEnumNameOrOptions extends
    | keyof DefaultSchema["Enums"]
    | { schema: keyof DatabaseWithoutInternals },
  EnumName extends DefaultSchemaEnumNameOrOptions extends {
    schema: keyof DatabaseWithoutInternals
  }
    ? keyof DatabaseWithoutInternals[DefaultSchemaEnumNameOrOptions["schema"]]["Enums"]
    : never = never,
> = DefaultSchemaEnumNameOrOptions extends {
  schema: keyof DatabaseWithoutInternals
}
  ? DatabaseWithoutInternals[DefaultSchemaEnumNameOrOptions["schema"]]["Enums"][EnumName]
  : DefaultSchemaEnumNameOrOptions extends keyof DefaultSchema["Enums"]
    ? DefaultSchema["Enums"][DefaultSchemaEnumNameOrOptions]
    : never

export type CompositeTypes<
  PublicCompositeTypeNameOrOptions extends
    | keyof DefaultSchema["CompositeTypes"]
    | { schema: keyof DatabaseWithoutInternals },
  CompositeTypeName extends PublicCompositeTypeNameOrOptions extends {
    schema: keyof DatabaseWithoutInternals
  }
    ? keyof DatabaseWithoutInternals[PublicCompositeTypeNameOrOptions["schema"]]["CompositeTypes"]
    : never = never,
> = PublicCompositeTypeNameOrOptions extends {
  schema: keyof DatabaseWithoutInternals
}
  ? DatabaseWithoutInternals[PublicCompositeTypeNameOrOptions["schema"]]["CompositeTypes"][CompositeTypeName]
  : PublicCompositeTypeNameOrOptions extends keyof DefaultSchema["CompositeTypes"]
    ? DefaultSchema["CompositeTypes"][PublicCompositeTypeNameOrOptions]
    : never

export const Constants = {
  public: {
    Enums: {
      app_role: ["admin", "user", "super_admin", "staff"],
      commission_status: ["pending", "paid", "cancelled"],
      dispute_status: ["open", "resolved", "rejected"],
      game_mode: ["CS", "BR", "Lone Wolf"],
      kyc_status: ["pending", "approved", "rejected"],
      notification_type: [
        "deposit",
        "withdrawal",
        "match",
        "win",
        "admin",
        "system",
        "referral",
        "streak",
        "promo",
      ],
      participant_status: ["joined", "eliminated"],
      payout_mode: ["per_kill", "per_kill_plus_placement", "manual"],
      promo_type: ["flat", "percent", "free_entry", "deposit_bonus"],
      pvp_status: [
        "open",
        "pending",
        "accepted",
        "in_progress",
        "awaiting_result",
        "resolved",
        "cancelled",
        "disputed",
      ],
      request_status: ["pending", "approved", "rejected"],
      staff_withdrawal_status: ["pending", "approved", "rejected"],
      tournament_mode: ["solo", "duo", "squad"],
      tournament_status: ["upcoming", "live", "completed", "cancelled"],
      txn_type: [
        "deposit",
        "entry",
        "winning",
        "withdrawal",
        "adjust",
        "referral",
        "streak",
        "promo",
        "refund",
        "bonus",
      ],
    },
  },
} as const
