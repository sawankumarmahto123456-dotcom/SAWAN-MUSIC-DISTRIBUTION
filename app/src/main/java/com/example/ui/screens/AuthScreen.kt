package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientButton
import com.example.ui.components.ParticlesBackdrop
import com.example.ui.theme.LocalSawanColors

private enum class AuthMode { LOGIN, SIGNUP, FORGOT }

@Composable
fun AuthScreen(
    authError: String?,
    authSuccess: String?,
    animationsEnabled: Boolean,
    onLogin: (String, String) -> Unit,
    onSignUp: (String, String, String, String) -> Unit,
    onResetPassword: (String, String) -> Unit,
    onDemoArtist: () -> Unit,
    onDemoAdmin: () -> Unit,
    onClearMessages: () -> Unit
) {
    val ext = LocalSawanColors.current
    var mode by remember { mutableStateOf(AuthMode.LOGIN) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf("") }
    var artistName by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var showGoogleNotice by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(MaterialTheme.colorScheme.background, MaterialTheme.colorScheme.surface)
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        ParticlesBackdrop(enabled = animationsEnabled)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    // Hero Brand Header
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(148.dp)
                            .clip(RoundedCornerShape(24.dp))
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_studio),
                            contentDescription = "Sawan Music Studio Banner",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Black.copy(alpha = 0.25f), Color.Black.copy(alpha = 0.78f))
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(18.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_sawan_logo),
                                    contentDescription = "Sawan Logo",
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                )
                                Column {
                                    Text(
                                        "SAWAN MUSIC",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        "GLOBAL DISTRIBUTION • 2026",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ext.gradientStart
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // Auth Mode Switcher
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AuthMode.entries.forEach { tab ->
                            val selected = mode == tab
                            FilterChip(
                                selected = selected,
                                onClick = { mode = tab; onClearMessages() },
                                label = {
                                    Text(
                                        when (tab) {
                                            AuthMode.LOGIN -> "Login"
                                            AuthMode.SIGNUP -> "Sign Up"
                                            AuthMode.FORGOT -> "Reset"
                                        }
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = when (mode) {
                                AuthMode.LOGIN -> "Artist & Label Sign In"
                                AuthMode.SIGNUP -> "Create Creator Account"
                                AuthMode.FORGOT -> "Reset Account Password"
                            },
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = when (mode) {
                                AuthMode.LOGIN -> "Access your private releases, analytics & royalty ledger."
                                AuthMode.SIGNUP -> "Each account has an isolated private studio dashboard."
                                AuthMode.FORGOT -> "Enter your registered email and a new password."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.textMuted
                        )
                        Spacer(Modifier.height(14.dp))

                        if (mode == AuthMode.SIGNUP) {
                            OutlinedTextField(
                                value = artistName,
                                onValueChange = { artistName = it },
                                label = { Text("Artist / Label Name") },
                                leadingIcon = { Icon(Icons.Default.MusicNote, contentDescription = null) },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("signup_artist_input")
                            )
                            Spacer(Modifier.height(10.dp))
                            OutlinedTextField(
                                value = displayName,
                                onValueChange = { displayName = it },
                                label = { Text("Full Name") },
                                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(10.dp))
                        }

                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Email Address") },
                            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_email_input")
                        )
                        Spacer(Modifier.height(10.dp))

                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text(if (mode == AuthMode.FORGOT) "New Password (min 6 chars)" else "Password") },
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                            trailingIcon = {
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(
                                        if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = "Toggle password"
                                    )
                                }
                            },
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_password_input")
                        )

                        AnimatedVisibility(visible = authError != null) {
                            Surface(
                                color = ext.danger.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 10.dp)
                            ) {
                                Text(
                                    text = authError.orEmpty(),
                                    color = ext.danger,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        AnimatedVisibility(visible = authSuccess != null) {
                            Surface(
                                color = ext.success.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 10.dp)
                            ) {
                                Text(
                                    text = authSuccess.orEmpty(),
                                    color = ext.success,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        GradientButton(
                            text = when (mode) {
                                AuthMode.LOGIN -> "Sign In to Studio"
                                AuthMode.SIGNUP -> "Create Private Studio"
                                AuthMode.FORGOT -> "Update Password"
                            },
                            onClick = {
                                when (mode) {
                                    AuthMode.LOGIN -> onLogin(email, password)
                                    AuthMode.SIGNUP -> onSignUp(email, password, displayName, artistName)
                                    AuthMode.FORGOT -> onResetPassword(email, password)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_submit_button"),
                            icon = { Icon(Icons.Default.ArrowForward, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp)) }
                        )

                        Spacer(Modifier.height(10.dp))

                        OutlinedButton(
                            onClick = { showGoogleNotice = !showGoogleNotice },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.AccountCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Continue with Google")
                        }

                        AnimatedVisibility(visible = showGoogleNotice) {
                            Surface(
                                color = ext.warning.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, ext.warning.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp)
                            ) {
                                Text(
                                    text = "Google Sign-In requires Firebase Auth provisioning in AI Studio. You can sign up locally above or launch Demo Mode below.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // Demo Mode & Admin Testing Access
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Science, contentDescription = null, tint = ext.warning, modifier = Modifier.size(18.dp))
                            Text("Instant Studio Testing (Demo Mode)", style = MaterialTheme.typography.titleSmall)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Explore all 2026 features with clearly labeled sample catalog, analytics & payouts — or inspect the Admin Command Panel.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.textMuted
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onDemoArtist,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("demo_artist_button")
                            ) {
                                Icon(Icons.Default.PlayCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Demo Artist")
                            }
                            OutlinedButton(
                                onClick = onDemoAdmin,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("demo_admin_button")
                            ) {
                                Icon(Icons.Default.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Admin Panel")
                            }
                        }
                    }
                }
            }
        }
    }
}
