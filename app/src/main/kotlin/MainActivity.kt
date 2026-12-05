package com.example.arisanku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.lifecycleScope
import com.example.arisanku.ui.HomeScreen
import com.example.arisanku.ui.theme.ArisankuTheme
import com.google.android.gms.ads.MobileAds
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        lifecycleScope.launch {
            MobileAds.initialize(this@MainActivity) {}
        }

        setContent {
            ArisankuTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigator()
                }
            }
        }
    }
}

@Composable
fun AppNavigator() {
    var currentScreen by remember { mutableStateOf("home") }
    var groupId: Long? by remember { mutableStateOf(null) }

    when (currentScreen) {
        "home" -> HomeScreen(
            onGoToCreateGroup = { currentScreen = "create_group" },
            onOpenGroup = { id ->
                groupId = id
                currentScreen = "group_detail"
            }
        )
        "create_group" -> CreateGroupScreen(
            onBack = { currentScreen = "home" },
            onGroupCreated = { id ->
                groupId = id
                currentScreen = "group_detail"
            }
        )
        "group_detail" -> GroupDetailScreen(
            groupId = groupId ?: 0L,
            onBack = { currentScreen = "home" }
        )
    }
}
