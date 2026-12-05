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
fun CreateGroupScreen(
    onBack: () -> Unit,
    onGroupCreated: (Long) -> Unit
) {
    val context = LocalContext.current
    val db = remember { AppDatabase.getDatabase(context) }
    val scope = rememberCoroutineScope()

    var groupName by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var isMonthly by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Buat Grup Baru") },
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = groupName,
                onValueChange = { groupName = it },
                label = { Text("Nama Grup Arisan") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it.filter { c -> c.isDigit() } },
                label = { Text("Nominal Iuran (Rp)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text("Periode Iuran", style = MaterialTheme.typography.titleSmall)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                RadioButton(
                    selected = !isMonthly,
                    onClick = { isMonthly = false }
                )
                Text("Mingguan")

                Spacer(modifier = Modifier.width(16.dp))

                RadioButton(
                    selected = isMonthly,
                    onClick = { isMonthly = true }
                )
                Text("Bulanan")
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    val amount = amountText.toIntOrNull() ?: 0
                    if (groupName.isNotBlank() && amount > 0) {
                        scope.launch(Dispatchers.IO) {
                            val newId = db.groupDao().insertGroup(
                                Group(name = groupName, amount = amount, isMonthly = isMonthly)
                            )
                            kotlinx.coroutines.withContext(Dispatchers.Main) {
                                onGroupCreated(newId)
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = groupName.isNotBlank() && amountText.isNotEmpty()
            ) {
                Text("✅ Buat Grup", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

