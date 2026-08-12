package com.example.onlyfarmers

import android.app.Application
import com.clerk.api.Clerk
import com.clerk.api.ClerkConfigurationOptions

class OnlyFarmersApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        val publishableKey = BuildConfig.CLERK_PUBLISHABLE_KEY
        if (publishableKey.isNotBlank()) {
            Clerk.initialize(
                context = this,
                publishableKey = publishableKey,
                options = ClerkConfigurationOptions(enableDebugMode = BuildConfig.DEBUG),
            )
        }
    }
}
