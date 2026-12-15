
package com.example.hppumkm

import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.example.hppumkm.ui.theme.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.roundToInt

// FORMAT RUPIAH
private fun salesRupiah(value: Double): String {
    val format = NumberFormat.getNumberInstance(
        Locale("id", "ID")
    )
    format.maximumFractionDigits = 0
    return "Rp${format.format(value)}"
}

// FORMAT ANGKA
private fun salesNumber(value: Long): String {
    return NumberFormat.getIntegerInstance(
        Locale("id", "ID")
    ).format(value)
}

@Composable
fun SalesSimulationScreen(
    onBack: () -> Unit
) {

    // DATA INPUT
    var biayaInput by rememberSaveable {
        mutableStateOf("620000")
    }

    var produksiInput by rememberSaveable {
        mutableStateOf("85")
    }

    var hargaInput by rememberSaveable {
        mutableStateOf("8500")
    }

    var persentase by rememberSaveable {
        mutableStateOf(80)
    }

    var showHelp by remember {
        mutableStateOf(false)
    }

    // LOGIKA PERHITUNGAN
    val totalBiaya =
        biayaInput.toDoubleOrNull() ?: 0.0

    val jumlahProduksi =
        produksiInput.toLongOrNull() ?: 0L

    val hargaJual =
        hargaInput.toDoubleOrNull() ?: 0.0

    val valid =
        biayaInput.toDoubleOrNull() != null &&
                jumlahProduksi > 0 &&
                hargaJual > 0

    val produkTerjual =
        jumlahProduksi * persentase / 100L

    val produkTersisa =
        jumlahProduksi - produkTerjual

    val omzet =
        produkTerjual * hargaJual

    val laba = omzet - totalBiaya

    // BREAK EVEN POINT
    val bep =
        if (hargaJual > 0) {
            ceil(totalBiaya / hargaJual).toLong()
        } else {
            0L
        }

    val bepPersen =
        if (jumlahProduksi > 0) {
            bep.toDouble() /
                    jumlahProduksi * 100
        } else {
            0.0
        }

    val tambahanPenjualan =
        (bep - produkTerjual).coerceAtLeast(0L)

    val warnaMerah = Color(0xFFC62828)
    val warnaOranye = Color(0xFFD68B37)
    val warnaAbu = Color(0xFF9DAABD)

    val warnaLaba =
        if (laba >= 0) Green
        else warnaMerah

    val statusPenjualan = when {

        !valid ->
            "Lengkapi data produksi terlebih dahulu."

        laba == 0.0 ->
            "Penjualan mencapai titik impas."

        laba > 0 ->
            "Penjualan sudah menutupi biaya produksi."

        bep > jumlahProduksi ->
            "Seluruh produk terjual pun belum menutupi biaya produksi."

        else ->
            "Perlu menjual ${salesNumber(tambahanPenjualan)} pcs lagi untuk menutupi biaya."
    }

    // TAMPILAN HALAMAN
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BuayaBackground)
            .systemBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {

        // HEADER
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.weight(1f)) {
                BuayaHeader(
                    title = "Simulasi Penjualan",
                    subtitle = "Kenali risiko penjualan",
                    onBack = onBack
                )
            }
            IconButton(onClick = { showHelp = true }) {
                Text("ⓘ", fontSize = 23.sp, color = SalesAccent)
            }
        }

        Spacer(Modifier.height(16.dp))

        // BANNER
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    SalesBackground,
                    RoundedCornerShape(20.dp)
                )
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Image(painter = painterResource(R.drawable.ic_sales), contentDescription = null, modifier = Modifier.size(36.dp))

            Spacer(Modifier.width(12.dp))

            Column {

                Text(
                    text = "Sales Simulation",
                    color = SalesAccent,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Ketahui risiko sebelum mulai berjualan.",
                    fontSize = 13.sp,
                    color = BuayaTextSecondary
                )
            }
        }

        Spacer(Modifier.height(22.dp))

        ProductionImportCard(
            onImport = { data ->

                biayaInput =
                    data.totalCost.toLong().toString()

                produksiInput =
                    data.quantity.toString()

                hargaInput =
                    data.sellingPrice.toLong().toString()
            }
        )

        Spacer(Modifier.height(22.dp))

        // INPUT BIAYA PRODUKSI
        SalesInput(
            label = "Total biaya produksi (Rp)",
            value = biayaInput,
            onValueChange = {
                biayaInput = it
            }
        )

        Spacer(Modifier.height(16.dp))

        Row(
            horizontalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            SalesInput(
                label = "Jumlah produksi (pcs)",
                value = produksiInput,
                onValueChange = {
                    produksiInput = it
                },
                modifier = Modifier.weight(1f),
                maxLength = 8
            )

            SalesInput(
                label = "Harga jual (Rp/pcs)",
                value = hargaInput,
                onValueChange = {
                    hargaInput = it
                },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(22.dp))

        // HASIL BREAK EVEN POINT
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    BuayaPrimary,
                    RoundedCornerShape(20.dp)
                )
                .padding(16.dp)
        ) {

            Text(
                text = "Minimal produk terjual agar tidak rugi (BEP)",
                fontSize = 13.sp,
                color = Color(0xFFD5E6D9)
            )

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Text(
                    text = if (valid)
                        "${salesNumber(bep)} pcs"
                    else "—",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = BuayaLime
                )

                Spacer(Modifier.weight(1f))

                Text(
                    text = if (valid) {
                        String.format(
                            Locale("id", "ID"),
                            "%.1f%%",
                            bepPersen
                        )
                    } else {
                        "—"
                    },
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = BuayaLime
                )
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = when {
                    !valid ->
                        "Lengkapi data produksi."

                    bep > jumlahProduksi ->
                        "Seluruh produk terjual pun belum menutupi biaya."

                    else ->
                        "Jumlah minimum penjualan untuk menutupi biaya produksi."
                },
                fontSize = 12.sp,
                color = if (
                    valid && bep > jumlahProduksi
                ) Color(0xFFFFDAD6) else Color(0xFFD5E6D9)
            )
        }

        Spacer(Modifier.height(24.dp))

        HorizontalDivider(
            color = BuayaBorder
        )

        Spacer(Modifier.height(20.dp))

        // SIMULASI PENJUALAN
        Text(
            text = "Simulasi penjualan",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Text(
                text = "Target produk terjual",
                fontSize = 14.sp,
                modifier = Modifier.weight(1f)
            )

            Text(
                text = "$persentase%",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = SalesAccent
            )
        }

        Slider(
            value = persentase.toFloat(),
            onValueChange = {
                persentase = it.roundToInt()
            },
            valueRange = 0f..100f,
            colors = SliderDefaults.colors(
                thumbColor = SalesAccent,
                activeTrackColor =
                    Color(0xFF8DC5CB),
                inactiveTrackColor =
                    BuayaBorder
            )
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement =
                Arrangement.SpaceBetween
        ) {

            Text(
                "0%",
                fontSize = 12.sp,
                color = BuayaTextSecondary
            )

            Text(
                "50%",
                fontSize = 12.sp,
                color = BuayaTextSecondary
            )

            Text(
                "100%",
                fontSize = 12.sp,
                color = BuayaTextSecondary
            )
        }

        Spacer(Modifier.height(20.dp))

        // JUMLAH PRODUK TERJUAL DAN TERSISA
        Row(
            horizontalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            Column(
                modifier = Modifier
                    .weight(1f)
                    .background(
                        SalesBackground,
                        RoundedCornerShape(12.dp)
                    )
                    .padding(14.dp)
            ) {

                SalesResult(
                    label = "Produk terjual",
                    value = "${salesNumber(produkTerjual)} pcs",
                    valueColor = Green
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .background(
                        Color(0xFFF1F2F4),
                        RoundedCornerShape(12.dp)
                    )
                    .padding(14.dp)
            ) {

                SalesResult(
                    label = "Produk tersisa",
                    value = "${salesNumber(produkTersisa)} pcs",
                    valueColor = Color(0xFF64748B)
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        // HASIL SIMULASI
        OutlinedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, BuayaBorder),
            colors = CardDefaults.outlinedCardColors(
                containerColor = BuayaSurface
            )
        ) {

            Column(
                modifier = Modifier.padding(16.dp)
            ) {

                Row(
                    horizontalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    SalesResult(
                        label = "Total omzet",
                        value = if (valid)
                            salesRupiah(omzet)
                        else "—",
                        modifier = Modifier.weight(1f)
                    )

                    SalesResult(
                        label = "Biaya produksi",
                        value = salesRupiah(totalBiaya),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(18.dp))

                HorizontalDivider(
                    color = BuayaBorder
                )

                Spacer(Modifier.height(18.dp))

                Text(
                    text = when {
                        laba < 0 ->
                            "Estimasi kerugian"

                        laba == 0.0 ->
                            "Hasil penjualan"

                        else ->
                            "Estimasi keuntungan"
                    },
                    fontSize = 13.sp,
                    color = BuayaTextSecondary
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = if (valid)
                        salesRupiah(abs(laba))
                    else "—",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (valid)
                        warnaLaba
                    else BuayaTextSecondary
                )

                Spacer(Modifier.height(16.dp))

                Text(
                    text = statusPenjualan,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (valid)
                        warnaLaba
                    else BuayaTextSecondary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            when {
                                !valid ->
                                    Color(0xFFF1F1F1)

                                laba < 0 ->
                                    Color(0xFFFFEEEE)

                                else -> LightGreen
                            },
                            RoundedCornerShape(10.dp)
                        )
                        .padding(12.dp)
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        // GRAFIK PROGRES PENJUALAN
        Text(
            text = "Progres penjualan",
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )

        Spacer(Modifier.height(14.dp))

        val bagianTerjual =
            if (jumlahProduksi > 0) {
                (
                        produkTerjual.toDouble() /
                                jumlahProduksi
                        ).coerceIn(0.0, 1.0).toFloat()
            } else {
                0f
            }

        val posisiBep =
            if (jumlahProduksi > 0) {
                (
                        bep.toDouble() /
                                jumlahProduksi
                        ).coerceIn(0.0, 1.0).toFloat()
            } else {
                0f
            }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
        ) {

            val lebarGrafik = maxWidth

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
                    .align(Alignment.Center)
                    .clip(RoundedCornerShape(8.dp))
                    .background(BuayaBorder)
            ) {

                Box(
                    modifier = Modifier
                        .fillMaxWidth(bagianTerjual)
                        .fillMaxHeight()
                        .background(
                            if (!valid) warnaAbu
                            else if (laba >= 0) Green
                            else warnaOranye
                        )
                )
            }

            // GARIS PENANDA BEP
            if (
                valid &&
                bep <= jumlahProduksi
            ) {

                val posisiGaris =
                    (lebarGrafik * posisiBep)
                        .coerceIn(
                            0.dp,
                            (lebarGrafik - 2.dp)
                                .coerceAtLeast(0.dp)
                        )

                Box(
                    modifier = Modifier
                        .offset(x = posisiGaris)
                        .width(2.dp)
                        .height(28.dp)
                        .background(
                            Color(0xFF263B2A)
                        )
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement =
                Arrangement.SpaceBetween
        ) {

            Text(
                text = "0 pcs",
                fontSize = 12.sp,
                color = BuayaTextSecondary
            )

            Text(
                text = if (valid)
                    "BEP: ${salesNumber(bep)} pcs"
                else "BEP: —",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = Green
            )

            Text(
                text = "${salesNumber(jumlahProduksi)} pcs",
                fontSize = 12.sp,
                color = BuayaTextSecondary
            )
        }

        Spacer(Modifier.height(20.dp))

        // LEGENDA GRAFIK
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement =
                Arrangement.SpaceBetween
        ) {

            Text(
                text = "● Terjual",
                fontSize = 12.sp,
                color = if (!valid) warnaAbu
                else if (laba >= 0) Green
                else warnaOranye
            )

            Text(
                text = "● Tersisa",
                fontSize = 12.sp,
                color = warnaAbu
            )

            Text(
                text = "│ Titik impas",
                fontSize = 12.sp,
                color = Color(0xFF263B2A)
            )
        }

        Spacer(Modifier.height(24.dp))

        // CATATAN
        Text(
            text = "ⓘ Simulasi mengasumsikan produk tersisa belum menghasilkan pendapatan dan seluruh biaya produksi sudah dikeluarkan.",
            fontSize = 12.sp,
            color = Color(0xFF465346),
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    SalesBackground,
                    RoundedCornerShape(12.dp)
                )
                .padding(14.dp)
        )

        Spacer(Modifier.height(16.dp))
    }

    // DIALOG BANTUAN
    if (showHelp) {

        AlertDialog(
            onDismissRequest = {
                showHelp = false
            },
            title = {
                Text("Cara simulasi penjualan")
            },
            text = {
                Text(
                    "Masukkan total biaya produksi, jumlah produk, dan harga jual per produk.\n\n" +
                            "Geser slider untuk menentukan persentase produk yang terjual.\n\n" +
                            "BEP adalah jumlah minimum produk yang harus terjual untuk menutupi biaya produksi.\n\n" +
                            "BEP = Total biaya produksi ÷ Harga jual per produk, dibulatkan ke atas."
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
private fun SalesInput(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    maxLength: Int = 12
) {

    Column(modifier = modifier) {

        Text(
            text = label,
            fontSize = 13.sp
        )

        Spacer(Modifier.height(6.dp))

        OutlinedTextField(
            value = value,
            onValueChange = { input ->

                if (
                    input.length <= maxLength &&
                    input.all { it in '0'..'9' }
                ) {
                    onValueChange(input)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = SalesAccent,
                unfocusedBorderColor =
                    BuayaBorder
            )
        )
    }
}

// KOMPONEN HASIL
@Composable
private fun SalesResult(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = BuayaText
) {

    Column(modifier = modifier) {

        Text(
            text = label,
            fontSize = 12.sp,
            color = BuayaTextSecondary
        )

        Spacer(Modifier.height(6.dp))

        Text(
            text = value,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            color = valueColor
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
fun SalesSimulationPreview() {

    HPPUMKMTheme {
        Surface(color = BuayaBackground) {
            SalesSimulationScreen(onBack = {})
        }
    }
}
