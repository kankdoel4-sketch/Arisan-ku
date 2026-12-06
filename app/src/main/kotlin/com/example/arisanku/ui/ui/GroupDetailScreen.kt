package com.example.arisanku.ui

import android.app.Activity
import android.content.Intent
import android.net.Uri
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
import com.example.arisanku.data.AppDatabase
import com.example.arisanku.data.Member
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupDetailScreen(groupId: Long, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val db = remember { AppDatabase.getDatabase(ctx) }
    val scope = rememberCoroutineScope()
    var gName by remember { mutableStateOf("") }
    var gAmount by remember { mutableStateOf(0) }
    var gMonthly by remember { mutableStateOf(false) }
    var members by remember { mutableStateOf(listOf<Member>()) }
    var addDialog by remember { mutableStateOf(false) }
    var winDialog by remember { mutableStateOf(false) }
    var winName by remember { mutableStateOf("") }
    var winWa by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        launch(Dispatchers.IO) {
            db.groupDao().getGroupById(groupId)?.let {
                gName = it.name; gAmount = it.amount; gMonthly = it.isMonthly
            }
        }
        db.memberDao().getMembersByGroupId(groupId).collect { members = it }
        RewardManager.load(ctx as Activity)
    }

    val allPaid = members.isNotEmpty() && members.all { it.isPaid }

    fun undi() {
        loading = true
        RewardManager.show(ctx as Activity,
            reward = {
                val paid = members.filter { it.isPaid }
                if (paid.isNotEmpty()) {
                    val w = paid[Random.nextInt(paid.size)]
                    winName = w.name; winWa = w.whatsapp; winDialog = true
                }
                loading = false
            },
            dismiss = { loading = false })
    }

    fun wa(no: String, msg: String) {
        val n = no.replace(Regex("[^0-9]"), "").replaceFirst("^0".toRegex(), "+62")
        ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$n?text=${Uri.encode(msg)}")))
    }

    Scaffold(topBar = { TopAppBar(title = { Text(gName) },
        navigationIcon = { TextButton(onClick = onBack) { Text("←") } }) }) { p ->
        Column(Modifier.fillMaxSize().padding(p).padding(16.dp)) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("💰 Rp $gAmount / ${if (gMonthly) "Bulan" else "Minggu"}", style = MaterialTheme.typography.titleMedium)
                    Text("${members.count { it.isPaid }} / ${members.size} lunas")
                }
            }
            Spacer(Modifier.height(16.dp))
            Button(onClick = { addDialog = true }, Modifier.fillMaxWidth()) { Text("➕ Tambah Anggota") }
            Spacer(Modifier.height(16.dp))
            if (members.isEmpty()) Text("Belum ada anggota", Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
            else {
                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(members) { m ->
                        Card(Modifier.fillMaxWidth()) {
                            Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = m.isPaid, onCheckedChange = { c ->
                                    scope.launch(Dispatchers.IO) { db.memberDao().updateMember(m.copy(isPaid = c)) }
                                })
                                Column(Modifier.weight(1f)) { Text(m.name); Text(m.whatsapp, style = MaterialTheme.typography.bodySmall) }
                                Text(if (m.isPaid) "✅" else "⏳")
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Button(onClick = { undi() }, enabled = allPaid && !loading, Modifier.fillMaxWidth().height(56.dp)) {
                    if (loading) CircularProgressIndicator(Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
                    else Text("🎲 Undi Pemenang")
                }
            }
        }

        if (addDialog) AddMemberDialog(
            dismiss = { addDialog = false },
            confirm = { n, w ->
                scope.launch(Dispatchers.IO) { db.memberDao().insertMember(Member(groupId = groupId, name = n, whatsapp = w)) }
                addDialog = false
            })

        if (winDialog) AlertDialog(
            onDismissRequest = { winDialog = false },
            title = { Text("🎉 SELAMAT!") },
            text = { Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Pemenang:"); Spacer(Modifier.height(8.dp))
                Text(winName, style = MaterialTheme.typography.headlineSmall); Text(winWa)
            }},
            confirmButton = { Button(onClick = {
                wa(winWa, "Selamat $winName! Kamu menang arisan Rp $gAmount 🎉")
                winDialog = false
            }) { Text("💬 WA") }},
            dismissButton = { TextButton(onClick = { winDialog = false }) { Text("Tutup") }}
        )
    }
}

@Composable
fun AddMemberDialog(dismiss: () -> Unit, confirm: (String, String) -> Unit) {
    var n by remember { mutableStateOf("") }
    var w by remember { mutableStateOf("") }
    AlertDialog(onDismissRequest = dismiss, title = { Text("Tambah Anggota") },
        text = { Column {
            OutlinedTextField(n, { n = it }, label = { Text("Nama") }, singleLine = true)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(w, { w = it }, label = { Text("WA") }, singleLine = true)
        }},
        confirmButton = { Button(onClick = { confirm(n, w) }, enabled = n.isNotBlank() && w.isNotBlank()) { Text("Tambah") }},
        dismissButton = { TextButton(onClick = dismiss) { Text("Batal") }})
}

