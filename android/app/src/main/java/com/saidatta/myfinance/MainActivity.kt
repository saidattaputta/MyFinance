package com.saidatta.myfinance

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

private fun money(paise: Long) = NumberFormat.getCurrencyInstance(Locale("en", "IN")).format(paise / 100.0)
private fun parsePaise(value: String): Long? = try { value.trim().replace(",", "").toBigDecimal().movePointRight(2).longValueExact() } catch (_: Exception) { null }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val authenticators = BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL
        if (BiometricManager.from(this).canAuthenticate(authenticators) == BiometricManager.BIOMETRIC_SUCCESS) authenticate()
        else showApp()
    }

    private fun authenticate() {
        val authenticators = BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL
        val prompt = BiometricPrompt(this, ContextCompat.getMainExecutor(this), object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) { showApp() }
            override fun onAuthenticationError(code: Int, message: CharSequence) {
                showLockScreen(message.toString())
            }
        })
        prompt.authenticate(BiometricPrompt.PromptInfo.Builder().setTitle("Unlock MyFinance")
            .setSubtitle("Authenticate to view your financial information")
            .setAllowedAuthenticators(authenticators).build())
    }

    private fun showLockScreen(message: String) {
        setContent {
            MaterialTheme {
                Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
                    Text("MyFinance is locked", style = MaterialTheme.typography.headlineMedium)
                    Spacer(Modifier.height(12.dp))
                    Text(message)
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = { authenticate() }) { Text("Try again") }
                }
            }
        }
    }

    private fun showApp() { setContent { FinanceHome(FinanceDatabase.get(applicationContext).dao()) } }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FinanceHome(dao: FinanceDao) {
    val transactions by dao.transactions().collectAsStateWithLifecycle(emptyList())
    val accounts by dao.accounts().collectAsStateWithLifecycle(emptyList())
    val debts by dao.debts().collectAsStateWithLifecycle(emptyList())
    val investments by dao.investments().collectAsStateWithLifecycle(emptyList())
    val budgets by dao.budgets().collectAsStateWithLifecycle(emptyList())
    val scope = rememberCoroutineScope()
    var tab by remember { mutableStateOf("Overview") }
    var dialog by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var second by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Food") }
    var account by remember { mutableStateOf("Cash") }
    var note by remember { mutableStateOf("") }
    var kind by remember { mutableStateOf("expense") }
    var search by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("All") }
    val income = transactions.filter { it.kind == "income" }.sumOf { it.amountPaise }
    val expense = transactions.filter { it.kind == "expense" }.sumOf { it.amountPaise }
    val invested = investments.sumOf { it.currentPaise }
    val outstanding = debts.filter { it.kind == "I owe" }.sumOf { it.remainingPaise }
    val receivables = debts.filter { it.kind == "Owed to me" }.sumOf { it.remainingPaise }
    val netWorth = accounts.sumOf { it.balancePaise } + invested + receivables - outstanding
    val month = java.time.YearMonth.now().toString()
    val monthExpense = transactions.filter { it.kind == "expense" && java.time.Instant.ofEpochMilli(it.occurredAt).atZone(java.time.ZoneId.systemDefault()).toLocalDate().toString().startsWith(month) }.sumOf { it.amountPaise }

    fun open(type: String) {
        dialog = type; name = ""; amount = ""; second = ""; note = ""; category = "Food"; account = "Cash"; kind = "expense"
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("MyFinance") }, actions = { TextButton(onClick = { tab = "Settings" }) { Text("Settings") } }) },
        bottomBar = { NavigationBar {
            listOf("Overview", "Transactions", "Accounts", "Debts", "Investments", "Budgets").forEach { label ->
                NavigationBarItem(selected = tab == label, onClick = { tab = label },
                    icon = { Text(when (label) { "Overview" -> "⌂"; "Transactions" -> "↕"; "Accounts" -> "▣"; "Debts" -> "₹"; "Investments" -> "↗"; else -> "◷" }) },
                    label = { Text(label, maxLines = 1) })
            }
        } }
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding).padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(vertical = 12.dp)) {
            when (tab) {
                "Overview" -> {
                    item { Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(18.dp)) {
                        Text("Estimated net worth", style = MaterialTheme.typography.titleMedium)
                        Text(money(netWorth), style = MaterialTheme.typography.headlineLarge)
                        Text("Accounts + investments + receivables − debts you owe", style = MaterialTheme.typography.bodySmall)
                    } } }
                    item { Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SummaryCard("Total income", money(income), Modifier.weight(1f))
                        SummaryCard("Total expenses", money(expense), Modifier.weight(1f))
                    } }
                    item { Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SummaryCard("This month", money(monthExpense), Modifier.weight(1f))
                        SummaryCard("Investments", money(invested), Modifier.weight(1f))
                    } }
                    item { Text("Quick add", style = MaterialTheme.typography.titleLarge) }
                    item { Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { open("transaction"); kind = "expense" }, modifier = Modifier.weight(1f)) { Text("+ Expense") }
                        Button(onClick = { open("transaction"); kind = "income" }, modifier = Modifier.weight(1f)) { Text("+ Income") }
                    } }
                    item { Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { open("debt") }, modifier = Modifier.weight(1f)) { Text("+ Debt") }
                        OutlinedButton(onClick = { open("investment") }, modifier = Modifier.weight(1f)) { Text("+ Investment") }
                    } }
                    item { Text("Recent transactions", style = MaterialTheme.typography.titleLarge) }
                    items(transactions.take(6), key = { it.id }) { row -> TransactionRow(row) { scope.launch { dao.deleteTransaction(row) } } }
                }
                "Transactions" -> {
                    item { OutlinedTextField(search, { search = it }, label = { Text("Search transactions") }, modifier = Modifier.fillMaxWidth()) }
                    item { Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf("All", "income", "expense", "transfer").forEach { value ->
                            FilterChip(selected = filter == value, onClick = { filter = value }, label = { Text(value.replaceFirstChar { it.uppercase() }) })
                        }
                    } }
                    item { Button(onClick = { open("transaction") }, modifier = Modifier.fillMaxWidth()) { Text("Add transaction") } }
                    val rows = transactions.filter { (filter == "All" || it.kind == filter) && (search.isBlank() || listOf(it.category, it.account, it.note).any { v -> v.contains(search, true) }) }
                    items(rows, key = { it.id }) { row -> TransactionRow(row) { scope.launch { dao.deleteTransaction(row) } } }
                    if (rows.isEmpty()) item { EmptyState("No matching transactions. Add your first income or expense.") }
                }
                "Accounts" -> {
                    item { Button(onClick = { open("account") }, modifier = Modifier.fillMaxWidth()) { Text("Add account") } }
                    items(accounts, key = { it.id }) { a -> Card(Modifier.fillMaxWidth()) { Row(Modifier.padding(12.dp)) {
                        Column(Modifier.weight(1f)) { Text(a.name, style = MaterialTheme.typography.titleMedium); Text(a.kind) }
                        Text(money(a.balancePaise)); TextButton(onClick = { scope.launch { dao.deleteAccount(a) } }) { Text("Delete") }
                    } } }
                    if (accounts.isEmpty()) item { EmptyState("Track cash, bank, savings and wallet balances. Balances are entered manually.") }
                }
                "Debts" -> {
                    item { Button(onClick = { open("debt") }, modifier = Modifier.fillMaxWidth()) { Text("Add debt / receivable") } }
                    item { Text("Outstanding you owe: " + money(outstanding), style = MaterialTheme.typography.titleLarge) }
                    items(debts, key = { it.id }) { d -> Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp)) {
                        Text(d.title, style = MaterialTheme.typography.titleMedium)
                        Text(d.kind + " · Remaining " + money(d.remainingPaise))
                        Text("Original " + money(d.originalPaise) + " · Due " + d.dueDate.ifBlank { "Not set" })
                        if (d.note.isNotBlank()) Text(d.note)
                        TextButton(onClick = { scope.launch { dao.deleteDebt(d) } }) { Text("Delete") }
                    } } }
                    if (debts.isEmpty()) item { EmptyState("Track loans you owe and money owed to you.") }
                }
                "Investments" -> {
                    item { Button(onClick = { open("investment") }, modifier = Modifier.fillMaxWidth()) { Text("Add investment") } }
                    item { Text("Current value " + money(invested), style = MaterialTheme.typography.titleLarge) }
                    items(investments, key = { it.id }) { inv -> Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp)) {
                        Text(inv.name, style = MaterialTheme.typography.titleMedium)
                        Text(inv.assetType + " · Invested " + money(inv.investedPaise))
                        Text("Value " + money(inv.currentPaise) + " · Gain/loss " + money(inv.currentPaise - inv.investedPaise))
                        if (inv.units.isNotBlank()) Text("Units: " + inv.units)
                        TextButton(onClick = { scope.launch { dao.deleteInvestment(inv) } }) { Text("Delete") }
                    } } }
                    if (investments.isEmpty()) item { EmptyState("Manually track stocks, mutual funds, gold, deposits and other assets. No live prices or broker connection.") }
                }
                "Budgets" -> {
                    item { Button(onClick = { open("budget") }, modifier = Modifier.fillMaxWidth()) { Text("Set monthly budget") } }
                    items(budgets, key = { it.id }) { b ->
                        val spent = transactions.filter { it.kind == "expense" && it.category.equals(b.category, true) && java.time.Instant.ofEpochMilli(it.occurredAt).atZone(java.time.ZoneId.systemDefault()).toLocalDate().toString().startsWith(b.month) }.sumOf { it.amountPaise }
                        Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp)) {
                            Text(b.category, style = MaterialTheme.typography.titleMedium)
                            Text(b.month + " · " + money(spent) + " of " + money(b.limitPaise))
                            LinearProgressIndicator(progress = { if (b.limitPaise <= 0) 0f else (spent.toFloat() / b.limitPaise).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())
                            TextButton(onClick = { scope.launch { dao.deleteBudget(b) } }) { Text("Delete") }
                        } }
                    }
                    if (budgets.isEmpty()) item { EmptyState("Create monthly category budgets and track spending progress.") }
                }
                "Settings" -> {
                    item { Text("Privacy & security", style = MaterialTheme.typography.titleLarge) }
                    item { Text("Financial records use a SQLCipher encrypted local database. Its random key is wrapped with Android Keystore. Biometric or device credential authentication is requested on supported devices.") }
                    item { Text("No cloud sync, bank login, UPI PIN, CVV or OTP is collected. No analytics SDK is included.") }
                    item { Text("Backup / restore", style = MaterialTheme.typography.titleMedium) }
                    item { Text("Encrypted export and restore are not included yet. Keep this limitation in mind before uninstalling or changing phones.") }
                    item { Text("Currency: INR · Offline-first · Manual investment valuations") }
                }
            }
        }
    }

    if (dialog.isNotBlank()) {
        val title = when (dialog) { "transaction" -> "Add transaction"; "account" -> "Add account"; "debt" -> "Add debt / receivable"; "investment" -> "Add investment"; else -> "Set monthly budget" }
        AlertDialog(onDismissRequest = { dialog = "" }, title = { Text(title) }, text = {
            Column(Modifier.heightIn(max = 500.dp).verticalScroll(androidx.compose.foundation.rememberScrollState()), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                when (dialog) {
                    "transaction" -> {
                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            listOf("expense", "income", "transfer").forEach { v -> FilterChip(selected = kind == v, onClick = { kind = v }, label = { Text(v) }) }
                        }
                        OutlinedTextField(amount, { amount = it }, label = { Text("Amount (₹)") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(category, { category = it }, label = { Text("Category") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(account, { account = it }, label = { Text("Account") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(note, { note = it }, label = { Text("Note (optional)") }, modifier = Modifier.fillMaxWidth())
                    }
                    "account" -> {
                        OutlinedTextField(name, { name = it }, label = { Text("Account name") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(category, { category = it }, label = { Text("Type (Cash / Bank / Wallet)") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(amount, { amount = it }, label = { Text("Current balance (₹)") }, modifier = Modifier.fillMaxWidth())
                    }
                    "debt" -> {
                        OutlinedTextField(name, { name = it }, label = { Text("Loan / person / description") }, modifier = Modifier.fillMaxWidth())
                        Row { listOf("I owe", "Owed to me").forEach { v -> FilterChip(selected = category == v, onClick = { category = v }, label = { Text(v) }) } }
                        OutlinedTextField(amount, { amount = it }, label = { Text("Original amount (₹)") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(second, { second = it }, label = { Text("Remaining amount (₹)") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(account, { account = it }, label = { Text("Due date (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(note, { note = it }, label = { Text("Notes") }, modifier = Modifier.fillMaxWidth())
                    }
                    "investment" -> {
                        OutlinedTextField(name, { name = it }, label = { Text("Investment name") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(category, { category = it }, label = { Text("Asset type (Stock / MF / Gold / FD)") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(amount, { amount = it }, label = { Text("Amount invested (₹)") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(second, { second = it }, label = { Text("Current value (₹)") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(account, { account = it }, label = { Text("Units (optional)") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(note, { note = it }, label = { Text("Notes") }, modifier = Modifier.fillMaxWidth())
                    }
                    else -> {
                        OutlinedTextField(category, { category = it }, label = { Text("Category") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(amount, { amount = it }, label = { Text("Monthly limit (₹)") }, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }, confirmButton = {
            Button(onClick = {
                val a = parsePaise(amount)
                when (dialog) {
                    "transaction" -> if (a != null && a > 0 && category.isNotBlank() && account.isNotBlank()) scope.launch {
                        dao.addTransaction(FinanceTransaction(kind = kind, amountPaise = a, category = category.trim(), account = account.trim(), note = note.trim())); dialog = ""
                    }
                    "account" -> if (name.isNotBlank() && a != null) scope.launch {
                        dao.addAccount(FinanceAccount(name = name.trim(), kind = category.trim(), balancePaise = a)); dialog = ""
                    }
                    "debt" -> { val b = parsePaise(second); if (name.isNotBlank() && a != null && b != null && b >= 0) scope.launch {
                        dao.addDebt(FinanceDebt(title = name.trim(), kind = category, originalPaise = a, remainingPaise = b, dueDate = account, note = note)); dialog = ""
                    } }
                    "investment" -> { val b = parsePaise(second); if (name.isNotBlank() && a != null && b != null) scope.launch {
                        dao.addInvestment(FinanceInvestment(name = name.trim(), assetType = category, investedPaise = a, currentPaise = b, units = account, note = note)); dialog = ""
                    } }
                    "budget" -> if (category.isNotBlank() && a != null && a > 0) scope.launch {
                        dao.addBudget(FinanceBudget(category = category.trim(), month = month, limitPaise = a)); dialog = ""
                    }
                }
            }) { Text("Save") }
        }, dismissButton = { TextButton(onClick = { dialog = "" }) { Text("Cancel") } })
    }
}

@Composable
private fun SummaryCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier) { Column(Modifier.padding(12.dp)) { Text(title, style = MaterialTheme.typography.labelMedium); Text(value, style = MaterialTheme.typography.titleMedium) } }
}

@Composable
private fun TransactionRow(item: FinanceTransaction, onDelete: () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(10.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Column(Modifier.weight(1f)) {
                Text(item.category, style = MaterialTheme.typography.titleMedium)
                Text(item.kind.replaceFirstChar { it.uppercase() } + " · " + item.account + " · " + java.text.SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(java.util.Date(item.occurredAt)), style = MaterialTheme.typography.bodySmall)
                if (item.note.isNotBlank()) Text(item.note, style = MaterialTheme.typography.bodySmall)
            }
            Text((if (item.kind == "expense") "−" else if (item.kind == "income") "+" else "") + money(item.amountPaise))
            TextButton(onClick = onDelete) { Text("Delete") }
        }
    }
}

@Composable
private fun EmptyState(message: String) {
    Card(Modifier.fillMaxWidth()) { Text(message, Modifier.padding(16.dp), style = MaterialTheme.typography.bodyMedium) }
}
