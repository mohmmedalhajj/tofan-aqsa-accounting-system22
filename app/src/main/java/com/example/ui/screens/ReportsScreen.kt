package com.example.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AppViewModel
import com.example.ui.components.UnifiedPeriodSelector
import com.example.ui.theme.*
import com.example.util.Helpers
import androidx.compose.ui.platform.testTag

data class TimelineOperation(
    val type: String,
    val docId: String,
    val date: String,
    val title: String,
    val details: String,
    val amount: Double,
    val isInflow: Boolean,
    val currency: String = "ريال يمني"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(viewModel: AppViewModel) {
    val context = LocalContext.current
    val invoices by viewModel.allInvoices.collectAsState()
    val expenses by viewModel.allExpenses.collectAsState()
    val taxHistory by viewModel.allTaxHistory.collectAsState()
    val purchases by viewModel.allPurchases.collectAsState()
    val transfers by viewModel.allTransfers.collectAsState()
    val allPurchaseItems by viewModel.allPurchaseItems.collectAsState()
    val allInvoiceItems by viewModel.allInvoiceItems.collectAsState()
    val rateVal by viewModel.sarToYerExchangeRate.collectAsState()

    var showBluetoothPrintTrigger by remember { mutableStateOf(false) }
    var bluetoothPrintText by remember { mutableStateOf("") }

    var selectedPeriod by remember { mutableStateOf(0) } // 0: Daily, 1: Weekly, 2: Monthly, 3: Yearly, 4: Archive (All Time), 5: Custom
    var activeCurrencyTab by remember { mutableStateOf(0) } // 0: ريال يمني, 1: ريال سعودي
    var customReportsType by remember { mutableStateOf("يوم") }
    var customReportsValue by remember { mutableStateOf(Helpers.getCurrentDate()) }
    var reportsReportDate by remember { mutableStateOf(Helpers.getCurrentDateTime()) }

    val todayStr = Helpers.getCurrentDate()
    val curMonthStr = todayStr.substring(0, 7)
    val curYearStr = todayStr.substring(0, 4)

    val dateFilter = when (selectedPeriod) {
        0 -> todayStr
        1 -> "7 أيام الماضية"
        2 -> curMonthStr
        3 -> curYearStr
        5 -> "$customReportsType : $customReportsValue"
        else -> "جميع الأوقات"
    }

    val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
    val todayTime = try { sdf.parse(todayStr)?.time ?: 0L } catch(e: Exception) { 0L }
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

    val matchesCustomFilter: (String) -> Boolean = { dateStr ->
        val dateOnly = dateStr.take(10)
        when (customReportsType) {
            "يوم" -> dateOnly == customReportsValue
            "شهر" -> dateOnly.startsWith(customReportsValue)
            "سنة" -> dateOnly.startsWith(customReportsValue)
            else -> true
        }
    }

    val filteredInvoices = when (selectedPeriod) {
        0 -> invoices.filter { it.date.startsWith(todayStr) }
        1 -> invoices.filter { isWeekly(it.date) }
        2 -> invoices.filter { it.date.startsWith(curMonthStr) }
        3 -> invoices.filter { it.date.startsWith(curYearStr) }
        5 -> invoices.filter { matchesCustomFilter(it.date) }
        else -> invoices
    }
    val filteredExpenses = when (selectedPeriod) {
        0 -> expenses.filter { it.date.startsWith(todayStr) }
        1 -> expenses.filter { isWeekly(it.date) }
        2 -> expenses.filter { it.date.startsWith(curMonthStr) }
        3 -> expenses.filter { it.date.startsWith(curYearStr) }
        5 -> expenses.filter { matchesCustomFilter(it.date) }
        else -> expenses
    }
    val filteredPurchases = when (selectedPeriod) {
        0 -> purchases.filter { it.date.startsWith(todayStr) }
        1 -> purchases.filter { isWeekly(it.date) }
        2 -> purchases.filter { it.date.startsWith(curMonthStr) }
        3 -> purchases.filter { it.date.startsWith(curYearStr) }
        5 -> purchases.filter { matchesCustomFilter(it.date) }
        else -> purchases
    }
    val filteredTaxHistory = when (selectedPeriod) {
        0 -> taxHistory.filter { it.date.startsWith(todayStr) }
        1 -> taxHistory.filter { isWeekly(it.date) }
        2 -> taxHistory.filter { it.date.startsWith(curMonthStr) }
        3 -> taxHistory.filter { it.date.startsWith(curYearStr) }
        5 -> taxHistory.filter { matchesCustomFilter(it.date) }
        else -> taxHistory
    }
    val filteredTransfers = when (selectedPeriod) {
        0 -> transfers.filter { it.date.startsWith(todayStr) }
        1 -> transfers.filter { isWeekly(it.date) }
        2 -> transfers.filter { it.date.startsWith(curMonthStr) }
        3 -> transfers.filter { it.date.startsWith(curYearStr) }
        5 -> transfers.filter { matchesCustomFilter(it.date) }
        else -> transfers
    }

    val totalSalesYer = filteredInvoices.sumOf {
        if (it.totalAmountYer > 0.0) it.totalAmountYer
        else if (it.currency.contains("يمني")) it.totalAmount
        else 0.0
    }
    val totalSalesSar = filteredInvoices.sumOf {
        if (it.totalAmountSar > 0.0) it.totalAmountSar
        else if (it.currency.contains("سعودي")) it.totalAmount
        else 0.0
    }

    val totalExpensesYer = filteredExpenses.filter { it.currency.contains("يمني") }.sumOf { it.amount }
    val totalExpensesSar = filteredExpenses.filter { it.currency.contains("سعودي") }.sumOf { it.amount }

    val totalPurchasesYer = filteredPurchases.sumOf {
        if (it.totalAmountYer > 0.0) it.totalAmountYer
        else if (it.currency.contains("يمني")) it.totalAmount
        else 0.0
    }
    val totalPurchasesSar = filteredPurchases.sumOf {
        if (it.totalAmountSar > 0.0) it.totalAmountSar
        else if (it.currency.contains("سعودي")) it.totalAmount
        else 0.0
    }

    val totalPurchasesPaidYer = filteredPurchases.sumOf {
        if (it.totalAmountYer > 0.0) {
            if (it.paidAmountYer > it.totalAmountYer) it.totalAmountYer else it.paidAmountYer
        } else if (it.currency.contains("يمني")) {
            if (it.paidAmount > it.totalAmount) it.totalAmount else it.paidAmount
        } else 0.0
    }
    val totalPurchasesPaidSar = filteredPurchases.sumOf {
        if (it.totalAmountSar > 0.0) {
            if (it.paidAmountSar > it.totalAmountSar) it.totalAmountSar else it.paidAmountSar
        } else if (it.currency.contains("سعودي")) {
            if (it.paidAmount > it.totalAmount) it.totalAmount else it.paidAmount
        } else 0.0
    }

    // Independent overpayment surpluses in favor of the agency/agency credits
    val totalSupplierSurplusYer = filteredPurchases.sumOf {
        if (it.totalAmountYer > 0.0) {
            if (it.paidAmountYer > it.totalAmountYer) (it.paidAmountYer - it.totalAmountYer) else 0.0
        } else if (it.currency.contains("يمني")) {
            if (it.paidAmount > it.totalAmount) (it.paidAmount - it.totalAmount) else 0.0
        } else 0.0
    }
    val totalSupplierSurplusSar = filteredPurchases.sumOf {
        if (it.totalAmountSar > 0.0) {
            if (it.paidAmountSar > it.totalAmountSar) (it.paidAmountSar - it.totalAmountSar) else 0.0
        } else if (it.currency.contains("سعودي")) {
            if (it.paidAmount > it.totalAmount) (it.paidAmount - it.totalAmount) else 0.0
        } else 0.0
    }

    val totalTaxAmountYer = filteredTaxHistory.sumOf { it.taxAmount }
    val totalStallOutflowYer = filteredTaxHistory.sumOf { it.stallOutflow }
    val totalLaborOutflowYer = filteredTaxHistory.sumOf { it.laborOutflow }

    val totalTransferredYer = filteredTransfers.filter { it.currency.contains("يمني") }.sumOf { it.amount }
    val totalTransferredSar = filteredTransfers.filter { it.currency.contains("سعودي") }.sumOf { it.amount }

    val customerPayments by viewModel.allPayments.collectAsState()
    val filteredCustomerPayments = when (selectedPeriod) {
        0 -> customerPayments.filter { it.date.startsWith(todayStr) }
        1 -> customerPayments.filter { isWeekly(it.date) }
        2 -> customerPayments.filter { it.date.startsWith(curMonthStr) }
        3 -> customerPayments.filter { it.date.startsWith(curYearStr) }
        5 -> customerPayments.filter { matchesCustomFilter(it.date) }
        else -> customerPayments
    }
    val totalCollectionsYer = filteredCustomerPayments.filter { it.currency.contains("يمني") }.sumOf { it.amount }
    val totalCollectionsSar = filteredCustomerPayments.filter { it.currency.contains("سعودي") }.sumOf { it.amount }

    val totalCashReceivedYer = filteredInvoices.sumOf {
        if (it.totalAmountYer > 0.0) {
            if (it.paymentMethodYer == "نقداً" || it.paymentMethodYer == "دفع جزئي") it.paidAmountYer else 0.0
        } else {
            if (it.currency.contains("يمني") && (it.paymentMethod == "نقداً" || it.paymentMethod == "دفع جزئي")) it.paidAmount else 0.0
        }
    }
    val totalCashReceivedSar = filteredInvoices.sumOf {
        if (it.totalAmountSar > 0.0) {
            if (it.paymentMethodSar == "نقداً" || it.paymentMethodSar == "دفع جزئي") it.paidAmountSar else 0.0
        } else {
            if (it.currency.contains("سعودي") && (it.paymentMethod == "نقداً" || it.paymentMethod == "دفع جزئي")) it.paidAmount else 0.0
        }
    }

    val totalTransferReceivedYer = filteredInvoices.sumOf {
        if (it.totalAmountYer > 0.0) {
            if (it.paymentMethodYer == "تحويل") it.paidAmountYer else 0.0
        } else {
            if (it.currency.contains("يمني") && it.paymentMethod == "تحويل") it.paidAmount else 0.0
        }
    }
    val totalTransferReceivedSar = filteredInvoices.sumOf {
        if (it.totalAmountSar > 0.0) {
            if (it.paymentMethodSar == "تحويل") it.paidAmountSar else 0.0
        } else {
            if (it.currency.contains("سعودي") && it.paymentMethod == "تحويل") it.paidAmount else 0.0
        }
    }

    val totalDepositReceivedYer = filteredInvoices.sumOf {
        if (it.totalAmountYer > 0.0) {
            if (it.paymentMethodYer == "إيداع") it.paidAmountYer else 0.0
        } else {
            if (it.currency.contains("يمني") && it.paymentMethod == "إيداع") it.paidAmount else 0.0
        }
    }
    val totalDepositReceivedSar = filteredInvoices.sumOf {
        if (it.totalAmountSar > 0.0) {
            if (it.paymentMethodSar == "إيداع") it.paidAmountSar else 0.0
        } else {
            if (it.currency.contains("سعودي") && it.paymentMethod == "إيداع") it.paidAmount else 0.0
        }
    }

    val totalCreditSalesYer = filteredInvoices.sumOf {
        if (it.totalAmountYer > 0.0) {
            if (it.paymentMethodYer == "آجل") it.totalAmountYer else 0.0
        } else {
            if (it.currency.contains("يمني") && it.paymentMethod == "آجل") it.totalAmount else 0.0
        }
    }
    val totalCreditSalesSar = filteredInvoices.sumOf {
        if (it.totalAmountSar > 0.0) {
            if (it.paymentMethodSar == "آجل") it.totalAmountSar else 0.0
        } else {
            if (it.currency.contains("سعودي") && it.paymentMethod == "آجل") it.totalAmount else 0.0
        }
    }

    val totalNewDebtsYer = filteredInvoices.sumOf {
        if (it.totalAmountYer > 0.0) it.debtAmountYer
        else if (it.currency.contains("يمني")) it.debtAmount
        else 0.0
    }
    val totalNewDebtsSar = filteredInvoices.sumOf {
        if (it.totalAmountSar > 0.0) it.debtAmountSar
        else if (it.currency.contains("سعودي")) it.debtAmount
        else 0.0
    }

    val salesInflowCashYer = totalCashReceivedYer + totalTransferReceivedYer + totalDepositReceivedYer
    val salesInflowCashSar = totalCashReceivedSar + totalTransferReceivedSar + totalDepositReceivedSar

    val netActualCashYer = (salesInflowCashYer + totalCollectionsYer) - (totalPurchasesPaidYer + totalExpensesYer + totalTaxAmountYer + totalStallOutflowYer + totalLaborOutflowYer + totalTransferredYer)
    val netActualCashSar = (salesInflowCashSar + totalCollectionsSar) - (totalPurchasesPaidSar + totalExpensesSar + totalTransferredSar)

    val netActualProfitYer = (salesInflowCashYer + totalCollectionsYer) - (totalPurchasesPaidYer + totalExpensesYer + totalTaxAmountYer + totalStallOutflowYer + totalLaborOutflowYer)
    val netActualProfitSar = (salesInflowCashSar + totalCollectionsSar) - (totalPurchasesPaidSar + totalExpensesSar)

    val timelineOps = remember(filteredInvoices, filteredExpenses, filteredPurchases, filteredTransfers, filteredTaxHistory, allPurchaseItems, allInvoiceItems) {
        val list = mutableListOf<TimelineOperation>()
        
        filteredInvoices.forEach { inv ->
            val items = allInvoiceItems.filter { it.invoiceId == inv.id }
            val itemsDetail = if (items.isNotEmpty()) {
                "الأصناف: " + items.joinToString(", ") { "${it.itemName} (${Helpers.formatQuantity(it.quantity)} حبة x ${Helpers.formatMoney(it.unitPrice)})" }
            } else ""

            if (inv.totalAmountYer > 0.0 && inv.totalAmountSar > 0.0) {
                list.add(
                    TimelineOperation(
                        type = "مبيعات",
                        docId = "فاتورة مبيعات #${inv.id}",
                        date = inv.date,
                        title = "فاتورة بيع (يمني) للزبون: ${inv.customerName}",
                        details = "طريقة الدفع: ${inv.paymentMethodYer} • المدفوع: ${Helpers.formatMoney(inv.paidAmountYer)} • المتبقي: ${Helpers.formatMoney(inv.debtAmountYer)}" + if (itemsDetail.isNotEmpty()) " • $itemsDetail" else "",
                        amount = inv.totalAmountYer,
                        isInflow = true,
                        currency = "ريال يمني"
                    )
                )
                list.add(
                    TimelineOperation(
                        type = "مبيعات",
                        docId = "فاتورة مبيعات #${inv.id}",
                        date = inv.date,
                        title = "فاتورة بيع (سعودي) للزبون: ${inv.customerName}",
                        details = "طريقة الدفع: ${inv.paymentMethodSar} • المدفوع: ${Helpers.formatMoney(inv.paidAmountSar)} • المتبقي: ${Helpers.formatMoney(inv.debtAmountSar)}" + if (itemsDetail.isNotEmpty()) " • $itemsDetail" else "",
                        amount = inv.totalAmountSar,
                        isInflow = true,
                        currency = "ريال سعودي"
                    )
                )
            } else {
                val dispTotal = if (inv.totalAmountSar > 0.0) inv.totalAmountSar else if (inv.totalAmountYer > 0.0) inv.totalAmountYer else inv.totalAmount
                val dispPaid = if (inv.totalAmountSar > 0.0) inv.paidAmountSar else if (inv.totalAmountYer > 0.0) inv.paidAmountYer else inv.paidAmount
                val dispDebt = if (inv.totalAmountSar > 0.0) inv.debtAmountSar else if (inv.totalAmountYer > 0.0) inv.debtAmountYer else inv.debtAmount
                val dispCurr = if (inv.totalAmountSar > 0.0 || inv.currency.contains("سعودي")) "ريال سعودي" else "ريال يمني"
                val fullDetails = "طريقة الدفع: ${inv.paymentMethod} • المدفوع: ${Helpers.formatMoney(dispPaid)} • المتبقي: ${Helpers.formatMoney(dispDebt)}" + if (itemsDetail.isNotEmpty()) " • $itemsDetail" else ""

                list.add(
                    TimelineOperation(
                        type = "مبيعات",
                        docId = "فاتورة مبيعات #${inv.id}",
                        date = inv.date,
                        title = "فاتورة بيع للزبون: ${inv.customerName}",
                        details = fullDetails,
                        amount = dispTotal,
                        isInflow = true,
                        currency = dispCurr
                    )
                )
            }
        }
        
        filteredPurchases.forEach { pur ->
            val items = allPurchaseItems.filter { it.purchaseId == pur.id }
            val itemsDetail = if (items.isNotEmpty()) {
                "الأصناف: " + items.joinToString(", ") { "${it.itemName} (${Helpers.formatQuantity(it.quantity)} حبة x ${Helpers.formatMoney(it.unitPrice)})" }
            } else ""

            if (pur.totalAmountYer > 0.0 && pur.totalAmountSar > 0.0) {
                list.add(
                    TimelineOperation(
                        type = "مشتريات",
                        docId = "أمر توريد #${pur.id}",
                        date = pur.date,
                        title = "توريد بضاعة (يمني) من المورد",
                        details = "طريقة الدفع: ${pur.paymentMethod} • المدفوع: ${Helpers.formatMoney(pur.paidAmount * (pur.totalAmountYer / pur.totalAmount))} • المتبقي: ${Helpers.formatMoney(pur.debtRemaining * (pur.totalAmountYer / pur.totalAmount))}" + if (itemsDetail.isNotEmpty()) " • $itemsDetail" else "",
                        amount = pur.totalAmountYer,
                        isInflow = false,
                        currency = "ريال يمني"
                    )
                )
                list.add(
                    TimelineOperation(
                        type = "مشتريات",
                        docId = "أمر توريد #${pur.id}",
                        date = pur.date,
                        title = "توريد بضاعة (سعودي) من المورد",
                        details = "طريقة الدفع: ${pur.paymentMethod} • المدفوع: ${Helpers.formatMoney(pur.paidAmount * (pur.totalAmountSar / pur.totalAmount))} • المتبقي: ${Helpers.formatMoney(pur.debtRemaining * (pur.totalAmountSar / pur.totalAmount))}" + if (itemsDetail.isNotEmpty()) " • $itemsDetail" else "",
                        amount = pur.totalAmountSar,
                        isInflow = false,
                        currency = "ريال سعودي"
                    )
                )
            } else {
                val fullDetails = "طريقة الدفع: ${pur.paymentMethod} • المدفوع: ${Helpers.formatMoney(pur.paidAmount)} • المتبقي: ${Helpers.formatMoney(pur.debtRemaining)}" + if (itemsDetail.isNotEmpty()) " • $itemsDetail" else ""
                list.add(
                    TimelineOperation(
                        type = "مشتريات",
                        docId = "أمر توريد #${pur.id}",
                        date = pur.date,
                        title = "توريد بضاعة من المورد",
                        details = fullDetails,
                        amount = pur.totalAmount,
                        isInflow = false,
                        currency = pur.currency
                    )
                )
            }
        }
        
        filteredExpenses.forEach { exp ->
            list.add(
                TimelineOperation(
                    type = "مصروفات",
                    docId = "سند صرف #${exp.id}",
                    date = exp.date,
                    title = "مصاريف تشغيلية: ${exp.category}",
                    details = exp.notes.ifEmpty { "مصاريف عامة" },
                    amount = exp.amount,
                    isInflow = false,
                    currency = exp.currency
                )
            )
        }
        
        filteredTransfers.forEach { tr ->
            list.add(
                TimelineOperation(
                    type = "حوالة",
                    docId = "حوالة مالية #${tr.id}",
                    date = tr.date,
                    title = "تحويل مالي من [${tr.sender}] ➔ إلى [${tr.receiver}]",
                    details = "مرجع: ${tr.referenceNumber.ifEmpty { "لا يوجد" }} • البيان: ${tr.statement}",
                    amount = tr.amount,
                    isInflow = false,
                    currency = tr.currency
                )
            )
        }
        
        filteredTaxHistory.forEach { tax ->
            list.add(
                TimelineOperation(
                    type = "رسوم",
                    docId = "رسوم يومية بتاريخ ${tax.date}",
                    date = tax.date,
                    title = "سجل التكلفة والرسوم والضرائب اليومية",
                    details = "ضريبة القات: ${Helpers.formatMoney(tax.taxAmount)} • خرج المفرش: ${Helpers.formatMoney(tax.stallOutflow)} • خرج العمال: ${Helpers.formatMoney(tax.laborOutflow)}",
                    amount = tax.taxAmount + tax.stallOutflow + tax.laborOutflow,
                    isInflow = false,
                    currency = "ريال يمني"
                )
            )
        }
        
        list.sortByDescending { it.date }
        list
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "التقارير المالية والتحليل الإحصائي",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateBack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "رجوع",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PalGreenDark)
            )
        },
        containerColor = PalBlackDark
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Institutional Brand Title Card
            Card(
                colors = CardDefaults.cardColors(containerColor = PalBlackNormal),
                border = BorderStroke(1.dp, PalGreenDark)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val bAppName = com.example.util.BrandingManager.appName.ifEmpty { "وكالة طوفان الأقصى" }
                    val bAgencyName = com.example.util.BrandingManager.agencyName.ifEmpty { "لأجود أنواع القات الصعدي" }
                    val bOwnerName = com.example.util.BrandingManager.ownerName.ifEmpty { "أحمد منصور" }
                    Text(
                        text = bAppName,
                        color = PalGoldCalligraphy,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "$bOwnerName • $bAgencyName",
                        color = PalWhitePure,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            // Tabs to select filter
            ScrollableTabRow(
                selectedTabIndex = selectedPeriod,
                containerColor = PalBlackNormal,
                contentColor = PalGreenLight,
                edgePadding = 8.dp,
                modifier = Modifier.clip(RoundedCornerShape(8.dp))
            ) {
                Tab(selected = selectedPeriod == 0, onClick = { selectedPeriod = 0 }, text = { Text("اليومية", fontSize = 11.sp, fontWeight = FontWeight.Bold) })
                Tab(selected = selectedPeriod == 1, onClick = { selectedPeriod = 1 }, text = { Text("أسبوعية", fontSize = 11.sp, fontWeight = FontWeight.Bold) })
                Tab(selected = selectedPeriod == 2, onClick = { selectedPeriod = 2 }, text = { Text("الشهرية", fontSize = 11.sp, fontWeight = FontWeight.Bold) })
                Tab(selected = selectedPeriod == 3, onClick = { selectedPeriod = 3 }, text = { Text("السنوية", fontSize = 11.sp, fontWeight = FontWeight.Bold) })
                Tab(selected = selectedPeriod == 4, onClick = { selectedPeriod = 4 }, text = { Text("الأرشيف", fontSize = 11.sp, fontWeight = FontWeight.Bold) })
                Tab(selected = selectedPeriod == 5, onClick = { selectedPeriod = 5 }, text = { Text("تقويم مخصص 📆", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PalGoldCalligraphy) })
            }

            if (selectedPeriod == 5) {
                UnifiedPeriodSelector(
                    initialType = customReportsType,
                    initialValue = customReportsValue,
                    onPeriodChanged = { type, finalVal ->
                        customReportsType = type
                        customReportsValue = finalVal
                        reportsReportDate = finalVal
                    }
                )
            }

            val periodLabel = when (selectedPeriod) {
                0 -> "تقرير أداء اليوم ($dateFilter)"
                1 -> "تقرير أداء الأسبوع الحالي ($dateFilter)"
                2 -> "تقرير أداء الشهر ($dateFilter)"
                3 -> "تقرير أداء السنة ($dateFilter)"
                5 -> "تقرير أداء الفترة المخصصة ($dateFilter)"
                else -> "تقرير الأداء المالي والأرشيف العام (شامل ماليًا)"
            }

            Text(
                text = periodLabel,
                color = PalWhitePure,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                textAlign = TextAlign.Right,
                modifier = Modifier.fillMaxWidth()
            )

            // Separator Tabs for YER vs SAR
            TabRow(
                selectedTabIndex = activeCurrencyTab,
                containerColor = PalBlackNormal,
                contentColor = PalGreenLight,
                modifier = Modifier.clip(RoundedCornerShape(8.dp))
            ) {
                Tab(
                    selected = activeCurrencyTab == 0,
                    onClick = { activeCurrencyTab = 0 },
                    text = { Text("🇾🇪 ريال يمني (منفصل)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (activeCurrencyTab == 0) PalGreenLight else PalWhiteMuted) }
                )
                Tab(
                    selected = activeCurrencyTab == 1,
                    onClick = { activeCurrencyTab = 1 },
                    text = { Text("🇸🇦 ريال سعودي (منفصل)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (activeCurrencyTab == 1) PalGreenLight else PalWhiteMuted) }
                )
            }

            if (activeCurrencyTab == 0) {
                // Profit / Loss Indicator Badge - YER
                val isProfitYer = netActualProfitYer >= 0
                val statusTextYer = if (isProfitYer) "📈 حالة الأرباح: صافي أرباح بالريال اليمني" else "📉 حالة الحساب: صافي خسارة بالريال اليمني"
                val statusColorYer = if (isProfitYer) PalGreenLight else PalRedLight
                val statusBgYer = if (isProfitYer) PalGreenLight.copy(0.12f) else PalRedLight.copy(0.12f)
                val statusBorderYer = if (isProfitYer) PalGreenLight.copy(0.3f) else PalRedLight.copy(0.3f)

                Card(
                    colors = CardDefaults.cardColors(containerColor = statusBgYer),
                    border = BorderStroke(1.dp, statusBorderYer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp).fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (isProfitYer) Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                            contentDescription = null,
                            tint = statusColorYer,
                            modifier = Modifier.size(24.dp)
                        )
                        Column {
                            Text(statusTextYer, color = statusColorYer, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(
                                "المجموع المالي المحقق: " + Helpers.formatWithCurrency(netActualProfitYer, "ريال يمني"),
                                color = PalWhitePure,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                // YER Performance Details Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = PalBlackNormal),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(0.5.dp, Color(0xFF222222))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "📊 تفاصيل القيود بالريال اليمني",
                            color = PalGreenLight,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "صافي النقدية الفعلية (الخزينة):", color = PalWhitePure, fontSize = 12.sp)
                            Text(
                                text = Helpers.formatWithCurrency(netActualCashYer, "ريال يمني"),
                                color = if (netActualCashYer >= 0) PalGreenLight else PalRedLight,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "صافي الربح الفعلي المالي 💰:", color = PalWhitePure, fontSize = 12.sp)
                            Text(
                                text = Helpers.formatWithCurrency(netActualProfitYer, "ريال يمني"),
                                color = PalGoldCalligraphy,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }

                        Divider(color = Color(0xFF222222), thickness = 1.dp)

                        Text(
                            text = "تفاصيل الإيرادات والمقبوضات اليوم اليمني (+):",
                            color = PalGreenLight,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        ReportBreakdownRow(label = "إجمالي المبيعات الكلية (+)", amount = totalSalesYer, isNegative = false, currency = "ريال يمني")
                        ReportBreakdownRow(label = "👈 المقبوض نقداً (كاش)", amount = totalCashReceivedYer, isNegative = false, tintColor = PalWhiteMuted, currency = "ريال يمني")
                        ReportBreakdownRow(label = "👈 المقبوض بنظام تحويل بنكي", amount = totalTransferReceivedYer, isNegative = false, tintColor = PalWhiteMuted, currency = "ريال يمني")
                        ReportBreakdownRow(label = "👈 المقبوض بنظام إيداع صرافة", amount = totalDepositReceivedYer, isNegative = false, tintColor = PalWhiteMuted, currency = "ريال يمني")
                        ReportBreakdownRow(label = "👈 مبيعات كليّة آجلة (على الحساب)", amount = totalCreditSalesYer, isNegative = false, tintColor = Color.Gray, currency = "ريال يمني")
                        ReportBreakdownRow(label = "إجمالي الديون الجديدة المسجلة (-)", amount = totalNewDebtsYer, isNegative = true, tintColor = PalRedLight, currency = "ريال يمني")
                        ReportBreakdownRow(label = "إجمالي تحصيلات ديون الزبائن (+)", amount = totalCollectionsYer, isNegative = false, tintColor = PalGoldCalligraphy, currency = "ريال يمني")

                        Divider(color = Color(0xFF222222), thickness = 0.5.dp)

                        Text(
                            text = "تفاصيل المدفوعات والخرجات اليمني (-):",
                            color = PalRedLight,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        ReportBreakdownRow(label = "إجمالي مدفوعات المشتريات والموردين", amount = totalPurchasesPaidYer, isNegative = true, currency = "ريال يمني")
                        if (totalSupplierSurplusYer > 0.0) {
                            ReportBreakdownRow(label = "👈 رصيد فائض فائض مستقل للوكالة", amount = totalSupplierSurplusYer, isNegative = false, tintColor = PalGreenLight, currency = "ريال يمني")
                        }
                        ReportBreakdownRow(label = "ضرائب ورسوم القات المسددة", amount = totalTaxAmountYer, isNegative = true, currency = "ريال يمني")
                        ReportBreakdownRow(label = "خرج المفرش وعمال اليومية", amount = totalStallOutflowYer + totalLaborOutflowYer, isNegative = true, currency = "ريال يمني")
                        ReportBreakdownRow(label = "مصاريف تشغيلية وعامة أخرى", amount = totalExpensesYer, isNegative = true, currency = "ريال يمني")
                        ReportBreakdownRow(label = "حركات الحوالات المالية الصادرة", amount = totalTransferredYer, isNegative = true, tintColor = PalWhiteSoft, currency = "ريال يمني")
                    }
                }
            } else {
                // Profit / Loss Indicator Badge - SAR
                val isProfitSar = netActualProfitSar >= 0
                val statusTextSar = if (isProfitSar) "📈 حالة الأرباح: صافي أرباح بالريال السعودي" else "📉 حالة الحساب: صافي خسارة بالريال السعودي"
                val statusColorSar = if (isProfitSar) PalGreenLight else PalRedLight
                val statusBgSar = if (isProfitSar) PalGreenLight.copy(0.12f) else PalRedLight.copy(0.12f)
                val statusBorderSar = if (isProfitSar) PalGreenLight.copy(0.3f) else PalRedLight.copy(0.3f)

                Card(
                    colors = CardDefaults.cardColors(containerColor = statusBgSar),
                    border = BorderStroke(1.dp, statusBorderSar),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp).fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (isProfitSar) Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                            contentDescription = null,
                            tint = statusColorSar,
                            modifier = Modifier.size(24.dp)
                        )
                        Column {
                            Text(statusTextSar, color = statusColorSar, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(
                                "المجموع المالي المحقق: " + Helpers.formatWithCurrency(netActualProfitSar, "ريال سعودي"),
                                color = PalWhitePure,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            )
                            Text(
                                "ما يعادل بالريال اليمني: " + Helpers.formatWithCurrency(netActualProfitSar * rateVal, "ريال يمني"),
                                color = PalGreenLight,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                // SAR Performance Details Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = PalBlackNormal),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(0.5.dp, Color(0xFF222222))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "📊 تفاصيل القيود بالريال السعودي",
                            color = PalGreenLight,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "صافي النقدية الفعلية (الخزينة):", color = PalWhitePure, fontSize = 12.sp)
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = Helpers.formatWithCurrency(netActualCashSar, "ريال سعودي"),
                                    color = if (netActualCashSar >= 0) PalGreenLight else PalRedLight,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "ما يعادل: " + Helpers.formatWithCurrency(netActualCashSar * rateVal, "ريال يمني"),
                                    color = if (netActualCashSar >= 0) PalGreenLight.copy(alpha = 0.8f) else PalRedLight.copy(alpha = 0.8f),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "صافي الربح الفعلي المالي 💰:", color = PalWhitePure, fontSize = 12.sp)
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = Helpers.formatWithCurrency(netActualProfitSar, "ريال سعودي"),
                                    color = PalGoldCalligraphy,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "ما يعادل: " + Helpers.formatWithCurrency(netActualProfitSar * rateVal, "ريال يمني"),
                                    color = PalGreenLight,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Divider(color = Color(0xFF222222), thickness = 1.dp)

                        Text(
                            text = "تفاصيل الإيرادات والمقبوضات السعودي (+):",
                            color = PalGreenLight,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        ReportBreakdownRow(label = "إجمالي المبيعات الكلية (+)", amount = totalSalesSar, isNegative = false, currency = "ريال سعودي")
                        ReportBreakdownRow(label = "👈 المقبوض نقداً (كاش)", amount = totalCashReceivedSar, isNegative = false, tintColor = PalWhiteMuted, currency = "ريال سعودي")
                        ReportBreakdownRow(label = "👈 المقبوض بنظام تحويل بنكي", amount = totalTransferReceivedSar, isNegative = false, tintColor = PalWhiteMuted, currency = "ريال سعودي")
                        ReportBreakdownRow(label = "👈 المقبوض بنظام إيداع صرافة", amount = totalDepositReceivedSar, isNegative = false, tintColor = PalWhiteMuted, currency = "ريال سعودي")
                        ReportBreakdownRow(label = "👈 مبيعات كليّة آجلة (على الحساب)", amount = totalCreditSalesSar, isNegative = false, tintColor = Color.Gray, currency = "ريال سعودي")
                        ReportBreakdownRow(label = "إجمالي الديون الجديدة المسجلة (-)", amount = totalNewDebtsSar, isNegative = true, tintColor = PalRedLight, currency = "ريال سعودي")
                        ReportBreakdownRow(label = "إجمالي تحصيلات ديون الزبائن (+)", amount = totalCollectionsSar, isNegative = false, tintColor = PalGoldCalligraphy, currency = "ريال سعودي")

                        Divider(color = Color(0xFF222222), thickness = 0.5.dp)

                        Text(
                            text = "تفاصيل المدفوعات والخرجات السعودي (-):",
                            color = PalRedLight,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        ReportBreakdownRow(label = "إجمالي مدفوعات المشتريات والموردين", amount = totalPurchasesPaidSar, isNegative = true, currency = "ريال سعودي")
                        if (totalSupplierSurplusSar > 0.0) {
                            ReportBreakdownRow(label = "👈 رصيد فائض فائض مستقل للوكالة", amount = totalSupplierSurplusSar, isNegative = false, tintColor = PalGreenLight, currency = "ريال سعودي")
                        }
                        ReportBreakdownRow(label = "مصاريف تشغيلية وعامة أخرى", amount = totalExpensesSar, isNegative = true, currency = "ريال سعودي")
                        ReportBreakdownRow(label = "حركات الحوالات المالية الصادرة", amount = totalTransferredSar, isNegative = true, tintColor = PalWhiteSoft, currency = "ريال سعودي")
                    }
                }
            }

            // Real-time Canvas Chart Visualization
            Text(
                text = "مقارنة نسب الأداء المالي والتحليلي",
                color = PalWhiteSoft,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = PalBlackNormal),
                border = BorderStroke(0.5.dp, Color(0xFF222222))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text("🇾🇪 ريال يمني:", color = PalGreenLight, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    val maxValYer = maxOf(totalSalesYer, totalPurchasesYer, totalTaxAmountYer + totalStallOutflowYer + totalLaborOutflowYer + totalExpensesYer, 1.0)
                    ChartBarItem(label = "إيراد المبيعات (يمني)", amount = totalSalesYer, maxAmount = maxValYer, color = PalGreenLight)
                    ChartBarItem(label = "قيمة المشتريات (يمني)", amount = totalPurchasesYer, maxAmount = maxValYer, color = PalRedLight)
                    ChartBarItem(label = "مجموع الرسوم (يمني)", amount = totalTaxAmountYer + totalStallOutflowYer + totalLaborOutflowYer, maxAmount = maxValYer, color = PalGoldCalligraphy)
                    ChartBarItem(label = "مصروفات تشغيلية (يمني)", amount = totalExpensesYer, maxAmount = maxValYer, color = Color(0xFF42A5F5))

                    Divider(color = Color(0xFF222222), modifier = Modifier.padding(vertical = 4.dp))

                    Text("🇸🇦 ريال سعودي:", color = PalGreenLight, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    val maxValSar = maxOf(totalSalesSar, totalPurchasesSar, totalExpensesSar, 1.0)
                    ChartBarItem(label = "إيراد المبيعات (سعودي)", amount = totalSalesSar, maxAmount = maxValSar, color = PalGreenLight)
                    ChartBarItem(label = "قيمة المشتريات (سعودي)", amount = totalPurchasesSar, maxAmount = maxValSar, color = PalRedLight)
                    ChartBarItem(label = "مصروفات تشغيلية (سعودي)", amount = totalExpensesSar, maxAmount = maxValSar, color = Color(0xFF42A5F5))
                }
            }

            // Shared Document / Message Formulation
            val shareTitle = when (selectedPeriod) {
                0 -> "تقرير اليوم المالي التفصيلي"
                1 -> "تقرير الأسبوع المالي التفصيلي"
                2 -> "تقرير الشهر المالي التفصيلي"
                3 -> "تقرير السنة المالي التفصيلي"
                else -> "تقرير الأداء المالي والأرشيف العام الشامل"
            }

            val currencyLabel = if (activeCurrencyTab == 0) "الريال اليمني" else "الريال السعودي"
            val currencySuffix = if (activeCurrencyTab == 0) "ريال يمني" else "ريال سعودي"
            val filterCurrencyName = if (activeCurrencyTab == 0) "يمني" else "سعودي"

            val filteredTimelineOps = remember(timelineOps, activeCurrencyTab) {
                timelineOps.filter { it.currency.contains(filterCurrencyName) }
            }
            
            val archiveMsg = remember(activeCurrencyTab, filteredTimelineOps, totalSalesYer, totalSalesSar, netActualCashYer, netActualCashSar, netActualProfitYer, netActualProfitSar, reportsReportDate, dateFilter) {
                buildString {
                    val bAppName = com.example.util.BrandingManager.appName.ifEmpty { "وكالة طوفان الأقصى" }
                    val bAgencyName = com.example.util.BrandingManager.agencyName.ifEmpty { "لأجود أنواع القات الصعدي" }
                    val bOwnerName = com.example.util.BrandingManager.ownerName.ifEmpty { "أحمد منصور" }
                    appendLine("📝 $bAppName - $bAgencyName")
                    appendLine("👤 صاحب الوكالة: $bOwnerName")
                    appendLine("📊 الأرشيف والسجل المالي ($shareTitle)")
                    appendLine("💵 العملة والفرع: $currencyLabel (منفصل)")
                    appendLine("📅 تاريخ التصدير: $reportsReportDate")
                    appendLine("========================================")
                    if (activeCurrencyTab == 0) {
                        appendLine("📊 🇾🇪 الخلاصة المالية بالريال اليمني:")
                        appendLine("• إجمالي المبيعات الكلية بالفترة (+): ${Helpers.formatWithCurrency(totalSalesYer, "ريال يمني")}")
                        appendLine("• إجمالي المقبوض نقداً (كاش): ${Helpers.formatWithCurrency(totalCashReceivedYer, "ريال يمني")}")
                        appendLine("• إجمالي المقبوض عبر تحويل: ${Helpers.formatWithCurrency(totalTransferReceivedYer, "ريال يمني")}")
                        appendLine("• إجمالي المقبوض عبر إيداع: ${Helpers.formatWithCurrency(totalDepositReceivedYer, "ريال يمني")}")
                        appendLine("• إجمالي المبيعات الآجلة (على الحساب): ${Helpers.formatWithCurrency(totalCreditSalesYer, "ريال يمني")}")
                        appendLine("• إجمالي الديون الجديدة المسجلة (-): ${Helpers.formatWithCurrency(totalNewDebtsYer, "ريال يمني")}")
                        appendLine("• إجمالي تحصيلات ديون الزبائن (+): ${Helpers.formatWithCurrency(totalCollectionsYer, "ريال يمني")}")
                        appendLine("• إجمالي مدفوعات المشتريات للموردين (-): ${Helpers.formatWithCurrency(totalPurchasesPaidYer, "ريال يمني")}")
                        appendLine("• ضرائب ورسوم القات المسددة (-): ${Helpers.formatWithCurrency(totalTaxAmountYer, "ريال يمني")}")
                        appendLine("• خرج المفرش وعمال اليومية (-): ${Helpers.formatWithCurrency(totalStallOutflowYer + totalLaborOutflowYer, "ريال يمني")}")
                        appendLine("• إجمالي المصروفات العامة (-): ${Helpers.formatWithCurrency(totalExpensesYer, "ريال يمني")}")
                        appendLine("• الحوالات المالية الصادرة (-): ${Helpers.formatWithCurrency(totalTransferredYer, "ريال يمني")}")
                        appendLine("----------------------------------------")
                        appendLine("💰 صافي النقدية بالخزينة: ${Helpers.formatWithCurrency(netActualCashYer, "ريال يمني")}")
                        appendLine("💰 صافي الربح الفعلي المالي: ${Helpers.formatWithCurrency(netActualProfitYer, "ريال يمني")}")
                        appendLine("📈 حالة الحساب: ${if (netActualProfitYer >= 0) "ربح بالريال اليمني 📈" else "خسارة بالريال اليمني 📉"}")
                    } else {
                        appendLine("📊 🇸🇦 الخلاصة المالية بالريال السعودي:")
                        appendLine("• إجمالي المبيعات الكلية بالفترة (+): ${Helpers.formatWithCurrency(totalSalesSar, "ريال سعودي")}")
                        appendLine("• إجمالي المقبوض نقداً (كاش): ${Helpers.formatWithCurrency(totalCashReceivedSar, "ريال سعودي")}")
                        appendLine("• إجمالي المقبوض عبر تحويل: ${Helpers.formatWithCurrency(totalTransferReceivedSar, "ريال سعودي")}")
                        appendLine("• إجمالي المقبوض عبر إيداع: ${Helpers.formatWithCurrency(totalDepositReceivedSar, "ريال سعودي")}")
                        appendLine("• إجمالي المبيعات الآجلة (على الحساب): ${Helpers.formatWithCurrency(totalCreditSalesSar, "ريال سعودي")}")
                        appendLine("• إجمالي الديون الجديدة المسجلة (-): ${Helpers.formatWithCurrency(totalNewDebtsSar, "ريال سعودي")}")
                        appendLine("• إجمالي تحصيلات ديون الزبائن (+): ${Helpers.formatWithCurrency(totalCollectionsSar, "ريال سعودي")}")
                        appendLine("• إجمالي مدفوعات المشتريات للموردين (-): ${Helpers.formatWithCurrency(totalPurchasesPaidSar, "ريال سعودي")}")
                        appendLine("• إجمالي المصروفات العامة (-): ${Helpers.formatWithCurrency(totalExpensesSar, "ريال سعودي")}")
                        appendLine("• الحوالات المالية الصادرة (-): ${Helpers.formatWithCurrency(totalTransferredSar, "ريال سعودي")}")
                        appendLine("----------------------------------------")
                        appendLine("💰 صافي النقدية بالخزينة: ${Helpers.formatWithCurrency(netActualCashSar, "ريال سعودي")}")
                        appendLine("💰 صافي الربح الفعلي المالي: ${Helpers.formatWithCurrency(netActualProfitSar, "ريال سعودي")}")
                        appendLine("📈 حالة الحساب: ${if (netActualProfitSar >= 0) "ربح بالريال السعودي 📈" else "خسارة بالريال السعودي 📉"}")
                    }
                    appendLine("============ سجل العمليات والقيود المفلترة ============")
                    if (filteredTimelineOps.isEmpty()) {
                        appendLine("لا توجد أي عمليات مالية مقيدة بالعملة المحددة.")
                    } else {
                        filteredTimelineOps.forEachIndexed { idx, op ->
                            appendLine("${idx + 1}. [${op.type}] - #${op.docId}")
                            appendLine("   • التفاصيل: ${op.title}")
                            appendLine("   • القيود: ${op.details}")
                            val sign = if (op.isInflow) "+" else "-"
                            appendLine("   • القيمة المالية: $sign ${Helpers.formatWithCurrency(op.amount, op.currency)}")
                            appendLine("   • التاريخ والوقت: ${op.date}")
                            appendLine("-------------------------")
                        }
                    }
                    appendLine("نظام $bAppName المحاسبي الموحد")
                }
            }

            // Report Export Section Header
            Text(
                text = "تصدير ومشاركة تقارير الأرشيف المالي 📤",
                color = PalWhiteSoft,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 8.dp)
            )

            // Custom Report Print Date Input Field
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = reportsReportDate,
                onValueChange = { reportsReportDate = it },
                label = { Text("تعيين وتخصيص تاريخ التقرير المطبوع", color = PalWhiteMuted, fontSize = 11.sp) },
                modifier = Modifier.fillMaxWidth().testTag("reports_custom_date_input"),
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

            Spacer(modifier = Modifier.height(10.dp))

            // Export Actions buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // PDF Button
                Button(
                    onClick = {
                        val headers = listOf("التاريخ", "رقم السند", "البيان والتفاصيل", "القيمة المالية والعملة")
                        val rows = filteredTimelineOps.map { op ->
                            listOf(
                                op.date.split(" ")[0],
                                "#${op.docId}",
                                "${op.title} - ${op.details}",
                                "${if (op.isInflow) "تحصيل +" else "صرف -"} ${Helpers.formatWithCurrency(op.amount, op.currency)}"
                            )
                        }
                        val pdfTotals = if (activeCurrencyTab == 0) {
                            mapOf(
                                "إجمالي المبيعات بالريال اليمني" to Helpers.formatWithCurrency(totalSalesYer, "ريال يمني"),
                                "صافي نقدية الخزينة (يمني)" to Helpers.formatWithCurrency(netActualCashYer, "ريال يمني"),
                                "صافي الربح الفعلي (يمني) 💰" to Helpers.formatWithCurrency(netActualProfitYer, "ريال يمني")
                            )
                        } else {
                            mapOf(
                                "إجمالي المبيعات بالريال السعودي" to Helpers.formatWithCurrency(totalSalesSar, "ريال سعودي"),
                                "صافي نقدية الخزينة (سعودي)" to Helpers.formatWithCurrency(netActualCashSar, "ريال سعودي"),
                                "صافي الربح الفعلي (سعودي) 💰" to Helpers.formatWithCurrency(netActualProfitSar, "ريال سعودي")
                            )
                        }
                        Helpers.generatePdfAndShare(
                            context = context,
                            title = "$shareTitle - $currencyLabel",
                            headers = headers,
                            rows = rows,
                            totals = pdfTotals,
                            customDate = reportsReportDate,
                            reportPeriod = dateFilter
                        )
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = PalRedNormal),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(vertical = 12.dp)
                ) {
                    Text("سجل PDF 📄", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                // WhatsApp Button
                Button(
                    onClick = {
                        Helpers.shareViaWhatsApp(context, "", archiveMsg)
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = PalGreenNormal),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(vertical = 12.dp)
                ) {
                    Text("واتساب 💬", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                // Bluetooth Print Button
                Button(
                    onClick = {
                        bluetoothPrintText = archiveMsg
                        showBluetoothPrintTrigger = true
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = PalGoldCalligraphy),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(vertical = 12.dp)
                ) {
                    Text("طباعة حرارية 🖨️", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            Divider(color = Color(0xFF222222), thickness = 1.dp, modifier = Modifier.padding(vertical = 8.dp))

            // Timeline Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "سجل العمليات والقيود ($shareTitle) - $currencyLabel",
                    color = PalWhiteSoft,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    text = "العدد: (${filteredTimelineOps.size})",
                    color = PalWhiteMuted,
                    fontSize = 12.sp
                )
            }

            // Timeline List of elements
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (filteredTimelineOps.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "لا توجد عمليات مسجلة تحت هذا النطاق الزمني لهذه العملة",
                            color = PalWhiteMuted,
                            fontSize = 13.sp
                        )
                    }
                } else {
                    filteredTimelineOps.forEach { op ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = PalBlackNormal),
                            border = BorderStroke(0.5.dp, Color(0xFF222222)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // Colored badge for the operation type
                                        val badgeBg = when (op.type) {
                                            "مبيعات" -> PalGreenDark
                                            "مشتريات" -> PalRedNormal
                                            "رسوم" -> PalGoldCalligraphy
                                            "مصروفات" -> Color(0xFFE57373)
                                            "حوالة" -> Color(0xFF1E88E5)
                                            else -> Color.Gray
                                        }
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(badgeBg)
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(op.type, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                        Text(op.docId, color = PalWhitePure, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                    
                                    val amountColor = if (op.isInflow) PalGreenLight else PalRedLight
                                    val sign = if (op.isInflow) "+" else "-"
                                    Text(
                                        text = "$sign ${Helpers.formatWithCurrency(op.amount, op.currency)}",
                                        color = amountColor,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }

                                Text(text = op.title, color = PalWhiteSoft, fontSize = 12.sp)
                                Text(text = op.details, color = PalWhiteMuted, fontSize = 11.sp)
                                
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    Text(
                                        text = "📅 ${op.date}",
                                        color = PalWhiteMuted,
                                        fontSize = 10.sp,
                                        textAlign = TextAlign.Left
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (showBluetoothPrintTrigger) {
                com.example.ui.components.BluetoothPrintDialog(
                    receiptText = bluetoothPrintText,
                    onDismiss = { showBluetoothPrintTrigger = false }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun ReportBreakdownRow(
    label: String,
    amount: Double,
    isNegative: Boolean,
    tintColor: Color = PalWhiteSoft,
    currency: String = ""
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, color = PalWhiteMuted, fontSize = 12.sp)
        val formatted = if (currency.isNotEmpty()) Helpers.formatWithCurrency(amount, currency) else Helpers.formatMoney(amount)
        val showText = if (isNegative) "- $formatted" else formatted
        val color = if (isNegative && amount > 0) PalRedLight else if (!isNegative && amount > 0) PalGreenLight else tintColor
        Text(text = showText, color = color, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}

@Composable
fun ChartBarItem(
    label: String,
    amount: Double,
    maxAmount: Double,
    color: Color
) {
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, color = PalWhiteSoft, fontSize = 11.sp)
            Text(text = Helpers.formatMoney(amount), color = PalWhiteMuted, fontSize = 11.sp)
        }
        
        val fraction = if (maxAmount <= 0.0 || amount.isNaN() || maxAmount.isNaN()) {
            0.0f
        } else {
            (amount / maxAmount).coerceIn(0.0, 1.0).toFloat()
        }
        
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xFF222222))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fraction)
                    .background(color)
            )
        }
    }
}
