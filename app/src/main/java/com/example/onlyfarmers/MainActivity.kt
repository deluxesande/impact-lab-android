package com.example.onlyfarmers

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import com.clerk.api.Clerk
import com.example.onlyfarmers.ui.navigation.NavGraph
import com.example.onlyfarmers.ui.theme.FarmersTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleClerkCallback(intent)
        enableEdgeToEdge()
        setContent {
            FarmersTheme {
                NavGraph()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleClerkCallback(intent)
    }

    private fun handleClerkCallback(intent: Intent?) {
        val data = intent?.data ?: return
        lifecycleScope.launch {
            Clerk.auth.handle(data)
        }
    }
}
