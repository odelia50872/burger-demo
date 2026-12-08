package com.burgerdemo.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.burgerdemo.app.api.ApiFactory
import com.burgerdemo.app.ui.BurgerApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val baseUrl = BuildConfig.API_BASE_URL
        val api = ApiFactory.create(baseUrl)
        setContent { BurgerApp(api, baseUrl) }
    }
}
