package com.example.pos.presentation.ui

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.compose.material.icons.filled.FileUpload
import android.widget.Toast
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.InputStreamReader
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.rememberAsyncImagePainter
import com.example.pos.domain.model.Product
import com.example.pos.presentation.viewmodel.ProductViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductsScreen(
    viewModel: ProductViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit,
    onNavigateToSuppliers: () -> Unit,
    onNavigateToCategories: () -> Unit
) {
    val products by viewModel.products.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val suppliers by viewModel.suppliers.collectAsState()
    
    var showAddDialog by remember { mutableStateOf(false) }
    var showDeleteAllDialog by remember { mutableStateOf(false) }
    var editingProduct by remember { mutableStateOf<Product?>(null) }
    var selectedCategoryId by remember { mutableStateOf<Int?>(null) }

    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { hasCameraPermission = it }
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Manajemen Produk", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    val scope = rememberCoroutineScope()
                    val pickFileLauncher = rememberLauncherForActivityResult(
                        contract = ActivityResultContracts.OpenDocument(),
                        onResult = { uri ->
                            uri?.let {
                                scope.launch {
                                    try {
                                        val content = withContext(Dispatchers.IO) {
                                            context.contentResolver.openInputStream(it)?.use { stream ->
                                                stream.bufferedReader().readText()
                                            } ?: ""
                                        }
                                        if (content.isNotBlank()) {
                                            viewModel.importCsv(content) { result ->
                                                result.onSuccess { count ->
                                                    Toast.makeText(context, "Berhasil import $count produk", Toast.LENGTH_SHORT).show()
                                                }.onFailure { e ->
                                                    Toast.makeText(context, "Gagal import: ${e.message}", Toast.LENGTH_LONG).show()
                                                }
                                            }
                                        }
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        }
                    )
                    IconButton(onClick = { pickFileLauncher.launch(arrayOf("text/*", "application/vnd.ms-excel", "text/csv")) }) {
                        Icon(Icons.Default.FileUpload, contentDescription = "Import CSV")
                    }
                    IconButton(onClick = { showDeleteAllDialog = true }) {
                        Icon(Icons.Default.DeleteSweep, contentDescription = "Hapus Semua", tint = MaterialTheme.colorScheme.error)
                    }
                    TextButton(onClick = { viewModel.addWarkopProducts() }) { Text("Warkop") }
                    TextButton(onClick = { viewModel.addAlfamartProducts() }) { Text("Alfamart") }
                    TextButton(onClick = onNavigateToCategories) { Text("Kategori") }
                    TextButton(onClick = onNavigateToSuppliers) { Text("Supplier") }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }, containerColor = MaterialTheme.colorScheme.primary) { 
                Icon(Icons.Default.Add, contentDescription = "Tambah", tint = Color.White) 
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (categories.isNotEmpty()) {
                ScrollableTabRow(
                    selectedTabIndex = if (selectedCategoryId == null) 0 else categories.indexOfFirst { it.id == selectedCategoryId } + 1,
                    edgePadding = 16.dp,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary,
                    divider = {}
                ) {
                    Tab(
                        selected = selectedCategoryId == null,
                        onClick = { selectedCategoryId = null },
                        text = { Text("Semua") }
                    )
                    categories.forEach { category ->
                        Tab(
                            selected = selectedCategoryId == category.id,
                            onClick = { selectedCategoryId = category.id },
                            text = { Text(category.name) }
                        )
                    }
                }
            }

            val filteredProducts = if (selectedCategoryId == null) {
                products
            } else {
                products.filter { it.categoryId == selectedCategoryId }
            }

            LazyColumn(modifier = Modifier.fillMaxSize().background(Color(0xFFF5F5F5))) {
                items(filteredProducts) { product ->
                    ProductItemRow(
                        product = product,
                        categoryName = categories.find { it.id == product.categoryId }?.name ?: "Umum",
                        onEdit = { editingProduct = product },
                        onDelete = { viewModel.deleteProduct(product) }
                    )
                }
            }
        }

        if (showDeleteAllDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAllDialog = false },
            title = { Text("Hapus Semua Produk?") },
            text = { Text("Tindakan ini akan menghapus seluruh daftar barang secara permanen. Anda yakin?") },
            confirmButton = {
                Button(
                    onClick = { 
                        viewModel.deleteAllProducts()
                        showDeleteAllDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Hapus Semua") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAllDialog = false }) { Text("Batal") }
            }
        )
    }

    if (showAddDialog) {
            AddProductDialog(
                hasCameraPermission = hasCameraPermission,
                onRequestPermission = { launcher.launch(Manifest.permission.CAMERA) },
                onDismiss = { showAddDialog = false },
                onConfirm = { n, p, s, b, c, sup, img ->
                    viewModel.addProduct(n, p, s, b, c, sup, img)
                    showAddDialog = false
                },
                categories = categories,
                suppliers = suppliers
            )
        }

        if (editingProduct != null) {
            AddProductDialog(
                hasCameraPermission = hasCameraPermission,
                onRequestPermission = { launcher.launch(Manifest.permission.CAMERA) },
                onDismiss = { editingProduct = null },
                onConfirm = { n, p, s, b, c, sup, img ->
                    viewModel.updateProduct(editingProduct!!.copy(name = n, price = p, stock = s, barcode = b, categoryId = c, supplierId = sup, imageUrl = img))
                    editingProduct = null
                },
                categories = categories,
                suppliers = suppliers,
                initialProduct = editingProduct
            )
        }
    }
}

