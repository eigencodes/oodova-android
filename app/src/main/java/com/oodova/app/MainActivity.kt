package com.oodova.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.oodova.app.data.Catalog
import com.oodova.app.data.ProgressStore
import com.oodova.app.ui.OodovaApp
import com.oodova.app.ui.OodovaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val catalog = Catalog.load(assets)
        val store = ProgressStore(applicationContext)
        setContent {
            OodovaTheme {
                OodovaApp(catalog, store)
            }
        }
    }
}
