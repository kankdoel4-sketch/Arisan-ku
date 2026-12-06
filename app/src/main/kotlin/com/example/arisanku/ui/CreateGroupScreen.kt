package com.example.arisanku.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.arisanku.data.AppDatabase
import com.example.arisanku.data.Group
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateGroupScreen(onBack: () -> Unit, onCreated: (Long) -> Unit) {
    val ctx = LocalContext.current
    val db = remember { AppDatabase.getDatabase(ctx) }
    val scope = rememberCoroutineScope()
    var name by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var monthly by remember { mutableStateOf(false) }

    Scaffold(topBar = { TopAppBar(title = { Text("Buat Grup") },
        navigationIcon = { TextButton(onClick = onBack) { Text("←") } }) }) { p ->
        Column(Modifier.fillMaxSize().padding(p).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            OutlinedTextField(name, { name = it }, Modifier.fillMaxWidth(), { Text("Nama Grup") }, singleLine = true)
            OutlinedTextField(amount, { amount = it.filter(Char::isDigit) }, Modifier.fillMaxWidth(), { Text("Nominal Rp") }, singleLine = true)
            Row {
                RadioButton(!monthly, { monthly = false }); Text("Mingguan")
                Spacer(Modifier.width(16.dp))
                RadioButton(monthly, { monthly = true }); Text("Bulanan")
            }
            Spacer(Modifier.weight(1f))
            Button(onClick = {
                val a = amount.toIntOrNull() ?: 0
                if (name.isNotBlank() && a > 0) scope.launch(Dispatchers.IO) {
                    val id = db.groupDao().insertGroup(Group(name = name, amount = a, isMonthly = monthly))
                    onCreated(id)
                }
            }, Modifier.fillMaxWidth().height(56.dp), enabled = name.isNotBlank() && amount.isNotEmpty()) {
                Text("✅ Buat Grup")
            }
        }
    }
}

