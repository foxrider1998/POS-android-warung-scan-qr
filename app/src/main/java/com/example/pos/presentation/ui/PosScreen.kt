package com.example.pos.presentation.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.filled.LocalMall
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.pos.presentation.viewmodel.PosState
import com.example.pos.presentation.viewmodel.PosViewModel
import com.example.pos.presentation.viewmodel.CartItem
import com.example.pos.domain.model.Product
import com.example.pos.domain.model.Category
import androidx.compose.foundation.lazy.items as lazyItems
import androidx.compose.foundation.lazy.grid.items as gridItems

private val HighContrastText = Color(0xFF1A1C1E)
private val HighContrastSecondaryText = Color(0xFF44474E)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PosScreen(
    viewModel: PosViewModel = hiltViewModel(),
    onNavigateToProducts: () -> Unit,
    onNavigateToReports: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    var showScanner by remember { mutableStateOf(false) }
    var showCheckoutDialog by remember { mutableStateOf(false) }
    var showProductList by remember { mutableStateOf(false) }

    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            hasCameraPermission = granted
            if (granted) showScanner = true
        }
    )

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { 
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Warung Digital", fontWeight = FontWeight.Bold)
                        Text("Kasir Pintar", style = MaterialTheme.typography.labelSmall)
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToReports) {
                        Icon(Icons.Default.ShoppingCart, contentDescription = "Laporan")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        bottomBar = {
            Surface(tonalElevation = 8.dp, shadowElevation = 8.dp, color = Color.White) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Total Tagihan", style = MaterialTheme.typography.labelMedium, color = HighContrastSecondaryText)
                        Text(
                            "Rp ${state.totalAmount}", 
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Button(
                        onClick = { showCheckoutDialog = true },
                        enabled = state.cartItems.isNotEmpty(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(56.dp).width(150.dp)
                    ) {
                        Text("BAYAR", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                }
            }
        }
    ) { padding ->
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize().padding(padding).background(Color(0xFFF1F4F9))
        ) {
            val isLandscape = maxWidth > maxHeight

            if (isLandscape) {
                Row(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.weight(0.5f).fillMaxHeight()) {
                        BarcodeScannerView(onBarcodeDetected = { viewModel.addProductToCart(it) })
                        Surface(
                            modifier = Modifier.align(Alignment.Center).size(200.dp).clip(RoundedCornerShape(20.dp)),
                            color = Color.Transparent,
                            border = androidx.compose.foundation.BorderStroke(2.dp, Color.White.copy(alpha = 0.5f))
                        ) {}
                    }

                    Column(modifier = Modifier.weight(0.5f).fillMaxHeight().background(Color.White)) {
                        SearchBarSection(
                            hasCameraPermission = true,
                            showScanner = true,
                            onToggleScanner = { },
                            onLaunchPermission = { },
                            onAddProduct = { viewModel.addProductToCart(it) },
                            onShowProductList = { showProductList = true },
                            searchQuery = state.searchQuery,
                            debouncedSearchQuery = state.debouncedSearchQuery,
                            onSearchQueryChange = { viewModel.onSearchQueryChange(it) },
                            allProducts = state.allProducts
                        )
                        OutlinedTextField(
                            value = state.note,
                            onValueChange = { viewModel.updateNote(it) },
                            label = { Text("Catatan Pembeli (Opsional)") },
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(8.dp)
                        )
                        Divider(modifier = Modifier.padding(horizontal = 12.dp))
                        CartSection(
                            state = state, 
                            onNavigateToProducts = onNavigateToProducts,
                            onIncrease = { viewModel.addProductToCart(it) },
                            onDecrease = { viewModel.removeProductFromCart(it) },
                            onDelete = { viewModel.clearItemCompletely(it) }
                        )
                    }
                }
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    if (state.lowStockProducts.isNotEmpty()) {
                        Surface(modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.errorContainer) {
                            Text(
                                "⚠️ Ada ${state.lowStockProducts.size} produk stok menipis!",
                                modifier = Modifier.padding(8.dp).clickable { onNavigateToProducts() },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    if (showScanner) {
                        Card(modifier = Modifier.fillMaxWidth().height(220.dp).padding(8.dp), elevation = CardDefaults.cardElevation(4.dp)) {
                            Box {
                                BarcodeScannerView(onBarcodeDetected = { viewModel.addProductToCart(it) })
                                IconButton(
                                    onClick = { showScanner = false },
                                    modifier = Modifier.align(Alignment.TopEnd).padding(8.dp).background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                                ) { Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White) }
                            }
                        }
                    }

                    SearchBarSection(
                        hasCameraPermission = hasCameraPermission,
                        showScanner = showScanner,
                        onToggleScanner = { showScanner = !it },
                        onLaunchPermission = { launcher.launch(Manifest.permission.CAMERA) },
                        onAddProduct = { viewModel.addProductToCart(it) },
                        onShowProductList = { showProductList = true },
                        searchQuery = state.searchQuery,
                        debouncedSearchQuery = state.debouncedSearchQuery,
                        onSearchQueryChange = { viewModel.onSearchQueryChange(it) },
                        allProducts = state.allProducts
                    )

                    OutlinedTextField(
                        value = state.note,
                        onValueChange = { viewModel.updateNote(it) },
                        label = { Text("Catatan Pembeli (Opsional)") },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(8.dp)
                    )

                    CartSection(
                        state = state, 
                        onNavigateToProducts = onNavigateToProducts,
                        onIncrease = { viewModel.addProductToCart(it) },
                        onDecrease = { viewModel.removeProductFromCart(it) },
                        onDelete = { viewModel.clearItemCompletely(it) }
                    )
                }
            }
        }
    }

    if (showProductList) {
        ProductSelectionDialog(
            state = state,
            onDismiss = { showProductList = false },
            onProductSelected = { 
                viewModel.addProductToCart(it)
                showProductList = false
            },
            onCategorySelected = { viewModel.selectCategory(it) }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductSelectionDialog(
    state: com.example.pos.presentation.viewmodel.PosState,
    onDismiss: () -> Unit,
    onProductSelected: (Product) -> Unit,
    onCategorySelected: (Int?) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        modifier = Modifier.fillMaxSize()
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Text("Pilih Produk", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
            
            // Categories Row
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    FilterChip(
                        selected = state.selectedCategoryId == null,
                        onClick = { onCategorySelected(null) },
                        label = { Text("Semua") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
                lazyItems(state.categories) { category ->
                    FilterChip(
                        selected = state.selectedCategoryId == category.id,
                        onClick = { onCategorySelected(category.id) },
                        label = { Text(category.name) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            val filteredProducts = if (state.selectedCategoryId == null) {
                state.allProducts
            } else {
                state.allProducts.filter { it.categoryId == state.selectedCategoryId }
            }
            
            if (filteredProducts.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Produk tidak ditemukan", color = HighContrastSecondaryText)
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    gridItems(filteredProducts) { product ->
                        Card(
                            onClick = { onProductSelected(product) },
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE0E0E0)),
                            elevation = CardDefaults.cardElevation(2.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(product.name, fontWeight = FontWeight.Bold, maxLines = 2)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Rp ${product.price}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.ExtraBold)
                                Text("Stok: ${product.stock}", style = MaterialTheme.typography.labelSmall, color = HighContrastSecondaryText)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun CheckoutDialog(
    totalAmount: Double,
    onDismiss: () -> Unit,
    onConfirm: (Double, String, Boolean, String?) -> Unit
) {
    var amountPaidText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var isDebt by remember { mutableStateOf(false) }
    var customerName by remember { mutableStateOf("") }
    
    val denominations = listOf(2000.0, 5000.0, 10000.0, 20000.0, 50000.0, 100000.0)
    val amountPaid = amountPaidText.toDoubleOrNull() ?: 0.0
    val change = if (amountPaid >= totalAmount) amountPaid - totalAmount else 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Proses Pembayaran", fontWeight = FontWeight.Bold, color = HighContrastText) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isDebt, onCheckedChange = { isDebt = it })
                    Text("Transaksi Kasbon (Hutang)", color = Color.Red, fontWeight = FontWeight.Bold)
                }

                if (isDebt) {
                    OutlinedTextField(
                        value = customerName,
                        onValueChange = { customerName = it },
                        label = { Text("Nama Pelanggan") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }

                Text("Total Tagihan", style = MaterialTheme.typography.labelMedium, color = HighContrastSecondaryText)
                Text("Rp $totalAmount", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                
                if (!isDebt) {
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = amountPaidText,
                        onValueChange = { if (it.all { char -> char.isDigit() }) amountPaidText = it },
                        label = { Text("Jumlah Bayar (Rp)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = TextStyle(fontWeight = FontWeight.Bold, fontSize = 20.sp, color = HighContrastText)
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Uang Cepat", style = MaterialTheme.typography.labelSmall, color = HighContrastSecondaryText)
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
                                Text("Kembalian:", color = HighContrastSecondaryText)
                                Text("Rp $change", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge, color = if (amountPaid >= totalAmount) Color(0xFF2E7D32) else Color(0xFFC62828))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Catatan Tambahan") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(amountPaid, note, isDebt, customerName.ifBlank { null }) },
                enabled = (isDebt && customerName.isNotBlank()) || (!isDebt && amountPaid >= totalAmount),
                modifier = Modifier.fillMaxWidth()
            ) { Text("SIMPAN TRANSAKSI", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) { Text("Batal", color = HighContrastSecondaryText) }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchBarSection(
    hasCameraPermission: Boolean,
    showScanner: Boolean,
    onToggleScanner: (Boolean) -> Unit,
    onLaunchPermission: () -> Unit,
    onAddProduct: (Product) -> Unit,
    onShowProductList: () -> Unit,
    searchQuery: String,
    debouncedSearchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    allProducts: List<Product>
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Card(
                onClick = { 
                    if (showScanner) {
                        onShowProductList()
                    } else {
                        if (hasCameraPermission) onToggleScanner(false) else onLaunchPermission()
                    }
                }, 
                modifier = Modifier.size(56.dp), 
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { 
                    Icon(
                        if (showScanner) Icons.Default.LocalMall else Icons.Default.QrCodeScanner, 
                        contentDescription = "Action", 
                        tint = Color.White
                    ) 
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text("Ketik Nama / Barcode...") },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = HighContrastText, unfocusedTextColor = HighContrastText, focusedContainerColor = Color.White, unfocusedContainerColor = Color.White),
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { onSearchQueryChange("") }) { Icon(Icons.Default.Close, contentDescription = "Clear") }
                    }
                }
            )
        }

        if (searchQuery.isNotBlank()) {
            val filteredProducts = allProducts.filter { 
                it.name.contains(debouncedSearchQuery, ignoreCase = true) || it.barcode.contains(debouncedSearchQuery)
            }
            if (filteredProducts.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp).heightIn(max = 300.dp),
                    elevation = CardDefaults.cardElevation(4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    LazyColumn {
                        lazyItems(filteredProducts) { product ->
                            ListItem(
                                headlineContent = { Text(product.name, fontWeight = FontWeight.Bold) },
                                supportingContent = { Text("Rp ${product.price} - Stok: ${product.stock}") },
                                modifier = Modifier.clickable { 
                                    onAddProduct(product)
                                    onSearchQueryChange("")
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CartSection(state: com.example.pos.presentation.viewmodel.PosState, onNavigateToProducts: () -> Unit, onIncrease: (Product) -> Unit, onDecrease: (Product) -> Unit, onDelete: (Product) -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = HighContrastText, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Keranjang Belanja", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = HighContrastText)
        }
        if (state.cartItems.isEmpty()) {
            Column(modifier = Modifier.fillMaxSize().weight(1f), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Keranjang masih kosong", color = HighContrastSecondaryText)
                TextButton(onClick = onNavigateToProducts) { Text("Lihat Daftar Produk", fontWeight = FontWeight.Bold) }
            }
        } else {
            LazyColumn(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
                lazyItems(state.cartItems) { item -> CartItemRow(item = item, onIncrease = { onIncrease(item.product) }, onDecrease = { onDecrease(item.product) }, onDelete = { onDelete(item.product) }) }
            }
        }
    }
}

@Composable
fun CartItemRow(item: CartItem, onIncrease: () -> Unit, onDecrease: () -> Unit, onDelete: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(1.dp)) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(item.product.name, fontWeight = FontWeight.Bold, color = HighContrastText, fontSize = 16.sp)
                Text("Rp ${item.product.price} / pcs", style = MaterialTheme.typography.bodySmall, color = HighContrastSecondaryText)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) { Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = Color(0xFFB00020), modifier = Modifier.size(18.dp)) }
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(Color(0xFFE0E0E0))) {
                    IconButton(onClick = onDecrease, modifier = Modifier.size(32.dp)) { Icon(Icons.Default.Remove, contentDescription = "Kurangi", modifier = Modifier.size(18.dp), tint = HighContrastText) }
                    Text("${item.quantity}", modifier = Modifier.padding(horizontal = 4.dp), fontWeight = FontWeight.ExtraBold, color = HighContrastText)
                    IconButton(onClick = onIncrease, modifier = Modifier.size(32.dp)) { Icon(Icons.Default.Add, contentDescription = "Tambah", modifier = Modifier.size(18.dp), tint = HighContrastText) }
                }
                Text("Rp ${item.product.price * item.quantity}", fontWeight = FontWeight.ExtraBold, modifier = Modifier.widthIn(min = 90.dp), textAlign = TextAlign.End, color = MaterialTheme.colorScheme.primary, fontSize = 15.sp)
            }
        }
    }
}
