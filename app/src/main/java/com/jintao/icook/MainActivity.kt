package com.jintao.icook

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.jintao.icook.data.Store
import com.jintao.icook.ui.AppState
import com.jintao.icook.ui.CookApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val store = Store(applicationContext)
        setContent {
            val state = remember { AppState(store, applicationContext) }
            val ctx = LocalContext.current
            LaunchedEffect(Unit) { state.bootstrap() }
            CookApp(state) { msg ->
                if (msg.isNotBlank()) Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show()
            }
        }
    }
}
