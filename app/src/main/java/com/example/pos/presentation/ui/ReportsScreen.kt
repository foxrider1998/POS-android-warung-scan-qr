package com.example.pos.presentation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import com.example.pos.presentation.viewmodel.GroupedDebt
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.pos.domain.model.Transaction
import com.example.pos.presentation.viewmodel.ReportViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    viewModel: ReportViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit
) {
    val state by viewModel.reportState.collectAsState()
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy HH:mm", Locale.getDefault()) }
    var showDatePicker by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Laporan, 1: Kasbon
    var selectedGroupedDebt by remember { mutableStateOf<GroupedDebt?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Laporan Keuangan", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF5F5F5))
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Riwayat Transaksi") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { 
                    BadgedBox(badge = { if (state.activeDebts.isNotEmpty()) Badge { Text("${state.activeDebts.size}") } }) {
                        Text("Daftar Kasbon")
                    }
                })
            }

            if (selectedTab == 0) {
                // Main Report Tab
                Column(modifier = Modifier.padding(16.dp)) {
                    // Filter Chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(selected = false, onClick = { viewModel.filterByToday() }, label = { Text("Hari Ini") })
                        FilterChip(selected = false, onClick = { viewModel.filterByLastWeek() }, label = { Text("7 Hari") })
                        FilterChip(selected = false, onClick = { viewModel.filterByMonth() }, label = { Text("Bulan Ini") })
                        IconButton(onClick = { showDatePicker = true }) {
                            Icon(Icons.Default.DateRange, contentDescription = "Custom Range")
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Total Pendapatan Terbayar", style = MaterialTheme.typography.labelMedium)
                            Text("Rp ${state.totalRevenue}", fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                            Text("${state.transactionCount} Transaksi Berhasil", style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(state.transactions.sortedByDescending { it.timestamp }) { transaction ->
                            TransactionItemCard(transaction, dateFormat)
                        }
                    }
                }
            } else {
                // Active Debts Tab (Grouped by Customer)
                Column(modifier = Modifier.padding(16.dp)) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFBE9E7))
                    ) {
                        Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text("Total Piutang (Belum Bayar)", style = MaterialTheme.typography.labelMedium, color = Color(0xFFC62828))
                                Text("Rp ${state.totalActiveDebt}", fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.headlineSmall, color = Color(0xFFC62828))
                                Text("${state.groupedDebts.size} Pelanggan Berhutang", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (state.groupedDebts.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Tidak ada kasbon aktif", color = Color.Gray)
                        }
                    } else {
                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            items(state.groupedDebts) { groupedDebt ->
                                GroupedDebtCard(groupedDebt, onSettle = { selectedGroupedDebt = it })
                            }
                        }
                    }
                }
            }
        }
    }

    if (selectedGroupedDebt != null) {
        SettleDebtDialog(
            groupedDebt = selectedGroupedDebt!!,
            onDismiss = { selectedGroupedDebt = null },
            onConfirm = { amountPaid, change ->
                viewModel.settleAllDebtsForCustomer(selectedGroupedDebt!!, amountPaid, change)
                selectedGroupedDebt = null
            }
        )
    }

    if (showDatePicker) {
        val datePickerState = rememberDateRangePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    val start = datePickerState.selectedStartDateMillis
                    val end = datePickerState.selectedEndDateMillis
                    if (start != null && end != null) viewModel.setRange(start, end)
                    showDatePicker = false
                }) { Text("Pilih") }
            }
        ) {
            DateRangePicker(state = datePickerState, modifier = Modifier.height(400.dp))
        }
    }
}

@Composable
fun TransactionItemCard(transaction: Transaction, dateFormat: SimpleDateFormat) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(dateFormat.format(Date(transaction.timestamp)), style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                if (transaction.isSettled) {
                    Surface(color = Color(0xFFE8F5E9), shape = RoundedCornerShape(4.dp)) {
                        Text(" PELUNASAN ", style = MaterialTheme.typography.labelSmall, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                    }
                }
            }
            Text("Total: Rp ${transaction.totalAmount}", fontWeight = FontWeight.Bold, color = Color.Black)
            if (transaction.customerName != null) Text("Pelanggan: ${transaction.customerName}", style = MaterialTheme.typography.bodySmall)
            transaction.note?.let { if (it.isNotBlank()) Text("Catatan: $it", style = MaterialTheme.typography.bodySmall, color = Color.Gray) }
            Divider(modifier = Modifier.padding(vertical = 8.dp))
            transaction.items.forEach { item ->
                Text("• ${item.productName} x${item.quantity}", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
fun GroupedDebtCard(groupedDebt: GroupedDebt, onSettle: (GroupedDebt) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFFCCBC)),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(groupedDebt.customerName, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = Color.Black)
                Text("${groupedDebt.transactions.size} Transaksi Belum Lunas", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                Text("Total Hutang: Rp ${groupedDebt.totalAmount}", fontWeight = FontWeight.Bold, color = Color(0xFFC62828), fontSize = 16.sp)
            }
            Button(
                onClick = { onSettle(groupedDebt) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("BAYAR", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettleDebtDialog(
    groupedDebt: GroupedDebt,
    onDismiss: () -> Unit,
    onConfirm: (Double, Double) -> Unit
) {
    var amountPaidText by remember { mutableStateOf("") }
    val totalAmount = groupedDebt.totalAmount
    val denominations = listOf(2000.0, 5000.0, 10000.0, 20000.0, 50000.0, 100000.0)
    val amountPaid = amountPaidText.toDoubleOrNull() ?: 0.0
    val change = if (amountPaid >= totalAmount) amountPaid - totalAmount else 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Pelunasan Kasbon", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text("Pelanggan: ${groupedDebt.customerName}", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Total Hutang", style = MaterialTheme.typography.labelMedium)
                Text("Rp $totalAmount", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = Color(0xFFC62828))
                
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = amountPaidText,
                    onValueChange = { if (it.all { char -> char.isDigit() }) amountPaidText = it },
                    label = { Text("Jumlah Bayar (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = TextStyle(fontWeight = FontWeight.Bold, fontSize = 20.sp)
                )

                Spacer(modifier = Modifier.height(12.dp))
                Text("Uang Cepat", style = MaterialTheme.typography.labelSmall)
                FlowRow(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SuggestionChip(onClick = { amountPaidText = totalAmount.toInt().toString() }, label = { Text("Uang Pas") })
                    denominations.forEach { denom ->
                        SuggestionChip(onClick = { 
                            val current = amountPaidText.toDoubleOrNull() ?: 0.0
                            amountPaidText = (current + denom).toInt().toString() 
                        }, label = { Text("${denom.toInt()/1000}rb") })
                    }
                }

                if (amountPaid > 0) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = if (amountPaid >= totalAmount) Color(0xFFE8F5E9) else Color(0xFFFBE9E7))) {
                        Row(modifier = Modifier.padding(12.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Kembalian:")
                            Text("Rp $change", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge, color = if (amountPaid >= totalAmount) Color(0xFF2E7D32) else Color(0xFFC62828))
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(amountPaid, change) },
                enabled = amountPaid >= totalAmount,
                modifier = Modifier.fillMaxWidth()
            ) { Text("LUNASKAN SEKARANG", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) { Text("Batal") }
        }
    )
}
