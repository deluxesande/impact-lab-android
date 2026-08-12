package com.example.onlyfarmers.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.clerk.api.Clerk
import com.clerk.ui.auth.AuthView
import com.example.onlyfarmers.BuildConfig
import com.example.onlyfarmers.data.BackendSession
import com.example.onlyfarmers.data.SessionStore
import com.example.onlyfarmers.ui.navigation.Screen
import com.example.onlyfarmers.ui.theme.BoardInk
import com.example.onlyfarmers.ui.theme.ConsumerBg
import com.example.onlyfarmers.ui.theme.TextMuted

@Composable
fun ClerkAuthScreen(navController: NavController, role: String, lang: String) {
    val isFarmer = role == "farmer"
    val user by Clerk.userFlow.collectAsState(initial = Clerk.user)
    val session by Clerk.sessionFlow.collectAsState(initial = Clerk.session)

    LaunchedEffect(user, session) {
        val signedInUser = user
        if (signedInUser != null && session != null) {
            SessionStore.current = BackendSession(
                userId = "clerk:${signedInUser.id}",
                role = if (isFarmer) "farmer" else "consumer",
            )
            navController.navigate(if (isFarmer) Screen.FarmerDashboard.route else Screen.ConsumerHome.route) {
                popUpTo(Screen.Splash.route) { inclusive = true }
            }
        }
    }

    if (BuildConfig.CLERK_PUBLISHABLE_KEY.isBlank()) {
        MissingClerkKey(lang = lang)
    } else {
        Box(modifier = Modifier.fillMaxSize().background(ConsumerBg)) {
            AuthView(
                modifier = Modifier.fillMaxSize().systemBarsPadding(),
                preferGoogleOneTap = false,
                startSocialOAuthAsSignUp = true,
            )
        }
    }
}

@Composable
private fun MissingClerkKey(lang: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ConsumerBg)
            .systemBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (lang == "EN") "Clerk key missing" else "Ufunguo wa Clerk haupo",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = BoardInk,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = if (lang == "EN") {
                    "Add onlyfarmers.clerkPublishableKey=pk_... to local.properties, then rebuild the app. Do not add a Clerk secret key."
                } else {
                    "Weka onlyfarmers.clerkPublishableKey=pk_... kwa local.properties, kisha rebuild. Usiweke secret key."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted,
                textAlign = TextAlign.Center,
            )
        }
    }
}
