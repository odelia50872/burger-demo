package com.burgerdemo.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.burgerdemo.app.api.ApiFactory
import com.burgerdemo.app.ui.BurgerApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val api = ApiFactory.create(BuildConfig.API_BASE_URL)
        setContent { BurgerApp(api) }
    }
}
