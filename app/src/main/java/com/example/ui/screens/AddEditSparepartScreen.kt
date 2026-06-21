package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.SparepartViewModel
import com.example.ui.components.BarcodeScannerDialog
import com.example.ui.components.OrganicLeafDecoration
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditSparepartScreen(
    viewModel: SparepartViewModel,
    itemId: Int, // Pass 0 for "Add"
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    // Pre-loaded scanning state from ViewModel if scanned from catalog screen
    val activeScannedCode by viewModel.activeScannedCode.collectAsState()

    // Form inputs state
    var barCode by remember { mutableStateOf("") }
    var partName by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Mesin") }
    var stock by remember { mutableStateOf("10") }
    var minStock by remember { mutableStateOf("5") }

    // Pre-fill barcode on screen launching if single scan detected
    LaunchedEffect(activeScannedCode) {
        if (!activeScannedCode.isNullOrBlank() && itemId == 0) {
            barCode = activeScannedCode!!
        }
    }

    // Dropdown state
    var dropdownExpanded by remember { mutableStateOf(false) }
    val categories = listOf("Mesin", "Kelistrikan", "Body", "Kaki-Kaki & Ban", "Oli & Cairan", "Aksesoris", "Lainnya")

    // Camera scanner state
    var showScannerDialog by remember { mutableStateOf(false) }

    // Load existing items if editing
    LaunchedEffect(itemId) {
        if (itemId > 0) {
            coroutineScope.launch {
                val existing = viewModel.getPartByCode("") // Query by ID or get by code? Wait, viewModel has repo, let's look at getPartByID or getById in viewModel
                // Wait! Let's check: if we pass itemId, let's fetch by ID. Let's see if our ViewModel has custom support.
                // Ah, yes! Our repository has getById(id). Let's expand our ViewModel to support live query by Id.
                // Wait, let's write a simple query:
                val db = com.example.data.database.SparepartDatabase.getDatabase(context)
                val part = db.sparepartDao().getById(itemId)
                if (part != null) {
                    barCode = part.code
                    partName = part.name
                    category = part.category
                    stock = part.stock.toString()
                    minStock = part.minStock.toString()
                }
            }
        }
    }

    if (showScannerDialog) {
        BarcodeScannerDialog(
            onDismiss = { showScannerDialog = false },
            onBarcodeScanned = { scannedCode ->
                barCode = scannedCode
                showScannerDialog = false
                Toast.makeText(context, "Barcode Terpindai: $scannedCode", Toast.LENGTH_SHORT).show()
                // Let's check if item already exists under this barcode so we can load its values!
                coroutineScope.launch {
                    val existing = viewModel.getPartByCode(scannedCode)
                    if (existing != null && itemId == 0) {
                        Toast.makeText(context, "Sparepart ditemukan! Mengisi formulir otomatis...", Toast.LENGTH_LONG).show()
                        partName = existing.name
                        category = existing.category
                        stock = existing.stock.toString()
                        minStock = existing.minStock.toString()
                    }
                }
            }
        )
    }

    Scaffold(
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
            ) {
                com.example.ui.components.TopBotanicalBanner(
                    modifier = Modifier.fillMaxSize()
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Start
                ) {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (itemId == 0) "Tambah Suku Cadang" else "Edit Suku Cadang",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = Color.White
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            OrganicLeafDecoration()

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(20.dp)
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Barcode Input card with Scan Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TextField(
                        value = barCode,
                        onValueChange = { barCode = it },
                        label = { Text("Kode Barcode / QR", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold) },
                        placeholder = { Text("Scan atau ketik kode") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(20.dp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f),
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            disabledIndicatorColor = Color.Transparent
                        ),
                        trailingIcon = {
                            IconButton(onClick = { showScannerDialog = true }) {
                                Icon(
                                    Icons.Default.QrCodeScanner,
                                    contentDescription = "Pindai Barcode",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    )
                }

                // Name
                TextField(
                    value = partName,
                    onValueChange = { partName = it },
                    label = { Text("Nama Sparepart", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold) },
                    placeholder = { Text("Contoh: Kampas Rem Depan Vario") },
                    singleLine = true,
                    shape = RoundedCornerShape(20.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f),
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Category selector Dropdown
                Box(modifier = Modifier.fillMaxWidth()) {
                    TextField(
                        value = category,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Kategori Suku Cadang", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f),
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            disabledIndicatorColor = Color.Transparent
                        ),
                        trailingIcon = {
                            IconButton(onClick = { dropdownExpanded = true }) {
                                Icon(Icons.Default.ArrowDropDown, contentDescription = "Pilih", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    )
                    DropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false },
                        modifier = Modifier.fillMaxWidth(0.9f)
                    ) {
                        categories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat) },
                                onClick = {
                                    category = cat
                                    dropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                // Stock and Minimum thresholds
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    TextField(
                        value = stock,
                        onValueChange = { if (it.isEmpty() || it.all { char -> char.isDigit() }) stock = it },
                        label = { Text("Jumlah Stok", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold) },
                        placeholder = { Text("0") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(20.dp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f),
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            disabledIndicatorColor = Color.Transparent
                        ),
                        modifier = Modifier.weight(1f)
                    )

                    TextField(
                        value = minStock,
                        onValueChange = { if (it.isEmpty() || it.all { char -> char.isDigit() }) minStock = it },
                        label = { Text("Batas Minimum", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold) },
                        placeholder = { Text("e.g. 5") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(20.dp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f),
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            disabledIndicatorColor = Color.Transparent
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Save Buttons in beautiful leaf color capsule shape
                Button(
                    onClick = {
                        if (barCode.isBlank() || partName.isBlank()) {
                            Toast.makeText(context, "Harap lengkapi Barcode dan Nama Sparepart!", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        val stockVal = stock.toIntOrNull() ?: 0
                        val minStockVal = minStock.toIntOrNull() ?: 5

                        viewModel.saveSparepart(
                            id = itemId,
                            code = barCode.trim(),
                            name = partName.trim(),
                            category = category,
                            stock = stockVal,
                            minStock = minStockVal,
                            onComplete = {
                                Toast.makeText(context, "Data berhasil disimpan!", Toast.LENGTH_SHORT).show()
                                onBackClick()
                            }
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Icon(Icons.Default.Save, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Simpan Suku Cadang", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }
    }
}
