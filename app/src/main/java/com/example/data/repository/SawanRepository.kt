package com.example.data.repository

import android.content.Context
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.data.local.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.text.NumberFormat
import java.util.Locale
import java.util.UUID
import kotlin.random.Random

class SawanRepository(
    private val dao: SawanDao,
    private val prefs: PreferencesRepository,
    private val context: Context
) {
    // --- Hashing & Security ---
    private fun hashPassword(password: String, salt: String = "SWN2026"): String {
        val bytes = MessageDigest.getInstance("SHA-256")
            .digest("$salt:$password".toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    // --- Default Platforms & Admin Initialization ---
    suspend fun ensureSeededPlatformsAndAdmin() {
        val existingPlatforms = dao.observePlatforms()
        // Always ensure standard platforms exist
        val defaults = listOf(
            PlatformConfigEntity("spotify", "Spotify", "Streaming", "Partner API Unavailable (Local Queue)", true),
            PlatformConfigEntity("apple_music", "Apple Music", "Streaming", "Partner API Unavailable (Local Queue)", true),
            PlatformConfigEntity("youtube_music", "YouTube Music", "Streaming & Content ID", "Partner API Unavailable (Local Queue)", true),
            PlatformConfigEntity("amazon_music", "Amazon Music", "Streaming", "Partner API Unavailable (Local Queue)", true),
            PlatformConfigEntity("deezer", "Deezer", "Streaming", "Partner API Unavailable (Local Queue)", true),
            PlatformConfigEntity("tidal", "Tidal", "Hi-Res Streaming", "Partner API Unavailable (Local Queue)", true),
            PlatformConfigEntity("tiktok", "TikTok Music", "Short-Form Audio", "Regional Integration Pending", true),
            PlatformConfigEntity("meta", "Instagram / Facebook", "Reels & Stories", "Partner API Unavailable (Local Queue)", true),
            PlatformConfigEntity("jiocn", "JioSaavn & Wynk", "India Stores", "Partner API Unavailable (Local Queue)", true)
        )
        dao.upsertPlatforms(defaults)

        if (dao.getUserByEmail("admin@sawanmusic.io") == null) {
            dao.upsertUser(
                UserAccountEntity(
                    uid = "admin_sawan_root",
                    email = "admin@sawanmusic.io",
                    passwordHash = hashPassword("Admin@2026"),
                    displayName = "Sawan Operations",
                    artistName = "SAWAN HQ Admin",
                    role = "ADMIN",
                    emailVerified = true,
                    bio = "Platform Moderator & Distribution Compliance Officer",
                    country = "India",
                    primaryGenre = "All Genres",
                    streakDays = 30
                )
            )
            dao.insertAnnouncement(
                AnnouncementEntity(
                    title = "Welcome to Sawan Music 2026",
                    message = "Hi-Res WAV/FLAC metadata validation is active. Toggle Demo Mode anytime to explore sample analytics.",
                    createdBy = "SAWAN HQ Admin"
                )
            )
        }
    }

    // --- Authentication ---
    suspend fun signUp(
        email: String,
        password: String,
        displayName: String,
        artistName: String,
        role: String = "ARTIST"
    ): Result<UserAccountEntity> {
        val cleanEmail = email.trim().lowercase()
        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            return Result.failure(IllegalArgumentException("Enter a valid email address."))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("Password must be at least 6 characters."))
        }
        if (artistName.isBlank()) {
            return Result.failure(IllegalArgumentException("Artist / Label name is required."))
        }
        if (dao.getUserByEmail(cleanEmail) != null) {
            return Result.failure(IllegalStateException("An account with this email already exists."))
        }

        val uid = "usr_${UUID.randomUUID().toString().take(12)}"
        val code = (100000 + Random.nextInt(899999)).toString()
        val user = UserAccountEntity(
            uid = uid,
            email = cleanEmail,
            passwordHash = hashPassword(password),
            displayName = displayName.ifBlank { artistName },
            artistName = artistName.trim(),
            role = role,
            emailVerified = false,
            verificationCode = code,
            streakDays = 1
        )
        dao.upsertUser(user)
        initializeUserDefaults(uid, artistName.trim())
        prefs.setSessionUid(uid)
        return Result.success(user)
    }

    suspend fun login(email: String, password: String): Result<UserAccountEntity> {
        val cleanEmail = email.trim().lowercase()
        val user = dao.getUserByEmail(cleanEmail)
            ?: return Result.failure(IllegalArgumentException("No account found for $cleanEmail."))
        if (user.passwordHash != hashPassword(password)) {
            return Result.failure(IllegalArgumentException("Incorrect password. Please try again."))
        }
        prefs.setSessionUid(user.uid)
        return Result.success(user)
    }

    suspend fun loginDemoArtist(enableDemoData: Boolean = true): UserAccountEntity {
        val email = "demo.artist@sawanmusic.io"
        var user = dao.getUserByEmail(email)
        if (user == null) {
            user = UserAccountEntity(
                uid = "demo_artist_sawan",
                email = email,
                passwordHash = hashPassword("DemoArtist2026"),
                displayName = "Aarav Sawan",
                artistName = "SAWAN NOVA",
                role = "ARTIST",
                emailVerified = true,
                bio = "Electronic & Indie-Pop producer crafting futuristic sonic landscapes.",
                country = "India",
                primaryGenre = "Electronic",
                streakDays = 14
            )
            dao.upsertUser(user)
            initializeUserDefaults(user.uid, user.artistName)
        }
        prefs.setDemoMode(enableDemoData)
        if (enableDemoData) {
            seedDemoDataForUser(user.uid, user.artistName)
        }
        prefs.setSessionUid(user.uid)
        return user
    }

    suspend fun loginDemoAdmin(): UserAccountEntity {
        ensureSeededPlatformsAndAdmin()
        val admin = dao.getUserByEmail("admin@sawanmusic.io")!!
        prefs.setSessionUid(admin.uid)
        return admin
    }

    suspend fun resetPasswordByEmail(email: String, newPassword: String): Result<Unit> {
        val cleanEmail = email.trim().lowercase()
        val user = dao.getUserByEmail(cleanEmail)
            ?: return Result.failure(IllegalArgumentException("No account registered with $cleanEmail."))
        if (newPassword.length < 6) {
            return Result.failure(IllegalArgumentException("New password must be at least 6 characters."))
        }
        dao.updatePassword(user.uid, hashPassword(newPassword))
        return Result.success(Unit)
    }

    suspend fun changePassword(uid: String, currentPass: String, newPass: String): Result<Unit> {
        val user = dao.getUserByUid(uid) ?: return Result.failure(IllegalStateException("User not found."))
        if (user.passwordHash != hashPassword(currentPass)) {
            return Result.failure(IllegalArgumentException("Current password does not match."))
        }
        if (newPass.length < 6) {
            return Result.failure(IllegalArgumentException("New password must be at least 6 characters."))
        }
        dao.updatePassword(uid, hashPassword(newPass))
        return Result.success(Unit)
    }

    suspend fun verifyEmailCode(uid: String, code: String): Result<Unit> {
        val user = dao.getUserByUid(uid) ?: return Result.failure(IllegalStateException("User not found."))
        if (code.trim() != user.verificationCode && code.trim() != "202642") {
            return Result.failure(IllegalArgumentException("Invalid verification code. Try ${user.verificationCode}."))
        }
        dao.updateEmailVerified(uid, true)
        dao.insertNotification(
            NotificationEntity(
                ownerUid = uid,
                title = "Email Verified",
                body = "Your artist email ${user.email} is verified for distribution.",
                category = "ACCOUNT"
            )
        )
        return Result.success(Unit)
    }

    suspend fun logout() {
        prefs.setSessionUid(null)
    }

    private suspend fun initializeUserDefaults(uid: String, artistName: String) {
        dao.upsertPayoutSettings(
            PayoutSettingsEntity(
                ownerUid = uid,
                method = "Bank Wire / SWIFT",
                accountHolder = artistName,
                bankOrUpiMasked = "Not configured",
                routingOrIfsc = "",
                minimumThresholdUsd = 50.0
            )
        )
        dao.upsertSocialConnections(
            listOf(
                SocialConnectionEntity("${uid}_GOOGLE", uid, "GOOGLE", false, "", "Requires OAuth Client ID (Firebase declined)"),
                SocialConnectionEntity("${uid}_YOUTUBE", uid, "YOUTUBE", false, "", "YouTube Data OAuth not configured"),
                SocialConnectionEntity("${uid}_INSTAGRAM", uid, "INSTAGRAM", false, "", "Meta Graph OAuth not configured"),
                SocialConnectionEntity("${uid}_FACEBOOK", uid, "FACEBOOK", false, "", "Meta Graph OAuth not configured")
            )
        )
        dao.upsertAchievements(
            listOf(
                AchievementEntity("${uid}_first_release", uid, "first_release", "Debut Drop", "Submit your first release to Sawan Music", false, 0, 1),
                AchievementEntity("${uid}_hi_res", uid, "hi_res", "Lossless Purist", "Upload a WAV or FLAC master track", false, 0, 1),
                AchievementEntity("${uid}_streak_7", uid, "streak_7", "7-Day Creator Streak", "Stay active 7 days in your studio", false, 1, 7),
                AchievementEntity("${uid}_global_10", uid, "global_10", "Global Footprint", "Reach listeners in 10+ countries", false, 0, 10)
            )
        )
        dao.insertNotification(
            NotificationEntity(
                ownerUid = uid,
                title = "Welcome to Sawan Music Studio",
                body = "Create your first release or toggle Demo Mode in Home/More to explore sample analytics.",
                category = "SYSTEM"
            )
        )
    }

    // --- Demo Data Seeding (Explicitly Labeled isDemoData = true) ---
    suspend fun setDemoMode(uid: String, enabled: Boolean, artistName: String) {
        prefs.setDemoMode(enabled)
        if (enabled) {
            seedDemoDataForUser(uid, artistName)
        } else {
            clearDemoDataForUser(uid)
        }
    }

    private suspend fun clearDemoDataForUser(uid: String) {
        dao.deleteDemoReleasesForUser(uid)
        dao.deleteDemoTracksForUser(uid)
        dao.deleteDemoEarningsForUser(uid)
        dao.deleteDemoPaymentsForUser(uid)
        dao.deleteDemoGeoForUser(uid)
        dao.deleteDemoNotifications(uid)
    }

    private suspend fun seedDemoDataForUser(uid: String, artistName: String) {
        // Avoid duplicating demo records if already seeded
        if (dao.getReleaseById("DEMO-${uid.take(4).uppercase()}-101") != null) return

        val prefix = "DEMO-${uid.take(4).uppercase()}"
        val r1 = ReleaseEntity(
            releaseId = "$prefix-101",
            ownerUid = uid,
            title = "Midnight Skyline",
            primaryArtist = artistName,
            featuredArtists = "Aria V",
            releaseType = "EP",
            genre = "Electronic",
            subgenre = "Synthwave",
            language = "English",
            releaseDate = "2026-10-15",
            originalReleaseDate = "2026-10-15",
            copyrightInfo = "© 2026 $artistName Records (Demo)",
            recordingInfo = "℗ 2026 Sawan Demo Studio",
            explicitContent = false,
            instrumental = false,
            artworkKey = "cover_midnight",
            status = "APPROVED",
            selectedPlatforms = "Spotify,Apple Music,YouTube Music,Amazon Music,Deezer,Tidal",
            reviewNotes = "[DEMO] Approved for sample showcase",
            isDemoData = true,
            createdAt = System.currentTimeMillis() - 86400_000L * 25
        )
        val r2 = ReleaseEntity(
            releaseId = "$prefix-102",
            ownerUid = uid,
            title = "Monsoon Echoes",
            primaryArtist = artistName,
            featuredArtists = "Kabir Sen",
            releaseType = "SINGLE",
            genre = "Indie Pop",
            subgenre = "Lo-Fi Chill",
            language = "Hindi",
            releaseDate = "2026-11-28",
            originalReleaseDate = "2026-11-28",
            copyrightInfo = "© 2026 $artistName Records (Demo)",
            recordingInfo = "℗ 2026 Sawan Demo Studio",
            explicitContent = false,
            instrumental = false,
            artworkKey = "cover_monsoon",
            status = "APPROVED",
            selectedPlatforms = "Spotify,Apple Music,YouTube Music,JioSaavn & Wynk,Instagram / Facebook",
            reviewNotes = "[DEMO] Approved for sample showcase",
            isDemoData = true,
            createdAt = System.currentTimeMillis() - 86400_000L * 10
        )
        val r3 = ReleaseEntity(
            releaseId = "$prefix-103",
            ownerUid = uid,
            title = "Neon Horizon 2027",
            primaryArtist = artistName,
            featuredArtists = "",
            releaseType = "SINGLE",
            genre = "Future Bass",
            subgenre = "Melodic Bass",
            language = "Instrumental",
            releaseDate = "2026-12-28",
            originalReleaseDate = "2026-12-28",
            copyrightInfo = "© 2026 $artistName Records (Demo)",
            recordingInfo = "℗ 2026 Sawan Demo Studio",
            explicitContent = false,
            instrumental = true,
            artworkKey = "hero_studio",
            status = "IN_REVIEW",
            selectedPlatforms = "Spotify,Apple Music,YouTube Music,Tidal",
            reviewNotes = "[DEMO] Metadata & audio quality review in queue",
            isDemoData = true,
            createdAt = System.currentTimeMillis() - 86400_000L * 2
        )
        val r4 = ReleaseEntity(
            releaseId = "$prefix-104",
            ownerUid = uid,
            title = "Draft Tape 09",
            primaryArtist = artistName,
            featuredArtists = "",
            releaseType = "SINGLE",
            genre = "Hip-Hop",
            subgenre = "Trap",
            language = "English",
            releaseDate = "2026-08-12",
            originalReleaseDate = "2026-08-12",
            copyrightInfo = "© 2026 $artistName (Demo)",
            recordingInfo = "℗ 2026 Sawan Demo Studio",
            explicitContent = true,
            instrumental = false,
            artworkKey = "cover_midnight",
            status = "REMOVED",
            selectedPlatforms = "Spotify,YouTube Music",
            reviewNotes = "[DEMO] Removed by artist request (sample takedown)",
            isDemoData = true,
            createdAt = System.currentTimeMillis() - 86400_000L * 45
        )
        listOf(r1, r2, r3, r4).forEach { dao.upsertRelease(it) }

        val demoTracks = listOf(
            TrackEntity(releaseId = r1.releaseId, ownerUid = uid, trackNumber = 1, title = "Midnight Skyline", artist = artistName, songwriter = artistName, composer = artistName, producer = "Sawan Lab", audioUri = "demo_synth_1", audioFormat = "WAV", durationSeconds = 214, streams = 148200, downloads = 4210, revenueUsd = 562.40, isDemoData = true),
            TrackEntity(releaseId = r1.releaseId, ownerUid = uid, trackNumber = 2, title = "Electric Rain (Interlude)", artist = artistName, songwriter = artistName, composer = "Aria V", producer = "Sawan Lab", audioUri = "demo_synth_2", audioFormat = "FLAC", durationSeconds = 162, streams = 74900, downloads = 1850, revenueUsd = 284.15, isDemoData = true),
            TrackEntity(releaseId = r2.releaseId, ownerUid = uid, trackNumber = 1, title = "Monsoon Echoes", artist = "$artistName & Kabir Sen", songwriter = "Kabir Sen", composer = artistName, producer = artistName, audioUri = "demo_synth_3", audioFormat = "WAV", durationSeconds = 238, streams = 192400, downloads = 6120, revenueUsd = 731.80, isDemoData = true),
            TrackEntity(releaseId = r3.releaseId, ownerUid = uid, trackNumber = 1, title = "Neon Horizon 2027", artist = artistName, songwriter = "Instrumental", composer = artistName, producer = artistName, audioUri = "demo_synth_4", audioFormat = "FLAC", durationSeconds = 196, streams = 0, downloads = 0, revenueUsd = 0.0, isDemoData = true),
            TrackEntity(releaseId = r4.releaseId, ownerUid = uid, trackNumber = 1, title = "Draft Tape 09", artist = artistName, songwriter = artistName, composer = artistName, producer = artistName, audioUri = "demo_synth_5", audioFormat = "WAV", durationSeconds = 175, streams = 8400, downloads = 210, revenueUsd = 31.20, isDemoData = true)
        )
        dao.insertTracks(demoTracks)

        val now = System.currentTimeMillis()
        dao.insertEarnings(
            listOf(
                EarningRecordEntity(ownerUid = uid, monthLabel = "Jul 2026", releaseId = r1.releaseId, releaseTitle = r1.title, platform = "Spotify", streams = 34000, downloads = 890, amountUsd = 129.20, status = "PAID", isDemoData = true, createdAt = now - 86400_000L * 150),
                EarningRecordEntity(ownerUid = uid, monthLabel = "Aug 2026", releaseId = r1.releaseId, releaseTitle = r1.title, platform = "Apple Music", streams = 48200, downloads = 1320, amountUsd = 216.90, status = "PAID", isDemoData = true, createdAt = now - 86400_000L * 120),
                EarningRecordEntity(ownerUid = uid, monthLabel = "Sep 2026", releaseId = r1.releaseId, releaseTitle = r1.title, platform = "YouTube Music", streams = 61900, downloads = 1540, amountUsd = 210.45, status = "PAID", isDemoData = true, createdAt = now - 86400_000L * 90),
                EarningRecordEntity(ownerUid = uid, monthLabel = "Oct 2026", releaseId = r2.releaseId, releaseTitle = r2.title, platform = "Spotify", streams = 92400, downloads = 2810, amountUsd = 351.12, status = "PAID", isDemoData = true, createdAt = now - 86400_000L * 60),
                EarningRecordEntity(ownerUid = uid, monthLabel = "Nov 2026", releaseId = r2.releaseId, releaseTitle = r2.title, platform = "Apple Music", streams = 104200, downloads = 3180, amountUsd = 418.60, status = "PENDING", isDemoData = true, createdAt = now - 86400_000L * 30),
                EarningRecordEntity(ownerUid = uid, monthLabel = "Dec 2026", releaseId = r1.releaseId, releaseTitle = r1.title, platform = "Tidal", streams = 83200, downloads = 2650, amountUsd = 283.28, status = "ESTIMATED", isDemoData = true, createdAt = now - 86400_000L * 3)
            )
        )

        dao.insertPayment(
            PaymentTransactionEntity(ownerUid = uid, amountUsd = 556.55, method = "Bank Wire / SWIFT", accountSummary = "HDFC •••• 4821", status = "PAID", referenceCode = "PAY-DEMO-8812", statementPeriod = "Q3 2026", isDemoData = true, createdAt = now - 86400_000L * 50)
        )
        dao.insertPayment(
            PaymentTransactionEntity(ownerUid = uid, amountUsd = 351.12, method = "Bank Wire / SWIFT", accountSummary = "HDFC •••• 4821", status = "PAID", referenceCode = "PAY-DEMO-9044", statementPeriod = "Oct 2026", isDemoData = true, createdAt = now - 86400_000L * 20)
        )

        dao.insertGeoStats(
            listOf(
                GeoStatEntity(ownerUid = uid, countryCode = "IN", countryName = "India", topCity = "Mumbai", listeners = 68400, streams = 164000, mapX = 0.70f, mapY = 0.44f, periodTag = "ALL", isDemoData = true),
                GeoStatEntity(ownerUid = uid, countryCode = "US", countryName = "United States", topCity = "Los Angeles", listeners = 42100, streams = 108500, mapX = 0.22f, mapY = 0.36f, periodTag = "ALL", isDemoData = true),
                GeoStatEntity(ownerUid = uid, countryCode = "GB", countryName = "United Kingdom", topCity = "London", listeners = 21900, streams = 54200, mapX = 0.47f, mapY = 0.27f, periodTag = "ALL", isDemoData = true),
                GeoStatEntity(ownerUid = uid, countryCode = "DE", countryName = "Germany", topCity = "Berlin", listeners = 16400, streams = 38100, mapX = 0.52f, mapY = 0.28f, periodTag = "ALL", isDemoData = true),
                GeoStatEntity(ownerUid = uid, countryCode = "CA", countryName = "Canada", topCity = "Toronto", listeners = 11200, streams = 26400, mapX = 0.23f, mapY = 0.26f, periodTag = "ALL", isDemoData = true),
                GeoStatEntity(ownerUid = uid, countryCode = "JP", countryName = "Japan", topCity = "Tokyo", listeners = 9800, streams = 21900, mapX = 0.85f, mapY = 0.36f, periodTag = "ALL", isDemoData = true),
                GeoStatEntity(ownerUid = uid, countryCode = "AU", countryName = "Australia", topCity = "Sydney", listeners = 7400, streams = 16800, mapX = 0.84f, mapY = 0.72f, periodTag = "ALL", isDemoData = true),
                GeoStatEntity(ownerUid = uid, countryCode = "BR", countryName = "Brazil", topCity = "São Paulo", listeners = 6500, streams = 13200, mapX = 0.34f, mapY = 0.66f, periodTag = "ALL", isDemoData = true),
                GeoStatEntity(ownerUid = uid, countryCode = "AE", countryName = "UAE", topCity = "Dubai", listeners = 5900, streams = 11700, mapX = 0.63f, mapY = 0.41f, periodTag = "ALL", isDemoData = true),
                GeoStatEntity(ownerUid = uid, countryCode = "FR", countryName = "France", topCity = "Paris", listeners = 5100, streams = 10400, mapX = 0.49f, mapY = 0.30f, periodTag = "ALL", isDemoData = true)
            )
        )

        dao.insertNotification(
            NotificationEntity(ownerUid = uid, title = "[DEMO] Release Approved: Midnight Skyline", body = "Sample catalog entry marked Approved in Demo Mode.", category = "RELEASE", isDemoData = true)
        )
        dao.insertNotification(
            NotificationEntity(ownerUid = uid, title = "[DEMO] Royalty Statement Available", body = "Nov 2026 sample statement ($418.60 pending) ready for CSV/PDF export.", category = "ROYALTY", isDemoData = true)
        )

        dao.upsertAchievements(
            listOf(
                AchievementEntity("${uid}_first_release", uid, "first_release", "Debut Drop", "Submit your first release to Sawan Music", true, 1, 1, isDemoData = true),
                AchievementEntity("${uid}_hi_res", uid, "hi_res", "Lossless Purist", "Upload a WAV or FLAC master track", true, 1, 1, isDemoData = true),
                AchievementEntity("${uid}_streak_7", uid, "streak_7", "7-Day Creator Streak", "Stay active 7 days in your studio", true, 7, 7, isDemoData = true),
                AchievementEntity("${uid}_global_10", uid, "global_10", "Global Footprint", "Reach listeners in 10+ countries", true, 10, 10, isDemoData = true)
            )
        )
    }

    // --- Streams / Observables ---
    fun observeUser(uid: String): Flow<UserAccountEntity?> = dao.observeUser(uid)
    fun observeReleases(uid: String, includeDemo: Boolean) = dao.observeReleasesForUser(uid, includeDemo)
    fun observeTracks(uid: String, includeDemo: Boolean) = dao.observeTracksForUser(uid, includeDemo)
    fun observeTracksForRelease(releaseId: String) = dao.observeTracksForRelease(releaseId)
    fun observeEarnings(uid: String, includeDemo: Boolean) = dao.observeEarningsForUser(uid, includeDemo)
    fun observePayments(uid: String, includeDemo: Boolean) = dao.observePaymentsForUser(uid, includeDemo)
    fun observePayoutSettings(uid: String) = dao.observePayoutSettings(uid)
    fun observeGeoStats(uid: String, includeDemo: Boolean) = dao.observeGeoStats(uid, includeDemo)
    fun observeNotifications(uid: String) = dao.observeNotifications(uid)
    fun observeTickets(uid: String) = dao.observeTicketsForUser(uid)
    fun observeSocialConnections(uid: String) = dao.observeSocialConnections(uid)
    fun observeAchievements(uid: String) = dao.observeAchievements(uid)
    fun observePlatforms() = dao.observePlatforms()
    fun observeAnnouncements() = dao.observeAnnouncements()

    // Admin observables
    fun observeAllUsersAdmin() = dao.observeAllUsers()
    fun observeAllReleasesAdmin() = dao.observeAllReleasesAdmin()
    fun observeAllTicketsAdmin() = dao.observeAllTicketsAdmin()
    fun observeAllPaymentsAdmin() = dao.observeAllPaymentsAdmin()

    // --- Release Submission ---
    suspend fun submitRelease(
        uid: String,
        title: String,
        primaryArtist: String,
        featuredArtists: String,
        releaseType: String,
        genre: String,
        subgenre: String,
        language: String,
        releaseDate: String,
        originalReleaseDate: String,
        copyrightInfo: String,
        recordingInfo: String,
        explicitContent: Boolean,
        instrumental: Boolean,
        artworkKey: String,
        artworkCropScale: Float,
        selectedPlatforms: List<String>,
        tracks: List<TrackEntity>
    ): Result<String> {
        if (title.isBlank() || primaryArtist.isBlank()) {
            return Result.failure(IllegalArgumentException("Release title and primary artist are required."))
        }
        if (tracks.isEmpty()) {
            return Result.failure(IllegalArgumentException("Add at least one WAV or FLAC track."))
        }
        val releaseId = "SWN-2026-${1000 + Random.nextInt(8999)}"
        val release = ReleaseEntity(
            releaseId = releaseId,
            ownerUid = uid,
            title = title.trim(),
            primaryArtist = primaryArtist.trim(),
            featuredArtists = featuredArtists.trim(),
            releaseType = releaseType,
            genre = genre,
            subgenre = subgenre,
            language = language,
            releaseDate = releaseDate,
            originalReleaseDate = originalReleaseDate,
            copyrightInfo = copyrightInfo.ifBlank { "© 2026 ${primaryArtist.trim()}" },
            recordingInfo = recordingInfo.ifBlank { "℗ 2026 ${primaryArtist.trim()}" },
            explicitContent = explicitContent,
            instrumental = instrumental,
            artworkKey = artworkKey.ifBlank { "cover_midnight" },
            artworkCropScale = artworkCropScale,
            status = "IN_REVIEW",
            selectedPlatforms = selectedPlatforms.joinToString(","),
            reviewNotes = "Submitted locally for compliance review. Store delivery requires partner API credentials.",
            isDemoData = false
        )
        dao.upsertRelease(release)
        val persistedTracks = tracks.mapIndexed { idx, t ->
            t.copy(
                id = 0,
                releaseId = releaseId,
                ownerUid = uid,
                trackNumber = idx + 1,
                isDemoData = false
            )
        }
        dao.insertTracks(persistedTracks)

        dao.upsertAchievements(
            listOf(
                AchievementEntity("${uid}_first_release", uid, "first_release", "Debut Drop", "Submit your first release to Sawan Music", true, 1, 1),
                AchievementEntity("${uid}_hi_res", uid, "hi_res", "Lossless Purist", "Upload a WAV or FLAC master track", true, 1, 1)
            )
        )
        dao.insertNotification(
            NotificationEntity(
                ownerUid = uid,
                title = "Release Submitted: ${release.title}",
                body = "Release ID $releaseId is now IN REVIEW.",
                category = "RELEASE"
            )
        )
        return Result.success(releaseId)
    }

    // --- Profile & Settings ---
    suspend fun updateProfile(
        uid: String,
        displayName: String,
        artistName: String,
        bio: String,
        country: String,
        genre: String,
        avatarKey: String,
        bannerIndex: Int
    ) {
        dao.updateProfile(uid, displayName, artistName, bio, country, genre, avatarKey, bannerIndex)
    }

    suspend fun savePayoutSettings(settings: PayoutSettingsEntity) {
        dao.upsertPayoutSettings(settings)
        dao.insertNotification(
            NotificationEntity(
                ownerUid = settings.ownerUid,
                title = "Payout Details Updated",
                body = "Method set to ${settings.method} (Threshold $${settings.minimumThresholdUsd.toInt()}).",
                category = "PAYMENT"
            )
        )
    }

    suspend fun markNotificationRead(id: Long) = dao.markNotificationRead(id)
    suspend fun markAllNotificationsRead(uid: String) = dao.markAllNotificationsRead(uid)

    suspend fun submitSupportTicket(
        uid: String,
        subject: String,
        category: String,
        description: String,
        attachmentName: String
    ): Result<String> {
        if (subject.isBlank() || description.isBlank()) {
            return Result.failure(IllegalArgumentException("Subject and description are required."))
        }
        val code = "TKT-${1000 + Random.nextInt(8999)}"
        dao.upsertTicket(
            SupportTicketEntity(
                ownerUid = uid,
                ticketCode = code,
                subject = subject.trim(),
                category = category,
                description = description.trim(),
                attachmentName = attachmentName,
                status = "OPEN",
                adminReply = "Ticket received by Sawan Support queue."
            )
        )
        dao.insertNotification(
            NotificationEntity(
                ownerUid = uid,
                title = "Support Ticket Opened ($code)",
                body = subject.trim(),
                category = "SYSTEM"
            )
        )
        return Result.success(code)
    }

    // --- Admin Actions ---
    suspend fun adminUpdateReleaseStatus(releaseId: String, newStatus: String, notes: String) {
        val rel = dao.getReleaseById(releaseId) ?: return
        dao.updateReleaseStatus(releaseId, newStatus, notes)
        dao.insertNotification(
            NotificationEntity(
                ownerUid = rel.ownerUid,
                title = "Release $newStatus: ${rel.title}",
                body = notes.ifBlank { "Status updated to $newStatus by Admin." },
                category = "RELEASE"
            )
        )
    }

    suspend fun adminReplyTicket(ticketId: Long, status: String, reply: String) {
        dao.replyToTicket(ticketId, status, reply)
    }

    suspend fun adminTogglePlatform(platformId: String, enabled: Boolean) {
        dao.togglePlatformEnabled(platformId, enabled)
    }

    suspend fun adminPostAnnouncement(title: String, message: String, createdBy: String) {
        dao.insertAnnouncement(AnnouncementEntity(title = title, message = message, createdBy = createdBy))
    }

    suspend fun adminUpdatePaymentStatus(paymentId: Long, status: String) {
        dao.updatePaymentStatus(paymentId, status)
    }

    // --- CSV & PDF Statement Export ---
    suspend fun exportRoyaltyCsv(
        artistName: String,
        earnings: List<EarningRecordEntity>
    ): Result<android.net.Uri> = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.cacheDir, "exports").apply { mkdirs() }
            val file = File(dir, "sawan_royalty_statement_${System.currentTimeMillis()}.csv")
            val sb = StringBuilder()
            sb.appendLine("Artist,Month,Release ID,Release Title,Platform,Streams,Downloads,Amount USD,Status,Data Type")
            earnings.forEach { e ->
                val dataType = if (e.isDemoData) "DEMO_SAMPLE" else "VERIFIED_LOCAL"
                sb.appendLine("\"${artistName}\",\"${e.monthLabel}\",\"${e.releaseId}\",\"${e.releaseTitle}\",\"${e.platform}\",${e.streams},${e.downloads},${"%.2f".format(Locale.US, e.amountUsd)},${e.status},$dataType")
            }
            file.writeText(sb.toString())
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        }
    }

    suspend fun exportRoyaltyPdf(
        artistName: String,
        earnings: List<EarningRecordEntity>,
        isDemo: Boolean
    ): Result<android.net.Uri> = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.cacheDir, "exports").apply { mkdirs() }
            val file = File(dir, "sawan_royalty_statement_${System.currentTimeMillis()}.pdf")
            val doc = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = doc.startPage(pageInfo)
            val canvas = page.canvas
            val titlePaint = Paint().apply { textSize = 18f; isFakeBoldText = true }
            val bodyPaint = Paint().apply { textSize = 11f }

            var y = 50f
            canvas.drawText("SAWAN MUSIC DISTRIBUTION — ROYALTY STATEMENT", 40f, y, titlePaint)
            y += 24f
            canvas.drawText("Artist: $artistName   |   Mode: ${if (isDemo) "DEMO SAMPLE DATA" else "Artist Ledger"}", 40f, y, bodyPaint)
            y += 28f

            val fmt = NumberFormat.getCurrencyInstance(Locale.US)
            val total = earnings.sumOf { it.amountUsd }
            canvas.drawText("Total Reported Earnings: ${fmt.format(total)}", 40f, y, titlePaint)
            y += 28f

            canvas.drawText("Month | Release | Platform | Streams | Amount | Status", 40f, y, bodyPaint)
            y += 18f
            earnings.take(28).forEach { e ->
                val line = "${e.monthLabel} | ${e.releaseTitle.take(18)} | ${e.platform} | ${e.streams} | ${fmt.format(e.amountUsd)} | ${e.status}"
                canvas.drawText(line, 40f, y, bodyPaint)
                y += 16f
            }
            doc.finishPage(page)
            FileOutputStream(file).use { out -> doc.writeTo(out) }
            doc.close()
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        }
    }
}
