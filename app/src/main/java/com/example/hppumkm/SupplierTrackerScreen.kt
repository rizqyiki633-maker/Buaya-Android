package com.example.hppumkm

import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.example.hppumkm.ui.theme.*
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
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import java.util.Locale

// MODEL DATA SUPPLIER
private data class SupplierV2(
    val id: Int,
    val name: String,
    val price: String,
    val quantity: String,
    val shipping: String,
    val unit: String
)

// PENYIMPANAN STATE SEMENTARA
private val SupplierListSaver =
    listSaver<List<SupplierV2>, String>(
        save = { items ->
            items.flatMap {
                listOf(
                    it.id.toString(),
                    it.name,
                    it.price,
                    it.quantity,
                    it.shipping,
                    it.unit
                )
            }
        },
        restore = { values ->
            values.chunked(6).map {
                SupplierV2(
                    it[0].toInt(),
                    it[1],
                    it[2],
                    it[3],
                    it[4],
                    it[5]
                )
            }
        }
    )

// FORMAT RUPIAH
private fun supplierMoney(value: Double): String {
    val format = NumberFormat.getNumberInstance(
        Locale("id", "ID")
    )
    format.maximumFractionDigits = 0
    return "Rp${format.format(value)}"
}

// FORMAT ANGKA INPUT
private class SupplierNumberFormat :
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

// KONVERSI DAN PERHITUNGAN
private fun supplierUnitPrice(
    item: SupplierV2
): Double? {

    val price =
        item.price.toDoubleOrNull()
            ?: return null

    val shipping =
        item.shipping.toDoubleOrNull()
            ?: return null

    val quantity =
        item.quantity.replace(',', '.')
            .toDoubleOrNull()
            ?: return null

    if (
        quantity <= 0 ||
        price < 0 ||
        shipping < 0
    ) return null

    val convertedQuantity = when (item.unit) {

        "gram", "ml" -> quantity / 1000.0

        else -> quantity
    }

    val result =
        (price + shipping) / convertedQuantity

    return if (result.isFinite())
        result
    else null
}

