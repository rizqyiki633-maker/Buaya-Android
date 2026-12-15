package com.example.hppumkm

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs
import androidx.compose.ui.platform.LocalContext
import com.example.hppumkm.database.AppDatabase
import com.example.hppumkm.database.ProductEntity
import com.example.hppumkm.database.IngredientEntity
import com.example.hppumkm.ui.theme.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException

// MODEL DATA BAHAN
private data class ProductionCost(
    val id: Int,
    val name: String,
    val cost: String
)

// PENYIMPANAN STATE SEMENTARA
private val ProductionCostSaver =
    listSaver<List<ProductionCost>, String>(
        save = { items ->
            items.flatMap {
                listOf(
                    it.id.toString(),
                    it.name,
                    it.cost
                )
            }
        },
        restore = { values ->
            values.chunked(3).map {
                ProductionCost(
                    it[0].toInt(),
                    it[1],
                    it[2]
                )
            }
        }
    )

// FORMAT RUPIAH
private fun productionRupiah(value: Double): String {
    val format = NumberFormat.getNumberInstance(
        Locale("id", "ID")
    )
    format.maximumFractionDigits = 0

    return "Rp${format.format(value)}"
}

// FORMAT PEMISAH RIBUAN OTOMATIS
private class ProductionNumberTransformation :
    VisualTransformation {

    override fun filter(
        text: AnnotatedString
    ): TransformedText {

        val original = text.text

        val formatted = original
            .reversed()
            .chunked(3)
            .joinToString(".")
            .reversed()

        val mapping = object : OffsetMapping {

            override fun originalToTransformed(
                offset: Int
            ): Int {

                if (offset == 0) return 0

                var digits = 0

                for (i in formatted.indices) {
                    if (formatted[i] != '.') {
                        digits++
                    }

                    if (digits == offset) {
                        return i + 1
                    }
                }

                return formatted.length
            }

            override fun transformedToOriginal(
                offset: Int
            ): Int {

                return formatted
                    .take(offset)
                    .count { it != '.' }
                    .coerceIn(0, original.length)
            }
        }

        return TransformedText(
            AnnotatedString(formatted),
            mapping
        )
    }
}

