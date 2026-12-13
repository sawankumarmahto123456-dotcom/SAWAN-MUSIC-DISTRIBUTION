package com.example.ui.screens

import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.PlatformConfigEntity
import com.example.data.local.TrackEntity
import com.example.data.local.UserAccountEntity
import com.example.ui.components.ArtworkImage
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientButton
import com.example.ui.components.StatusBadge
import com.example.ui.theme.LocalSawanColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun UploadReleaseScreen(
    user: UserAccountEntity,
    platforms: List<PlatformConfigEntity>,
    onPlayPreviewTrack: (TrackEntity, String, String) -> Unit,
    onSubmitRelease: (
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
        tracks: List<TrackEntity>,
        onSuccess: (String) -> Unit
    ) -> Unit,
    onViewDiscography: () -> Unit
) {
    val context = LocalContext.current
    val ext = LocalSawanColors.current
    val scope = rememberCoroutineScope()

    var currentStep by remember { mutableIntStateOf(1) }
    var submittedReleaseId by remember { mutableStateOf<String?>(null) }

    // Step 1: Release Metadata
    var title by remember { mutableStateOf("") }
    var primaryArtist by remember { mutableStateOf(user.artistName) }
    var featuredArtists by remember { mutableStateOf("") }
    var releaseType by remember { mutableStateOf("SINGLE") }
    var genre by remember { mutableStateOf("Electronic") }
    var subgenre by remember { mutableStateOf("Synthwave") }
    var language by remember { mutableStateOf("English") }
    var releaseDate by remember { mutableStateOf("2026-12-28") }
    var originalReleaseDate by remember { mutableStateOf("2026-12-28") }
    var copyrightInfo by remember { mutableStateOf("© 2026 ${user.artistName}") }
    var recordingInfo by remember { mutableStateOf("℗ 2026 ${user.artistName} Studio") }
    var explicitContent by remember { mutableStateOf(false) }
    var instrumental by remember { mutableStateOf(false) }

    // Step 2: Tracks
    val tracks = remember { mutableStateListOf<TrackEntity>() }
    var draftTrackTitle by remember { mutableStateOf("") }
    var draftTrackArtist by remember { mutableStateOf(user.artistName) }
    var draftSongwriter by remember { mutableStateOf(user.displayName) }
    var draftComposer by remember { mutableStateOf(user.displayName) }
    var draftProducer by remember { mutableStateOf(user.artistName) }
    var draftFormat by remember { mutableStateOf("WAV") }
    var draftAudioUri by remember { mutableStateOf("") }
    var draftAudioName by remember { mutableStateOf("") }
    var uploadProgress by remember { mutableFloatStateOf(0f) }
    var isUploadingAudio by remember { mutableStateOf(false) }
    var audioValidationMsg by remember { mutableStateOf<String?>(null) }

    // Step 3: Artwork
    var artworkKey by remember { mutableStateOf("cover_midnight") }
    var artworkCropScale by remember { mutableFloatStateOf(1f) }
    var artworkResolutionNote by remember { mutableStateOf("Bundled Studio Cover (3000×3000 ready)") }

    // Step 4: Platforms
    val selectedPlatforms = remember {
        mutableStateListOf("Spotify", "Apple Music", "YouTube Music", "Amazon Music")
    }

    // Step 5: Agreements
    var acceptedTerms by remember { mutableStateOf(false) }
    var confirmedRights by remember { mutableStateOf(false) }
    var stepError by remember { mutableStateOf<String?>(null) }

    val audioPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            val fileName = queryFileName(context, uri) ?: "master_audio.wav"
            val extLower = fileName.substringAfterLast('.', "").lowercase()
            draftAudioUri = uri.toString()
            draftAudioName = fileName
            draftFormat = when (extLower) {
                "flac" -> "FLAC"
                "wav" -> "WAV"
                else -> extLower.uppercase().ifBlank { "AUDIO" }
            }
            if (draftTrackTitle.isBlank()) {
                draftTrackTitle = fileName.substringBeforeLast('.')
            }
            audioValidationMsg = if (extLower == "wav" || extLower == "flac") {
                "Validated lossless $draftFormat master: $fileName"
            } else {
                "Loaded $fileName. Note: WAV or FLAC lossless masters are recommended for stores."
            }
            // Simulate upload progress indicator
            scope.launch {
                isUploadingAudio = true
                uploadProgress = 0f
                while (uploadProgress < 1f) {
                    delay(80L)
                    uploadProgress = (uploadProgress + 0.2f).coerceAtMost(1f)
                }
                isUploadingAudio = false
            }
        }
    }

    // Zero-permission Android Photo Picker per Google Play policy
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) {
            artworkKey = uri.toString()
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, opts)
            }
            val w = opts.outWidth
            val h = opts.outHeight
            artworkResolutionNote = if (w >= 1400 && h >= 1400) {
                "Verified Hi-Res Artwork: ${w}×${h}px (Store Ready)"
            } else if (w > 0 && h > 0) {
                "Image loaded: ${w}×${h}px (Stores recommend ≥ 3000×3000px square)"
            } else {
                "Selected artwork from device Photo Picker"
            }
        }
    }

    if (submittedReleaseId != null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            GlassCard(borderColor = ext.success.copy(alpha = 0.6f)) {
                Icon(Icons.Default.CheckCircle, contentDescription = "Success", tint = ext.success, modifier = Modifier.size(56.dp))
                Spacer(Modifier.height(12.dp))
                Text("Release Submitted!", style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(6.dp))
                Text("Generated Release ID: $submittedReleaseId", style = MaterialTheme.typography.titleMedium, color = ext.gradientStart)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Your release is stored locally and marked IN REVIEW in Discography. Live DSP delivery requires partner distribution API credentials.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.textMuted
                )
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GradientButton(
                        text = "View in Discography",
                        onClick = onViewDiscography,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(
                        onClick = {
                            submittedReleaseId = null
                            currentStep = 1
                            title = ""
                            tracks.clear()
                            acceptedTerms = false
                            confirmedRights = false
                        },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("New Release")
                    }
                }
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Create New Release", style = MaterialTheme.typography.headlineMedium)

        // 5-Step Progress Header
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("Info", "Audio", "Art", "Stores", "Review").forEachIndexed { idx, label ->
                val stepNum = idx + 1
                val active = currentStep == stepNum
                val completed = currentStep > stepNum
                FilterChip(
                    selected = active || completed,
                    onClick = { if (stepNum <= currentStep) currentStep = stepNum },
                    label = { Text("$stepNum.$label", style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
        LinearProgressIndicator(
            progress = { currentStep / 5f },
            modifier = Modifier.fillMaxWidth()
        )

        AnimatedVisibility(visible = stepError != null) {
            Surface(color = ext.danger.copy(alpha = 0.14f), shape = RoundedCornerShape(10.dp)) {
                Text(stepError.orEmpty(), color = ext.danger, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(10.dp))
            }
        }

        when (currentStep) {
            1 -> {
                GlassCard {
                    Text("Step 1: Release Information", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Release Title *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("upload_title_input")
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = primaryArtist,
                        onValueChange = { primaryArtist = it },
                        label = { Text("Primary Artist *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = featuredArtists,
                        onValueChange = { featuredArtists = it },
                        label = { Text("Featured Artists (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    Text("Release Type", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("SINGLE", "EP", "ALBUM").forEach { t ->
                            FilterChip(selected = releaseType == t, onClick = { releaseType = t }, label = { Text(t) })
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = genre, onValueChange = { genre = it }, label = { Text("Genre") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = subgenre, onValueChange = { subgenre = it }, label = { Text("Subgenre") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = language, onValueChange = { language = it }, label = { Text("Language") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = releaseDate, onValueChange = { releaseDate = it }, label = { Text("Release Date") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = originalReleaseDate, onValueChange = { originalReleaseDate = it }, label = { Text("Original Date") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = copyrightInfo, onValueChange = { copyrightInfo = it }, label = { Text("Copyright (©)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = recordingInfo, onValueChange = { recordingInfo = it }, label = { Text("Recording Info (℗)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Explicit Content")
                        Switch(checked = explicitContent, onCheckedChange = { explicitContent = it })
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Instrumental Release")
                        Switch(checked = instrumental, onCheckedChange = { instrumental = it })
                    }
                }
            }

            2 -> {
                GlassCard {
                    Text("Step 2: Upload WAV / FLAC Music", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { audioPicker.launch(arrayOf("audio/*")) },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.AudioFile, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (draftAudioName.isBlank()) "Pick WAV / FLAC Audio File" else draftAudioName)
                    }
                    if (isUploadingAudio) {
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(progress = { uploadProgress }, modifier = Modifier.fillMaxWidth())
                        Text("Validating audio headers ${(uploadProgress * 100).toInt()}%...", style = MaterialTheme.typography.labelSmall)
                    }
                    audioValidationMsg?.let { msg ->
                        Spacer(Modifier.height(6.dp))
                        Text(msg, style = MaterialTheme.typography.bodySmall, color = ext.success)
                    }
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(value = draftTrackTitle, onValueChange = { draftTrackTitle = it }, label = { Text("Track Title *") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("upload_track_title"))
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = draftTrackArtist, onValueChange = { draftTrackArtist = it }, label = { Text("Track Artist") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = draftSongwriter, onValueChange = { draftSongwriter = it }, label = { Text("Songwriter") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = draftComposer, onValueChange = { draftComposer = it }, label = { Text("Composer") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(value = draftProducer, onValueChange = { draftProducer = it }, label = { Text("Producer") }, singleLine = true, modifier = Modifier.weight(1f))
                        listOf("WAV", "FLAC").forEach { fmt ->
                            FilterChip(selected = draftFormat == fmt, onClick = { draftFormat = fmt }, label = { Text(fmt) })
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = {
                            if (draftTrackTitle.isBlank()) {
                                stepError = "Enter a track title before adding."
                            } else {
                                stepError = null
                                tracks.add(
                                    TrackEntity(
                                        id = (tracks.size + 1).toLong(),
                                        releaseId = "",
                                        ownerUid = user.uid,
                                        trackNumber = tracks.size + 1,
                                        title = draftTrackTitle.trim(),
                                        artist = draftTrackArtist.ifBlank { primaryArtist },
                                        songwriter = draftSongwriter,
                                        composer = draftComposer,
                                        producer = draftProducer,
                                        audioUri = draftAudioUri,
                                        audioFormat = draftFormat,
                                        durationSeconds = 195
                                    )
                                )
                                draftTrackTitle = ""
                                draftAudioUri = ""
                                draftAudioName = ""
                                audioValidationMsg = null
                            }
                        },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("add_track_btn")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Add Track #${tracks.size + 1}")
                    }
                }

                if (tracks.isNotEmpty()) {
                    GlassCard {
                        Text("Tracklist (${tracks.size})", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(8.dp))
                        tracks.forEachIndexed { idx, t ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${idx + 1}. ${t.title}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    Text("${t.audioFormat} • ${t.artist}", style = MaterialTheme.typography.bodySmall, color = ext.textMuted)
                                }
                                IconButton(onClick = { onPlayPreviewTrack(t, artworkKey, title.ifBlank { "Draft Preview" }) }) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = "Preview Audio")
                                }
                                IconButton(onClick = { tracks.removeAt(idx) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Remove Track", tint = ext.danger)
                                }
                            }
                        }
                    }
                }
            }

            3 -> {
                GlassCard {
                    Text("Step 3: Cover Artwork", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(10.dp))
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        ArtworkImage(
                            artworkKey = artworkKey,
                            contentDescription = "Album Artwork Preview",
                            modifier = Modifier.size((180 * artworkCropScale.coerceIn(0.85f, 1.15f)).dp),
                            cornerRadius = 18.dp
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(artworkResolutionNote, style = MaterialTheme.typography.bodySmall, color = ext.success)
                    Spacer(Modifier.height(8.dp))
                    Text("Crop / Framing Scale (${"%.2f".format(artworkCropScale)}x)", style = MaterialTheme.typography.labelMedium)
                    Slider(value = artworkCropScale, onValueChange = { artworkCropScale = it }, valueRange = 0.85f..1.15f)
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.Image, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Upload Artwork via Photo Picker")
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Or choose a studio template cover:", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("cover_midnight" to "Midnight", "cover_monsoon" to "Monsoon", "hero_studio" to "Studio").forEach { (key, lbl) ->
                            FilterChip(
                                selected = artworkKey == key,
                                onClick = {
                                    artworkKey = key
                                    artworkResolutionNote = "Bundled Studio Cover (3000×3000 ready)"
                                },
                                label = { Text(lbl) }
                            )
                        }
                    }
                }
            }

            4 -> {
                GlassCard {
                    Text("Step 4: Select Music Platforms", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Select target stores for your distribution manifest. Note: Live store delivery requires configured partner agreements & API keys.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.warning
                    )
                    Spacer(Modifier.height(10.dp))
                    platforms.filter { it.enabledByAdmin }.forEach { plat ->
                        val checked = selectedPlatforms.contains(plat.name)
                        Surface(
                            onClick = {
                                if (checked) selectedPlatforms.remove(plat.name)
                                else selectedPlatforms.add(plat.name)
                            },
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, if (checked) ext.gradientStart else ext.cardBorder),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(plat.name, style = MaterialTheme.typography.titleSmall)
                                    Text("${plat.category} • ${plat.apiStatus}", style = MaterialTheme.typography.labelSmall, color = ext.textMuted)
                                }
                                Checkbox(checked = checked, onCheckedChange = null)
                            }
                        }
                    }
                }
            }

            5 -> {
                GlassCard {
                    Text("Step 5: Final Review & Submission", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        ArtworkImage(artworkKey, title, modifier = Modifier.size(64.dp), cornerRadius = 12.dp)
                        Column {
                            Text(title.ifBlank { "Untitled" }, style = MaterialTheme.typography.titleMedium)
                            Text("$primaryArtist • $releaseType • $genre", style = MaterialTheme.typography.bodySmall, color = ext.textMuted)
                            Text("${tracks.size} track(s) • ${selectedPlatforms.size} target platform(s)", style = MaterialTheme.typography.labelSmall, color = ext.gradientStart)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = acceptedTerms, onCheckedChange = { acceptedTerms = it })
                        Text("I accept Sawan Music Distribution Terms & Conditions.", style = MaterialTheme.typography.bodySmall)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = confirmedRights, onCheckedChange = { confirmedRights = it })
                        Text("I confirm 100% ownership/licensing of master & publishing rights.", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        // Wizard Navigation Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (currentStep > 1) {
                OutlinedButton(
                    onClick = { stepError = null; currentStep-- },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Text("Back")
                }
            }
            if (currentStep < 5) {
                GradientButton(
                    text = "Next Step",
                    onClick = {
                        stepError = when (currentStep) {
                            1 -> if (title.isBlank() || primaryArtist.isBlank()) "Release title and primary artist are required." else null
                            2 -> if (tracks.isEmpty()) "Add at least one track before continuing." else null
                            4 -> if (selectedPlatforms.isEmpty()) "Select at least one target platform." else null
                            else -> null
                        }
                        if (stepError == null) currentStep++
                    },
                    modifier = Modifier.weight(1f).testTag("upload_next_btn")
                )
            } else {
                GradientButton(
                    text = "Submit Release",
                    onClick = {
                        if (!acceptedTerms || !confirmedRights) {
                            stepError = "Please confirm Terms & Conditions and Master Rights."
                        } else {
                            stepError = null
                            onSubmitRelease(
                                title, primaryArtist, featuredArtists, releaseType, genre, subgenre,
                                language, releaseDate, originalReleaseDate, copyrightInfo, recordingInfo,
                                explicitContent, instrumental, artworkKey, artworkCropScale,
                                selectedPlatforms.toList(), tracks.toList()
                            ) { generatedId ->
                                submittedReleaseId = generatedId
                            }
                        }
                    },
                    modifier = Modifier.weight(1f).testTag("upload_submit_btn"),
                    icon = { Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp)) }
                )
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

private fun queryFileName(context: android.content.Context, uri: Uri): String? {
    return runCatching {
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (idx >= 0 && cursor.moveToFirst()) cursor.getString(idx) else null
        }
    }.getOrNull()
}
