package com.example.arisanku.ui

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import kotlinx.coroutines.withContext
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupDetailScreen(
    groupId: Long,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val db = remember { AppDatabase.getDatabase(context) }
    val scope = rememberCoroutineScope()

    var groupName by remember { mutableStateOf("") }
    var groupAmount by remember { mutableStateOf(0) }
    var groupIsMonthly by remember { mutableStateOf(false) }
    var members by remember { mutableStateOf(listOf<Member>()) }
    var showAddDialog by remember { mutableStateOf(false) }
    var showWinnerDialog by remember { mutableStateOf(false) }
    var winnerName by remember { mutableStateOf("") }
    var winnerWa by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        launch(Dispatchers.IO) {
            val group = db.groupDao().getGroupById(groupId)
            group?.let {
                groupName = it.name
                groupAmount = it.amount
                groupIsMonthly = it.isMonthly
            }
        }
        db.memberDao().getMembersByGroupId(groupId).collect { members = it }
    }

    val allPaid = members.isNotEmpty() && members.all { it.isPaid }
    val paidCount = members.count { it.isPaid }

    fun drawWinner() {
        isLoading = true
        RewardManager.show(
            activity = context as Activity,
            onReward = {
                scope.launch {
                    val paidMembers = members.filter { it.isPaid }
                    if (paidMembers.isNotEmpty()) {
                        val winner = paidMembers[Random.nextInt(paidMembers.size)]
                        winnerName = winner.name
                        winnerWa = winner.whatsapp
                        showWinnerDialog = true
                    }
                    isLoading = false
                }
            },
            onDismiss = { isLoading = false }
        )
    }

    fun openWhatsApp(number: String, message: String) {
        val cleanNumber = number.replace(Regex("[^0-9]"), "").replaceFirst("0", "+62")
        val url = "https://wa.me/$cleanNumber?text=${Uri.encode(message)}"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        context.startActivity(intent)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(groupName) },
                navigationIcon
package com.example.arisanku.ui

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import kotlinx.coroutines.withContext
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupDetailScreen(
    groupId: Long,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val db = remember { AppDatabase.getDatabase(context) }
    val scope = rememberCoroutineScope()

    var groupName by remember { mutableStateOf("") }
    var groupAmount by remember { mutableStateOf(0) }
    var groupIsMonthly by remember { mutableStateOf(false) }
    var members by remember { mutableStateOf(listOf<Member>()) }
    var showAddDialog by remember { mutableStateOf(false) }
    var showWinnerDialog by remember { mutableStateOf(false) }
    var winnerName by remember { mutableStateOf("") }
    var winnerWa by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        launch(Dispatchers.IO) {
            val group = db.groupDao().getGroupById(groupId)
            group?.let {
                groupName = it.name
                groupAmount = it.amount
                groupIsMonthly = it.isMonthly
            }
        }
        db.memberDao().getMembersByGroupId(groupId).collect { members = it }
    }

    val allPaid = members.isNotEmpty() && members.all { it.isPaid }
    val paidCount = members.count { it.isPaid }

    fun drawWinner() {
        isLoading = true
        RewardManager.show(
            activity = context as Activity,
            onReward = {
                scope.launch {
                    val paidMembers = members.filter { it.isPaid }
                    if (paidMembers.isNotEmpty()) {
                        val winner = paidMembers[Random.nextInt(paidMembers.size)]
                        winnerName = winner.name
                        winnerWa = winner.whatsapp
                        showWinnerDialog = true
                    }
                    isLoading = false
                }
            },
            onDismiss = { isLoading = false }
        )
    }

    fun openWhatsApp(number: String, message: String) {
        val cleanNumber = number.replace(Regex("[^0-9]"), "").replaceFirst("0", "+62")
        val url = "https://wa.me/$cleanNumber?text=${Uri.encode(message)}"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        context.startActivity(intent)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(groupName) },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text("← Kembali") }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("💰 Rp $groupAmount / ${if (groupIsMonthly) "Bulan" else "Minggu"}",
                        style = MaterialTheme.typography.titleMedium)
                    Text("Anggota: $paidCount / ${members.size} sudah bayar",
                        style = MaterialTheme.typography.bodySmall)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { showAddDialog = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("➕ Tambah Anggota")
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (members.isEmpty()) {
                Text("Belum ada anggota. Tambahkan anggota pertama!",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center)
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(members) { member ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = member.isPaid,
                                    onCheckedChange = { checked ->
                                        scope.launch(Dispatchers.IO) {
                                            db.memberDao().updateMember(member.copy(isPaid = checked))
                                        }
                                    }
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(member.name, style = MaterialTheme.typography.titleSmall)
                                    Text(member.whatsapp, style = MaterialTheme.typography.bodySmall)
                                }
                                Text(
                                    if (member.isPaid) "✅" else "⏳",
                                    style = MaterialTheme.typography.titleLarge
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { drawWinner() },
                    enabled = allPaid && !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text("🎲 Undi Pemenang", style = MaterialTheme.typography.titleMedium)
                    }
                }

                if (!allPaid && members.isNotEmpty()) {
                    Text(
                        "Semua anggota harus lunas dulu untuk mengundi pemenang",
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    )
                }
            }
        }

        if (showAddDialog) {
            AddMemberDialog(
                onDismiss = { showAddDialog = false },
                onConfirm = { name, wa ->
                    scope.launch(Dispatchers.IO) {
                        db.memberDao().insertMember(
                            Member(groupId = groupId, name = name, whatsapp = wa)
                        )
                    }
                    showAddDialog = false
                }
            )
        }

        if (showWinnerDialog) {
            AlertDialog(
                onDismissRequest = { showWinnerDialog = false },
                title = { Text("🎉 SELAMAT!") },
                text = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Pemenang Arisan adalah:", style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(winnerName, style = MaterialTheme.typography.headlineSmall)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(winnerWa, style = MaterialTheme.typography.bodySmall)
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        openWhatsApp(winnerWa, "Selamat $winnerName! Kamu memenangkan arisan sebesar Rp $groupAmount 🎉")
                        showWinnerDialog = false
                    }) {
                        Text("💬 Hubungi via WA")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showWinnerDialog = false }) {
                        Text("Tutup")
                    }
                }
            )
        }
    }
}

@Composable
fun AddMemberDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var wa by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tambah Anggota") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Anggota") },
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = wa,
                    onValueChange = { wa = it },
                    label = { Text("Nomor WhatsApp") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name, wa) },
                enabled = name.isNotBlank() && wa.isNotBlank()
            ) {
                Text("Tambah")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}
