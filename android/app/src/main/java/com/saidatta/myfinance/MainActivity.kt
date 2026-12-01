package com.saidatta.myfinance

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MyFinanceApp() }
    }
}

@Composable
private fun MyFinanceApp() {
    MaterialTheme {
        Scaffold { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text("MyFinance", style = MaterialTheme.typography.headlineMedium)
                    Text("Your finances, privately on your device", style = MaterialTheme.typography.bodyMedium)
                }
                item {
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(18.dp)) {
                            Text("Net worth", style = MaterialTheme.typography.titleMedium)
                            Text("₹0.00", style = MaterialTheme.typography.headlineLarge)
                            Text("Add accounts, transactions, debts and investments to get started.", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                item { Text("Quick actions", style = MaterialTheme.typography.titleLarge) }
                item { Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = {}, modifier = Modifier.weight(1f)) { Text("+ Expense") }
                    OutlinedButton(onClick = {}, modifier = Modifier.weight(1f)) { Text("+ Income") }
                } }
                item { Text("Coming next", style = MaterialTheme.typography.titleLarge) }
                item { Text("Transactions · Accounts · Debts · Investments · Budgets · Reports") }
                item { Text("Privacy-first: no bank connection, no cloud sync, and no financial data leaves this device in this starter build.", style = MaterialTheme.typography.bodySmall) }
            }
        }
    }
}
