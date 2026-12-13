package com.example.i18n

enum class AppLanguage(val code: String, val label: String) {
    EN("en", "English"),
    HI("hi", "हिंदी")
}

data class SawanStrings(
    val navHome: String,
    val navDiscography: String,
    val navUpload: String,
    val navStatistics: String,
    val navMore: String,
    val welcomeBack: String,
    val quickUpload: String,
    val totalReleases: String,
    val totalTracks: String,
    val totalStreams: String,
    val totalDownloads: String,
    val totalEarnings: String,
    val pendingEarnings: String,
    val monthlyEarnings: String,
    val latestReleases: String,
    val recentActivity: String,
    val demoModeBadge: String,
    val approved: String,
    val inReview: String,
    val removed: String,
    val viewDetails: String,
    val earningsTitle: String,
    val fanMapTitle: String,
    val sawanAiTitle: String,
    val socialConnectTitle: String,
    val supportTitle: String,
    val adminTitle: String,
    val notificationsTitle: String,
    val logout: String
)

object AppLocalization {
    private val english = SawanStrings(
        navHome = "Home",
        navDiscography = "Discography",
        navUpload = "Upload",
        navStatistics = "Statistics",
        navMore = "More",
        welcomeBack = "Welcome back",
        quickUpload = "Quick Upload",
        totalReleases = "Total Releases",
        totalTracks = "Total Tracks",
        totalStreams = "Total Streams",
        totalDownloads = "Downloads",
        totalEarnings = "Total Earnings",
        pendingEarnings = "Pending",
        monthlyEarnings = "Monthly",
        latestReleases = "Latest Releases",
        recentActivity = "Recent Activity",
        demoModeBadge = "DEMO DATA",
        approved = "APPROVED",
        inReview = "IN REVIEW",
        removed = "REMOVED",
        viewDetails = "View Details",
        earningsTitle = "Earnings & Payouts",
        fanMapTitle = "Fan Location Map",
        sawanAiTitle = "SAWAN AI Studio",
        socialConnectTitle = "Social Connect",
        supportTitle = "Support Center",
        adminTitle = "Admin Command",
        notificationsTitle = "Notifications",
        logout = "Logout"
    )

    private val hindi = SawanStrings(
        navHome = "होम",
        navDiscography = "डिस्कोग्राफी",
        navUpload = "अपलोड",
        navStatistics = "आँकड़े",
        navMore = "अधिक",
        welcomeBack = "वापसी पर स्वागत है",
        quickUpload = "नया रिलीज़ अपलोड",
        totalReleases = "कुल रिलीज़",
        totalTracks = "कुल ट्रैक",
        totalStreams = "कुल स्ट्रीम",
        totalDownloads = "डाउनलोड",
        totalEarnings = "कुल कमाई",
        pendingEarnings = "लंबित कमाई",
        monthlyEarnings = "मासिक कमाई",
        latestReleases = "नवीनतम रिलीज़",
        recentActivity = "हाल की गतिविधि",
        demoModeBadge = "डेमो डेटा",
        approved = "स्वीकृत",
        inReview = "समीक्षा में",
        removed = "हटाया गया",
        viewDetails = "विवरण देखें",
        earningsTitle = "कमाई और भुगतान",
        fanMapTitle = "प्रशंसक मानचित्र",
        sawanAiTitle = "SAWAN AI स्टूडियो",
        socialConnectTitle = "सोशल कनेक्ट",
        supportTitle = "सहायता केंद्र",
        adminTitle = "एडमिन पैनल",
        notificationsTitle = "सूचनाएँ",
        logout = "लॉग आउट"
    )

    fun of(language: AppLanguage): SawanStrings = when (language) {
        AppLanguage.EN -> english
        AppLanguage.HI -> hindi
    }
}
