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
