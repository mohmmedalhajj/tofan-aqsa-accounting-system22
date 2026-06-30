@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.InventoryItem
import com.example.data.Supplier
import com.example.data.SupplierPurchase
import com.example.ui.AppViewModel
import com.example.ui.theme.*
import com.example.util.Helpers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import com.example.ui.components.BluetoothPrintDialog
import com.example.ui.components.UnifiedPeriodSelector

@Composable
fun AssistButton(
    onClick: () -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    tint: Color
) {
    Surface(
        onClick = onClick,
        color = PalBlackDark,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, PalBlackLight),
        modifier = Modifier.padding(vertical = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = text, tint = tint, modifier = Modifier.size(16.dp))
            Text(text, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupplierScreen(viewModel: AppViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val suppliersList by viewModel.allSuppliers.collectAsState()
    val allPurchasesList by viewModel.allPurchases.collectAsState()
    val inventoryItems by viewModel.inventoryItems.collectAsState()
    val allPurchaseItems by viewModel.allPurchaseItems.collectAsState()

    var isAddingPurchase by remember { mutableStateOf(false) }
    var showAddSupplierDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    // Forms for adding/editing suppliers
    var selectedSupplierForEdit by remember { mutableStateOf<Supplier?>(null) }
    var supplierFormName by remember { mutableStateOf("") }
    var supplierFormPhone by remember { mutableStateOf("") }
    var supplierFormRegion by remember { mutableStateOf("") }

    // Forms for creating new purchase
    var selectedSupplierForPurchase by remember { mutableStateOf<Supplier?>(null) }
    val newPurchaseItems = remember { mutableStateListOf<Triple<InventoryItem, Double, Double>>() } // Item, Quantity, Unit Buy Price
    var paidAmountInput by remember { mutableStateOf("") }
    var paidAmountInputYer by remember { mutableStateOf("") }
    var paidAmountInputSar by remember { mutableStateOf("") }
    var purchasePaymentMethod by remember { mutableStateOf("نقداً") }
    var purchasePaymentMethodYer by remember { mutableStateOf("نقداً") }
    var purchasePaymentMethodSar by remember { mutableStateOf("نقداً") }
    
    var showProductSelectionDialog by remember { mutableStateOf(false) }

    // View Purchase Details State
    var viewingPurchase by remember { mutableStateOf<SupplierPurchase?>(null) }
    var viewingPurchaseItems by remember { mutableStateOf<List<com.example.data.SupplierPurchaseItem>>(emptyList()) }
    var showPurchaseDetailsDialog by remember { mutableStateOf(false) }

    LaunchedEffect(viewingPurchase) {
        viewingPurchase?.let { purchase ->
            viewModel.getPurchaseItemsFlow(purchase.id).collect { items ->
                viewingPurchaseItems = items
            }
        }
    }

    // Void Purchase Confirm State
    var purchaseToVoid by remember { mutableStateOf<SupplierPurchase?>(null) }
    var showVoidConfirm by remember { mutableStateOf(false) }

    var showSupplierReportsDialog by remember { mutableStateOf(false) }
    var selectedSupplierReportPeriod by remember { mutableStateOf("يومي") } // يومي, شهري, سنوي

    var showSupplierStatementDialog by remember { mutableStateOf(false) }
    var selectedSupplierForStatement by remember { mutableStateOf<Supplier?>(null) }
    var selectedSupplierStatementPeriod by remember { mutableStateOf("الكل") }
    var supplierSearchQuery by remember { mutableStateOf("") }
    var editingPurchaseId by remember { mutableStateOf<Int?>(null) }
    var deedDateInput by remember { mutableStateOf("") }
    var purchaseSearchQuery by remember { mutableStateOf("") }
    var supplierReportDate by remember { mutableStateOf(Helpers.getCurrentDateTime()) }
    var supplierGeneralReportDate by remember { mutableStateOf(Helpers.getCurrentDateTime()) }

    var showEditPurchaseItemDialog by remember { mutableStateOf(false) }
    var editingSupplierPurchaseItemState by remember { mutableStateOf<com.example.data.SupplierPurchaseItem?>(null) }
    var editPurchaseItemNameInput by remember { mutableStateOf("") }
    var editPurchaseItemQtyInput by remember { mutableStateOf("") }
    var editPurchaseItemPriceInput by remember { mutableStateOf("") }
    var editPurchaseItemNumberInput by remember { mutableStateOf("") }

    var customSupplierReportType by remember { mutableStateOf("date") }
    var customSupplierReportValue by remember { mutableStateOf("") }
    var customSupplierStatementType by remember { mutableStateOf("date") }
    var customSupplierStatementValue by remember { mutableStateOf("") }

    var showBluetoothPrintTrigger by remember { mutableStateOf(false) }
    var bluetoothPrintText by remember { mutableStateOf("") }

    var showEditPurchaseDialog by remember { mutableStateOf(false) }
    var editPurchasePaidAmount by remember { mutableStateOf("") }
    var editPurchasePaymentMethod by remember { mutableStateOf("نقداً") }

    // Supplier Payment states
    var showSupplierPaymentDialog by remember { mutableStateOf(false) }
    var selectedSupplierForPayment by remember { mutableStateOf<Supplier?>(null) }
    var paymentMethodChoice by remember { mutableStateOf("نقداً") } // "نقداً", "تحويل عبر صرافة عبدالله المشرقي", "تحويل عبر صراف آخر", "إيداع إلى حساب"
    var exchangeOfficeName by remember { mutableStateOf("") }
    var bankName by remember { mutableStateOf("") }
    var accountCurrency by remember { mutableStateOf("يمني") } // "يمني" or "سعودي"
    var paymentAmountInput by remember { mutableStateOf("") }
    var selectedPurchaseForPayment by remember { mutableStateOf<SupplierPurchase?>(null) }
    var useAutoPaymentDate by remember { mutableStateOf(true) }
    var customPaymentDate by remember { mutableStateOf(Helpers.getCurrentDateTime()) }
    var paymentNotesInput by remember { mutableStateOf("") }
    var paymentTransferNumberInput by remember { mutableStateOf("") }
    var paymentBankNameInput by remember { mutableStateOf("") }
    var demarAmountInput by remember { mutableStateOf("") }
    var demarCurrencySelected by remember { mutableStateOf("يمني") }

    // Return Goods form states
    var showAddReturnDialog by remember { mutableStateOf(false) }
    var selectedSupplierForReturn by remember { mutableStateOf<Supplier?>(null) }
    var selectedItemForReturn by remember { mutableStateOf<InventoryItem?>(null) }
    var returnedQtyInput by remember { mutableStateOf("") }
    var returnedPriceInput by remember { mutableStateOf("") }
    var returnDateInput by remember { mutableStateOf(Helpers.getCurrentDateTime()) }
    var returnNotesInput by remember { mutableStateOf("") }
    var refundedAmountInput by remember { mutableStateOf("") }

    // Calculations
    val purchaseTotalYer = newPurchaseItems.filter { (it.first.buyPriceCurrency.ifEmpty { "ريال يمني" }).contains("يمني") }.sumOf { it.second * it.third }
    val purchaseTotalSar = newPurchaseItems.filter { (it.first.buyPriceCurrency.ifEmpty { "ريال يمني" }).contains("سعودي") }.sumOf { it.second * it.third }

    val paidBuyAmountYer = if (purchaseTotalYer > 0.0 && purchaseTotalSar > 0.0) {
        paidAmountInputYer.toDoubleOrNull() ?: 0.0
    } else if (newPurchaseItems.any { (it.first.buyPriceCurrency.ifEmpty { "ريال يمني" }).contains("يمني") }) {
        paidAmountInput.toDoubleOrNull() ?: 0.0
    } else 0.0

    val paidBuyAmountSar = if (purchaseTotalYer > 0.0 && purchaseTotalSar > 0.0) {
        paidAmountInputSar.toDoubleOrNull() ?: 0.0
    } else if (newPurchaseItems.any { (it.first.buyPriceCurrency.ifEmpty { "ريال يمني" }).contains("سعودي") }) {
        paidAmountInput.toDoubleOrNull() ?: 0.0
    } else 0.0

    val remainingDebtOwedYer = if (purchaseTotalYer > paidBuyAmountYer) purchaseTotalYer - paidBuyAmountYer else 0.0
    val remainingDebtOwedSar = if (purchaseTotalSar > paidBuyAmountSar) purchaseTotalSar - paidBuyAmountSar else 0.0

    val purchaseTotal = purchaseTotalYer + purchaseTotalSar
    val paidBuyAmount = paidBuyAmountYer + paidBuyAmountSar
    val remainingDebtOwed = remainingDebtOwedYer + remainingDebtOwedSar

    LaunchedEffect(purchasePaymentMethod) {
        if (purchaseTotalYer > 0.0 && purchaseTotalSar == 0.0) {
            purchasePaymentMethodYer = purchasePaymentMethod
        } else if (purchaseTotalSar > 0.0 && purchaseTotalYer == 0.0) {
            purchasePaymentMethodSar = purchasePaymentMethod
        }
    }

    LaunchedEffect(purchasePaymentMethodYer, purchaseTotalYer) {
        if (purchasePaymentMethodYer in listOf("نقداً", "تحويل", "إيداع")) {
            paidAmountInputYer = if (purchaseTotalYer == 0.0) "" else purchaseTotalYer.toString()
        } else if (purchasePaymentMethodYer == "آجل") {
            paidAmountInputYer = "0"
        } else if (purchasePaymentMethodYer == "دفعة جزئية") {
            if (paidAmountInputYer == purchaseTotalYer.toString() || paidAmountInputYer == "0" || paidAmountInputYer == "0.0") {
                paidAmountInputYer = ""
            }
        }
    }

    LaunchedEffect(purchasePaymentMethodSar, purchaseTotalSar) {
        if (purchasePaymentMethodSar in listOf("نقداً", "تحويل", "إيداع")) {
            paidAmountInputSar = if (purchaseTotalSar == 0.0) "" else purchaseTotalSar.toString()
        } else if (purchasePaymentMethodSar == "آجل") {
            paidAmountInputSar = "0"
        } else if (purchasePaymentMethodSar == "دفعة جزئية") {
            if (paidAmountInputSar == purchaseTotalSar.toString() || paidAmountInputSar == "0" || paidAmountInputSar == "0.0") {
                paidAmountInputSar = ""
            }
        }
    }

    // Legacy sync
    LaunchedEffect(purchasePaymentMethod, purchaseTotal) {
        if (purchasePaymentMethod in listOf("نقداً", "تحويل", "إيداع")) {
            paidAmountInput = if (purchaseTotal == 0.0) "" else purchaseTotal.toString()
        } else if (purchasePaymentMethod == "آجل") {
            paidAmountInput = "0"
        } else if (purchasePaymentMethod == "دفعة جزئية") {
            if (paidAmountInput == purchaseTotal.toString() || paidAmountInput == "0" || paidAmountInput == "0.0") {
                paidAmountInput = ""
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isAddingPurchase) "شراء وتوريد بضوع قات" else "إدارة الموردين والمشتريات", color = PalWhitePure, fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = {
                        if (isAddingPurchase) {
                            isAddingPurchase = false
                        } else {
                            viewModel.navigateBack()
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع", tint = PalWhitePure)
                    }
                },
                actions = {
                    if (!isAddingPurchase) {
                        IconButton(onClick = {
                            android.widget.Toast.makeText(context, "تم مزامنة وتحديث سجلات الموردين والمشتريات بنجاح 🔄", android.widget.Toast.LENGTH_SHORT).show()
                        }) {
                            Icon(Icons.Default.Refresh, contentDescription = "تحديث السجلات", tint = PalWhitePure)
                        }
                        IconButton(onClick = {
                            selectedSupplierForEdit = null
                            supplierFormName = ""
                            supplierFormPhone = ""
                            supplierFormRegion = ""
                            showAddSupplierDialog = true
                        }) {
                            Icon(Icons.Default.PersonAdd, contentDescription = "مورد جديد", tint = PalGreenLight)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PalBlackNormal)
            )
        },
        containerColor = PalBlackDark
    ) { innerPadding ->
        if (isAddingPurchase) {
            // Screen layout to ADD multi-item Purchases under a supplier
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Supplier select
                Card(colors = CardDefaults.cardColors(containerColor = PalBlackNormal)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("مورد البضاعة المسجلة", color = PalWhiteMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(10.dp))
                        
                        var expanded by remember { mutableStateOf(false) }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expanded = true }
                                .border(1.dp, PalBlackLight, RoundedCornerShape(4.dp))
                                .padding(12.dp)
                        ) {
                            Text(
                                text = selectedSupplierForPurchase?.name ?: "انقر هنا لتحديد المورد المعتمد للعملية",
                                color = if (selectedSupplierForPurchase != null) PalWhitePure else PalWhiteMuted
                            )
                        }

                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false },
                            modifier = Modifier
                                .fillMaxWidth(0.9f)
                                .background(PalBlackNormal)
                        ) {
                            suppliersList.forEach { supplier ->
                                DropdownMenuItem(
                                    text = { Text(supplier.name, color = PalWhitePure) },
                                    onClick = {
                                        selectedSupplierForPurchase = supplier
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Add several items inside the purchase block
                Card(colors = CardDefaults.cardColors(containerColor = PalBlackNormal)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("أصناف فاتورة التوريد والشراء", color = PalWhiteMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Button(
                                onClick = { showProductSelectionDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = PalGreenNormal)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("توريد صنف", fontSize = 12.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        if (newPurchaseItems.isEmpty()) {
                            Text(
                                "لم يتم إدراج أصناف توريد في هذه الفاتورة",
                                color = PalWhiteMuted,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 16.dp)
                            )
                        } else {
                            newPurchaseItems.forEachIndexed { index, triple ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1.5f)) {
                                        Text(triple.first.name, color = PalWhitePure, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text("${Helpers.formatQuantity(triple.second)} حبة x ${Helpers.formatMoney(triple.third)}", color = PalWhiteMuted, fontSize = 11.sp)
                                    }

                                    Text(
                                        Helpers.formatMoney(triple.second * triple.third),
                                        color = PalWhitePure,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        modifier = Modifier.weight(1f),
                                        textAlign = TextAlign.End
                                    )

                                    IconButton(
                                        onClick = { newPurchaseItems.removeAt(index) },
                                        modifier = Modifier.weight(0.5f)
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = null, tint = PalRedLight, modifier = Modifier.size(18.dp))
                                    }
                                }
                                Divider(color = PalBlackLight, thickness = 1.dp)
                            }
                        }
                    }
                }

                // Financial Box for Purchases
                Card(colors = CardDefaults.cardColors(containerColor = PalBlackNormal)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("التحاسب المالي للتوريد", color = PalWhiteMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)

                        if (purchaseTotalYer > 0.0 && purchaseTotalSar > 0.0) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("إجمالي المشتريات (ريال يمني):", color = PalWhiteSoft)
                                Text(Helpers.formatWithCurrency(purchaseTotalYer, "ريال يمني"), color = PalWhitePure, fontWeight = FontWeight.Bold)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("إجمالي المشتريات (ريال سعودي):", color = PalWhiteSoft)
                                Text(Helpers.formatWithCurrency(purchaseTotalSar, "ريال سعودي"), color = PalWhitePure, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            val activeCurrency = if (purchaseTotalYer > 0.0) "ريال يمني" else if (purchaseTotalSar > 0.0) "ريال سعودي" else "ريال يمني"
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("إجمالي قيمة المشتريات:", color = PalWhiteSoft)
                                Text(Helpers.formatWithCurrency(purchaseTotal, activeCurrency), color = PalWhitePure, fontWeight = FontWeight.Bold)
                            }
                        }

                        OutlinedTextField(
                            value = deedDateInput,
                            onValueChange = { deedDateInput = it },
                            label = { Text("تاريخ وقت السند (yyyy-MM-dd HH:mm)", color = PalWhiteMuted) },
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PalGreenLight, unfocusedBorderColor = PalBlackLight, focusedTextColor = Color.White, unfocusedTextColor = PalWhiteSoft),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (purchaseTotalYer > 0.0 && purchaseTotalSar > 0.0) {
                            Text("طريقة تسديد الجزء بالريال اليمني 🇾🇪:", color = PalWhiteSoft, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            val buyPaymentMethods = listOf("نقداً", "آجل", "إيداع", "تحويل", "دفعة جزئية")
                            Row(
                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                buyPaymentMethods.forEach { method ->
                                    val isSel = purchasePaymentMethodYer == method
                                    val bg = if (isSel) PalGreenNormal else PalBlackLight
                                    val fg = if (isSel) Color.White else Color.Gray
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(bg)
                                            .clickable { purchasePaymentMethodYer = method }
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text(text = method, color = fg, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            if (purchasePaymentMethodYer == "دفعة جزئية") {
                                OutlinedTextField(
                                    value = paidAmountInputYer,
                                    onValueChange = { paidAmountInputYer = it },
                                    label = { Text("المبلغ المدفوع بالريال اليمني *", color = PalWhiteMuted, fontSize = 11.sp) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PalGreenLight, unfocusedBorderColor = PalBlackLight, focusedTextColor = Color.White, unfocusedTextColor = PalWhiteSoft),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            } else {
                                val labelYer = when (purchasePaymentMethodYer) {
                                    "آجل" -> "المبلغ المدفوع باليمني: 0 (مخزن بالآجل)"
                                    else -> "المبلغ المدفوع باليمني: $purchaseTotalYer (مسدد بالكامل)"
                                }
                                OutlinedTextField(
                                    value = if (purchasePaymentMethodYer == "آجل") "0" else purchaseTotalYer.toString(),
                                    onValueChange = {},
                                    enabled = false,
                                    label = { Text(labelYer, color = PalWhiteMuted, fontSize = 11.sp) },
                                    colors = OutlinedTextFieldDefaults.colors(disabledBorderColor = PalBlackLight, disabledTextColor = PalWhiteMuted),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Text("طريقة تسديد الجزء بالريال السعودي 🇸🇦:", color = PalWhiteSoft, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Row(
                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                buyPaymentMethods.forEach { method ->
                                    val isSel = purchasePaymentMethodSar == method
                                    val bg = if (isSel) PalGreenNormal else PalBlackLight
                                    val fg = if (isSel) Color.White else Color.Gray
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(bg)
                                            .clickable { purchasePaymentMethodSar = method }
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text(text = method, color = fg, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            if (purchasePaymentMethodSar == "دفعة جزئية") {
                                OutlinedTextField(
                                    value = paidAmountInputSar,
                                    onValueChange = { paidAmountInputSar = it },
                                    label = { Text("المبلغ المدفوع بالريال السعودي *", color = PalWhiteMuted, fontSize = 11.sp) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PalGreenLight, unfocusedBorderColor = PalBlackLight, focusedTextColor = Color.White, unfocusedTextColor = PalWhiteSoft),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            } else {
                                val labelSar = when (purchasePaymentMethodSar) {
                                    "آجل" -> "المبلغ المدفوع بالسعودي: 0 (مخزن بالآجل)"
                                    else -> "المبلغ المدفوع بالسعودي: $purchaseTotalSar (مسدد بالكامل)"
                                }
                                OutlinedTextField(
                                    value = if (purchasePaymentMethodSar == "آجل") "0" else purchaseTotalSar.toString(),
                                    onValueChange = {},
                                    enabled = false,
                                    label = { Text(labelSar, color = PalWhiteMuted, fontSize = 11.sp) },
                                    colors = OutlinedTextFieldDefaults.colors(disabledBorderColor = PalBlackLight, disabledTextColor = PalWhiteMuted),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        } else {
                            // Single Currency purchase flow
                            val activeCurrency = if (purchaseTotalYer > 0.0) "ريال يمني" else if (purchaseTotalSar > 0.0) "ريال سعودي" else "ريال يمني"
                            val isPaidAmountEditable = purchasePaymentMethod == "دفعة جزئية"
                            if (isPaidAmountEditable) {
                                OutlinedTextField(
                                    value = paidAmountInput,
                                    onValueChange = { paidAmountInput = it },
                                    label = { Text("المبلغ المدفوع للمورد ($activeCurrency) *", color = PalWhiteMuted) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PalGreenLight, unfocusedBorderColor = PalBlackLight, focusedTextColor = Color.White, unfocusedTextColor = PalWhiteSoft),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            } else {
                                val placeholderLabel = when (purchasePaymentMethod) {
                                    "آجل" -> "المبلغ المدفوع للمورد بقيمة 0 (آجل بالكامل)"
                                    else -> "المبلغ المدفوع للمورد بالكامل (مسدد بالكامل)"
                                }
                                OutlinedTextField(
                                    value = if (purchasePaymentMethod == "آجل") "0" else purchaseTotal.toString(),
                                    onValueChange = {},
                                    enabled = false,
                                    label = { Text("$placeholderLabel ($activeCurrency)", color = PalWhiteMuted) },
                                    colors = OutlinedTextFieldDefaults.colors(disabledBorderColor = PalBlackLight, disabledTextColor = PalWhiteMuted),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Text("طريقة تسديد المشتريات:", color = PalWhiteSoft, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            val buyPaymentMethods = listOf("نقداً", "آجل", "إيداع", "تحويل", "دفعة جزئية")
                            Row(
                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                buyPaymentMethods.forEach { method ->
                                    val isSel = purchasePaymentMethod == method
                                    val bg = if (isSel) PalGreenNormal else PalBlackLight
                                    val fg = if (isSel) Color.White else Color.Gray
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(bg)
                                            .clickable { purchasePaymentMethod = method }
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text(text = method, color = fg, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        Divider(color = PalBlackLight, thickness = 1.dp)

                        if (purchaseTotalYer > 0.0 && purchaseTotalSar > 0.0) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("الآجل المتبقي (بالريال اليمني):", color = PalWhiteSoft)
                                Text(Helpers.formatWithCurrency(remainingDebtOwedYer, "ريال يمني"), color = if (remainingDebtOwedYer > 0) PalRedLight else PalWhitePure, fontWeight = FontWeight.Bold)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("الآجل المتبقي (بالريال السعودي):", color = PalWhiteSoft)
                                Text(Helpers.formatWithCurrency(remainingDebtOwedSar, "ريال سعودي"), color = if (remainingDebtOwedSar > 0) PalRedLight else PalWhitePure, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            val activeCurrency = if (purchaseTotalYer > 0.0) "ريال يمني" else if (purchaseTotalSar > 0.0) "ريال سعودي" else "ريال يمني"
                            val diffDebt = if (purchaseTotalYer > 0.0) remainingDebtOwedYer else if (purchaseTotalSar > 0.0) remainingDebtOwedSar else remainingDebtOwed
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("الرصيد المتبقي آجل للمورد (علينا ديون):", color = PalWhiteSoft)
                                Text(Helpers.formatWithCurrency(diffDebt, activeCurrency), color = if (diffDebt > 0) PalRedLight else PalWhitePure, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Save Purchases
                Button(
                    onClick = {
                        if (selectedSupplierForPurchase == null) {
                            android.widget.Toast.makeText(context, "الرجاء تحديد المورد المعتمد لهذه العملية!", android.widget.Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        if (newPurchaseItems.isEmpty()) {
                            android.widget.Toast.makeText(context, "الرجاء إدراج صنف وارد واحد على الأقل!", android.widget.Toast.LENGTH_SHORT).show()
                            return@Button
                        }

                        val finalDate = deedDateInput.ifEmpty { Helpers.getCurrentDateTime() }

                        val finalPaid = if (purchaseTotalYer > 0.0 && purchaseTotalSar > 0.0) {
                            (paidBuyAmountYer + paidBuyAmountSar)
                        } else if (purchaseTotalYer > 0.0) {
                            paidBuyAmountYer
                        } else if (purchaseTotalSar > 0.0) {
                            paidBuyAmountSar
                        } else {
                            paidBuyAmount
                        }

                        if (editingPurchaseId == null) {
                            viewModel.executeSupplierPurchase(
                                supplierId = selectedSupplierForPurchase!!.id,
                                itemsPriceAndQty = newPurchaseItems.toList(),
                                paidAmount = finalPaid,
                                paymentMethod = purchasePaymentMethod,
                                paidAmountYer = if (purchaseTotalYer > 0.0 && purchaseTotalSar > 0.0) paidBuyAmountYer else if (purchaseTotalYer > 0.0) finalPaid else 0.0,
                                paidAmountSar = if (purchaseTotalYer > 0.0 && purchaseTotalSar > 0.0) paidBuyAmountSar else if (purchaseTotalSar > 0.0) finalPaid else 0.0,
                                paymentMethodYer = purchasePaymentMethodYer,
                                paymentMethodSar = purchasePaymentMethodSar,
                                customDate = finalDate
                            )
                            android.widget.Toast.makeText(context, "تم حفظ وتوريد الأصناف بنجاح للمخازن وحفظ القيود", android.widget.Toast.LENGTH_SHORT).show()
                        } else {
                            viewModel.editSupplierPurchase(
                                purchaseId = editingPurchaseId!!,
                                newSupplierId = selectedSupplierForPurchase!!.id,
                                newDate = finalDate,
                                newItemsPriceAndQty = newPurchaseItems.toList(),
                                newPaidAmount = finalPaid,
                                newPaymentMethod = purchasePaymentMethod,
                                paidAmountYer = if (purchaseTotalYer > 0.0 && purchaseTotalSar > 0.0) paidBuyAmountYer else if (purchaseTotalYer > 0.0) finalPaid else 0.0,
                                paidAmountSar = if (purchaseTotalYer > 0.0 && purchaseTotalSar > 0.0) paidBuyAmountSar else if (purchaseTotalSar > 0.0) finalPaid else 0.0,
                                paymentMethodYer = purchasePaymentMethodYer,
                                paymentMethodSar = purchasePaymentMethodSar
                            )
                            android.widget.Toast.makeText(context, "تم تعديل سند التوريد وتحديث المخزون والقيود بنجاح", android.widget.Toast.LENGTH_SHORT).show()
                        }
                        isAddingPurchase = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PalGreenNormal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text("حفظ وتسجيل عملية التوريد والمشتريات", color = PalWhitePure, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }
        } else {
            // General suppliers directory and purchase statements list
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Segment Choice: Suppliers Directory or Past Purchases List
                var selectedTab by remember { mutableStateOf(0) }
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = PalBlackNormal,
                    contentColor = PalGreenLight
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("سجل الموردين المسجلين", fontWeight = FontWeight.SemiBold, fontSize = 13.sp) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("فواتير المشتريات والتوريد الواردة", fontWeight = FontWeight.SemiBold, fontSize = 13.sp) }
                    )
                }

                // Reports and Refresh action buttons row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { showSupplierReportsDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = PalGreenDark),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1.3f)
                    ) {
                        Icon(Icons.Default.Assessment, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("التقارير والمشتريات 🗓️", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            android.widget.Toast.makeText(context, "تم قراءة وتعمير وتحميل أحدث السجلات والمشتريات والموردين بنجاح 🔄", android.widget.Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PalBlackLight),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("تحديث البيانات 🔄", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                if (selectedTab == 0) {
                    // Search box for suppliers
                    OutlinedTextField(
                        value = supplierSearchQuery,
                        onValueChange = { supplierSearchQuery = it },
                        modifier = Modifier.fillMaxWidth().testTag("supplier_search_bar"),
                        placeholder = { Text("ابحث عن مورد باسمه أو رقم هاتفه...", color = PalWhiteMuted, fontSize = 12.sp) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "بحث", tint = PalGreenLight) },
                        trailingIcon = {
                            if (supplierSearchQuery.isNotEmpty()) {
                                IconButton(onClick = { supplierSearchQuery = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = "مسح", tint = PalWhiteMuted)
                                }
                            }
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PalGreenLight,
                            unfocusedBorderColor = PalBlackLight,
                            focusedTextColor = PalWhitePure,
                            unfocusedTextColor = PalWhiteSoft,
                            focusedContainerColor = PalBlackDark,
                            unfocusedContainerColor = PalBlackDark
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )

                    val filteredSuppliers = remember(suppliersList, supplierSearchQuery) {
                        suppliersList.filter {
                            it.name.contains(supplierSearchQuery, ignoreCase = true) ||
                            it.phone.contains(supplierSearchQuery)
                        }
                    }

                    // Suppliers List
                    if (filteredSuppliers.isEmpty()) {
                        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text(
                                text = if (supplierSearchQuery.isEmpty()) "لا يوجد موردين مسجلين" else "لا توجد نتائج مطابقة للبحث",
                                color = PalWhiteMuted
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(filteredSuppliers) { supplier ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = PalBlackNormal),
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp)
                                    ) {
                                        // Deck 1: Info and Balance
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(supplier.name, color = PalWhitePure, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text("📞 هاتف: ${supplier.phone.ifEmpty { "غير محدد" }}", color = PalWhiteMuted, fontSize = 12.sp)
                                            }

                                            Column(horizontalAlignment = Alignment.End) {
                                                Text("حساب المورد (علينا له)", color = PalWhiteMuted, fontSize = 9.sp)
                                                val sPurchases = allPurchasesList.filter { it.supplierId == supplier.id }
                                                val sDebtYer = sPurchases.sumOf { it.debtRemainingYer }
                                                val sDebtSar = sPurchases.sumOf { it.debtRemainingSar }
                                                if (sDebtYer > 0 || sDebtSar > 0) {
                                                    if (sDebtYer > 0) {
                                                        Text(Helpers.formatWithCurrency(sDebtYer, "ريال يمني"), color = PalRedLight, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                                    }
                                                    if (sDebtSar > 0) {
                                                        Text(Helpers.formatWithCurrency(sDebtSar, "ريال سعودي"), color = PalRedLight, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                                    }
                                                } else {
                                                    Text("0 ريال يمني", color = PalGreenLight, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))
                                        Divider(color = PalBlackLight.copy(0.5f), modifier = Modifier.fillMaxWidth())
                                        Spacer(modifier = Modifier.height(8.dp))

                                        // Deck 2: Actions Bar which makes Edit, Delete, Return, Statement, and Supply visible & spaced
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            // Action 1: Statement (كشف الحساب)
                                            AssistButton(
                                                onClick = {
                                                    selectedSupplierForStatement = supplier
                                                    selectedSupplierStatementPeriod = "الكل"
                                                    showSupplierStatementDialog = true
                                                },
                                                icon = Icons.Default.ReceiptLong,
                                                text = "كشف حساب",
                                                tint = PalGoldCalligraphy
                                            )

                                            // Action 2: Supply (توريد بضاعة)
                                            AssistButton(
                                                onClick = {
                                                    selectedSupplierForPurchase = supplier
                                                    newPurchaseItems.clear()
                                                    paidAmountInput = ""
                                                    editingPurchaseId = null
                                                    deedDateInput = Helpers.getCurrentDateTime()
                                                    purchasePaymentMethod = "نقداً"
                                                    isAddingPurchase = true
                                                },
                                                icon = Icons.Default.CloudUpload,
                                                text = "توريد بضاعة",
                                                tint = PalGreenLight
                                            )

                                            // Action 3: Return (إضافة مرتجع بضاعة)
                                            AssistButton(
                                                onClick = {
                                                    selectedSupplierForReturn = supplier
                                                    selectedItemForReturn = null
                                                    returnedQtyInput = ""
                                                    returnedPriceInput = ""
                                                    refundedAmountInput = ""
                                                    returnNotesInput = ""
                                                    returnDateInput = Helpers.getCurrentDateTime()
                                                    showAddReturnDialog = true
                                                },
                                                icon = Icons.Default.AssignmentReturn,
                                                text = "إضافة مرتجع",
                                                tint = PalRedLight
                                            )

                                            // Action 6: Pay (تسديد المورد)
                                            AssistButton(
                                                onClick = {
                                                    selectedSupplierForPayment = supplier
                                                    accountCurrency = "يمني"
                                                    paymentAmountInput = ""
                                                    selectedPurchaseForPayment = null
                                                    useAutoPaymentDate = true
                                                    customPaymentDate = Helpers.getCurrentDateTime()
                                                    paymentNotesInput = ""
                                                    paymentTransferNumberInput = ""
                                                    paymentBankNameInput = ""
                                                    demarAmountInput = ""
                                                    demarCurrencySelected = "يمني"
                                                    showSupplierPaymentDialog = true
                                                 },
                                                 icon = Icons.Default.Payments,
                                                 text = "تسديد المورد",
                                                 tint = PalGreenLight
                                            )

                                            // Action 4: Edit (تعديل)
                                            AssistButton(
                                                onClick = {
                                                    selectedSupplierForEdit = supplier
                                                    supplierFormName = supplier.name
                                                    supplierFormPhone = supplier.phone
                                                    supplierFormRegion = supplier.region
                                                    showAddSupplierDialog = true
                                                },
                                                icon = Icons.Default.Edit,
                                                text = "تعديل",
                                                tint = PalWhiteMuted
                                            )

                                            // Action 5: Delete (حذف)
                                            AssistButton(
                                                onClick = {
                                                    selectedSupplierForEdit = supplier
                                                    showDeleteConfirm = true
                                                },
                                                icon = Icons.Default.Delete,
                                                text = "حذف",
                                                tint = PalRedNormal
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // Purchases List with advanced search box supporting: Supplier name, phone, operation ID, date, amount, payment method
                    val filteredPurchases = remember(allPurchasesList, suppliersList, purchaseSearchQuery) {
                        allPurchasesList.filter { p ->
                            val sup = suppliersList.find { it.id == p.supplierId }
                            val nameMatch = sup?.name?.contains(purchaseSearchQuery, ignoreCase = true) == true
                            val phoneMatch = sup?.phone?.contains(purchaseSearchQuery) == true
                            val idMatch = p.id.toString() == purchaseSearchQuery.trim()
                            val dateMatch = p.date.contains(purchaseSearchQuery)
                            val methodMatch = p.paymentMethod.contains(purchaseSearchQuery)
                            val amountMatch = p.totalAmount.toString().contains(purchaseSearchQuery) || p.paidAmount.toString().contains(purchaseSearchQuery) || p.debtRemaining.toString().contains(purchaseSearchQuery)
                            
                            purchaseSearchQuery.isEmpty() || nameMatch || phoneMatch || idMatch || dateMatch || methodMatch || amountMatch
                        }
                    }

                    OutlinedTextField(
                        value = purchaseSearchQuery,
                        onValueChange = { purchaseSearchQuery = it },
                        modifier = Modifier.fillMaxWidth().testTag("purchase_search_bar"),
                        placeholder = { Text("بحث متقدم (مورد، هاتف، رقم، تاريخ، مبلغ، سداد)...", color = PalWhiteMuted, fontSize = 12.sp) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "بحث", tint = PalGreenLight) },
                        trailingIcon = {
                            if (purchaseSearchQuery.isNotEmpty()) {
                                IconButton(onClick = { purchaseSearchQuery = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = "مسح", tint = PalWhiteMuted)
                                }
                            }
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = PalWhiteSoft,
                            focusedBorderColor = PalGreenLight,
                            unfocusedBorderColor = PalBlackLight,
                            focusedContainerColor = PalBlackDark,
                            unfocusedContainerColor = PalBlackDark
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )

                    if (filteredPurchases.isEmpty()) {
                        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text(if (purchaseSearchQuery.isEmpty()) "لا توجد فواتير مشتريات وتوريد مسجلة حاليا" else "لا توجد نتائج مطابقة للبحث السريع", color = PalWhiteMuted)
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(filteredPurchases) { purchase ->
                                val sup = suppliersList.find { it.id == purchase.supplierId }
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = PalBlackNormal),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            viewingPurchase = purchase
                                            showPurchaseDetailsDialog = true
                                        }
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("سند شراء #${purchase.id}", color = PalWhiteMuted, fontSize = 11.sp)
                                            Text(purchase.date, color = PalWhiteMuted, fontSize = 11.sp)
                                        }

                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text("المورد: ${sup?.name ?: "مورد مجهول"}", color = PalWhitePure, fontWeight = FontWeight.Bold, fontSize = 15.sp)

                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column {
                                                Text(if (purchase.totalAmountYer > 0.0 && purchase.totalAmountSar > 0.0) "إجمالي (متعدد)" else "إجمالي الفاتورة", color = PalWhiteMuted, fontSize = 11.sp)
                                                Text(if (purchase.totalAmountYer > 0.0 && purchase.totalAmountSar > 0.0) "🇾🇪 ${purchase.totalAmountYer.toInt()}\n🇸🇦 ${purchase.totalAmountSar.toInt()}" else Helpers.formatWithCurrency(purchase.totalAmount, purchase.currency), color = PalWhitePure, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                            }
                                            Column {
                                                Text("المدفوع للمورد", color = PalWhiteMuted, fontSize = 11.sp)
                                                Text(if (purchase.totalAmountYer > 0.0 && purchase.totalAmountSar > 0.0) "🇾🇪 ${purchase.paidAmountYer.toInt()}\n🇸🇦 ${purchase.paidAmountSar.toInt()}" else Helpers.formatWithCurrency(purchase.paidAmount, purchase.currency), color = PalGreenLight, fontSize = 11.sp)
                                            }
                                            Column(horizontalAlignment = Alignment.End) {
                                                Text("الآجل علينا متبقي", color = PalWhiteMuted, fontSize = 11.sp)
                                                Text(if (purchase.totalAmountYer > 0.0 && purchase.totalAmountSar > 0.0) "🇾🇪 ${purchase.debtRemainingYer.toInt()}\n🇸🇦 ${purchase.debtRemainingSar.toInt()}" else Helpers.formatWithCurrency(purchase.debtRemaining, purchase.currency), color = if (purchase.debtRemaining > 0) PalRedLight else PalWhitePure, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(10.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("انقر للاطلاع والتصدير 📋", color = PalWhiteMuted, fontSize = 11.sp)
                                            Row {
                                                IconButton(onClick = {
                                                    editingPurchaseId = purchase.id
                                                    selectedSupplierForPurchase = suppliersList.find { it.id == purchase.supplierId }
                                                    val itemsForThisPurchase = allPurchaseItems.filter { it.purchaseId == purchase.id }
                                                    val loadedItems = itemsForThisPurchase.map { pi ->
                                                        val invItem = inventoryItems.find { it.id == pi.itemId } ?: com.example.data.InventoryItem(id = pi.itemId, name = pi.itemName, quantity = pi.quantity, buyPrice = pi.unitPrice, sellPrice = 0.0, lowStockThreshold = 5.0)
                                                        Triple(invItem, pi.quantity, pi.unitPrice)
                                                    }
                                                    newPurchaseItems.clear()
                                                    newPurchaseItems.addAll(loadedItems)
                                                    paidAmountInput = purchase.paidAmount.toString()
                                                    purchasePaymentMethod = purchase.paymentMethod
                                                    deedDateInput = purchase.date
                                                    isAddingPurchase = true
                                                }) {
                                                    Icon(Icons.Default.Edit, contentDescription = "تعديل الفاتورة", tint = PalGreenLight)
                                                }
                                                IconButton(onClick = {
                                                    purchaseToVoid = purchase
                                                    showVoidConfirm = true
                                                }) {
                                                    Icon(Icons.Default.Delete, contentDescription = "إلغاء المشتريات", tint = PalRedLight)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // --- Add / Edit Supplier Dialog ---
    if (showAddSupplierDialog) {
        AlertDialog(
            onDismissRequest = { showAddSupplierDialog = false },
            title = { Text(if (selectedSupplierForEdit == null) "إضافة مورد جديد" else "تعديل بيانات المورد", color = PalWhitePure, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Right) },
            text = {
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = supplierFormName,
                        onValueChange = { supplierFormName = it },
                        label = { Text("اسم المورد المسجل", color = PalWhiteMuted) },
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PalGreenLight, unfocusedBorderColor = PalBlackLight),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = supplierFormPhone,
                        onValueChange = { supplierFormPhone = it },
                        label = { Text("رقم هاتفه المعتمد", color = PalWhiteMuted) },
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PalGreenLight, unfocusedBorderColor = PalBlackLight),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = supplierFormRegion,
                        onValueChange = { supplierFormRegion = it },
                        label = { Text("المنطقة أو المحافظة", color = PalWhiteMuted) },
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PalGreenLight, unfocusedBorderColor = PalBlackLight),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (selectedSupplierForEdit != null) {
                        Button(
                            onClick = {
                                showDeleteConfirm = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PalRedNormal)
                        ) {
                            Text("حذف المورد", color = PalWhitePure)
                        }
                    }
                    Button(
                        onClick = {
                            if (supplierFormName.trim().isEmpty()) {
                                android.widget.Toast.makeText(context, "الرجاء إدخال اسم المورد!", android.widget.Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            if (selectedSupplierForEdit == null) {
                                viewModel.createSupplier(supplierFormName, supplierFormPhone, supplierFormRegion)
                            } else {
                                viewModel.updateSupplier(selectedSupplierForEdit!!.copy(name = supplierFormName, phone = supplierFormPhone, region = supplierFormRegion))
                            }
                            showAddSupplierDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PalGreenNormal)
                    ) {
                        Text("حفظ", color = PalWhitePure)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddSupplierDialog = false }) {
                    Text("إلغاء", color = PalWhiteMuted)
                }
            },
            containerColor = PalBlackNormal
        )
    }

    // --- Supplier Product Selection Picker ---
    if (showProductSelectionDialog) {
        AlertDialog(
            onDismissRequest = { showProductSelectionDialog = false },
            title = { Text("إدراج صنف توريد قات", color = PalWhitePure, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Right) },
            text = {
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    var isCustomItem by remember { mutableStateOf(false) }
                    var customItemNameInput by remember { mutableStateOf("") }
                    var customItemSellPriceInput by remember { mutableStateOf("") }
                    var customItemNumberInput by remember { mutableStateOf("") }
                    var pickedProd by remember { mutableStateOf<InventoryItem?>(null) }
                    var supplyQty by remember { mutableStateOf("10") }
                    var supplyBuyPrice by remember { mutableStateOf("") }
                    var customItemCurrency by remember { mutableStateOf("ريال يمني") }

                    // Toggle row
                    val btnBgColor1 = if (!isCustomItem) PalGreenNormal else PalBlackLight
                    val btnBgColor2 = if (isCustomItem) PalGreenNormal else PalBlackLight
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { isCustomItem = false },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = btnBgColor1
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("اختيار صنف موجود", fontSize = 11.sp, color = Color.White)
                        }
                        Button(
                            onClick = { isCustomItem = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = btnBgColor2
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("إدخال صنف جديد يدوياً", fontSize = 11.sp, color = Color.White)
                        }
                    }

                    if (!isCustomItem) {
                        Text("اختر الصنف لتوريده للمخزن:", color = PalWhiteMuted, fontSize = 12.sp)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(110.dp)
                                .border(1.dp, PalBlackLight)
                                .verticalScroll(rememberScrollState())
                        ) {
                            Column {
                                inventoryItems.forEach { prod ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(if (pickedProd == prod) PalGreenDark else Color.Transparent)
                                            .clickable {
                                                pickedProd = prod
                                                supplyBuyPrice = prod.buyPrice.toString()
                                            }
                                            .padding(10.dp)
                                    ) {
                                        Text(prod.name, color = PalWhitePure, fontSize = 13.sp)
                                    }
                                    Divider(color = PalBlackLight)
                                }
                            }
                        }
                    } else {
                        val currentQatTypes = remember {
                            com.example.util.BrandingManager.qatTypes.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                        }
                        OutlinedTextField(
                            value = customItemNameInput,
                            onValueChange = { customItemNameInput = it },
                            label = { Text("اسم الصنف الجديد (أمثلة: ${com.example.util.BrandingManager.qatTypes})", color = PalWhiteMuted) },
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PalGreenLight, unfocusedBorderColor = PalBlackLight, focusedTextColor = PalWhitePure, unfocusedTextColor = PalWhiteSoft),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (currentQatTypes.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("أنواع القات المتاحة:", color = PalWhiteMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Row(
                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                currentQatTypes.forEach { type ->
                                    Box(
                                        modifier = Modifier
                                            .border(1.dp, PalGreenLight.copy(0.5f), RoundedCornerShape(12.dp))
                                            .background(if (customItemNameInput == type) PalGreenDark else PalBlackDark, RoundedCornerShape(12.dp))
                                            .clickable { customItemNameInput = type }
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(type, color = PalWhitePure, fontSize = 10.sp)
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = customItemNumberInput,
                            onValueChange = { customItemNumberInput = it },
                            label = { Text("الرقم", color = PalWhiteMuted) },
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PalGreenLight, unfocusedBorderColor = PalBlackLight, focusedTextColor = PalWhitePure, unfocusedTextColor = PalWhiteSoft),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("عملة سعر الشراء للرأس/الحبة:", color = PalWhiteMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("ريال يمني", "ريال سعودي").forEach { curr ->
                                Button(
                                    onClick = { customItemCurrency = curr },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (customItemCurrency == curr) PalGreenNormal else PalBlackLight
                                    ),
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(curr, fontSize = 11.sp, color = Color.White)
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = supplyQty,
                        onValueChange = { supplyQty = it },
                        label = { Text("الكمية المستلمة الموردة (حبة)", color = PalWhiteMuted) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PalGreenLight, unfocusedBorderColor = PalBlackLight, focusedTextColor = PalWhitePure, unfocusedTextColor = PalWhiteSoft),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = supplyBuyPrice,
                        onValueChange = { supplyBuyPrice = it },
                        label = { Text(if (isCustomItem) "سعر شراء الحبة (ريال)" else "سعر شراء الحبة (ريال)", color = PalWhiteMuted) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PalGreenLight, unfocusedBorderColor = PalBlackLight, focusedTextColor = PalWhitePure, unfocusedTextColor = PalWhiteSoft),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            val qty = supplyQty.toDoubleOrNull() ?: 0.0
                            val bPrice = supplyBuyPrice.toDoubleOrNull() ?: 0.0
                            if (qty <= 0.0 || bPrice <= 0.0) {
                                android.widget.Toast.makeText(context, "الرجاء كتابة كمية وسعر شراء أكبر من الصفر!", android.widget.Toast.LENGTH_SHORT).show()
                                return@Button
                            }

                            if (!isCustomItem) {
                                if (pickedProd != null) {
                                    newPurchaseItems.add(Triple(pickedProd!!, qty, bPrice))
                                    showProductSelectionDialog = false
                                } else {
                                    android.widget.Toast.makeText(context, "يرجى تحديد الصنف أولاً!", android.widget.Toast.LENGTH_SHORT).show()
                                }
                            } else {
                                if (customItemNameInput.trim().isEmpty()) {
                                    android.widget.Toast.makeText(context, "يرجى كتابة اسم الصنف الجديد!", android.widget.Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                                val sPrice = 0.0
                                scope.launch {
                                    val newItem = InventoryItem(
                                        id = 0,
                                        name = customItemNameInput.trim(),
                                        quantity = 0.0,
                                        buyPrice = bPrice,
                                        sellPrice = sPrice,
                                        lowStockThreshold = 5.0,
                                        buyPriceCurrency = customItemCurrency,
                                        itemNumber = customItemNumberInput.trim(),
                                        supplierId = selectedSupplierForPurchase?.id ?: 0,
                                        supplierName = selectedSupplierForPurchase?.name ?: ""
                                    )
                                    val generatedId = viewModel.saveInventoryItemDirectly(newItem)
                                    val completeItem = newItem.copy(id = generatedId)
                                    newPurchaseItems.add(Triple(completeItem, qty, bPrice))
                                    showProductSelectionDialog = false
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PalGreenNormal),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("إدراج بفاتورة التوريد", color = PalWhitePure)
                    }
                }
            },
            confirmButton = {},
            containerColor = PalBlackNormal
        )
    }

    // --- Details Viewing Dialog ---
    if (showPurchaseDetailsDialog && viewingPurchase != null) {
        val sup = suppliersList.find { it.id == viewingPurchase!!.supplierId }
        val totalYer = if (viewingPurchase!!.totalAmountYer > 0.0) viewingPurchase!!.totalAmountYer else if (viewingPurchase!!.currency.contains("يمني")) viewingPurchase!!.totalAmount else 0.0
        val totalSar = if (viewingPurchase!!.totalAmountSar > 0.0) viewingPurchase!!.totalAmountSar else if (viewingPurchase!!.currency.contains("سعودي")) viewingPurchase!!.totalAmount else 0.0
        val paidYer = if (viewingPurchase!!.totalAmountYer > 0.0) viewingPurchase!!.paidAmountYer else if (viewingPurchase!!.currency.contains("يمني")) viewingPurchase!!.paidAmount else 0.0
        val paidSar = if (viewingPurchase!!.totalAmountSar > 0.0) viewingPurchase!!.paidAmountSar else if (viewingPurchase!!.currency.contains("سعودي")) viewingPurchase!!.paidAmount else 0.0
        val debtYer = if (viewingPurchase!!.totalAmountYer > 0.0) viewingPurchase!!.debtRemainingYer else if (viewingPurchase!!.currency.contains("يمني")) viewingPurchase!!.debtRemaining else 0.0
        val debtSar = if (viewingPurchase!!.totalAmountSar > 0.0) viewingPurchase!!.debtRemainingSar else if (viewingPurchase!!.currency.contains("سعودي")) viewingPurchase!!.debtRemaining else 0.0

        val yerDetailsItems = viewingPurchaseItems.filter { it.currency.contains("يمني") || (!it.currency.contains("سعودي") && viewingPurchase!!.currency.contains("يمني")) }
        val sarDetailsItems = viewingPurchaseItems.filter { it.currency.contains("سعودي") || (!it.currency.contains("يمني") && viewingPurchase!!.currency.contains("سعودي")) }

        val msg = buildString {
            val bAppName = com.example.util.BrandingManager.appName.ifEmpty { "وكالة طوفان الأقصى" }
            val bAgencyName = com.example.util.BrandingManager.agencyName.ifEmpty { "لأجود أنواع القات الصعدي" }
            val bOwnerName = com.example.util.BrandingManager.ownerName.ifEmpty { "أحمد منصور" }
            appendLine("★ $bAppName $bAgencyName ★")
            val isRet = viewingPurchase!!.totalAmount < 0 || viewingPurchase!!.paymentMethod.startsWith("مرتجع")
            val docType = if (isRet) "سند مرتجع بضاعة" else "أمر توريد بضاعة صعدي"
            appendLine("$docType")
            val supRegionSuffix = if (sup != null && sup.region.isNotEmpty()) " (${sup.region})" else ""
            appendLine("المورد: ${sup?.name ?: "مورد مجهول"}$supRegionSuffix")
            appendLine("مستند رقم: #${viewingPurchase!!.id}")
            appendLine("التاريخ والوقت: ${viewingPurchase!!.date}")
            appendLine("-------------------------")
            
            if (yerDetailsItems.isNotEmpty()) {
                appendLine("🔺 أصناف بالريال اليمني 🇾🇪:")
                yerDetailsItems.forEach { item ->
                    appendLine("  • ${item.itemName} x ${Helpers.formatQuantity(item.quantity)} حبة = ${Helpers.formatWithCurrency(item.quantity * item.unitPrice, "ريال يمني")}")
                }
            }
            if (sarDetailsItems.isNotEmpty()) {
                appendLine("🔷 أصناف بالريال السعودي 🇸🇦:")
                sarDetailsItems.forEach { item ->
                    appendLine("  • ${item.itemName} x ${Helpers.formatQuantity(item.quantity)} حبة = ${Helpers.formatWithCurrency(item.quantity * item.unitPrice, "ريال سعودي")}")
                }
            }
            appendLine("-------------------------")
            
            if (totalYer > 0.0 || totalSar > 0.0) {
                if (totalYer > 0.0) {
                    appendLine("🇾🇪 بالريال اليمني:")
                    appendLine("  • الإجمالي الصافي: ${Helpers.formatWithCurrency(totalYer, "ريال يمني")}")
                    appendLine("  • المدفوع نقداً: ${Helpers.formatWithCurrency(paidYer, "ريال يمني")}")
                    val statusSuffix = if (debtYer < 0.0) " (فائض زائد لنا)" else ""
                    appendLine("  • المتبقي علينا: ${Helpers.formatWithCurrency(debtYer, "ريال يمني")}$statusSuffix")
                    if (viewingPurchase!!.paymentMethodYer.isNotEmpty()) {
                        appendLine("  • تفاصيل السداد: ${viewingPurchase!!.paymentMethodYer}")
                    }
                }
                if (totalSar > 0.0) {
                    appendLine("🇸🇦 بالريال السعودي:")
                    appendLine("  • الإجمالي الصافي: ${Helpers.formatWithCurrency(totalSar, "ريال سعودي")}")
                    appendLine("  • المدفوع نقداً: ${Helpers.formatWithCurrency(paidSar, "ريال سعودي")}")
                    val statusSuffix = if (debtSar < 0.0) " (فائض زائد لنا)" else ""
                    appendLine("  • المتبقي علينا: ${Helpers.formatWithCurrency(debtSar, "ريال سعودي")}$statusSuffix")
                    if (viewingPurchase!!.paymentMethodSar.isNotEmpty()) {
                        appendLine("  • تفاصيل السداد: ${viewingPurchase!!.paymentMethodSar}")
                    }
                }
            } else {
                val dispTotal = if (totalSar > 0.0) totalSar else totalYer
                val dispPaid = if (totalSar > 0.0) paidSar else paidYer
                val dispDebt = if (totalSar > 0.0) debtSar else debtYer
                val dispCurr = if (totalSar > 0.0) "ريال سعودي" else "ريال يمني"
                appendLine("المجموع الإجمالي: ${Helpers.formatWithCurrency(dispTotal, dispCurr)}")
                appendLine("المدفوع نقداً للمورد: ${Helpers.formatWithCurrency(dispPaid, dispCurr)}")
                appendLine("الرصيد الآجل المتبقي: ${Helpers.formatWithCurrency(dispDebt, dispCurr)}")
            }
            appendLine("-------------------------")
            appendLine("البيان الكلي: ${viewingPurchase!!.paymentMethod}")
            appendLine("-------------------------")
            appendLine("صاحب الوكالة: $bOwnerName")
        }

        AlertDialog(
            onDismissRequest = { showPurchaseDetailsDialog = false },
            title = { Text("تفاصيل المستند #${viewingPurchase!!.id}", color = PalWhitePure, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Right) },
            text = {
                Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("المورد: ${sup?.name ?: "مورد مجهول"}", color = PalWhitePure, fontWeight = FontWeight.Bold)
                    Text("التاريخ والوقت: ${viewingPurchase!!.date}", color = PalWhiteMuted, fontSize = 12.sp)
                    Divider(color = PalBlackLight)

                    if (yerDetailsItems.isNotEmpty()) {
                        Text("🔺 الأصناف بالريال اليمني 🇾🇪:", color = PalGreenLight, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
                        yerDetailsItems.forEach { item ->
                            Row(modifier = Modifier.fillMaxWidth().padding(start = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("• " + item.itemName, color = PalWhitePure, fontSize = 12.sp)
                                Text("${Helpers.formatQuantity(item.quantity)} حبة x ${Helpers.formatWithCurrency(item.unitPrice, "ريال يمني")}", color = PalWhiteSoft, fontSize = 12.sp)
                            }
                        }
                    }

                    if (sarDetailsItems.isNotEmpty()) {
                        Text("🔷 الأصناف بالريال السعودي 🇸🇦:", color = PalGoldCalligraphy, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
                        sarDetailsItems.forEach { item ->
                            Row(modifier = Modifier.fillMaxWidth().padding(start = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("• " + item.itemName, color = PalWhitePure, fontSize = 12.sp)
                                Text("${Helpers.formatQuantity(item.quantity)} حبة x ${Helpers.formatWithCurrency(item.unitPrice, "ريال سعودي")}", color = PalWhiteSoft, fontSize = 12.sp)
                            }
                        }
                    }

                    Divider(color = PalBlackLight)

                    Text("💳 سجل وقيود سداد الدفعات والبيان:", color = PalWhiteMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    val rawMethod = viewingPurchase!!.paymentMethod
                    val logs = rawMethod.split("|").map { it.trim() }.filter { it.isNotEmpty() }
                    if (logs.isNotEmpty()) {
                        logs.forEach { log ->
                            Text("  • $log", color = PalGreenLight, fontSize = 11.sp)
                        }
                    } else {
                        Text("  • لا توجد عمليات تسديد مسجلة حتى الآن لهذا السند.", color = Color.Gray, fontSize = 11.sp)
                    }

                    Divider(color = PalBlackLight)

                    if (totalYer > 0.0 || totalSar > 0.0) {
                        Text("القيم الإجمالية بالتفصيل والفرز مستقلين:", color = PalGoldCalligraphy, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        if (totalYer > 0.0) {
                            Text("🇾🇪 ريال يمني:", color = PalWhitePure, fontWeight = FontWeight.Bold)
                            Text("  إجمالي يمني: ${Helpers.formatWithCurrency(totalYer, "ريال يمني")}", color = PalWhitePure, fontSize = 12.sp)
                            Text("  مدفوع يمني: ${Helpers.formatWithCurrency(paidYer, "ريال يمني")}", color = PalGreenLight, fontSize = 12.sp)
                            val remainingLabel = if (debtYer < 0.0) "رصيد زائد لنا عند المورد" else "متبقي علينا"
                            Text("  $remainingLabel: ${Helpers.formatWithCurrency(java.lang.Math.abs(debtYer), "ريال يمني")}", color = if (debtYer > 0) PalRedLight else PalWhitePure, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        if (totalSar > 0.0) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("🇸🇦 ريال سعودي:", color = PalWhitePure, fontWeight = FontWeight.Bold)
                            Text("  إجمالي سعودي: ${Helpers.formatWithCurrency(totalSar, "ريال سعودي")}", color = PalWhitePure, fontSize = 12.sp)
                            Text("  مدفوع سعودي: ${Helpers.formatWithCurrency(paidSar, "ريال سعودي")}", color = PalGreenLight, fontSize = 12.sp)
                            val remainingLabel = if (debtSar < 0.0) "رصيد زائد لنا عند المورد" else "متبقي علينا"
                            Text("  $remainingLabel: ${Helpers.formatWithCurrency(java.lang.Math.abs(debtSar), "ريال سعودي")}", color = if (debtSar > 0) PalRedLight else PalWhitePure, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        val dispTotal = if (totalSar > 0.0) totalSar else totalYer
                        val dispPaid = if (totalSar > 0.0) paidSar else paidYer
                        val dispDebt = if (totalSar > 0.0) debtSar else debtYer
                        val dispCurr = if (totalSar > 0.0) "ريال سعودي" else "ريال يمني"
                        Text("المجموع الإجمالي: ${Helpers.formatWithCurrency(dispTotal, dispCurr)}", color = PalGreenLight, fontWeight = FontWeight.Bold)
                        Text("المدفوع نقداً للمورد: ${Helpers.formatWithCurrency(dispPaid, dispCurr)}", color = PalWhiteSoft)
                        Text("الرصيد الآجل المتبقي ديون للمورد: ${Helpers.formatWithCurrency(dispDebt, dispCurr)}", color = if (dispDebt > 0) PalRedLight else PalWhitePure)
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Button(
                            onClick = {
                                val headers = listOf("الصنف المورد", "الكمية", "سعر الوحدة", "العملة", "الإجمالي")
                                val rows = mutableListOf<List<String>>()
                                if (yerDetailsItems.isNotEmpty()) {
                                    yerDetailsItems.forEach {
                                        rows.add(listOf(it.itemName, "${Helpers.formatQuantity(it.quantity)} حبة", Helpers.formatMoney(it.unitPrice), "ريال يمني", Helpers.formatWithCurrency(it.quantity * it.unitPrice, "ريال يمني")))
                                    }
                                }
                                if (sarDetailsItems.isNotEmpty()) {
                                    sarDetailsItems.forEach {
                                        rows.add(listOf(it.itemName, "${Helpers.formatQuantity(it.quantity)} حبة", Helpers.formatMoney(it.unitPrice), "ريال سعودي", Helpers.formatWithCurrency(it.quantity * it.unitPrice, "ريال سعودي")))
                                    }
                                }

                                val totalsMap = mutableMapOf<String, String>()
                                if (totalYer > 0.0 || totalSar > 0.0) {
                                    if (totalYer > 0.0) {
                                        totalsMap["إجمالي التوريد الصافي بالريال اليمني"] = Helpers.formatWithCurrency(totalYer, "ريال يمني")
                                        totalsMap["المدفوع بالريال اليمني"] = Helpers.formatWithCurrency(paidYer, "ريال يمني")
                                        val labelStr = if (debtYer < 0.0) "الرصيد الزائد لنا باليمني" else "المتبقي علينا باليمني"
                                        totalsMap[labelStr] = Helpers.formatWithCurrency(java.lang.Math.abs(debtYer), "ريال يمني")
                                    }
                                    if (totalSar > 0.0) {
                                        totalsMap["-----------------------"] = "-----------------------"
                                        totalsMap["إجمالي التوريد الصافي بالريال السعودي"] = Helpers.formatWithCurrency(totalSar, "ريال سعودي")
                                        totalsMap["المدفوع بالريال السعودي"] = Helpers.formatWithCurrency(paidSar, "ريال سعودي")
                                        val labelStr = if (debtSar < 0.0) "الرصيد الزائد لنا بالسعودي" else "المتبقي علينا بالسعودي"
                                        totalsMap[labelStr] = Helpers.formatWithCurrency(java.lang.Math.abs(debtSar), "ريال سعودي")
                                    }
                                } else {
                                    val dispTotal = if (totalSar > 0.0) totalSar else totalYer
                                    val dispPaid = if (totalSar > 0.0) paidSar else paidYer
                                    val dispDebt = if (totalSar > 0.0) debtSar else debtYer
                                    val dispCurr = if (totalSar > 0.0) "ريال سعودي" else "ريال يمني"
                                    totalsMap["قيمة البضائع والتوريد الكلية"] = Helpers.formatWithCurrency(dispTotal, dispCurr)
                                    totalsMap["المبلغ المدفوع للمورد"] = Helpers.formatWithCurrency(dispPaid, dispCurr)
                                    totalsMap["المتبقي للدائن في الذمة"] = Helpers.formatWithCurrency(dispDebt, dispCurr)
                                }

                                Helpers.generatePdfAndShare(
                                    context = context,
                                    title = "أمر توريد بضاعة صعدي - مستند رقم #${viewingPurchase!!.id}",
                                    headers = headers,
                                    rows = rows,
                                    totals = totalsMap
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PalRedNormal),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                        ) {
                            Text("PDF", color = PalWhitePure, fontSize = 11.sp)
                        }

                        Button(
                            onClick = {
                                Helpers.shareViaWhatsApp(context, sup?.phone ?: "", msg)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PalGreenNormal),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                        ) {
                            Text("واتساب", color = PalWhitePure, fontSize = 11.sp)
                        }

                        Button(
                            onClick = {
                                Helpers.shareViaSMS(context, sup?.phone ?: "", msg)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2196F3)),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                        ) {
                            Text("SMS", color = PalWhitePure, fontSize = 11.sp)
                        }

                        Button(
                            onClick = {
                                bluetoothPrintText = msg
                                showBluetoothPrintTrigger = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PalGoldCalligraphy),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                        ) {
                            Text("طباعة 🖨️", color = PalWhitePure, fontSize = 11.sp)
                        }
                    }
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            editPurchasePaidAmount = viewingPurchase!!.paidAmount.toString()
                            editPurchasePaymentMethod = viewingPurchase!!.paymentMethod
                            showEditPurchaseDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PalGreenNormal)
                    ) {
                        Text("تعديل فاتورة الشراء ✏️", color = PalWhitePure, fontSize = 12.sp)
                    }
                    TextButton(onClick = { showPurchaseDetailsDialog = false }) {
                        Text("إغلاق", color = PalWhiteMuted)
                    }
                }
            },
            containerColor = PalBlackNormal
        )
    }

    // --- Edit Purchase Invoice Dialog ---
    if (showEditPurchaseDialog && viewingPurchase != null) {
        val sup = suppliersList.find { it.id == viewingPurchase!!.supplierId }
        AlertDialog(
            onDismissRequest = { showEditPurchaseDialog = false },
            title = {
                Text(
                    text = "تعديل فاتورة الشراء رقم #${viewingPurchase!!.id}",
                    color = PalWhitePure,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Right
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "المورد: ${sup?.name ?: "مورد مجهول"}",
                        color = PalWhiteMuted,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "إجمالي قيمة الفاتورة: ${Helpers.formatMoney(viewingPurchase!!.totalAmount)}",
                        color = PalWhitePure,
                        fontWeight = FontWeight.Bold
                    )

                    OutlinedTextField(
                        value = editPurchasePaidAmount,
                        onValueChange = { editPurchasePaidAmount = it },
                        label = { Text("المبلغ المدفوع للمورد (ريال)", color = PalWhiteMuted) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = PalWhitePure,
                            unfocusedTextColor = PalWhiteSoft,
                            focusedBorderColor = PalGreenLight,
                            unfocusedBorderColor = PalBlackLight
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("طريقة التحصيل / الدفع:", color = PalWhiteSoft, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    val purchasePaymentMethods = listOf("نقداً", "آجل", "إيداع", "تحويل")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        purchasePaymentMethods.forEach { method ->
                            val isSel = editPurchasePaymentMethod == method
                            val bg = if (isSel) PalGreenNormal else PalBlackLight
                            val fg = if (isSel) Color.White else Color.Gray
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(bg)
                                    .clickable { editPurchasePaymentMethod = method }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(method, color = fg, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val newPaid = editPurchasePaidAmount.toDoubleOrNull() ?: 0.0
                        viewModel.updateSupplierPurchase(
                            purchaseId = viewingPurchase!!.id,
                            newPaidAmount = newPaid,
                            newPaymentMethod = editPurchasePaymentMethod
                        )
                        showEditPurchaseDialog = false
                        showPurchaseDetailsDialog = false
                        android.widget.Toast.makeText(context, "تم تعديل فاتورة الشراء وتعديل حسابات المورد بنجاح", android.widget.Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PalGreenNormal)
                ) {
                    Text("حفظ التعديلات", color = PalWhitePure)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditPurchaseDialog = false }) {
                    Text("إلغاء", color = PalWhiteMuted)
                }
            },
            containerColor = PalBlackNormal
        )
    }

    // --- Void Purchase Dialog ---
    if (showVoidConfirm && purchaseToVoid != null) {
        val isReturn = purchaseToVoid!!.totalAmount < 0.0 || purchaseToVoid!!.paymentMethod.startsWith("مرتجع")
        val titleText = if (isReturn) "تأكيد حذف وإلغاء سند مرتجع البضاعة" else "تأكيد حذف وإلغاء سند توريد البضاعة"
        val bodyText = if (isReturn) {
            "هل أنت متأكد من رغبتك في حذف وإلغاء سند المرتجع رقم #${purchaseToVoid!!.id}؟ سيتم إعادة الكميات إلى المخازن تلقائياً وتسوية حساب المورد المالي."
        } else {
            "هل أنت متأكد من رغبتك في حذف وإلغاء سند التوريد رقم #${purchaseToVoid!!.id}؟ سيتم إسقاط الكميات المضافة للمخازن تلقائياً وتسوية حساب المورد المالي."
        }
        AlertDialog(
            onDismissRequest = { showVoidConfirm = false },
            title = { Text(titleText, color = PalWhitePure, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Right, fontWeight = FontWeight.Bold) },
            text = { Text(bodyText, color = PalWhiteMuted, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Right) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.voidPurchase(purchaseToVoid!!.id)
                        showVoidConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PalRedNormal)
                ) {
                    Text("نعم، تأكيد الحذف", color = PalWhitePure, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showVoidConfirm = false }) {
                    Text("تراجع", color = PalWhiteMuted)
                }
            },
            containerColor = PalBlackNormal
        )
    }

    // --- Edit Purchase Item Dialog ---
    if (showEditPurchaseItemDialog && editingSupplierPurchaseItemState != null) {
        AlertDialog(
            onDismissRequest = { showEditPurchaseItemDialog = false },
            title = {
                Text(
                    text = "تعديل صنف توريد المخزون",
                    color = PalWhitePure,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Right,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = editPurchaseItemNameInput,
                        onValueChange = { editPurchaseItemNameInput = it },
                        label = { Text("اسم الصنف", color = PalWhiteMuted) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PalGreenLight,
                            unfocusedBorderColor = PalBlackLight,
                            focusedTextColor = PalWhitePure,
                            unfocusedTextColor = PalWhiteSoft
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = editPurchaseItemQtyInput,
                        onValueChange = { editPurchaseItemQtyInput = it },
                        label = { Text("العدد المستورد (الكمية)", color = PalWhiteMuted) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PalGreenLight,
                            unfocusedBorderColor = PalBlackLight,
                            focusedTextColor = PalWhitePure,
                            unfocusedTextColor = PalWhiteSoft
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = editPurchaseItemPriceInput,
                        onValueChange = { editPurchaseItemPriceInput = it },
                        label = { Text("سعر الحبة (ريال)", color = PalWhiteMuted) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PalGreenLight,
                            unfocusedBorderColor = PalBlackLight,
                            focusedTextColor = PalWhitePure,
                            unfocusedTextColor = PalWhiteSoft
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = editPurchaseItemNumberInput,
                        onValueChange = { editPurchaseItemNumberInput = it },
                        label = { Text("الرقم", color = PalWhiteMuted) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PalGreenLight,
                            unfocusedBorderColor = PalBlackLight,
                            focusedTextColor = PalWhitePure,
                            unfocusedTextColor = PalWhiteSoft
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val qValue = editPurchaseItemQtyInput.toDoubleOrNull() ?: 0.0
                        val pValue = editPurchaseItemPriceInput.toDoubleOrNull() ?: 0.0
                        viewModel.editSupplierPurchaseItem(
                            purchaseItemId = editingSupplierPurchaseItemState!!.id,
                            newItemName = editPurchaseItemNameInput.trim(),
                            newQuantity = qValue,
                            newUnitPrice = pValue,
                            newItemNumber = editPurchaseItemNumberInput.trim()
                        )
                        showEditPurchaseItemDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PalGreenNormal)
                ) {
                    Text("حفظ التغييرات والتحديث الفوري", color = PalWhitePure, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditPurchaseItemDialog = false }) {
                    Text("إلغاء", color = PalWhiteMuted)
                }
            },
            containerColor = PalBlackNormal
        )
    }

    if (showDeleteConfirm && selectedSupplierForEdit != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = {
                Text(
                    text = "تأكيد حذف المورد",
                    color = PalWhitePure,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Right
                )
            },
            text = {
                Text(
                    text = "هل أنت متأكد من رغبتك في حذف المورد (${selectedSupplierForEdit!!.name}) نهائياً؟ سيتم مسح حساب المورد السحابي وكل السجلات المالية المرتبطة به.",
                    color = PalWhiteSoft,
                    fontSize = 14.sp,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Right
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteSupplier(selectedSupplierForEdit!!)
                        showDeleteConfirm = false
                        showAddSupplierDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PalRedNormal),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("تأكيد الحذف", color = PalWhitePure, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteConfirm = false }
                ) {
                    Text("إلغاء", color = PalWhiteMuted, fontWeight = FontWeight.Normal)
                }
            },
            containerColor = PalBlackNormal
        )
    }

    if (showSupplierReportsDialog) {
        val todayStr = Helpers.getCurrentDate()
        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
        val todayTime = sdf.parse(todayStr)?.time ?: 0L
        val isWeekly: (String) -> Boolean = { dateStr ->
            val itemDate = dateStr.take(10)
            try {
                val itemTime = sdf.parse(itemDate)?.time ?: 0L
                val diff = todayTime - itemTime
                diff in 0..(7L * 24 * 60 * 60 * 1000)
            } catch (e: Exception) {
                false
            }
        }

        val periodPurchases = when (selectedSupplierReportPeriod) {
            "يومي" -> allPurchasesList.filter { it.date.startsWith(todayStr) }
            "أسبوعي" -> allPurchasesList.filter { isWeekly(it.date) }
            "شهري" -> allPurchasesList.filter { it.date.startsWith(todayStr.substring(0, 7)) }
            "سنوي" -> allPurchasesList.filter { it.date.startsWith(todayStr.substring(0, 4)) }
            "تقويم مخصص" -> {
                allPurchasesList.filter { p ->
                    val pDate = p.date.take(10)
                    when (customSupplierReportType) {
                        "date" -> pDate == customSupplierReportValue
                        "month" -> pDate.startsWith(customSupplierReportValue) // yyyy-MM
                        "year" -> pDate.startsWith(customSupplierReportValue) // yyyy
                        else -> true
                    }
                }
            }
            else -> allPurchasesList
        }
        val periodCostYer = periodPurchases.sumOf { it.totalAmountYer }
        val periodCostSar = periodPurchases.sumOf { it.totalAmountSar }

        val periodPaidYer = periodPurchases.sumOf { it.paidAmountYer }
        val periodPaidSar = periodPurchases.sumOf { it.paidAmountSar }

        val periodDebtYer = periodPurchases.sumOf { it.debtRemainingYer }
        val periodDebtSar = periodPurchases.sumOf { it.debtRemainingSar }

        val outstandingYer = allPurchasesList.sumOf { it.debtRemainingYer }
        val outstandingSar = allPurchasesList.sumOf { it.debtRemainingSar }

        AlertDialog(
            onDismissRequest = { showSupplierReportsDialog = false },
            title = {
                Text(
                    text = "تقارير المشتريات والتوريد للمفرش",
                    color = PalWhitePure,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Right,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "اختر دورة أو فترة التقرير لتجهيز إحصائيات المشتريات وحركات سداد الموردين:",
                        color = Color.LightGray,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Right
                    )

                    // Period Selection Toggles
                    val periods = listOf("يومي", "أسبوعي", "شهري", "سنوي", "تقويم مخصص")
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        periods.forEach { period ->
                            val isSel = selectedSupplierReportPeriod == period
                            val bg = if (isSel) PalGreenNormal else PalBlackLight
                            val fg = if (isSel) Color.White else Color.Gray
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(bg)
                                    .clickable { selectedSupplierReportPeriod = period }
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = when (period) {
                                        "يومي" -> "يومية (اليوم)"
                                        "أسبوعي" -> "أسبوعي"
                                        "شهري" -> "شهرية (الشهر)"
                                        "سنوي" -> "سنوية (العام)"
                                        "تقويم مخصص" -> "تقويم مخصص"
                                        else -> period
                                    },
                                    color = fg,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    if (selectedSupplierReportPeriod == "تقويم مخصص") {
                        UnifiedPeriodSelector(
                            initialType = if (customSupplierReportType == "date") "يوم" else if (customSupplierReportType == "month") "شهر" else "سنة",
                            initialValue = customSupplierReportValue.ifEmpty { Helpers.getCurrentDate() },
                            onPeriodChanged = { type, formattedValue ->
                                customSupplierReportType = when (type) {
                                    "يوم" -> "date"
                                    "شهر" -> "month"
                                    "سنة" -> "year"
                                    else -> "date"
                                }
                                customSupplierReportValue = formattedValue
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = supplierGeneralReportDate,
                        onValueChange = { supplierGeneralReportDate = it },
                        label = { Text("تعيين وتخصيص تاريخ التقرير المطبوع", color = PalWhiteMuted, fontSize = 11.sp) },
                        modifier = Modifier.fillMaxWidth().testTag("supplier_general_report_date_input"),
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.CalendarToday, contentDescription = null, tint = PalGreenLight) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PalGreenLight,
                            unfocusedBorderColor = PalBlackLight,
                            focusedTextColor = PalWhitePure,
                            unfocusedTextColor = PalWhiteSoft,
                            focusedContainerColor = PalBlackDark,
                            unfocusedContainerColor = PalBlackDark
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )

                    Divider(color = PalBlackLight)

                    // Display Calculations
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(PalBlackDark, RoundedCornerShape(8.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("إجمالي قيمة المشتريات:", color = PalWhiteSoft, fontSize = 12.sp)
                            Column(horizontalAlignment = Alignment.End) {
                                Text(Helpers.formatWithCurrency(periodCostYer, "ريال يمني"), color = PalWhitePure, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                Text(Helpers.formatWithCurrency(periodCostSar, "ريال سعودي"), color = PalWhitePure, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                            }
                        }
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("المسدد نقداً للموردين:", color = PalWhiteSoft, fontSize = 12.sp)
                            Column(horizontalAlignment = Alignment.End) {
                                Text(Helpers.formatWithCurrency(periodPaidYer, "ريال يمني"), color = PalGreenLight, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                Text(Helpers.formatWithCurrency(periodPaidSar, "ريال سعودي"), color = PalGreenLight, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                            }
                        }
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("الديون المتبقية للموردين:", color = PalWhiteSoft, fontSize = 12.sp)
                            Column(horizontalAlignment = Alignment.End) {
                                Text(Helpers.formatWithCurrency(periodDebtYer, "ريال يمني"), color = PalRedLight, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                Text(Helpers.formatWithCurrency(periodDebtSar, "ريال سعودي"), color = PalRedLight, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "كشف مفصل بالتوريد والتواريخ ($selectedSupplierReportPeriod):",
                        color = PalWhiteSoft,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .background(PalBlackDark, RoundedCornerShape(8.dp))
                            .padding(8.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (periodPurchases.isEmpty()) {
                                Text(
                                    text = "لا توجد عمليات مبيعات أو توريد مشتريات مسجلة لهذه الفترة.",
                                    color = Color.Gray,
                                    fontSize = 11.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            } else {
                                periodPurchases.forEach { purchase ->
                                    val supName = suppliersList.find { it.id == purchase.supplierId }?.name ?: "مورد"
                                    val isReturn = purchase.totalAmount < 0 || purchase.paymentMethod.startsWith("مرتجع")
                                    val valPrefix = if (isReturn) "مرتجع: " else "توريد: "
                                    val absAmount = java.lang.Math.abs(purchase.totalAmount)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("$supName: $valPrefix${Helpers.formatMoney(absAmount)}", color = if (isReturn) PalGoldCalligraphy else PalWhitePure, fontSize = 10.sp)
                                        Text(purchase.date.split(" ")[0], color = PalWhiteMuted, fontSize = 9.sp)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    val reportMsg = buildString {
                        val bAppName = com.example.util.BrandingManager.appName.ifEmpty { "وكالة طوفان الأقصى" }
                        val bAgencyName = com.example.util.BrandingManager.agencyName.ifEmpty { "لأجود أنواع القات الصعدي" }
                        val bOwnerName = com.example.util.BrandingManager.ownerName.ifEmpty { "أحمد منصور" }
                        appendLine("📝 $bAppName $bAgencyName")
                        appendLine("تقرير المشتريات والتوريد وحسابات الموردين التفصيلي")
                        appendLine("فترة التقرير: $selectedSupplierReportPeriod")
                        appendLine("التاريخ والوقت: $supplierGeneralReportDate")
                        appendLine("---------------------------------")
                        if (periodPurchases.isNotEmpty()) {
                            appendLine("📋 كشف تفاصيل عمليات الشراء والتوريد بالتفصيل والتواريخ:")
                            periodPurchases.forEachIndexed { index, p ->
                                val sup = suppliersList.find { it.id == p.supplierId }
                                val supName = sup?.name ?: "مورد غير معروف"
                                val supRegionSuffix = if (sup != null && sup.region.isNotEmpty()) " (${sup.region})" else ""
                                val isReturn = p.totalAmount < 0 || p.paymentMethod.startsWith("مرتجع")
                                val docTitle = if (isReturn) "🔄 سند مرتجع بضاعة" else "📥 سند توريد"
                                val absTotal = java.lang.Math.abs(p.totalAmount)
                                val absPaid = java.lang.Math.abs(p.paidAmount)
                                val absDebt = java.lang.Math.abs(p.debtRemaining)

                                appendLine("${index + 1}) $docTitle #${p.id} - المورد: $supName$supRegionSuffix")
                                appendLine("   التاريخ والوقت: ${p.date}")
                                appendLine("   العملة: ${p.currency}")
                                appendLine("   طريقة الدفع/البيان: ${p.paymentMethod}")
                                appendLine("   قيمة الفاتورة الكلية: ${Helpers.formatWithCurrency(absTotal, p.currency)}")
                                appendLine("   المسترد/المدفوع نقداً: ${Helpers.formatWithCurrency(absPaid, p.currency)}")
                                appendLine("   المتبقي آجل ديون: ${Helpers.formatWithCurrency(absDebt, p.currency)}")
                                appendLine("   -------------------")
                            }
                            appendLine("---------------------------------")
                        } else {
                            appendLine("لا توجد فواتير مشتريات وتوريد مسجلة حاليا لهذه الفترة.")
                        }
                        appendLine("📊 إجمالي قيمة المشتريات:")
                        appendLine("👈 بالريال اليمني: ${Helpers.formatWithCurrency(periodCostYer, "ريال يمني")}")
                        appendLine("👈 بالريال السعودي: ${Helpers.formatWithCurrency(periodCostSar, "ريال سعودي")}")
                        appendLine("📊 إجمالي المسدد نقداً للموردين:")
                        appendLine("👈 بالريال اليمني: ${Helpers.formatWithCurrency(periodPaidYer, "ريال يمني")}")
                        appendLine("👈 بالريال السعودي: ${Helpers.formatWithCurrency(periodPaidSar, "ريال سعودي")}")
                        appendLine("📊 إجمالي الديون الآجلة الجديدة:")
                        appendLine("👈 بالريال اليمني: ${Helpers.formatWithCurrency(periodDebtYer, "ريال يمني")}")
                        appendLine("👈 بالريال السعودي: ${Helpers.formatWithCurrency(periodDebtSar, "ريال سعودي")}")
                        appendLine("---------------------------------")
                        appendLine("📊 إجمالي الذمم والديون المتبقية المعلقة للموردين حالياً:")
                        appendLine("👈 بالريال اليمني: ${Helpers.formatWithCurrency(outstandingYer, "ريال يمني")}")
                        appendLine("👈 بالريال السعودي: ${Helpers.formatWithCurrency(outstandingSar, "ريال سعودي")}")
                        appendLine("---------------------------------")
                        appendLine("صاحب الوكالة: $bOwnerName")
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Button(
                            onClick = {
                                val bAppName = com.example.util.BrandingManager.appName.ifEmpty { "وكالة طوفان الأقصى" }
                                val tPrefix = when (selectedSupplierReportPeriod) {
                                    "يومي" -> "تقرير يومي"
                                    "أسبوعي" -> "تقرير أسبوعي"
                                    "شهري" -> "تقرير شهري"
                                    "سنوي" -> "تقرير سنوي"
                                    "تقويم مخصص" -> "التقرير المخصص ($customSupplierReportValue)"
                                    else -> "تقرير دوري"
                                }
                                val headers = listOf("التاريخ والسند", "تفاصيل العملية والأصناف المشمولة", "العملة", "المبلغ الكلي", "المدفوع/المسترد", "المتبقي الآجل", "طريقة الدفع/البيان")
                                val rows = periodPurchases.map { p ->
                                    val sup = suppliersList.find { it.id == p.supplierId }
                                    val supName = sup?.name ?: "مورد غير معروف"
                                    val supRegionSuffix = if (sup != null && sup.region.isNotEmpty()) " (${sup.region})" else ""
                                    val isReturn = p.totalAmount < 0 || p.paymentMethod.startsWith("مرتجع")
                                    val typeTitle = if (isReturn) "🔄 مرتجع" else "📥 توريد"
                                    val items = allPurchaseItems.filter { it.purchaseId == p.id }
                                    val itemsText = if (items.isNotEmpty()) {
                                        "\n الأصناف: " + items.joinToString(" | ") { "${it.itemName} (${Helpers.formatQuantity(java.lang.Math.abs(it.quantity))} حبة • بسعر: ${Helpers.formatWithCurrency(it.unitPrice, p.currency)})" }
                                    } else ""
                                    listOf(
                                        p.date,
                                        "$typeTitle #${p.id} - المورد: $supName$supRegionSuffix$itemsText",
                                        p.currency,
                                        Helpers.formatWithCurrency(java.lang.Math.abs(p.totalAmount), p.currency),
                                        Helpers.formatWithCurrency(java.lang.Math.abs(p.paidAmount), p.currency),
                                        Helpers.formatWithCurrency(java.lang.Math.abs(p.debtRemaining), p.currency),
                                        p.paymentMethod
                                    )
                                }
                                Helpers.generatePdfAndShare(
                                    context = context,
                                    title = "$tPrefix مشتريات وتوريد $bAppName التفصيلي",
                                    headers = headers,
                                    rows = rows,
                                    totals = mapOf(
                                        "إجمالي المشتريات بالريال اليمني" to Helpers.formatWithCurrency(periodCostYer, "ريال يمني"),
                                        "إجمالي المشتريات بالريال السعودي" to Helpers.formatWithCurrency(periodCostSar, "ريال سعودي"),
                                        "المسدد للموردين بالريال اليمني" to Helpers.formatWithCurrency(periodPaidYer, "ريال يمني"),
                                        "المسدد للموردين بالريال السعودي" to Helpers.formatWithCurrency(periodPaidSar, "ريال سعودي"),
                                        "الديون الجديدة بالريال اليمني" to Helpers.formatWithCurrency(periodDebtYer, "ريال يمني"),
                                        "الديون الجديدة بالريال السعودي" to Helpers.formatWithCurrency(periodDebtSar, "ريال سعودي"),
                                        "الدين الحالي المعلق بالريال اليمني" to Helpers.formatWithCurrency(outstandingYer, "ريال يمني"),
                                        "الدين الحالي المعلق بالريال السعودي" to Helpers.formatWithCurrency(outstandingSar, "ريال سعودي")
                                    ),
                                    customDate = supplierGeneralReportDate
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PalRedNormal),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                        ) {
                            Text("PDF", color = Color.White, fontSize = 11.sp)
                        }

                        Button(
                            onClick = {
                                Helpers.shareViaWhatsApp(context, "", reportMsg)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PalGreenNormal),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                        ) {
                            Text("واتساب", color = Color.White, fontSize = 11.sp)
                        }

                        Button(
                            onClick = {
                                bluetoothPrintText = reportMsg
                                showBluetoothPrintTrigger = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PalGoldCalligraphy),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                        ) {
                            Text("طباعة 🖨️", color = Color.White, fontSize = 11.sp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSupplierReportsDialog = false }) {
                    Text("إغلاق", color = PalWhiteMuted)
                }
            },
            containerColor = PalBlackNormal
        )
    }

    if (showSupplierStatementDialog && selectedSupplierForStatement != null) {
        val todayStrStr = Helpers.getCurrentDate()
        val curMonthStrStr = todayStrStr.substring(0, 7)
        val curYearStrStr = todayStrStr.substring(0, 4)

        val filteredStatementPurchases = allPurchasesList.filter { it.supplierId == selectedSupplierForStatement!!.id }.filter { p ->
            val pDate = p.date.take(10)
            val pMonth = p.date.take(7)
            val pYear = p.date.take(4)
            
            val activeVal = customSupplierStatementValue.ifEmpty {
                when (selectedSupplierStatementPeriod) {
                    "حسب اليوم", "تقويم مخصص" -> todayStrStr
                    "حسب الشهر" -> curMonthStrStr
                    "حسب السنة" -> curYearStrStr
                    else -> todayStrStr
                }
            }

            when (selectedSupplierStatementPeriod) {
                "يومي" -> p.date.startsWith(todayStrStr)
                "اسبوعي" -> Helpers.isWithinLast7Days(p.date)
                "شهري" -> p.date.startsWith(curMonthStrStr)
                "سنوي" -> p.date.startsWith(curYearStrStr)
                "تقويم مخصص" -> {
                    when (customSupplierStatementType) {
                        "date" -> pDate == activeVal
                        "month" -> pMonth == activeVal.take(7)
                        "year" -> pYear == activeVal.take(4)
                        else -> true
                    }
                }
                "حسب اليوم" -> pDate == activeVal
                "حسب الشهر" -> pMonth == activeVal.take(7)
                "حسب السنة" -> pYear == activeVal.take(4)
                else -> true
            }
        }

        val sPurchasesAll = allPurchasesList.filter { it.supplierId == selectedSupplierForStatement!!.id }
        val totalOutstandingYer = sPurchasesAll.sumOf { it.debtRemainingYer }
        val totalOutstandingSar = sPurchasesAll.sumOf { it.debtRemainingSar }

        // Purchases (positive totalAmount)
        val periodTotalPurchasesYer = filteredStatementPurchases.filter { it.totalAmount > 0 }.sumOf { it.totalAmountYer }
        val periodTotalPurchasesSar = filteredStatementPurchases.filter { it.totalAmount > 0 }.sumOf { it.totalAmountSar }

        // Returns (negative totalAmount or starts with "مرتجع")
        val periodTotalReturnsYer = java.lang.Math.abs(filteredStatementPurchases.filter { it.totalAmount < 0 || it.paymentMethod.startsWith("مرتجع") }.sumOf { it.totalAmountYer })
        val periodTotalReturnsSar = java.lang.Math.abs(filteredStatementPurchases.filter { it.totalAmount < 0 || it.paymentMethod.startsWith("مرتجع") }.sumOf { it.totalAmountSar })

        // Paid amounts
        val periodTotalPaidYer = filteredStatementPurchases.filter { it.totalAmount > 0 }.sumOf { it.paidAmountYer }
        val periodTotalPaidSar = filteredStatementPurchases.filter { it.totalAmount > 0 }.sumOf { it.paidAmountSar }

        // Refund amounts for returns
        val periodTotalRefundsYer = java.lang.Math.abs(filteredStatementPurchases.filter { it.totalAmount < 0 || it.paymentMethod.startsWith("مرتجع") }.sumOf { it.paidAmountYer })
        val periodTotalRefundsSar = java.lang.Math.abs(filteredStatementPurchases.filter { it.totalAmount < 0 || it.paymentMethod.startsWith("مرتجع") }.sumOf { it.paidAmountSar })

        val periodStartDate = when (selectedSupplierStatementPeriod) {
            "يومي" -> todayStrStr
            "اسبوعي" -> {
                val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
                val cal = java.util.Calendar.getInstance()
                cal.add(java.util.Calendar.DAY_OF_YEAR, -7)
                sdf.format(cal.time)
            }
            "شهري" -> "$curMonthStrStr-01"
            "سنوي" -> "$curYearStrStr-01-01"
            "تقويم مخصص" -> {
                val activeVal = customSupplierStatementValue.ifEmpty { todayStrStr }
                when (customSupplierStatementType) {
                    "date" -> activeVal
                    "month" -> if (activeVal.length >= 7) "${activeVal.take(7)}-01" else "$curMonthStrStr-01"
                    "year" -> if (activeVal.length >= 4) "${activeVal.take(4)}-01-01" else "$curYearStrStr-01-01"
                    else -> ""
                }
            }
            "حسب اليوم" -> customSupplierStatementValue.ifEmpty { todayStrStr }
            "حسب الشهر" -> {
                val activeVal = customSupplierStatementValue.ifEmpty { curMonthStrStr }
                if (activeVal.length >= 7) "${activeVal.take(7)}-01" else "$curMonthStrStr-01"
            }
            "حسب السنة" -> {
                val activeVal = customSupplierStatementValue.ifEmpty { curYearStrStr }
                if (activeVal.length >= 4) "${activeVal.take(4)}-01-01" else "$curYearStrStr-01-01"
            }
            else -> ""
        }

        val sPurchasesBeforePeriod = if (periodStartDate.isNotEmpty()) {
            sPurchasesAll.filter { it.date < periodStartDate }
        } else {
            emptyList()
        }
        val prevOutstandingYer = sPurchasesBeforePeriod.sumOf { it.debtRemainingYer }
        val prevOutstandingSar = sPurchasesBeforePeriod.sumOf { it.debtRemainingSar }

        val statementMsg = buildString {
            val bAppName = com.example.util.BrandingManager.appName.ifEmpty { "وكالة طوفان الأقصى" }
            val bAgencyName = com.example.util.BrandingManager.agencyName.ifEmpty { "لأجود أنواع القات الصعدي" }
            val bOwnerName = com.example.util.BrandingManager.ownerName.ifEmpty { "أحمد منصور" }
            appendLine("📝 كشف حساب محاسبي وتفصيلي للمورد من $bAppName $bAgencyName:")
            appendLine("مورد: ${selectedSupplierForStatement!!.name}")
            if (selectedSupplierForStatement!!.region.isNotEmpty()) {
                appendLine("المنطقة/المحافظة: ${selectedSupplierForStatement!!.region}")
            }
            appendLine("رقم الهاتف: ${selectedSupplierForStatement!!.phone.ifEmpty { "غير محدد" }}")
            appendLine("الفترة المعنية: $selectedSupplierStatementPeriod")
            appendLine("تاريخ إصدار التقرير: $supplierReportDate")
            appendLine("---------------------------------------")
            appendLine("⚖️ الأرصدة المفتوحة (الرصيد السابق):")
            appendLine("👈 بالريال اليمني: ${Helpers.formatWithCurrency(prevOutstandingYer, "ريال يمني")}")
            appendLine("👈 بالريال السعودي: ${Helpers.formatWithCurrency(prevOutstandingSar, "ريال سعودي")}")
            appendLine("---------------------------------------")
            if (filteredStatementPurchases.isNotEmpty()) {
                appendLine("📥 حركات الفواتير والتسديدات والمرتجعات خلال هذه الفترة:")
                filteredStatementPurchases.forEach { purchase ->
                    val isReturn = purchase.totalAmount < 0 || purchase.paymentMethod.startsWith("مرتجع")
                    val typeStr = if (isReturn) "🔄 سند مرتجع" else "📥 سند توريد"
                    val absTotal = java.lang.Math.abs(purchase.totalAmount)
                    val absPaid = java.lang.Math.abs(purchase.paidAmount)
                    val absDebt = java.lang.Math.abs(purchase.debtRemaining)
                    
                    val hasDual = java.lang.Math.abs(purchase.totalAmountYer) > 0.0 && java.lang.Math.abs(purchase.totalAmountSar) > 0.0
                    val detailsText = if (hasDual) {
                        "القيمة: [${Helpers.formatWithCurrency(java.lang.Math.abs(purchase.totalAmountYer), "ريال يمني")} + ${Helpers.formatWithCurrency(java.lang.Math.abs(purchase.totalAmountSar), "ريال سعودي")}] • المسدد: [${Helpers.formatWithCurrency(java.lang.Math.abs(purchase.paidAmountYer), "ريال يمني")} + ${Helpers.formatWithCurrency(java.lang.Math.abs(purchase.paidAmountSar), "ريال سعودي")}] • المتبقي: [${Helpers.formatWithCurrency(java.lang.Math.abs(purchase.debtRemainingYer), "ريال يمني")} + ${Helpers.formatWithCurrency(java.lang.Math.abs(purchase.debtRemainingSar), "ريال سعودي")}]"
                    } else {
                        val actualCurrency = if (java.lang.Math.abs(purchase.totalAmountSar) > 0.0) "ريال سعودي" else "ريال يمني"
                        "القيمة: ${Helpers.formatWithCurrency(absTotal, actualCurrency)} • المسدد: ${Helpers.formatWithCurrency(absPaid, actualCurrency)} • المتبقي: ${Helpers.formatWithCurrency(absDebt, actualCurrency)}"
                    }
                    
                    appendLine("• $typeStr #${purchase.id} بتاريخ ${purchase.date}:")
                    appendLine("   - $detailsText")
                    appendLine("   - البيان وسجل التسديدات: ${purchase.paymentMethod}")
                    
                    val items = allPurchaseItems.filter { it.purchaseId == purchase.id }
                    if (items.isNotEmpty()) {
                        appendLine("   🔹 محتويات السند (الأصناف):")
                        items.forEach { item ->
                            val absQty = java.lang.Math.abs(item.quantity)
                            val itemTotal = absQty * item.unitPrice
                            val formattedCurrency = if (item.currency.contains("سعودي")) "ريال سعودي" else "ريال يمني"
                            appendLine("     👈 ${item.itemName} (${Helpers.formatQuantity(absQty)} حبة × ${Helpers.formatMoney(item.unitPrice)} - $formattedCurrency) [الإجمالي: ${Helpers.formatWithCurrency(itemTotal, formattedCurrency)}]")
                        }
                    }
                    appendLine("   -------------------")
                }
                appendLine("---------------------------------------")
            }
            appendLine("📈 إجماليات ملخص الفترة بشكل مستقل:")
            appendLine("💰 إجمالي المشتريات:")
            appendLine("  • بالريال اليمني: ${Helpers.formatWithCurrency(periodTotalPurchasesYer, "ريال يمني")}")
            appendLine("  • بالريال السعودي: ${Helpers.formatWithCurrency(periodTotalPurchasesSar, "ريال سعودي")}")
            
            appendLine("🔄 إجمالي المرتجعات:")
            appendLine("  • بالريال اليمني: ${Helpers.formatWithCurrency(periodTotalReturnsYer, "ريال يمني")}")
            appendLine("  • بالريال السعودي: ${Helpers.formatWithCurrency(periodTotalReturnsSar, "ريال سعودي")}")
            
            appendLine("💸 إجمالي المسدد الفعلي:")
            appendLine("  • بالريال اليمني: ${Helpers.formatWithCurrency(periodTotalPaidYer, "ريال يمني")}")
            appendLine("  • بالريال السعودي: ${Helpers.formatWithCurrency(periodTotalPaidSar, "ريال سعودي")}")
            
            appendLine("💵 إجمالي مسترد المرتجعات:")
            appendLine("  • بالريال اليمني: ${Helpers.formatWithCurrency(periodTotalRefundsYer, "ريال يمني")}")
            appendLine("  • بالريال السعودي: ${Helpers.formatWithCurrency(periodTotalRefundsSar, "ريال سعودي")}")
            appendLine("---------------------------------------")
            appendLine("⚖️ أرصدة المديونية الكلية المتبقية حالياً:")
            appendLine("👈 بالريال اليمني: ${Helpers.formatWithCurrency(totalOutstandingYer, "ريال يمني")}")
            appendLine("👈 بالريال السعودي: ${Helpers.formatWithCurrency(totalOutstandingSar, "ريال سعودي")}")
            appendLine("---------------------------------------")
            appendLine("نرجو مسارعة تصفية حساباتنا معكم. شاكرين حسن تعاونكم.")
            appendLine("صاحب الوكالة: $bOwnerName")
        }


        AlertDialog(
            onDismissRequest = { showSupplierStatementDialog = false },
            title = {
                Text(
                    text = "كشف حساب المورد التفصيلي",
                    color = PalWhitePure,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Right,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "تفاصيل كافة حركات التوريد والتسديد وقيمتها بالعملية والتاريخ وبالتأصيل للمورد: ${selectedSupplierForStatement!!.name}",
                        color = Color.LightGray,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Right
                    )

                    // Period Toggles
                    val periodsToggle = listOf("يومي", "اسبوعي", "شهري", "سنوي", "تقويم مخصص", "حسب اليوم", "حسب الشهر", "حسب السنة", "الكل")
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        periodsToggle.forEach { period ->
                            val isSel = selectedSupplierStatementPeriod == period
                            val bg = if (isSel) PalGreenNormal else PalBlackLight
                            val fg = if (isSel) Color.White else Color.Gray
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(bg)
                                    .clickable { selectedSupplierStatementPeriod = period }
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = when (period) {
                                        "يومي" -> "يومي"
                                        "اسبوعي" -> "أسبوعي"
                                        "شهري" -> "شهري"
                                        "سنوي" -> "سنوي"
                                        "تقويم مخصص" -> "تقويم مخصص"
                                        "حسب اليوم" -> "حسب اليوم"
                                        "حسب الشهر" -> "حسب الشهر"
                                        "حسب السنة" -> "حسب السنة"
                                        else -> period
                                    },
                                    color = fg,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    if (selectedSupplierStatementPeriod == "تقويم مخصص" || 
                        selectedSupplierStatementPeriod == "حسب اليوم" || 
                        selectedSupplierStatementPeriod == "حسب الشهر" || 
                        selectedSupplierStatementPeriod == "حسب السنة") {
                        val initType = when (selectedSupplierStatementPeriod) {
                            "حسب اليوم" -> "يوم"
                            "حسب الشهر" -> "شهر"
                            "حسب السنة" -> "سنة"
                            else -> if (customSupplierStatementType == "date") "يوم" else if (customSupplierStatementType == "month") "شهر" else "سنة"
                        }
                        UnifiedPeriodSelector(
                            initialType = initType,
                            initialValue = customSupplierStatementValue.ifEmpty { Helpers.getCurrentDate() },
                            onPeriodChanged = { type, formattedValue ->
                                customSupplierStatementType = when (type) {
                                    "يوم" -> "date"
                                    "شهر" -> "month"
                                    "سنة" -> "year"
                                    else -> "date"
                                }
                                customSupplierStatementValue = formattedValue
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = supplierReportDate,
                        onValueChange = { supplierReportDate = it },
                        label = { Text("تعيين وتخصيص تاريخ السند المطبوع", color = PalWhiteMuted, fontSize = 11.sp) },
                        modifier = Modifier.fillMaxWidth().testTag("supplier_statement_date_input"),
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.CalendarToday, contentDescription = null, tint = PalGreenLight) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PalGreenLight,
                            unfocusedBorderColor = PalBlackLight,
                            focusedTextColor = PalWhitePure,
                            unfocusedTextColor = PalWhiteSoft,
                            focusedContainerColor = PalBlackDark,
                            unfocusedContainerColor = PalBlackDark
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // ON-SCREEN SUMMARY CONTROLS OF THE TOTALS (YER vs SAR SPLIT)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(PalBlackLight, RoundedCornerShape(10.dp))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "📊 ملخص الحساب للفترة المحددة:",
                            color = PalGreenLight,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Right
                        )
                        
                        // YER section
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(PalBlackDark.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                                .padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                "🟢 المعاملات بالريال اليمني:",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Right,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "المشتريات: ${Helpers.formatWithCurrency(periodTotalPurchasesYer, "ريال يمني")}",
                                    color = PalWhiteSoft,
                                    fontSize = 10.sp
                                )
                                Text(
                                    text = "المرتجعات: ${Helpers.formatWithCurrency(periodTotalReturnsYer, "ريال يمني")}",
                                    color = PalRedLight,
                                    fontSize = 10.sp
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "المسدد للمورد: ${Helpers.formatWithCurrency(periodTotalPaidYer, "ريال يمني")}",
                                    color = PalGreenNormal,
                                    fontSize = 10.sp
                                )
                                Text(
                                    text = "المسترد للمرتجعات: ${Helpers.formatWithCurrency(periodTotalRefundsYer, "ريال يمني")}",
                                    color = PalGoldCalligraphy,
                                    fontSize = 10.sp
                                )
                            }
                            Divider(color = Color.DarkGray.copy(alpha = 0.3f), thickness = 0.5.dp)
                            Text(
                                text = "رصيد المديونية الكلي الحالي: ${Helpers.formatWithCurrency(totalOutstandingYer, "ريال يمني")}",
                                color = PalGoldCalligraphy,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Right,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        
                        // SAR section
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(PalBlackDark.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                                .padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                "🔵 المعاملات بالريال السعودي:",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Right,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "المشتريات: ${Helpers.formatWithCurrency(periodTotalPurchasesSar, "ريال سعودي")}",
                                    color = PalWhiteSoft,
                                    fontSize = 10.sp
                                )
                                Text(
                                    text = "المرتجعات: ${Helpers.formatWithCurrency(periodTotalReturnsSar, "ريال سعودي")}",
                                    color = PalRedLight,
                                    fontSize = 10.sp
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "المسدد للمورد: ${Helpers.formatWithCurrency(periodTotalPaidSar, "ريال سعودي")}",
                                    color = PalGreenNormal,
                                    fontSize = 10.sp
                                )
                                Text(
                                    text = "المسترد للمرتجعات: ${Helpers.formatWithCurrency(periodTotalRefundsSar, "ريال سعودي")}",
                                    color = PalGoldCalligraphy,
                                    fontSize = 10.sp
                                )
                            }
                            Divider(color = Color.DarkGray.copy(alpha = 0.3f), thickness = 0.5.dp)
                            Text(
                                text = "رصيد المديونية الكلي الحالي: ${Helpers.formatWithCurrency(totalOutstandingSar, "ريال سعودي")}",
                                color = PalGoldCalligraphy,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Right,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Divider(color = PalBlackLight)

                    // Detailed Transactions View Block
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 160.dp, max = 340.dp)
                            .background(PalBlackDark, RoundedCornerShape(8.dp))
                            .padding(8.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (filteredStatementPurchases.isEmpty()) {
                                Text(
                                    text = "لا توجد معاملات شراء أو توريد بضاعة مسجلة خلال الفترة المحددة.",
                                    color = Color.Gray,
                                    fontSize = 11.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            } else {
                                filteredStatementPurchases.forEach { purchase ->
                                    val isReturn = purchase.totalAmount < 0 || purchase.paymentMethod.startsWith("مرتجع")
                                    val typeStr = if (isReturn) "🔄 سند مرتجع بضاعة" else "📥 سند توريد"
                                    val absTotal = java.lang.Math.abs(purchase.totalAmount)
                                    val absPaid = java.lang.Math.abs(purchase.paidAmount)
                                    val absDebt = java.lang.Math.abs(purchase.debtRemaining)

                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(PalBlackLight, RoundedCornerShape(4.dp))
                                            .padding(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("$typeStr #${purchase.id}", color = if (isReturn) PalGoldCalligraphy else PalWhitePure, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            Text(purchase.date, color = PalWhiteMuted, fontSize = 10.sp)
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("البيان: ${purchase.paymentMethod}", color = PalWhiteSoft, fontSize = 10.sp)
                                            Row(
                                                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Button(
                                                    onClick = {
                                                        editingPurchaseId = purchase.id
                                                        selectedSupplierForPurchase = suppliersList.find { it.id == purchase.supplierId }
                                                        val itemsForThisPurchase = allPurchaseItems.filter { it.purchaseId == purchase.id }
                                                        val loadedItems = itemsForThisPurchase.map { pi ->
                                                            val invItem = inventoryItems.find { it.id == pi.itemId } ?: com.example.data.InventoryItem(id = pi.itemId, name = pi.itemName, quantity = pi.quantity, buyPrice = pi.unitPrice, sellPrice = 0.0, lowStockThreshold = 5.0)
                                                            Triple(invItem, pi.quantity, pi.unitPrice)
                                                        }
                                                        newPurchaseItems.clear()
                                                        newPurchaseItems.addAll(loadedItems)
                                                        paidAmountInput = purchase.paidAmount.toString()
                                                        purchasePaymentMethod = purchase.paymentMethod
                                                        deedDateInput = purchase.date
                                                        isAddingPurchase = true
                                                        showSupplierStatementDialog = false
                                                    },
                                                    colors = ButtonDefaults.buttonColors(containerColor = PalGreenNormal),
                                                    shape = RoundedCornerShape(4.dp),
                                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                    modifier = Modifier.height(26.dp)
                                                ) {
                                                    Icon(Icons.Default.Edit, contentDescription = "تعديل", tint = Color.White, modifier = Modifier.size(12.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("تعديل", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                                }

                                                Button(
                                                    onClick = {
                                                        purchaseToVoid = purchase
                                                        showVoidConfirm = true
                                                        showSupplierStatementDialog = false
                                                    },
                                                    colors = ButtonDefaults.buttonColors(containerColor = PalRedNormal),
                                                    shape = RoundedCornerShape(4.dp),
                                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                    modifier = Modifier.height(26.dp)
                                                ) {
                                                    Icon(Icons.Default.Delete, contentDescription = "حذف", tint = Color.White, modifier = Modifier.size(12.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("حذف (إلغاء)", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                        val hasDual = java.lang.Math.abs(purchase.totalAmountYer) > 0.0 && java.lang.Math.abs(purchase.totalAmountSar) > 0.0
                                        if (hasDual) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text("القيمة (يمني): ${Helpers.formatWithCurrency(java.lang.Math.abs(purchase.totalAmountYer), "ريال يمني")}", color = PalWhiteSoft, fontSize = 10.sp)
                                                Text("القيمة (سعودي): ${Helpers.formatWithCurrency(java.lang.Math.abs(purchase.totalAmountSar), "ريال سعودي")}", color = PalWhiteSoft, fontSize = 10.sp)
                                            }
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text("المسدد (يمني): ${Helpers.formatWithCurrency(java.lang.Math.abs(purchase.paidAmountYer), "ريال يمني")}", color = PalGreenLight, fontSize = 10.sp)
                                                Text("المسدد (سعودي): ${Helpers.formatWithCurrency(java.lang.Math.abs(purchase.paidAmountSar), "ريال سعودي")}", color = PalGreenLight, fontSize = 10.sp)
                                            }
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text("المتبقي (يمني): ${Helpers.formatWithCurrency(java.lang.Math.abs(purchase.debtRemainingYer), "ريال يمني")}", color = PalGoldCalligraphy, fontSize = 10.sp)
                                                Text("المتبقي (سعودي): ${Helpers.formatWithCurrency(java.lang.Math.abs(purchase.debtRemainingSar), "ريال سعودي")}", color = PalGoldCalligraphy, fontSize = 10.sp)
                                            }
                                        } else {
                                            val actualCurrency = if (java.lang.Math.abs(purchase.totalAmountSar) > 0.0) "ريال سعودي" else "ريال يمني"
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text("القيمة الكلية: ${Helpers.formatWithCurrency(absTotal, actualCurrency)}", color = PalWhiteSoft, fontSize = 10.sp)
                                                Text("المسدد/المسترد: ${Helpers.formatWithCurrency(absPaid, actualCurrency)}", color = PalGreenLight, fontSize = 10.sp)
                                            }
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text("الآجل المتبقي: ${Helpers.formatWithCurrency(absDebt, actualCurrency)}", color = PalGoldCalligraphy, fontSize = 10.sp)
                                            }
                                        }
                                        val items = allPurchaseItems.filter { it.purchaseId == purchase.id }
                                        if (items.isNotEmpty()) {
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Column(modifier = Modifier.padding(start = 12.dp)) {
                                                items.forEach { item ->
                                                    val absQty = java.lang.Math.abs(item.quantity)
                                                    val formattedQty = if (absQty % 1.0 == 0.0) absQty.toInt().toString() else absQty.toString()
                                                    val curText = if (item.currency.contains("سعودي") || (!item.currency.contains("يمني") && purchase.currency.contains("سعودي"))) "ريال سعودي" else "ريال يمني"
                                                    Row(
                                                         modifier = Modifier
                                                             .fillMaxWidth()
                                                             .clickable {
                                                                 editingSupplierPurchaseItemState = item
                                                                 editPurchaseItemNameInput = item.itemName
                                                                 editPurchaseItemQtyInput = formattedQty
                                                                 editPurchaseItemPriceInput = item.unitPrice.toString()
                                                                 val relatedInvItem = inventoryItems.find { it.id == item.itemId }
                                                                 editPurchaseItemNumberInput = relatedInvItem?.itemNumber ?: ""
                                                                 showEditPurchaseItemDialog = true
                                                             }
                                                             .padding(vertical = 2.dp),
                                                         verticalAlignment = Alignment.CenterVertically,
                                                         horizontalArrangement = Arrangement.SpaceBetween
                                                     ) {
                                                         Text(
                                                             text = "• ${item.itemName} (${formattedQty} حبة × ${item.unitPrice.toInt()} - $curText)",
                                                             color = PalWhitePure,
                                                             fontSize = 11.sp,
                                                             fontWeight = FontWeight.Medium,
                                                             modifier = Modifier.weight(1f)
                                                         )
                                                         Icon(
                                                             imageVector = Icons.Default.Edit,
                                                             contentDescription = "تعديل الصنف",
                                                             tint = PalGreenLight,
                                                             modifier = Modifier.size(12.dp)
                                                         )
                                                     }


                                                 }
                                             }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Button(
                            onClick = {
                                val tPrefix = when (selectedSupplierStatementPeriod) {
                                    "يومي" -> "تقرير يومي"
                                    "اسبوعي" -> "تقرير أسبوعي"
                                    "شهري" -> "تقرير شهري"
                                    "سنوي" -> "تقرير سنوي"
                                    "تقويم مخصص" -> "التقرير المخصص لفترة ($customSupplierStatementValue)"
                                    "حسب اليوم" -> "تقرير يوم مخصص ($customSupplierStatementValue)"
                                    "حسب الشهر" -> "تقرير شهر مخصص ($customSupplierStatementValue)"
                                    "حسب السنة" -> "تقرير سنة مخصصة ($customSupplierStatementValue)"
                                    else -> "تقرير دوري"
                                }
                                val hasReturns = filteredStatementPurchases.any { it.totalAmount < 0 || it.paymentMethod.startsWith("مرتجع") }
                                val hasRemainingDebt = filteredStatementPurchases.any { it.debtRemaining > 0.0 || it.debtRemainingYer > 0.0 || it.debtRemainingSar > 0.0 }

                                val headers = mutableListOf<String>()
                                headers.add("التاريخ")
                                headers.add("ضمار صافي البيعة")
                                headers.add("رقم الحوالة أو الإيداع مع الملاحظات")
                                headers.add("نوع العملية")
                                headers.add("القيمة الإجمالية")
                                headers.add("المبلغ المسدد")
                                if (hasReturns) {
                                    headers.add("المسترد")
                                }
                                if (hasRemainingDebt) {
                                    headers.add("الآجل المتبقي")
                                }

                                val rows = filteredStatementPurchases.map { purchase ->
                                    val isReturn = purchase.totalAmount < 0 || purchase.paymentMethod.startsWith("مرتجع")
                                    val typeStr = if (purchase.totalAmount == 0.0) "💸 سداد" else if (isReturn) "🔄 مرتجع" else "📥 توريد"
                                    val absTotal = java.lang.Math.abs(purchase.totalAmount)
                                    val absPaid = java.lang.Math.abs(purchase.paidAmount)
                                    val absDebt = java.lang.Math.abs(purchase.debtRemaining)
                                    
                                    val curLabel = if (isReturn) {
                                        if (purchase.totalAmountYer < 0 && purchase.totalAmountSar < 0) "ريال يمني / ريال سعودي"
                                        else if (purchase.totalAmountSar < 0) "ريال سعودي"
                                        else "ريال يمني"
                                    } else {
                                        purchase.currency
                                    }

                                    val transferDetails = buildString {
                                        if (purchase.transferNumber.isNotEmpty()) {
                                            append("رقم الحوالة: ${purchase.transferNumber}\n")
                                        }
                                        if (purchase.bankName.isNotEmpty()) {
                                            append("البنك: ${purchase.bankName}\n")
                                        }
                                        val notesPart = purchase.paymentMethod.substringAfter(" - ", "").ifEmpty {
                                            purchase.paymentMethod.substringAfter(" | سداد: ", "")
                                        }
                                        if (notesPart.isNotEmpty()) {
                                            append("ملاحظة: $notesPart")
                                        }
                                        if (purchase.transferNumber.isEmpty() && purchase.bankName.isEmpty() && notesPart.isEmpty()) {
                                            append("-")
                                        }
                                    }.trim()
                                    
                                    val hasDual = java.lang.Math.abs(purchase.totalAmountYer) > 0.0 && java.lang.Math.abs(purchase.totalAmountSar) > 0.0
                                    val totalCell = if (hasDual) {
                                        "يمني: ${Helpers.formatWithCurrency(java.lang.Math.abs(purchase.totalAmountYer), "ريال يمني")}\nسعودي: ${Helpers.formatWithCurrency(java.lang.Math.abs(purchase.totalAmountSar), "ريال سعودي")}"
                                    } else {
                                        Helpers.formatWithCurrency(absTotal, curLabel)
                                    }
                                    val paidCell = if (hasDual) {
                                        "يمني: ${Helpers.formatWithCurrency(java.lang.Math.abs(purchase.paidAmountYer), "ريال يمني")}\nسعودي: ${Helpers.formatWithCurrency(java.lang.Math.abs(purchase.paidAmountSar), "ريال سعودي")}"
                                    } else {
                                        Helpers.formatWithCurrency(absPaid, curLabel)
                                    }
                                    val returnCell = if (isReturn) {
                                        if (hasDual) {
                                            "يمني: ${Helpers.formatWithCurrency(java.lang.Math.abs(purchase.totalAmountYer), "ريال يمني")}\nسعودي: ${Helpers.formatWithCurrency(java.lang.Math.abs(purchase.totalAmountSar), "ريال سعودي")}"
                                        } else {
                                            Helpers.formatWithCurrency(absTotal, curLabel)
                                        }
                                    } else {
                                        "-"
                                    }
                                    val debtCell = if (hasDual) {
                                        "يمني: ${Helpers.formatWithCurrency(java.lang.Math.abs(purchase.debtRemainingYer), "ريال يمني")}\nسعودي: ${Helpers.formatWithCurrency(java.lang.Math.abs(purchase.debtRemainingSar), "ريال سعودي")}"
                                    } else {
                                        Helpers.formatWithCurrency(absDebt, curLabel)
                                    }
                                    
                                    val demarCell = if (purchase.demarSar > 0.0) {
                                        "حوالة سعودي:\n${Helpers.formatWithCurrency(purchase.demarSar, "ريال سعودي")}\n(يعادل: ${Helpers.formatWithCurrency(purchase.demarYer, "ريال يمني")})"
                                    } else if (purchase.demarYer > 0.0) {
                                        "إيداع يمني:\n${Helpers.formatWithCurrency(purchase.demarYer, "ريال يمني")}"
                                    } else {
                                        "-"
                                    }

                                    val rowCells = mutableListOf<String>()
                                    rowCells.add(Helpers.formatDateTo29June2026(purchase.date)) // 1. التاريخ
                                    rowCells.add(demarCell) // 2. ضمار صافي البيعة لليوم
                                    rowCells.add(transferDetails) // 3. رقم الحوالة مع الملاحظة
                                    rowCells.add(typeStr) // 4. نوع العملية
                                    rowCells.add(if (purchase.totalAmount == 0.0) "-" else totalCell) // 5. القيمة الإجمالية
                                    rowCells.add(paidCell) // 6. المبلغ المسدد
                                    if (hasReturns) {
                                        rowCells.add(returnCell) // 7. المسترد
                                    }
                                    if (hasRemainingDebt) {
                                        rowCells.add(debtCell) // 8. الآجل المتبقي
                                    }
                                    rowCells
                                }

                                val periodTotalDemarSar = filteredStatementPurchases.sumOf { it.demarSar }
                                val periodTotalDemarYer = filteredStatementPurchases.sumOf { it.demarYer }

                                val pdfTotals = mutableMapOf<String, String>()
                                // These 4 must always be shown:
                                pdfTotals["إجمالي ضمار صافي البيعة بالريال اليمني"] = Helpers.formatWithCurrency(periodTotalDemarYer, "ريال يمني")
                                pdfTotals["إجمالي ضمار صافي البيعة بالريال السعودي"] = Helpers.formatWithCurrency(periodTotalDemarSar, "ريال سعودي")
                                pdfTotals["إجمالي المشتريات المستوردة بالريال السعودي"] = Helpers.formatWithCurrency(periodTotalPurchasesSar, "ريال سعودي")
                                pdfTotals["المسدد الفعلي للمورد بالريال السعودي"] = Helpers.formatWithCurrency(periodTotalPaidSar, "ريال سعودي")

                                // These are only shown if they contain real/positive values (> 0.0):
                                if (prevOutstandingYer > 0.0) {
                                    pdfTotals["الرصيد السابق بالريال اليمني"] = Helpers.formatWithCurrency(prevOutstandingYer, "ريال يمني")
                                }
                                if (prevOutstandingSar > 0.0) {
                                    pdfTotals["الرصيد السابق بالريال السعودي"] = Helpers.formatWithCurrency(prevOutstandingSar, "ريال سعودي")
                                }
                                if (periodTotalPurchasesYer > 0.0) {
                                    pdfTotals["إجمالي المشتريات المستوردة بالريال اليمني"] = Helpers.formatWithCurrency(periodTotalPurchasesYer, "ريال يمني")
                                }
                                if (periodTotalReturnsYer > 0.0) {
                                    pdfTotals["إجمالي مرتجعات البضاعة بالريال اليمني"] = Helpers.formatWithCurrency(periodTotalReturnsYer, "ريال يمني")
                                }
                                if (periodTotalReturnsSar > 0.0) {
                                    pdfTotals["إجمالي مرتجعات البضاعة بالريال السعودي"] = Helpers.formatWithCurrency(periodTotalReturnsSar, "ريال سعودي")
                                }
                                if (periodTotalPaidYer > 0.0) {
                                    pdfTotals["المسدد الفعلي للمورد بالريال اليمني"] = Helpers.formatWithCurrency(periodTotalPaidYer, "ريال يمني")
                                }
                                if (periodTotalRefundsYer > 0.0) {
                                    pdfTotals["المسترد الفعلي للمرتجع بالريال اليمني"] = Helpers.formatWithCurrency(periodTotalRefundsYer, "ريال يمني")
                                }
                                if (periodTotalRefundsSar > 0.0) {
                                    pdfTotals["المسترد الفعلي للمرتجع بالريال السعودي"] = Helpers.formatWithCurrency(periodTotalRefundsSar, "ريال سعودي")
                                }
                                if (totalOutstandingYer > 0.0) {
                                    pdfTotals["المديونية الكلية المستحقة له بالريال اليمني"] = Helpers.formatWithCurrency(totalOutstandingYer, "ريال يمني")
                                }
                                if (totalOutstandingSar > 0.0) {
                                    pdfTotals["المديونية الكلية المستحقة له بالريال السعودي"] = Helpers.formatWithCurrency(totalOutstandingSar, "ريال سعودي")
                                }

                                Helpers.generatePdfAndShare(
                                    context = context,
                                    title = "$tPrefix كشف حساب المورد التفصيلي: ${selectedSupplierForStatement!!.name}" + if (selectedSupplierForStatement!!.region.isNotEmpty()) " (${selectedSupplierForStatement!!.region})" else "",
                                    headers = headers,
                                    rows = rows,
                                    totals = pdfTotals,
                                    customDate = supplierReportDate
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PalRedNormal),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                        ) {
                            Text("PDF", color = Color.White, fontSize = 11.sp)
                        }

                        Button(
                            onClick = {
                                Helpers.shareViaWhatsApp(context, selectedSupplierForStatement!!.phone, statementMsg)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PalGreenNormal),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                        ) {
                            Text("واتساب", color = Color.White, fontSize = 11.sp)
                        }

                        Button(
                            onClick = {
                                Helpers.shareViaSMS(context, selectedSupplierForStatement!!.phone, statementMsg)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2196F3)),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                        ) {
                            Text("SMS", color = Color.White, fontSize = 11.sp)
                        }

                        Button(
                            onClick = {
                                bluetoothPrintText = statementMsg
                                showBluetoothPrintTrigger = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PalGoldCalligraphy),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                        ) {
                            Text("طباعة 🖨️", color = Color.White, fontSize = 11.sp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSupplierStatementDialog = false }) {
                    Text("إغلاق", color = PalWhiteMuted)
                }
            },
            containerColor = PalBlackNormal
        )
    }

    if (showBluetoothPrintTrigger) {
        BluetoothPrintDialog(
            receiptText = bluetoothPrintText,
            onDismiss = { showBluetoothPrintTrigger = false }
        )
    }

    if (showAddReturnDialog && selectedSupplierForReturn != null) {
        AlertDialog(
            onDismissRequest = { showAddReturnDialog = false },
            title = {
                Text(
                    text = "تسجيل مرتجع بضاعة للمورد: ${selectedSupplierForReturn!!.name}",
                    color = PalWhitePure,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "قم بتحديد الصنف والكمية المرتجعة والمبلغ المسترد نقداً إن وجد لتحديث حساب المورد والمخزون بدقة:",
                        color = PalWhiteSoft,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Right
                    )

                    // 1. Product selection dropdown
                    var showProductDropdown by remember { mutableStateOf(false) }
                    Text("الصنف المراد إرجاعه:", color = PalWhiteMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { showProductDropdown = true },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = PalWhitePure),
                            border = BorderStroke(1.dp, PalBlackLight),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = selectedItemForReturn?.name ?: "اضغط لاختيار الصنف",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedItemForReturn != null) PalGreenLight else Color.White
                            )
                        }
                        DropdownMenu(
                            expanded = showProductDropdown,
                            onDismissRequest = { showProductDropdown = false },
                            modifier = Modifier.background(PalBlackDark).fillMaxWidth(0.9f)
                        ) {
                            inventoryItems.forEach { item ->
                                DropdownMenuItem(
                                    text = { Text("${item.name} (المتوفر: ${Helpers.formatQuantity(item.quantity)} حبة)", color = Color.White, fontSize = 12.sp) },
                                    onClick = {
                                        selectedItemForReturn = item
                                        returnedPriceInput = item.buyPrice.toString()
                                        showProductDropdown = false
                                    }
                                )
                            }
                        }
                    }

                    // 2. Quantity Input
                    OutlinedTextField(
                        value = returnedQtyInput,
                        onValueChange = { returnedQtyInput = it },
                        label = { Text("الكمية المرتجعة", color = PalWhiteMuted, fontSize = 11.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PalGreenLight,
                            unfocusedBorderColor = PalBlackLight,
                            focusedTextColor = PalWhitePure,
                            focusedContainerColor = PalBlackDark,
                            unfocusedContainerColor = PalBlackDark
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )

                    // 3. Price per Unit Input
                    OutlinedTextField(
                        value = returnedPriceInput,
                        onValueChange = { returnedPriceInput = it },
                        label = { Text("سعر الإرجاع للوحدة (ريال)", color = PalWhiteMuted, fontSize = 11.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PalGreenLight,
                            unfocusedBorderColor = PalBlackLight,
                            focusedTextColor = PalWhitePure,
                            focusedContainerColor = PalBlackDark,
                            unfocusedContainerColor = PalBlackDark
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )

                    // 4. Refunded Cash (if any)
                    OutlinedTextField(
                        value = refundedAmountInput,
                        onValueChange = { refundedAmountInput = it },
                        label = { Text("المبلغ المسترد نقداً (اختياري - افتراضي: 0)", color = PalWhiteMuted, fontSize = 11.sp) },
                        placeholder = { Text("0", color = Color.Gray, fontSize = 11.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PalGreenLight,
                            unfocusedBorderColor = PalBlackLight,
                            focusedTextColor = PalWhitePure,
                            focusedContainerColor = PalBlackDark,
                            unfocusedContainerColor = PalBlackDark
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )

                    // 5. Date Input
                    OutlinedTextField(
                        value = returnDateInput,
                        onValueChange = { returnDateInput = it },
                        label = { Text("تاريخ ووقت الإرجاع", color = PalWhiteMuted, fontSize = 11.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.CalendarToday, contentDescription = null, tint = PalGreenLight) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PalGreenLight,
                            unfocusedBorderColor = PalBlackLight,
                            focusedTextColor = PalWhitePure,
                            focusedContainerColor = PalBlackDark,
                            unfocusedContainerColor = PalBlackDark
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )

                    // 6. Notes Input
                    OutlinedTextField(
                        value = returnNotesInput,
                        onValueChange = { returnNotesInput = it },
                        label = { Text("بيان أو ملاحظات المرتجع", color = PalWhiteMuted, fontSize = 11.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PalGreenLight,
                            unfocusedBorderColor = PalBlackLight,
                            focusedTextColor = PalWhitePure,
                            focusedContainerColor = PalBlackDark,
                            unfocusedContainerColor = PalBlackDark
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val product = selectedItemForReturn
                        val qty = returnedQtyInput.toDoubleOrNull() ?: 0.0
                        val price = returnedPriceInput.toDoubleOrNull() ?: 0.0
                        val refund = refundedAmountInput.toDoubleOrNull() ?: 0.0

                        if (product == null) {
                            android.widget.Toast.makeText(context, "الرجاء اختيار صنف مرتجع أولاً!", android.widget.Toast.LENGTH_SHORT).show()
                        } else if (qty <= 0.0) {
                            android.widget.Toast.makeText(context, "يرجى تحديد كمية إرجاع صحيحة تزيد عن الصفر!", android.widget.Toast.LENGTH_SHORT).show()
                        } else {
                            viewModel.executeSupplierReturn(
                                supplierId = selectedSupplierForReturn!!.id,
                                itemId = product.id,
                                itemName = product.name,
                                returnedQty = qty,
                                returnedPrice = price,
                                returnDate = returnDateInput.ifEmpty { Helpers.getCurrentDateTime() },
                                refundedAmount = refund,
                                notes = returnNotesInput
                            )
                            android.widget.Toast.makeText(context, "تم تسجيل المرتجع بنجاح وتحديث الحساب والمخزن!", android.widget.Toast.LENGTH_SHORT).show()
                            showAddReturnDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PalGreenNormal)
                ) {
                    Text("حفظ المرتجع", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddReturnDialog = false }) {
                    Text("إلغاء", color = PalWhiteMuted)
                }
            },
            containerColor = PalBlackNormal
        )
    }

    if (showSupplierPaymentDialog && selectedSupplierForPayment != null) {
        val sarToYerRate by viewModel.sarToYerExchangeRate.collectAsState()
        val supplierPurchases = allPurchasesList.filter { 
            it.supplierId == selectedSupplierForPayment!!.id
        }.sortedWith(
            compareBy<com.example.data.SupplierPurchase> { (it.debtRemainingYer <= 0.0 && it.debtRemainingSar <= 0.0) }
            .thenByDescending { it.date }
        )

        AlertDialog(
            onDismissRequest = { showSupplierPaymentDialog = false },
            title = {
                Text(
                    text = "تسجيل مستند سداد للمورد: ${selectedSupplierForPayment!!.name}",
                    color = PalWhitePure,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "قم بإدخال بيانات تسديد الحساب للمورد وتحديد سند التوريد أو المرتجع المراد تسويته:",
                        color = PalWhiteSoft,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Right
                    )

                    // 1. Selection of Purchase/Return Invoice
                    var purchaseDropdownExpanded by remember { mutableStateOf(false) }
                    Text("اختر سند التوريد أو المرتجع للاستقطاع منه:", color = PalWhiteMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { purchaseDropdownExpanded = true },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = PalWhitePure),
                            border = BorderStroke(1.dp, PalBlackLight),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            val displayText = if (selectedPurchaseForPayment != null) {
                                val p = selectedPurchaseForPayment!!
                                val isRet = p.totalAmount < 0 || p.paymentMethod.startsWith("مرتجع")
                                val typeStr = if (isRet) "🔄 مرتجع" else "📥 توريد"
                                val isFullyPaid = p.debtRemainingYer <= 0.0 && p.debtRemainingSar <= 0.0
                                val statusStr = if (isFullyPaid) "✅ [مسدد بالكامل]" else "⏳ [معلق متبقي]"
                                "$statusStr سند $typeStr رقم ${p.id} (${p.date.take(10)})\nمتبقي يمني: ${p.debtRemainingYer} | سعودي: ${p.debtRemainingSar}"
                            } else {
                                "اضغط لاختيار السند المراد سداده"
                            }
                            Text(
                                text = displayText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedPurchaseForPayment != null) PalGreenLight else Color.White,
                                textAlign = TextAlign.Center
                            )
                        }
                        DropdownMenu(
                            expanded = purchaseDropdownExpanded,
                            onDismissRequest = { purchaseDropdownExpanded = false },
                            modifier = Modifier.background(PalBlackDark).fillMaxWidth(0.9f)
                        ) {
                            if (supplierPurchases.isEmpty()) {
                                DropdownMenuItem(
                                    text = { Text("لا توجد فواتير أو مرتجعات لهذا المورد", color = Color.Gray, fontSize = 11.sp) },
                                    onClick = { purchaseDropdownExpanded = false }
                                )
                            } else {
                                supplierPurchases.forEach { purchase ->
                                    val isRet = purchase.totalAmount < 0 || purchase.paymentMethod.startsWith("مرتجع")
                                    val typeStr = if (isRet) "🔄 مرتجع" else "📥 توريد"
                                    val isFullyPaid = purchase.debtRemainingYer <= 0.0 && purchase.debtRemainingSar <= 0.0
                                    
                                    val statusStr = if (isFullyPaid) " (✅ مسدد بالكامل)" else " (⏳ معلق ومتبقي)"
                                    val dColor = if (isFullyPaid) PalGreenLight else PalWhitePure
                                    
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = "رقم ${purchase.id} ($typeStr)$statusStr - تاريخ: ${purchase.date.take(10)}\nمتبقي يمني: ${purchase.debtRemainingYer} | سعودي: ${purchase.debtRemainingSar}",
                                                color = dColor,
                                                fontSize = 11.sp
                                            )
                                        },
                                        onClick = {
                                            selectedPurchaseForPayment = purchase
                                            purchaseDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // New Fields requested by user:
                    Text("بيانات الحوالة أو الإيداع والضمار:", color = PalWhiteMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = paymentTransferNumberInput,
                        onValueChange = { paymentTransferNumberInput = it },
                        label = { Text("رقم الحوالة أو الإيداع (اختياري)", color = Color.Gray, fontSize = 11.sp) },
                        textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 12.sp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PalGreenLight,
                            unfocusedBorderColor = PalBlackLight
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = paymentBankNameInput,
                        onValueChange = { paymentBankNameInput = it },
                        label = { Text("البنك الذي تم التحويل أو الإيداع من خلاله (اختياري)", color = Color.Gray, fontSize = 11.sp) },
                        textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 12.sp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PalGreenLight,
                            unfocusedBorderColor = PalBlackLight
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Text("ضمار صافي البيعة لليوم:", color = PalWhiteMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = demarAmountInput,
                        onValueChange = { demarAmountInput = it },
                        label = { Text("قيمة ضمار صافي البيعة لليوم", color = Color.Gray, fontSize = 11.sp) },
                        textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PalGreenLight,
                            unfocusedBorderColor = PalBlackLight
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )

                    // Currency choice for Damar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { demarCurrencySelected = "يمني" }
                        ) {
                            RadioButton(
                                selected = demarCurrencySelected == "يمني",
                                onClick = { demarCurrencySelected = "يمني" },
                                colors = RadioButtonDefaults.colors(selectedColor = PalGreenLight)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("بالريال اليمني 🇾🇪", color = PalWhitePure, fontSize = 12.sp)
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { demarCurrencySelected = "سعودي" }
                        ) {
                            RadioButton(
                                selected = demarCurrencySelected == "سعودي",
                                onClick = { demarCurrencySelected = "سعودي" },
                                colors = RadioButtonDefaults.colors(selectedColor = PalGreenLight)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("بالريال السعودي 🇸🇦", color = PalWhitePure, fontSize = 12.sp)
                        }
                    }

                    val dAmountVal = demarAmountInput.toDoubleOrNull() ?: 0.0
                    if (dAmountVal > 0.0 && demarCurrencySelected == "سعودي") {
                        val demarYerEquivalentVal = dAmountVal * sarToYerRate
                        Text(
                            text = "ما يعادل بالريال اليمني تلقائياً (بسعر صرف $sarToYerRate): ${Helpers.formatMoneyClean(demarYerEquivalentVal)} ر.ي",
                            color = PalGoldCalligraphy,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Right,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // 4. Currency and Account specifier
                    Text("تحديد نوع الحساب والعملة المسدد بها:", color = PalWhiteMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { accountCurrency = "يمني" }
                        ) {
                            RadioButton(
                                selected = accountCurrency == "يمني",
                                onClick = { accountCurrency = "يمني" },
                                colors = RadioButtonDefaults.colors(selectedColor = PalGreenLight)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("حساب يمني 🇾🇪", color = PalWhitePure, fontSize = 12.sp)
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { accountCurrency = "سعودي" }
                        ) {
                            RadioButton(
                                selected = accountCurrency == "سعودي",
                                onClick = { accountCurrency = "سعودي" },
                                colors = RadioButtonDefaults.colors(selectedColor = PalGreenLight)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("حساب سعودي 🇸🇦", color = PalWhitePure, fontSize = 12.sp)
                        }
                    }

                    // 5. Payment Date Choice
                    Text("تاريخ السداد:", color = PalWhiteMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { useAutoPaymentDate = true }
                        ) {
                            RadioButton(
                                selected = useAutoPaymentDate,
                                onClick = { useAutoPaymentDate = true },
                                colors = RadioButtonDefaults.colors(selectedColor = PalGreenLight)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("تلقائي (الآن)", color = PalWhitePure, fontSize = 12.sp)
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { 
                                useAutoPaymentDate = false 
                                customPaymentDate = Helpers.getCurrentDateTime()
                            }
                        ) {
                            RadioButton(
                                selected = !useAutoPaymentDate,
                                onClick = { useAutoPaymentDate = false },
                                colors = RadioButtonDefaults.colors(selectedColor = PalGreenLight)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("تحديد تاريخ مخصص", color = PalWhitePure, fontSize = 12.sp)
                        }
                    }

                    if (!useAutoPaymentDate) {
                        OutlinedTextField(
                            value = customPaymentDate,
                            onValueChange = { customPaymentDate = it },
                            label = { Text("تاريخ السداد (yyyy-MM-dd HH:mm)", color = Color.Gray, fontSize = 11.sp) },
                            textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 12.sp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PalGreenLight,
                                unfocusedBorderColor = PalBlackLight
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }

                    // 6. Payment Amount
                    OutlinedTextField(
                        value = paymentAmountInput,
                        onValueChange = { paymentAmountInput = it },
                        label = { Text("المبلغ المراد سداده بالشكل الصحيح", color = Color.Gray) },
                        textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PalGreenLight,
                            unfocusedBorderColor = PalBlackLight
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )

                    // Explanation of overpayment
                    val currentRemaining = selectedPurchaseForPayment?.let { if (accountCurrency == "سعودي") it.debtRemainingSar else it.debtRemainingYer } ?: 0.0
                    val inputtedDouble = paymentAmountInput.toDoubleOrNull() ?: 0.0
                    if (inputtedDouble > currentRemaining && selectedPurchaseForPayment != null) {
                        val overAmt = inputtedDouble - currentRemaining
                        Text(
                            text = "💡 تنبيه: المبلغ المدخل ($inputtedDouble) يزيد عن متبقي السند ($currentRemaining). سيتم تسجيل المبلغ الزائد ($overAmt) كرصيد إضافي فائض لصاحب الوكالة عند المورد مباشرة بشكل صحيح ومنفصل.",
                            color = PalGoldCalligraphy,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Right
                        )
                    }

                    // 7. Payment Notes
                    OutlinedTextField(
                        value = paymentNotesInput,
                        onValueChange = { paymentNotesInput = it },
                        label = { Text("ملاحظات إضافية على السداد", color = Color.Gray) },
                        textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 12.sp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PalGreenLight,
                            unfocusedBorderColor = PalBlackLight
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = false,
                        maxLines = 2
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amount = paymentAmountInput.toDoubleOrNull() ?: 0.0
                        if (selectedPurchaseForPayment == null) {
                            android.widget.Toast.makeText(context, "الرجاء تحديد سند التوريد أو المرتجع المختار أولاً!", android.widget.Toast.LENGTH_SHORT).show()
                        } else if (selectedPurchaseForPayment!!.debtRemainingYer <= 0.0 && selectedPurchaseForPayment!!.debtRemainingSar <= 0.0) {
                            android.widget.Toast.makeText(context, "هذا سند التوريد مسدد بالكامل.", android.widget.Toast.LENGTH_LONG).show()
                        } else if (amount <= 0.0) {
                            android.widget.Toast.makeText(context, "الرجاء إدخال قيمة سداد صحيحة وموجبة!", android.widget.Toast.LENGTH_SHORT).show()
                        } else {
                            val finalPaymentDateStr = if (useAutoPaymentDate) Helpers.getCurrentDateTime() else customPaymentDate
                            val targetDateStr = finalPaymentDateStr.take(10)

                            val dAmt = demarAmountInput.toDoubleOrNull() ?: 0.0
                            if (dAmt > 0.0) {
                                val alreadyHasDemar = allPurchasesList.any { p ->
                                    p.supplierId == selectedSupplierForPayment!!.id &&
                                    p.date.take(10) == targetDateStr &&
                                    (p.demarSar > 0.0 || p.demarYer > 0.0)
                                }
                                if (alreadyHasDemar) {
                                    android.widget.Toast.makeText(
                                        context,
                                        "تنبيه: لقد تم تسجيل ضمار صافي البيعة لهذا اليوم ($targetDateStr) بالفعل لهذا المورد في عملية أخرى! لا يمكن تكرار ضمار اليوم مرتين.",
                                        android.widget.Toast.LENGTH_LONG
                                    ).show()
                                    return@Button
                                }
                            }

                            val details = buildString {
                                if (paymentTransferNumberInput.isNotEmpty()) {
                                    append("رقم الحوالة: $paymentTransferNumberInput")
                                }
                                if (paymentBankNameInput.isNotEmpty()) {
                                    if (isNotEmpty()) append(" - ")
                                    append("البنك: $paymentBankNameInput")
                                }
                                if (paymentNotesInput.isNotEmpty()) {
                                    if (isNotEmpty()) append(" - ")
                                    append(paymentNotesInput)
                                }
                                if (isEmpty()) {
                                    append("نقداً")
                                }
                            }

                            val dSar = if (demarCurrencySelected == "سعودي") dAmt else 0.0
                            val dYer = if (demarCurrencySelected == "سعودي") dAmt * sarToYerRate else dAmt

                            viewModel.paySupplierInvoice(
                                purchaseId = selectedPurchaseForPayment!!.id,
                                payAmount = amount,
                                currency = if (accountCurrency == "سعودي") "ريال سعودي" else "ريال يمني",
                                paymentDetails = details,
                                dateOfPayment = finalPaymentDateStr,
                                transferNumber = paymentTransferNumberInput,
                                bankName = paymentBankNameInput,
                                demarSar = dSar,
                                demarYer = dYer
                             )

                            android.widget.Toast.makeText(context, "تم قيد سداد الدفعة بنجاح وتصفية رصيد المورد للعملة المحددة!", android.widget.Toast.LENGTH_SHORT).show()
                            showSupplierPaymentDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PalGreenNormal)
                ) {
                    Text("إجراء السداد وحفظ", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSupplierPaymentDialog = false }) {
                    Text("إلغاء", color = PalWhiteMuted)
                }
            },
            containerColor = PalBlackNormal
        )
    }
}
