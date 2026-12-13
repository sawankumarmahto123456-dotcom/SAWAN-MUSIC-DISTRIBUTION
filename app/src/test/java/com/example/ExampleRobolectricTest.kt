package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.SawanDatabase
import com.example.data.repository.PreferencesRepository
import com.example.data.repository.SawanRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

    @Test
    fun `read app name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Sawan Music", appName)
    }

    @Test
    fun `signUp and release submission isolate user data`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = SawanDatabase.getInstance(context)
        val repo = SawanRepository(db.sawanDao(), PreferencesRepository(context), context)
        repo.ensureSeededPlatformsAndAdmin()

        val signUpResult = repo.signUp(
            email = "artist.test@sawanmusic.io",
            password = "password123",
            displayName = "Test Artist",
            artistName = "NOVA TEST"
        )
        assertTrue(signUpResult.isSuccess)
        val user = signUpResult.getOrThrow()

        val tracks = listOf(
            com.example.data.local.TrackEntity(
                releaseId = "",
                ownerUid = user.uid,
                trackNumber = 1,
                title = "Neon Wave",
                artist = "NOVA TEST",
                audioFormat = "WAV"
            )
        )
        val releaseRes = repo.submitRelease(
            uid = user.uid,
            title = "Test Single",
            primaryArtist = "NOVA TEST",
            featuredArtists = "",
            releaseType = "SINGLE",
            genre = "Electronic",
            subgenre = "Synthwave",
            language = "English",
            releaseDate = "2026-12-28",
            originalReleaseDate = "2026-12-28",
            copyrightInfo = "© 2026 NOVA TEST",
            recordingInfo = "℗ 2026 NOVA TEST",
            explicitContent = false,
            instrumental = false,
            artworkKey = "cover_midnight",
            artworkCropScale = 1f,
            selectedPlatforms = listOf("Spotify"),
            tracks = tracks
        )
        assertTrue(releaseRes.isSuccess)
        val userReleases = repo.observeReleases(user.uid, includeDemo = false).first()
        assertEquals(1, userReleases.size)
        assertEquals("IN_REVIEW", userReleases.first().status)
    }
}
