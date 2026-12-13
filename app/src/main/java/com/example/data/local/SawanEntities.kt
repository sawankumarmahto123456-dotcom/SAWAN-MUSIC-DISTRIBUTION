package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_accounts")
data class UserAccountEntity(
    @PrimaryKey val uid: String,
    val email: String,
    val passwordHash: String,
    val displayName: String,
    val artistName: String,
    val role: String = "ARTIST", // ARTIST or ADMIN
    val emailVerified: Boolean = false,
    val verificationCode: String = "202642",
    val bio: String = "Independent artist & sound architect on Sawan Music Distribution.",
    val country: String = "India",
    val primaryGenre: String = "Electronic / Indie",
    val avatarKey: String = "default_avatar",
    val bannerGradientIndex: Int = 0,
    val streakDays: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "releases")
data class ReleaseEntity(
    @PrimaryKey val releaseId: String, // e.g. SWN-2026-4821
    val ownerUid: String,
    val title: String,
    val primaryArtist: String,
    val featuredArtists: String = "",
    val releaseType: String = "SINGLE", // SINGLE, EP, ALBUM
    val genre: String = "Electronic",
    val subgenre: String = "Synthwave",
    val language: String = "English",
    val releaseDate: String = "2026-12-20",
    val originalReleaseDate: String = "2026-12-20",
    val copyrightInfo: String = "© 2026 Artist Label",
    val recordingInfo: String = "℗ 2026 Artist Studio",
    val explicitContent: Boolean = false,
    val instrumental: Boolean = false,
    val artworkKey: String = "cover_midnight", // drawable key or content:// URI
    val artworkCropScale: Float = 1f,
    val status: String = "IN_REVIEW", // APPROVED, IN_REVIEW, REMOVED
    val selectedPlatforms: String = "Spotify,Apple Music,YouTube Music",
    val reviewNotes: String = "",
    val isDemoData: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "tracks")
data class TrackEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val releaseId: String,
    val ownerUid: String,
    val trackNumber: Int = 1,
    val title: String,
    val artist: String,
    val songwriter: String = "",
    val composer: String = "",
    val producer: String = "",
    val audioUri: String = "", // content:// URI or "demo_synth_1"
    val audioFormat: String = "WAV", // WAV, FLAC
    val durationSeconds: Int = 185,
    val streams: Long = 0L,
    val downloads: Long = 0L,
    val revenueUsd: Double = 0.0,
    val isDemoData: Boolean = false
)

@Entity(tableName = "earning_records")
data class EarningRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ownerUid: String,
    val monthLabel: String, // e.g. "Dec 2026"
    val releaseId: String,
    val releaseTitle: String,
    val platform: String,
    val streams: Long,
    val downloads: Long,
    val amountUsd: Double,
    val status: String, // PAID, PENDING, ESTIMATED
    val isDemoData: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "payment_transactions")
data class PaymentTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ownerUid: String,
    val amountUsd: Double,
    val method: String,
    val accountSummary: String,
    val status: String, // PAID, PROCESSING, SCHEDULED
    val referenceCode: String,
    val statementPeriod: String,
    val isDemoData: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "geo_stats")
data class GeoStatEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ownerUid: String,
    val countryCode: String,
    val countryName: String,
    val topCity: String,
    val listeners: Long,
    val streams: Long,
    val mapX: Float, // Normalized 0f..1f equirectangular X
    val mapY: Float, // Normalized 0f..1f equirectangular Y
    val periodTag: String = "ALL", // 7D, 30D, 90D, 6M, 1Y, ALL
    val isDemoData: Boolean = false
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ownerUid: String,
    val title: String,
    val body: String,
    val category: String, // RELEASE, ROYALTY, PAYMENT, PLATFORM, ACCOUNT, ANNOUNCEMENT
    val isRead: Boolean = false,
    val isDemoData: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "support_tickets")
data class SupportTicketEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ownerUid: String,
    val ticketCode: String,
    val subject: String,
    val category: String,
    val description: String,
    val attachmentName: String = "",
    val status: String = "OPEN", // OPEN, IN_PROGRESS, RESOLVED
    val adminReply: String = "",
    val isDemoData: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "social_connections")
data class SocialConnectionEntity(
    @PrimaryKey val id: String, // "${uid}_${platform}"
    val ownerUid: String,
    val platform: String, // GOOGLE, FACEBOOK, INSTAGRAM, YOUTUBE
    val connected: Boolean = false,
    val accountName: String = "",
    val statusNote: String = "OAuth client configuration required",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey val id: String, // "${uid}_${badgeKey}"
    val ownerUid: String,
    val badgeKey: String,
    val title: String,
    val description: String,
    val unlocked: Boolean = false,
    val progress: Int = 0,
    val target: Int = 1,
    val isDemoData: Boolean = false
)

@Entity(tableName = "payout_settings")
data class PayoutSettingsEntity(
    @PrimaryKey val ownerUid: String,
    val method: String = "Bank Wire / SWIFT",
    val accountHolder: String = "",
    val bankOrUpiMasked: String = "",
    val routingOrIfsc: String = "",
    val minimumThresholdUsd: Double = 50.0
)

@Entity(tableName = "platform_configs")
data class PlatformConfigEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val apiStatus: String, // "Unavailable (Partner API Not Configured)" or "Sandbox Ready"
    val enabledByAdmin: Boolean = true
)

@Entity(tableName = "announcements")
data class AnnouncementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val message: String,
    val createdBy: String,
    val createdAt: Long = System.currentTimeMillis()
)