@Composable
fun ProductionLabScreen(
    onBack: () -> Unit
) {

    val context = LocalContext.current

    val database = remember(context) {
        AppDatabase.getDatabase(context)
    }

    val productDao = database.productDao()

    val scope = rememberCoroutineScope()

    var isSaving by remember {
        mutableStateOf(false)
    }

    var saveError by remember {
        mutableStateOf<String?>(null)
    }

    // DATA PRODUK
    var productName by rememberSaveable {
        mutableStateOf("Kerupuk")
    }

    var items by rememberSaveable(
        stateSaver = ProductionCostSaver
    ) {
        mutableStateOf(
            listOf(
                ProductionCost(
                    1, "Tepung", "120000"
                ),
                ProductionCost(
                    2, "Bahan utama", "250000"
                ),
                ProductionCost(
                    3, "Minyak", "100000"
                ),
                ProductionCost(
                    4, "Biaya lainnya", "150000"
                )
            )
        )
    }

    var nextId by rememberSaveable {
        mutableStateOf(5)
    }

    var quantityInput by rememberSaveable {
        mutableStateOf("85")
    }

    var priceInput by rememberSaveable {
        mutableStateOf("8500")
    }

    var showHelp by remember {
        mutableStateOf(false)
    }

    var showSaved by remember {
        mutableStateOf(false)
    }
    // LOGIKA PERHITUNGAN
    val totalCost = items.sumOf {
        it.cost.toDoubleOrNull() ?: 0.0
    }

    val quantity =
        quantityInput.toLongOrNull() ?: 0L

    val sellingPrice =
        priceInput.toDoubleOrNull() ?: 0.0

    val validCost =
        items.isNotEmpty() &&
                items.all {
                    it.cost.toDoubleOrNull() != null
                }

    val validHpp =
        validCost && quantity > 0

    val validSales =
        validHpp &&
                priceInput.toDoubleOrNull() != null

    val hpp =
        if (quantity > 0)
            totalCost / quantity
        else 0.0

    val revenue = quantity * sellingPrice

    val profit = revenue - totalCost

    val profitColor =
        if (profit >= 0) BuayaSuccess
        else BuayaError

    // TAMPILAN UTAMA
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BuayaBackground)
            .systemBarsPadding()
            .imePadding()
            .verticalScroll(
                rememberScrollState()
            )
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f)) {
                BuayaHeader(
                    title = "Hitung HPP",
                    subtitle = "Kenali biaya produksi usahamu",
                    onBack = onBack
                )
            }
            TextButton(onClick = { showHelp = true }) {
                Text("ⓘ", fontSize = 24.sp, color = BuayaPrimary)
            }
        }
        Spacer(Modifier.height(20.dp))
        BuayaCard {
            BuayaSectionTitle("Informasi Produk")
            Spacer(Modifier.height(12.dp))
            ProductionInput(
                label = "Nama produk",
                value = productName,
                onValueChange = { productName = it },
                numeric = false,
                placeholder = "Contoh: Kerupuk"
            )
        }
        Spacer(Modifier.height(16.dp))
        BuayaCard {
            // DAFTAR BAHAN DINAMIS
            Text(
                "Biaya Produksi",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(16.dp))

            Row(
                horizontalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {

                Text(
                    "Nama bahan / biaya",
                    fontSize = 12.sp,
                    color = TextGray,
                    modifier = Modifier.weight(1.3f)
                )

                Text(
                    "Biaya (Rp)",
                    fontSize = 12.sp,
                    color = TextGray,
                    modifier = Modifier.weight(1f)
                )

                Spacer(Modifier.width(40.dp))
            }

            Spacer(Modifier.height(8.dp))

            items.forEach { item ->

                key(item.id) {

                    Row(
                        verticalAlignment =
                            Alignment.CenterVertically,
                        horizontalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {

                        ProductionInput(
                            label = "",
                            value = item.name,
                            onValueChange = { newName ->

                                items = items.map {
                                    if (it.id == item.id)
                                        it.copy(
                                            name = newName
                                        )
                                    else it
                                }
                            },
                            numeric = false,
                            placeholder = "Nama bahan",
                            modifier =
                                Modifier.weight(1.3f)
                        )

                        ProductionInput(
                            label = "",
                            value = item.cost,
                            onValueChange = { newCost ->

                                items = items.map {
                                    if (it.id == item.id)
                                        it.copy(
                                            cost = newCost
                                        )
                                    else it
                                }
                            },
                            placeholder = "0",
                            modifier =
                                Modifier.weight(1f)
                        )

                        IconButton(
                            onClick = {
                                items = items.filter {
                                    it.id != item.id
                                }
                            },
                            modifier =
                                Modifier.size(40.dp)
                        ) {

                            Text(
                                "×",
                                fontSize = 26.sp,
                                color = Color(0xFFB85C5C)
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                }
            }

            // TOMBOL TAMBAH BAHAN
            OutlinedButton(
                onClick = {

                    items = items + ProductionCost(
                        id = nextId,
                        name = "",
                        cost = ""
                    )

                    nextId++
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {

                Text(
                    "+ Tambah bahan / biaya",
                    color = BuayaPrimary
                )
            }

            Spacer(Modifier.height(18.dp))

            // TOTAL BIAYA
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Text(
                    "Total biaya produksi",
                    fontSize = 13.sp,
                    color = TextGray,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    productionRupiah(totalCost),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }

        }
        Spacer(Modifier.height(16.dp))
        BuayaCard {
            BuayaSectionTitle("Hasil Produksi")
            Spacer(Modifier.height(12.dp))
            ProductionInput(
                label = "Jumlah produk yang dihasilkan (pcs)",
                value = quantityInput,
                onValueChange = { quantityInput = it },
                maxLength = 8
            )
        }
        Spacer(Modifier.height(16.dp))
        BuayaCard(containerColor = BuayaPrimary) {
            Text("HPP per produk", color = Color.White, fontSize = 14.sp)
            Spacer(Modifier.height(6.dp))
            Text(
                if (validHpp) productionRupiah(hpp) else "—",
                color = BuayaLime,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold
            )
            Text("Biaya dasar untuk setiap produk", color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp)
        }
        Spacer(Modifier.height(16.dp))
        BuayaCard {
            BuayaSectionTitle("Harga Jual")
            Spacer(Modifier.height(12.dp))
            ProductionInput(
                label = "Harga jual (Rp/pcs)",
                value = priceInput,
                onValueChange = { priceInput = it }
            )
            Spacer(Modifier.height(16.dp))
            HorizontalDivider(color = BuayaBorder)
            Spacer(Modifier.height(16.dp))
            val unitProfit = sellingPrice - hpp
            Text(
                if (!validSales) "Laba / rugi per produk" else if (profit > 0) "Keuntungan per produk" else if (profit < 0) "Kerugian per produk" else "Balik modal per produk",
                color = BuayaTextSecondary,
                fontSize = 13.sp
            )
            Text(
                if (validSales) (if (unitProfit < 0) "− " else if (unitProfit > 0) "+ " else "") + productionRupiah(abs(unitProfit)) else "—",
                color = if (validSales) profitColor else BuayaTextSecondary,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Estimasi omzet", modifier = Modifier.weight(1f), color = BuayaTextSecondary, fontSize = 13.sp)
                Text(if (validSales) productionRupiah(revenue) else "—", fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(if (!validSales) "Estimasi laba / rugi" else if (profit < 0) "Estimasi kerugian" else if (profit == 0.0) "Balik modal" else "Estimasi keuntungan", modifier = Modifier.weight(1f), color = BuayaTextSecondary, fontSize = 13.sp)
                Text(if (validSales) productionRupiah(abs(profit)) else "—", color = if (validSales) profitColor else BuayaTextSecondary, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(24.dp))

        BuayaCard {
            Text("Distribusi pendapatan", style = MaterialTheme.typography.titleMedium,
                color = BuayaPrimary, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            if (validSales && maxOf(totalCost, revenue) > 0.0) {
                val base = maxOf(totalCost, revenue)
                val covered = (minOf(totalCost, revenue) / base).toFloat()
                val remainder = 1f - covered
                Row(Modifier.fillMaxWidth().height(14.dp)
                    .clip(RoundedCornerShape(8.dp))) {
                    if (covered > 0f) Box(Modifier.weight(covered).fillMaxHeight()
                        .background(Color(0xFF9DAABD)))
                    if (remainder > 0f) Box(Modifier.weight(remainder).fillMaxHeight()
                        .background(if (profit < 0) BuayaError else BuayaSuccess))
                }
                Spacer(Modifier.height(12.dp))
                Text(if (profit < 0) "● Biaya tertutup: ${productionRupiah(revenue)}"
                else "● Biaya produksi: ${productionRupiah(totalCost)}",
                    color = BuayaTextSecondary, fontSize = 12.sp)
                Text(if (profit < 0) "● Biaya belum tertutup: ${productionRupiah(abs(profit))}"
                else "● Keuntungan: ${productionRupiah(profit)}",
                    color = if (profit < 0) BuayaError else BuayaSuccess, fontSize = 12.sp)
                if (profit < 0) {
                    Spacer(Modifier.height(10.dp))
                    Text("Harga jual belum menutupi biaya produksi.", color = BuayaError,
                        fontSize = 13.sp)
                }
            } else {
                Text("Lengkapi data produksi dan harga jual untuk melihat distribusi.",
                    color = BuayaTextSecondary, fontSize = 13.sp)
            }
        }

        Spacer(Modifier.height(20.dp))

        Text(
            "ⓘ Asumsi seluruh produk terjual dan seluruh biaya produksi telah dimasukkan.",
            fontSize = 12.sp,
            color = Color(0xFF465346),
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Color(0xFFF3F8EF),
                    RoundedCornerShape(12.dp)
                )
                .padding(14.dp)
        )

        Spacer(Modifier.height(20.dp))
        Button(
            onClick = {

                val product = ProductEntity(
                    name = productName.trim(),
                    quantity = quantity.toInt(),
                    sellingPrice = priceInput.toLong()
                )

                val ingredients = items.map { item ->
                    IngredientEntity(
                        productId = 0,
                        name = item.name.trim(),
                        cost = item.cost.toLong()
                    )
                }

                val productionData = ProductionData(
                    productName = productName.trim(),
                    totalCost = totalCost,
                    quantity = quantity,
                    sellingPrice = sellingPrice,
                    hpp = hpp
                )

                isSaving = true

                scope.launch {
                    try {

                        productDao.saveNewProduct(
                            product = product,
                            ingredients = ingredients
                        )

                        SharedProductionData.save(
                            productionData
                        )

                        showSaved = true

                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {

                        saveError = e.message
                            ?: "Data gagal disimpan."

                    } finally {

                        isSaving = false
                    }
                }
            },

            enabled = validSales &&
                    productName.isNotBlank() &&
                    sellingPrice > 0 &&
                    quantity <= Int.MAX_VALUE &&
                    priceInput.toLongOrNull() != null &&
                    items.all {
                        it.name.isNotBlank() &&
                                it.cost.toLongOrNull() != null
                    } &&
                    !isSaving,

            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),

            shape = RoundedCornerShape(14.dp),

            colors = ButtonDefaults.buttonColors(
                containerColor = BuayaPrimary
            )
        ) {
            Text(
                if (isSaving)
                    "Menyimpan..."
                else
                    "Simpan Produk"
            )
        }

        Spacer(Modifier.height(20.dp))

        Spacer(Modifier.height(16.dp))
    }


// DIALOG BERHASIL MENYIMPAN
    if (showSaved) {

        AlertDialog(
            containerColor = BuayaSurface,
            titleContentColor = BuayaPrimary,
            textContentColor = BuayaTextSecondary,
            shape = RoundedCornerShape(24.dp),
            onDismissRequest = {
                showSaved = false
            },

            title = {
                Text("Produk berhasil disimpan", fontWeight = FontWeight.Bold)
            },

            text = {
                Text(
                    "Data produk dan seluruh rincian " +
                            "biaya produksi telah tersimpan " +
                            "di perangkat."
                )
            },

            confirmButton = {
                TextButton(
                    onClick = {
                        showSaved = false
                    }
                ) {
                    Text("Oke")
                }
            }
        )
    }

// DIALOG GAGAL MENYIMPAN
    if (saveError != null) {

        AlertDialog(
            containerColor = BuayaSurface,
            titleContentColor = BuayaPrimary,
            textContentColor = BuayaTextSecondary,
            shape = RoundedCornerShape(24.dp),
            onDismissRequest = {
                saveError = null
            },

            title = {
                Text("Gagal menyimpan")
            },

            text = {
                Text(saveError.orEmpty())
            },

            confirmButton = {
                TextButton(
                    onClick = {
                        saveError = null
                    }
                ) {
                    Text("Tutup")
                }
            }
        )
    }

    // DIALOG BANTUAN
    if (showHelp) {

        AlertDialog(
            containerColor = BuayaSurface,
            titleContentColor = BuayaPrimary,
            textContentColor = BuayaTextSecondary,
            shape = RoundedCornerShape(24.dp),
            onDismissRequest = {
                showHelp = false
            },
            title = {
                Text("Cara menghitung HPP")
            },
            text = {
                Text(
                    "Masukkan nama produk dan seluruh biaya produksi.\n\n" +
                            "Gunakan tombol tambah untuk memasukkan bahan atau biaya lainnya.\n\n" +
                            "Masukkan jumlah produksi dan harga jual.\n\n" +
                            "HPP = Total biaya produksi ÷ Jumlah produksi.\n\n" +
                            "Hasil dihitung secara otomatis."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showHelp = false
                    }
                ) {
                    Text("Mengerti")
                }
            }
        )
    }
}

// KOMPONEN INPUT
@Composable
private fun ProductionInput(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    numeric: Boolean = true,
    placeholder: String = "",
    maxLength: Int = 12
) {

    Column(modifier = modifier) {

        if (label.isNotEmpty()) {

            Text(
                label,
                fontSize = 12.sp
            )

            Spacer(Modifier.height(6.dp))
        }

        OutlinedTextField(
            value = value,
            onValueChange = { input ->

                if (numeric) {

                    if (
                        input.length <= maxLength &&
                        input.all { it in '0'..'9' }
                    ) {
                        onValueChange(input)
                    }

                } else if (input.length <= 60) {

                    onValueChange(input)
                }
            },
            placeholder = {
                Text(
                    placeholder,
                    fontSize = 12.sp
                )
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            textStyle =
                LocalTextStyle.current.copy(
                    fontSize = 14.sp
                ),
            keyboardOptions = KeyboardOptions(
                keyboardType = if (numeric)
                    KeyboardType.Number
                else
                    KeyboardType.Text
            ),
            visualTransformation = if (numeric)
                ProductionNumberTransformation()
            else
                VisualTransformation.None,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = BuayaPrimary,
                unfocusedBorderColor =
                    BuayaBorder
            )
        )
    }
}

// KOMPONEN HASIL
@Composable
private fun ProductionResult(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {

    Column(modifier = modifier) {

        Text(
            label,
            fontSize = 12.sp,
            color = TextGray
        )
        Spacer(Modifier.height(6.dp))

        Text(
            value,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

// PREVIEW
@Preview(
    showBackground = true,
    showSystemUi = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
fun ProductionLabPreview() {

    HPPUMKMTheme {
        Surface(color = BuayaBackground) {
            ProductionLabScreen(onBack = {})
        }
    }
}
