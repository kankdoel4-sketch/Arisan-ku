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
import androidx.compose.ui.unit.dp
import com.example.arisanku.RewardManager
import com.example.arisanku.data.AppDatabase
import com.example.arisanku.data.AppPreferences
import com.example.arisanku.data.Group
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(onGoToCreate: () -> Unit, onOpenGroup: (Long) -> Unit) {
    val ctx = LocalContext.current
    val prefs = remember { AppPreferences(ctx) }
    val db = remember { AppDatabase.getDatabase(ctx) }
    val scope = rememberCoroutineScope()
    var isAdmin by remember { mutableStateOf(false) }
    var groups by remember { mutableStateOf(listOf<Group>()) }
    var loading by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        prefs.isAdmin.collect { isAdmin = it }
        db.groupDao().getAllGroups().collect { groups = it }
        RewardManager.load(ctx as Activity)
    }

    Scaffold(topBar = { TopAppBar(title = { Text("🏠 ArisanKu") }) }) { p ->
        Column(Modifier.fillMaxSize().padding(p).padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            if (!isAdmin) {
                Button(onClick = {
                    loading = true
                    RewardManager.show(ctx as Activity,
                        reward = { scope.launch(Dispatchers.IO) { prefs.setAdmin(true) } },
                        dismiss = { loading = false })
                }, enabled = !loading, Modifier.fillMaxWidth().height(60.dp)) {
                    if (loading) CircularProgressIndicator(Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
                    else Text("👑 Jadi Admin")
                }
            } else {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text("✅ Anda Admin", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))
                        Button(onClick = onGoToCreate, Modifier.fillMaxWidth()) { Text("➕ Buat Grup") }
                    }
                }
                Spacer(Modifier.height(24.dp))
                LazyColumn {
                    items(groups) { g ->
                        Card(Modifier.fillMaxWidth().padding(vertical = 4.dp), onClick = { onOpenGroup(g.id) }) {
                            Column(Modifier.padding(16.dp)) {
                                Text(g.name, style = MaterialTheme.typography.titleMedium)
                                Text("Rp ${g.amount} / ${if (g.isMonthly) "Bulan" else "Minggu"}")
                            }
                        }
                    }
                }
            }
        }
    }
}