@Composable
fun ProductItemRow(
    product: Product,
    categoryName: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Product Image
            Image(
                painter = rememberAsyncImagePainter(product.imageUrl ?: "https://via.placeholder.com/150"),
                contentDescription = null,
                modifier = Modifier
                    .size(70.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.LightGray.copy(alpha = 0.3f)),
                contentScale = ContentScale.Crop
            )
            
            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(text = product.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFF1A1C1E))
                Text(text = "Rp ${product.price}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            " $categoryName ",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Stok: ${product.stock}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                }
            }

            Row {
                IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Color.Gray) }
                IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = Color(0xFFB00020)) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddProductDialog(
    hasCameraPermission: Boolean,
    onRequestPermission: () -> Unit,
    onDismiss: () -> Unit,
    onConfirm: (String, Double, Int, String, Int, Int, String?) -> Unit,
    categories: List<com.example.pos.domain.model.Category>,
    suppliers: List<com.example.pos.domain.model.Supplier>,
    initialProduct: Product? = null
) {
    var name by remember { mutableStateOf(initialProduct?.name ?: "") }
    var price by remember { mutableStateOf(initialProduct?.price?.toString() ?: "") }
    var stock by remember { mutableStateOf(initialProduct?.stock?.toString() ?: "") }
    var barcode by remember { mutableStateOf(initialProduct?.barcode ?: "") }
    var categoryId by remember { mutableStateOf(initialProduct?.categoryId ?: (categories.firstOrNull()?.id ?: 1)) }
    var supplierId by remember { mutableStateOf(initialProduct?.supplierId ?: (suppliers.firstOrNull()?.id ?: 1)) }
    var imageUrl by remember { mutableStateOf(initialProduct?.imageUrl) }
    var showScanner by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> imageUrl = uri?.toString() }
    )

    var categoryExpanded by remember { mutableStateOf(false) }
    var supplierExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialProduct == null) "Tambah Produk" else "Edit Produk", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                // Image Picker
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFEEEEEE))
                        .clickable { photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    contentAlignment = Alignment.Center
                ) {
                    if (imageUrl != null) {
                        Image(
                            painter = rememberAsyncImagePainter(imageUrl),
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Surface(
                            modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
                            color = Color.Black.copy(alpha = 0.5f),
                            shape = CircleShape
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, tint = Color.White, modifier = Modifier.padding(4.dp).size(16.dp))
                        }
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.AddAPhoto, contentDescription = null, modifier = Modifier.size(32.dp), tint = Color.Gray)
                            Text("Pilih Foto", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (showScanner) {
                    Box(modifier = Modifier.fillMaxWidth().height(180.dp).padding(bottom = 8.dp)) {
                        BarcodeScannerView(onBarcodeDetected = { barcode = it; showScanner = false })
                        Button(onClick = { showScanner = false }, modifier = Modifier.align(Alignment.BottomCenter)) { Text("Batal Scan") }
                    }
                }
                
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama Produk") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Harga Jual") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = stock, onValueChange = { stock = it }, label = { Text("Stok Barang") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(value = barcode, onValueChange = { barcode = it }, label = { Text("Barcode") }, modifier = Modifier.weight(1f))
                    IconButton(onClick = { if (hasCameraPermission) showScanner = true else onRequestPermission() }) { Icon(Icons.Default.QrCodeScanner, contentDescription = "Scan") }
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                ExposedDropdownMenuBox(expanded = categoryExpanded, onExpandedChange = { categoryExpanded = !categoryExpanded }) {
                    OutlinedTextField(value = categories.find { it.id == categoryId }?.name ?: "Pilih Kategori", onValueChange = {}, readOnly = true, label = { Text("Kategori") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) }, modifier = Modifier.menuAnchor().fillMaxWidth())
                    ExposedDropdownMenu(expanded = categoryExpanded, onDismissRequest = { categoryExpanded = false }) {
                        categories.forEach { category ->
                            DropdownMenuItem(text = { Text(category.name) }, onClick = { categoryId = category.id; categoryExpanded = false })
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                ExposedDropdownMenuBox(expanded = supplierExpanded, onExpandedChange = { supplierExpanded = !supplierExpanded }) {
                    OutlinedTextField(value = suppliers.find { it.id == supplierId }?.name ?: "Pilih Supplier", onValueChange = {}, readOnly = true, label = { Text("Supplier") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = supplierExpanded) }, modifier = Modifier.menuAnchor().fillMaxWidth())
                    ExposedDropdownMenu(expanded = supplierExpanded, onDismissRequest = { supplierExpanded = false }) {
                        suppliers.forEach { supplier ->
                            DropdownMenuItem(text = { Text(supplier.name) }, onClick = { supplierId = supplier.id; supplierExpanded = false })
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name, price.toDoubleOrNull() ?: 0.0, stock.toIntOrNull() ?: 0, barcode, categoryId, supplierId, imageUrl) }, 
                enabled = name.isNotBlank() && barcode.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Simpan Produk", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) { Text("Batal", color = Color.Gray) }
        }
    )
}
