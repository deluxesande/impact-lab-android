package com.example.onlyfarmers.ui.screens

import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.navigation.NavController
import com.example.onlyfarmers.data.BackendSession
import com.example.onlyfarmers.data.OnlyFarmersApi
import com.example.onlyfarmers.data.SessionStore
import com.example.onlyfarmers.data.backendUserId
import com.example.onlyfarmers.ui.components.LangPill
import com.example.onlyfarmers.ui.navigation.Screen
import com.example.onlyfarmers.ui.theme.BoardInk
import com.example.onlyfarmers.ui.theme.BuyerGreen
import com.example.onlyfarmers.ui.theme.ConsumerBg
import com.example.onlyfarmers.ui.theme.Cream
import com.example.onlyfarmers.ui.theme.FarmLime
import com.example.onlyfarmers.ui.theme.LightSurface
import com.example.onlyfarmers.ui.theme.SavingsOrange
import com.example.onlyfarmers.ui.theme.TextMuted
import com.example.onlyfarmers.ui.theme.TextSubtle

@Composable
fun SignUpScreen(
    navController: NavController,
    role: String,
    lang: String,
    onLangChange: (String) -> Unit,
) {
    val isFarmer = role == "farmer"
    val accent = if (isFarmer) FarmLime else BuyerGreen
    val accentText = if (isFarmer) BoardInk else Cream

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun continueToApp() {
        val destination = if (isFarmer) Screen.FarmerDashboard.route else Screen.ConsumerHome.route
        navController.navigate(destination) {
            popUpTo(Screen.Splash.route) { inclusive = true }
        }
    }

    fun signUp() {
        if (loading) return
        val trimmedEmail = email.trim()
        when {
            name.trim().length < 2 -> errorMessage = if (lang == "EN") "Enter your name." else "Weka jina lako."
            !trimmedEmail.contains("@") -> errorMessage = if (lang == "EN") "Enter a valid email." else "Weka barua pepe sahihi."
            password.length < 8 -> errorMessage = if (lang == "EN") "Password must be at least 8 characters." else "Nenosiri liwe angalau herufi 8."
            password != confirmPassword -> errorMessage = if (lang == "EN") "Passwords do not match." else "Nenosiri hazifanani."
            else -> {
                loading = true
                errorMessage = null
                val session = BackendSession(
                    userId = trimmedEmail.backendUserId(),
                    role = if (isFarmer) "farmer" else "consumer",
                )
                Thread {
                    val result = runCatching { OnlyFarmersApi.checkSession(session) }
                    Handler(Looper.getMainLooper()).post {
                        loading = false
                        result.onSuccess {
                            SessionStore.current = session
                            continueToApp()
                        }.onFailure { error ->
                            errorMessage = error.message ?: "Backend unavailable. Start impact-lab with AUTH_DEV_BYPASS=1."
                        }
                    }
                }.start()
            }
        }
    }

    fun signUpWithGoogle() {
        if (loading) return
        loading = true
        errorMessage = null
        val session = BackendSession(
            userId = "android:google:$role",
            role = if (isFarmer) "farmer" else "consumer",
        )
        Thread {
            val result = runCatching { OnlyFarmersApi.checkSession(session) }
            Handler(Looper.getMainLooper()).post {
                loading = false
                result.onSuccess {
                    SessionStore.current = session
                    continueToApp()
                }.onFailure { error ->
                    errorMessage = error.message ?: "Backend unavailable. Start impact-lab with AUTH_DEV_BYPASS=1."
                }
            }
        }.start()
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = accent,
        unfocusedBorderColor = LightSurface,
        focusedLabelColor = accent,
        unfocusedLabelColor = TextMuted,
        cursorColor = accent,
        focusedTextColor = BoardInk,
        unfocusedTextColor = BoardInk,
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ConsumerBg)
            .systemBarsPadding(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
        ) {
            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = { navController.popBackStack() }, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.Rounded.ArrowBack, contentDescription = "Back", tint = TextSubtle)
                }
                LangPill(selected = lang, onSelect = onLangChange, onDark = false)
            }

            Spacer(Modifier.height(30.dp))

            Text(
                text = if (lang == "EN") "Create account" else "Fungua akaunti",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.02).em,
                ),
                color = BoardInk,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (lang == "EN") "Join as ${if (isFarmer) "a farmer" else "a buyer"}." else "Jiunge kama ${if (isFarmer) "mkulima" else "mnunuzi"}.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted,
            )

            Spacer(Modifier.height(28.dp))

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(if (lang == "EN") "Full name" else "Jina kamili") },
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(14.dp))
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text(if (lang == "EN") "Email" else "Barua pepe") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                colors = fieldColors,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(14.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text(if (lang == "EN") "Password" else "Nenosiri") },
                singleLine = true,
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                            contentDescription = if (passwordVisible) "Hide" else "Show",
                            tint = TextMuted,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                },
                colors = fieldColors,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(14.dp))
            OutlinedTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                label = { Text(if (lang == "EN") "Confirm password" else "Rudia nenosiri") },
                singleLine = true,
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                colors = fieldColors,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(26.dp))

            Button(
                onClick = { signUp() },
                enabled = !loading,
                modifier = Modifier.fillMaxWidth().height(62.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = accentText),
            ) {
                Text(
                    text = if (loading) {
                        if (lang == "EN") "Creating…" else "Inafungua…"
                    } else if (lang == "EN") "Create account" else "Fungua akaunti",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                )
            }

            Spacer(Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.5.dp, LightSurface, RoundedCornerShape(16.dp))
                    .background(ConsumerBg)
                    .clickable { signUpWithGoogle() },
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(BoardInk.copy(alpha = 0.06f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "G",
                            style = MaterialTheme.typography.labelLarge,
                            color = BoardInk,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = if (loading) {
                            if (lang == "EN") "Connecting…" else "Inaunganisha…"
                        } else if (lang == "EN") "Sign up with Google" else "Jisajili na Google",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = BoardInk,
                    )
                }
            }

            errorMessage?.let { message ->
                Spacer(Modifier.height(10.dp))
                Text(text = message, style = MaterialTheme.typography.bodySmall, color = SavingsOrange)
            }

            Spacer(Modifier.height(18.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                Text(
                    text = if (lang == "EN") "Already have an account? " else "Una akaunti tayari? ",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextMuted,
                )
                Text(
                    text = if (lang == "EN") "Sign in" else "Ingia",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = accent,
                    modifier = Modifier.clickable { navController.navigate(Screen.Auth.createRoute(role)) },
                )
            }

            Spacer(Modifier.height(24.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, LightSurface, RoundedCornerShape(16.dp))
                    .background(ConsumerBg)
                    .padding(14.dp),
            ) {
                Text(
                    text = if (lang == "EN") {
                        "Sign-up uses our Android screen. The current backend accepts this session through AUTH_DEV_BYPASS."
                    } else {
                        "Usajili unatumia skrini yetu ya Android. Backend ya sasa inapokea session hii kupitia AUTH_DEV_BYPASS."
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    textAlign = TextAlign.Center,
                    lineHeight = 1.45.em,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}
