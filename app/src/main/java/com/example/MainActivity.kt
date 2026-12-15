package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.notifications.NotificationHelper
import com.example.ui.SteadfastAppRoot
import com.example.ui.SteadfastViewModel
import com.example.ui.theme.SteadfastTheme

class MainActivity : ComponentActivity() {

    private val viewModel: SteadfastViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val initialTab = intent?.getStringExtra(NotificationHelper.EXTRA_OPEN_TAB)

        setContent {
            SteadfastTheme {
                SteadfastAppRoot(
                    viewModel = viewModel,
                    initialTabExtra = initialTab
                )
            }
        }
    }
}