@Composable
fun SupplierTrackerScreen(
    onBack: () -> Unit
) {

    // DATA INPUT
    var materialName by rememberSaveable {
        mutableStateOf("Tepung")
    }

    var category by rememberSaveable {
        mutableStateOf("Berat")
    }

    var suppliers by rememberSaveable(
        stateSaver = SupplierListSaver
    ) {

        mutableStateOf(
            listOf(
                SupplierV2(
                    1,
                    "Pasar Baru",
                    "150000",
                    "15",
                    "10000",
                    "kg"
                ),
                SupplierV2(
                    2,
                    "Pasar Lama",
                    "145000",
                    "15",
                    "14000",
                    "kg"
                )
            )
        )
    }

    var nextId by rememberSaveable {
        mutableStateOf(3)
    }

    var showHelp by remember {
        mutableStateOf(false)
    }

    // KATEGORI SATUAN
    val units = when (category) {

        "Berat" -> listOf("kg", "gram")

        "Volume" -> listOf("liter", "ml")

        else -> listOf("pcs")
    }

    val baseUnit = units.first()

    // URUTKAN SUPPLIER TERMURAH
    val ranked = suppliers.mapNotNull { item ->

        supplierUnitPrice(item)?.let { price ->
            item to price
        }

    }.sortedBy { it.second }

    val best = ranked.firstOrNull()

    val highestPrice =
        ranked.lastOrNull()?.second ?: 0.0

    val saving =
        if (ranked.size >= 2) {

            ranked[1].second -
                    ranked[0].second

        } else 0.0

    // FUNGSI UPDATE SUPPLIER
    fun updateSupplier(updated: SupplierV2) {

        suppliers = suppliers.map {

            if (it.id == updated.id)
                updated
            else it
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().background(BuayaBackground)
            .systemBarsPadding().imePadding().verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f)) {
                BuayaHeader("Supplier Tracker", "Temukan harga bahan terbaik", onBack)
            }
            IconButton(onClick = { showHelp = true }) {
                Text("ⓘ", color = SupplierAccent, fontSize = 24.sp)
            }
        }
        Row(
            Modifier.fillMaxWidth().background(SupplierBackground, RoundedCornerShape(20.dp)).padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(painterResource(R.drawable.ic_supplier), contentDescription = null, modifier = Modifier.size(42.dp))
            Column(Modifier.weight(1f)) {
                Text("Belanja lebih hemat", style = MaterialTheme.typography.titleMedium, color = SupplierAccent)
                Text("Bandingkan harga, ukuran, dan ongkir setiap supplier.", style = MaterialTheme.typography.bodySmall, color = SupplierAccent)
            }
        }
        BuayaCard {
            BuayaSectionTitle("Informasi Bahan")
            Spacer(Modifier.height(12.dp))
            SupplierInputV2("Nama bahan", materialName, { materialName = it }, mode = "text", placeholder = "Contoh: Tepung")
            Spacer(Modifier.height(12.dp))
            Text("Jenis satuan", style = MaterialTheme.typography.bodySmall)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Berat", "Volume", "Jumlah").forEach { option ->
                    FilterChip(selected = category == option, onClick = {
                        if (category != option) {
                            category = option
                            val newUnit = when(option) { "Berat" -> "kg"; "Volume" -> "liter"; else -> "pcs" }
                            suppliers = suppliers.map { it.copy(unit = newUnit, quantity = "") }
                        }
                    }, label = { Text(option, fontSize = 12.sp) }, modifier = Modifier.weight(1f),
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = SupplierBackground, selectedLabelColor = SupplierAccent))
                }
            }
        }
        BuayaSectionTitle("Daftar Supplier", "Masukkan rincian pembelian setiap supplier.")
        suppliers.forEachIndexed { index, item ->
            key(item.id) {
                val unitPrice = supplierUnitPrice(item)
                val isBest = ranked.size >= 2 && best?.first?.id == item.id && saving > 0
                BuayaCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Supplier ${index + 1}", modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, color = SupplierAccent)
                        if (isBest) Text("Paling hemat", fontSize = 11.sp, color = BuayaSuccess, modifier = Modifier.background(ProductionBackground, RoundedCornerShape(8.dp)).padding(6.dp))
                        IconButton(onClick = { suppliers = suppliers.filter { it.id != item.id } }) {
                            Text("×", color = BuayaError, fontSize = 25.sp)
                        }
                    }
                    SupplierInputV2("Nama supplier", item.name, { updateSupplier(item.copy(name = it)) }, mode = "text", placeholder = "Nama supplier")
                    Spacer(Modifier.height(12.dp))
                    SupplierInputV2("Harga bahan (Rp)", item.price, { updateSupplier(item.copy(price = it)) })
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SupplierInputV2("Ukuran pembelian", item.quantity, { updateSupplier(item.copy(quantity = it)) }, modifier = Modifier.weight(1f), mode = if (category == "Jumlah") "integer" else "decimal")
                        SupplierUnitSelector(item.unit, units, { updateSupplier(item.copy(unit = it)) }, Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(12.dp))
                    SupplierInputV2("Ongkos kirim (Rp)", item.shipping, { updateSupplier(item.copy(shipping = it)) })
                    Spacer(Modifier.height(14.dp))
                    Row(Modifier.fillMaxWidth().background(SupplierBackground, RoundedCornerShape(12.dp)).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Harga per $baseUnit", Modifier.weight(1f), color = SupplierAccent, fontSize = 13.sp)
                        Text(unitPrice?.let { supplierMoney(it) } ?: "—", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = if (isBest) BuayaSuccess else SupplierAccent)
                    }
                }
            }
        }
        OutlinedButton(onClick = {
            suppliers = suppliers + SupplierV2(nextId, "", "", "", "0", baseUnit)
            nextId++
        }, modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.outlinedButtonColors(contentColor = SupplierAccent)) {
            Text("+ Tambah supplier")
        }
        if (ranked.size >= 2 && best != null) {
            val bestName = best.first.name.ifBlank { "Supplier ${suppliers.indexOf(best.first) + 1}" }
            val tied = saving == 0.0
            Column(Modifier.fillMaxWidth().background(BuayaPrimary, RoundedCornerShape(20.dp)).padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(if (tied) "Harga termurah sama" else "Supplier paling hemat", color = Color.White, style = MaterialTheme.typography.bodyMedium)
                if (!tied) Text(bestName, color = Color.White, style = MaterialTheme.typography.titleLarge)
                Text("${supplierMoney(best.second)}/$baseUnit", color = BuayaLime, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                Text("Selisih dengan supplier termurah berikutnya: ${supplierMoney(saving)}/$baseUnit", color = Color.White, style = MaterialTheme.typography.bodySmall)
                if (!tied && ranked[1].second > 0) {
                    val percent = saving / ranked[1].second * 100
                    Text("Lebih hemat ${String.format(Locale("id", "ID"), "%.1f", percent)}% dibandingkan pilihan termurah berikutnya.", color = BuayaLime, style = MaterialTheme.typography.bodySmall)
                }
            }
            BuayaCard {
                BuayaSectionTitle("Urutan harga per $baseUnit", "Dari harga termurah hingga termahal.")
                Spacer(Modifier.height(16.dp))
                ranked.forEachIndexed { index, result ->
                    val (supplier, price) = result
                    val name = supplier.name.ifBlank { "Supplier ${suppliers.indexOf(supplier) + 1}" }
                    val fraction = if (highestPrice > 0) (price / highestPrice).coerceIn(0.0, 1.0).toFloat() else 0f
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("${index + 1}. $name", Modifier.weight(1f), fontSize = 13.sp)
                        Text(supplierMoney(price), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    }
                    Spacer(Modifier.height(8.dp))
                    Box(Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(8.dp)).background(SupplierBackground)) {
                        Box(Modifier.fillMaxWidth(fraction).fillMaxHeight().clip(RoundedCornerShape(8.dp)).background(if (price == best.second) BuayaSuccess else Color(0xFFD8C8A5)))
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        } else {
            BuayaCard(containerColor = SupplierBackground) {
                Text("Lengkapi data minimal dua supplier untuk melihat perbandingan.", color = SupplierAccent, style = MaterialTheme.typography.bodyMedium)
            }
        }
        if (ranked.size < suppliers.size) {
            BuayaCard(containerColor = SupplierBackground) {
                Text("Supplier dengan data belum lengkap tidak dimasukkan ke perbandingan.", color = SupplierAccent, style = MaterialTheme.typography.bodySmall)
            }
        }
        BuayaCard(containerColor = ProductionBackground) {
            Text("ⓘ Bandingkan bahan dengan jenis dan kualitas yang setara. Harga satuan sudah termasuk ongkos kirim.", color = BuayaPrimary, style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.height(8.dp))
    }

    // DIALOG BANTUAN
    if (showHelp) {

        AlertDialog(
            onDismissRequest = {
                showHelp = false
            },
            title = {
                Text("Cara membandingkan supplier")
            },
            text = {

                Text(
                    "Masukkan nama bahan dan pilih jenis satuan.\n\n" +
                            "Isi harga, ukuran pembelian, dan ongkos kirim setiap supplier.\n\n" +
                            "Gram otomatis dikonversi ke kilogram, sedangkan ml dikonversi ke liter.\n\n" +
                            "Harga satuan = (Harga bahan + Ongkir) ÷ Ukuran pembelian setelah konversi."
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
private fun SupplierInputV2(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    mode: String = "money",
    placeholder: String = ""
) {

    Column(modifier = modifier) {

        Text(
            label,
            fontSize = 12.sp
        )

        Spacer(Modifier.height(6.dp))

        OutlinedTextField(
            value = value,
            onValueChange = { input ->

                when (mode) {

                    "text" -> {

                        if (input.length <= 60)
                            onValueChange(input)
                    }

                    "decimal" -> {

                        val valid = input.matches(
                            Regex("[0-9]*[.,]?[0-9]*")
                        )

                        if (
                            valid &&
                            input.length <= 12
                        ) {
                            onValueChange(input)
                        }
                    }

                    else -> {

                        if (
                            input.length <= 12 &&
                            input.all { it in '0'..'9' }
                        ) {
                            onValueChange(input)
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text(
                    placeholder,
                    fontSize = 12.sp
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            textStyle = LocalTextStyle.current.copy(
                fontSize = 15.sp
            ),
            keyboardOptions = KeyboardOptions(
                keyboardType = when (mode) {

                    "text" -> KeyboardType.Text

                    "decimal" -> KeyboardType.Decimal

                    else -> KeyboardType.Number
                }
            ),
            visualTransformation =
                if (mode == "money")
                    SupplierNumberFormat()
                else
                    VisualTransformation.None,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = SupplierAccent,
                unfocusedBorderColor =
                    BuayaBorder
            )
        )
    }
}

// KOMPONEN PILIHAN SATUAN
@Composable
private fun SupplierUnitSelector(
    selected: String,
    units: List<String>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {

    var expanded by remember {
        mutableStateOf(false)
    }

    Column(modifier = modifier) {

        Text(
            "Satuan",
            fontSize = 12.sp
        )

        Spacer(Modifier.height(6.dp))

        Box {

            OutlinedButton(
                onClick = {
                    expanded = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp)
            ) {

                Text(
                    "$selected  ▾",
                    color = SupplierAccent,
                    fontSize = 14.sp
                )
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = {
                    expanded = false
                }
            ) {

                units.forEach { unit ->

                    DropdownMenuItem(
                        text = {
                            Text(unit)
                        },
                        onClick = {

                            onSelect(unit)

                            expanded = false
                        }
                    )
                }
            }
        }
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
fun SupplierTrackerPreview() {

    HPPUMKMTheme {
        Surface(color = BuayaBackground) {
            SupplierTrackerScreen(onBack = {})
        }
    }
}
