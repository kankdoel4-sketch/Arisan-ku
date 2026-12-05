package com.example.arisanku.ui

import android.app.Activity
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.arisanku.RewardManager
import com.example.arisanku.data.AppPreferences
import com.example.arisanku.data.AppDatabase
import com.example.arisanku.data.Group
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onGoToCreateGroup: () -> Unit,
    onOpenGroup: (Long) -> Unit
) {
    val context = LocalContext.current
    val prefs = remember { AppPreferences(context) }
    val db = remember { AppDatabase.getDatabase(context) }
    
    var isAdmin by remember { mutableStateOf(false) }
    var groups by remember { mutableStateOf(listOf<Group>()) }
    var showLoading by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        prefs.isAdmin.collect { isAdmin = it }
        db.groupDao().getAllGroups().collect { groups = it }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("🏠 ArisanKu") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            if (!isAdmin) {
                Button(
                    onClick = {
                        showLoading = true
                        RewardManager.show(
                            activity = context as Activity,
                            onReward = {
                                CoroutineScope(Dispatchers.IO).launch {
                                    prefs.setAdmin(true)
                                    isAdmin = true
                                }
                            },
                            onDismiss = { showLoading = false }
                        )
                    },
                    enabled = !showLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                ) {
                    if (showLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text("👑 Jadi Admin (Tonton Iklan)", fontSize = 16.sp)
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Text(
                    "Jadilah admin untuk membuat grup arisan dan mengelola anggota!",
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium
                )
            } else {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("✅ Anda adalah Admin!", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = onGoToCreateGroup,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("➕ Buat Grup Arisan Baru")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text("📋 Grup Arisan Anda", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))

                if (groups.isEmpty()) {
                    Text("Belum ada grup. Buat yang pertama sekarang!",
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 32.dp))
                } else {
                    LazyColumn {
                        items(groups) { group ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                onClick = { onOpenGroup(group.id) }
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(group.name, style = MaterialTheme.typography.titleMedium)
                                    Text("Rp ${group.amount} / ${if (group.isMonthly) "Bulan" else "Minggu"}",
                                        style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
