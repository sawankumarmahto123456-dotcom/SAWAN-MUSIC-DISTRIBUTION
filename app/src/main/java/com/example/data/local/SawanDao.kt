package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SawanDao {
    // --- Users ---
    @Query("SELECT * FROM user_accounts WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserAccountEntity?

    @Query("SELECT * FROM user_accounts WHERE uid = :uid LIMIT 1")
    suspend fun getUserByUid(uid: String): UserAccountEntity?

    @Query("SELECT * FROM user_accounts WHERE uid = :uid LIMIT 1")
    fun observeUser(uid: String): Flow<UserAccountEntity?>

    @Query("SELECT * FROM user_accounts ORDER BY createdAt DESC")
    fun observeAllUsers(): Flow<List<UserAccountEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUser(user: UserAccountEntity)

    @Query("UPDATE user_accounts SET passwordHash = :newHash WHERE uid = :uid")
    suspend fun updatePassword(uid: String, newHash: String)

    @Query("UPDATE user_accounts SET emailVerified = :verified WHERE uid = :uid")
    suspend fun updateEmailVerified(uid: String, verified: Boolean)

    @Query("UPDATE user_accounts SET displayName = :displayName, artistName = :artistName, bio = :bio, country = :country, primaryGenre = :genre, avatarKey = :avatarKey, bannerGradientIndex = :bannerIndex WHERE uid = :uid")
    suspend fun updateProfile(
        uid: String,
        displayName: String,
        artistName: String,
        bio: String,
        country: String,
        genre: String,
        avatarKey: String,
        bannerIndex: Int
    )

    // --- Releases ---
    @Query("SELECT * FROM releases WHERE ownerUid = :uid AND (:includeDemo = 1 OR isDemoData = 0) ORDER BY createdAt DESC")
    fun observeReleasesForUser(uid: String, includeDemo: Boolean): Flow<List<ReleaseEntity>>

    @Query("SELECT * FROM releases ORDER BY createdAt DESC")
    fun observeAllReleasesAdmin(): Flow<List<ReleaseEntity>>

    @Query("SELECT * FROM releases WHERE releaseId = :releaseId LIMIT 1")
    suspend fun getReleaseById(releaseId: String): ReleaseEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRelease(release: ReleaseEntity)

    @Query("UPDATE releases SET status = :status, reviewNotes = :notes WHERE releaseId = :releaseId")
    suspend fun updateReleaseStatus(releaseId: String, status: String, notes: String)

    @Query("DELETE FROM releases WHERE ownerUid = :uid AND isDemoData = 1")
    suspend fun deleteDemoReleasesForUser(uid: String)

    // --- Tracks ---
    @Query("SELECT * FROM tracks WHERE ownerUid = :uid AND (:includeDemo = 1 OR isDemoData = 0) ORDER BY releaseId, trackNumber ASC")
    fun observeTracksForUser(uid: String, includeDemo: Boolean): Flow<List<TrackEntity>>

    @Query("SELECT * FROM tracks WHERE releaseId = :releaseId ORDER BY trackNumber ASC")
    fun observeTracksForRelease(releaseId: String): Flow<List<TrackEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTracks(tracks: List<TrackEntity>)

    @Query("DELETE FROM tracks WHERE ownerUid = :uid AND isDemoData = 1")
    suspend fun deleteDemoTracksForUser(uid: String)

    // --- Earnings & Payments ---
    @Query("SELECT * FROM earning_records WHERE ownerUid = :uid AND (:includeDemo = 1 OR isDemoData = 0) ORDER BY createdAt DESC")
    fun observeEarningsForUser(uid: String, includeDemo: Boolean): Flow<List<EarningRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEarnings(records: List<EarningRecordEntity>)

    @Query("DELETE FROM earning_records WHERE ownerUid = :uid AND isDemoData = 1")
    suspend fun deleteDemoEarningsForUser(uid: String)

    @Query("SELECT * FROM payment_transactions WHERE ownerUid = :uid AND (:includeDemo = 1 OR isDemoData = 0) ORDER BY createdAt DESC")
    fun observePaymentsForUser(uid: String, includeDemo: Boolean): Flow<List<PaymentTransactionEntity>>

    @Query("SELECT * FROM payment_transactions ORDER BY createdAt DESC")
    fun observeAllPaymentsAdmin(): Flow<List<PaymentTransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: PaymentTransactionEntity)

    @Query("UPDATE payment_transactions SET status = :status WHERE id = :id")
    suspend fun updatePaymentStatus(id: Long, status: String)

    @Query("DELETE FROM payment_transactions WHERE ownerUid = :uid AND isDemoData = 1")
    suspend fun deleteDemoPaymentsForUser(uid: String)

    @Query("SELECT * FROM payout_settings WHERE ownerUid = :uid LIMIT 1")
    fun observePayoutSettings(uid: String): Flow<PayoutSettingsEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPayoutSettings(settings: PayoutSettingsEntity)

    // --- Geo Stats ---
    @Query("SELECT * FROM geo_stats WHERE ownerUid = :uid AND (:includeDemo = 1 OR isDemoData = 0) ORDER BY listeners DESC")
    fun observeGeoStats(uid: String, includeDemo: Boolean): Flow<List<GeoStatEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGeoStats(stats: List<GeoStatEntity>)

    @Query("DELETE FROM geo_stats WHERE ownerUid = :uid AND isDemoData = 1")
    suspend fun deleteDemoGeoForUser(uid: String)

    // --- Notifications ---
    @Query("SELECT * FROM notifications WHERE ownerUid = :uid ORDER BY createdAt DESC")
    fun observeNotifications(uid: String): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markNotificationRead(id: Long)

    @Query("UPDATE notifications SET isRead = 1 WHERE ownerUid = :uid")
    suspend fun markAllNotificationsRead(uid: String)

    @Query("DELETE FROM notifications WHERE ownerUid = :uid AND isDemoData = 1")
    suspend fun deleteDemoNotifications(uid: String)

    // --- Support Tickets ---
    @Query("SELECT * FROM support_tickets WHERE ownerUid = :uid ORDER BY createdAt DESC")
    fun observeTicketsForUser(uid: String): Flow<List<SupportTicketEntity>>

    @Query("SELECT * FROM support_tickets ORDER BY createdAt DESC")
    fun observeAllTicketsAdmin(): Flow<List<SupportTicketEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTicket(ticket: SupportTicketEntity)

    @Query("UPDATE support_tickets SET status = :status, adminReply = :reply WHERE id = :ticketId")
    suspend fun replyToTicket(ticketId: Long, status: String, reply: String)

    // --- Social Connections ---
    @Query("SELECT * FROM social_connections WHERE ownerUid = :uid ORDER BY platform ASC")
    fun observeSocialConnections(uid: String): Flow<List<SocialConnectionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSocialConnections(connections: List<SocialConnectionEntity>)

    // --- Achievements ---
    @Query("SELECT * FROM achievements WHERE ownerUid = :uid ORDER BY unlocked DESC, title ASC")
    fun observeAchievements(uid: String): Flow<List<AchievementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAchievements(achievements: List<AchievementEntity>)

    // --- Admin Platforms & Announcements ---
    @Query("SELECT * FROM platform_configs ORDER BY name ASC")
    fun observePlatforms(): Flow<List<PlatformConfigEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlatforms(platforms: List<PlatformConfigEntity>)

    @Query("UPDATE platform_configs SET enabledByAdmin = :enabled WHERE id = :id")
    suspend fun togglePlatformEnabled(id: String, enabled: Boolean)

    @Query("SELECT * FROM announcements ORDER BY createdAt DESC")
    fun observeAnnouncements(): Flow<List<AnnouncementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnnouncement(announcement: AnnouncementEntity)
}
