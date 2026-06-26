package com.gymapp.mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.ui.platform.LocalContext
import com.gymapp.mobile.data.SessionManager
import com.gymapp.mobile.network.RetrofitClient
import com.gymapp.mobile.ui.navigation.AppNavigation
import com.stripe.android.PaymentConfiguration

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        RetrofitClient.init(this)

        PaymentConfiguration.init(
            applicationContext,
            BuildConfig.STRIPE_PUBLISHABLE_KEY
        )

        setContent {
            val context = LocalContext.current
            val sessionManager = SessionManager(context)


            AppNavigation(
                sessionManager = sessionManager
            )
        }
    }
}
