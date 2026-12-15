package com.example.hppumkm

import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.BorderStroke
import com.example.hppumkm.ui.theme.*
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
import kotlin.math.floor
import kotlin.math.roundToInt

// FORMAT RUPIAH
private fun promoRupiah(value: Double): String {
    val format = NumberFormat.getNumberInstance(
        Locale("id", "ID")
    )
    format.maximumFractionDigits = 0
    return "Rp${format.format(value)}"
}

// FORMAT PERSENTASE
private fun promoPercent(value: Double): String {
    val format = NumberFormat.getNumberInstance(
        Locale("id", "ID")
    )
    format.maximumFractionDigits = 2
    return "${format.format(value)}%"
}

@Composable
fun PromoCalculatorScreen(
    onBack: () -> Unit
) {

    // DATA INPUT
    var hppInput by rememberSaveable {
        mutableStateOf("7294")
    }

    var hargaNormalInput by rememberSaveable {
        mutableStateOf("10000")
    }

    var targetLabaInput by rememberSaveable {
        mutableStateOf("1000")
    }

    var diskon by rememberSaveable {
        mutableStateOf(10)
    }

    var showHelp by remember {
        mutableStateOf(false)
    }

    // LOGIKA PERHITUNGAN
    val hpp = hppInput.toDoubleOrNull() ?: 0.0

    val hargaNormal =
        hargaNormalInput.toDoubleOrNull() ?: 0.0

    val targetLaba =
        targetLabaInput.toDoubleOrNull() ?: 0.0

    val valid =
        hppInput.toDoubleOrNull() != null &&
                hargaNormalInput.toDoubleOrNull() != null &&
                targetLabaInput.toDoubleOrNull() != null &&
                hargaNormal > 0

    val hargaMinimum = hpp + targetLaba

    val diskonMaksimal =
        if (hargaNormal > 0) {
            (
                    (hargaNormal - hargaMinimum) /
                            hargaNormal * 100
                    ).coerceIn(0.0, 100.0)
        } else {
            0.0
        }

    val diskonAman =
        floor(diskonMaksimal * 100) / 100

    val hargaPromo =
        hargaNormal * (100 - diskon) / 100.0

    val laba = hargaPromo - hpp

    val targetTercapai = laba >= targetLaba

    val warnaMerah = Color(0xFFC62828)
    val warnaKuning = Color(0xFFB77912)

    val warnaStatus = when {
        laba < 0 -> warnaMerah
        !targetTercapai -> warnaKuning
        else -> BuayaSuccess
    }

    val warnaStatusBg = when {
        laba < 0 -> Color(0xFFFFEEEE)
        !targetTercapai -> Color(0xFFFFF5DD)
        else -> ProductionBackground
    }

    val statusPromo = when {
        !valid -> "Lengkapi data terlebih dahulu."
        laba < 0 -> "Diskon menyebabkan kerugian."
        !targetTercapai ->
            "Keuntungan di bawah target minimum."
        else ->
            "Diskon aman, target keuntungan tercapai."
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
                    title = "Hitung Promo",
                    subtitle = "Bikin promo tanpa takut rugi",
                    onBack = onBack
                )
            }
            IconButton(onClick = { showHelp = true }) {
                Text("ⓘ", fontSize = 23.sp, color = PromoAccent)
            }
        }

        Spacer(Modifier.height(16.dp))

        // BANNER
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    PromoBackground,
                    RoundedCornerShape(20.dp)
                )
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Image(
                painter = painterResource(R.drawable.ic_promo),
                contentDescription = null,
                modifier = Modifier.size(36.dp)
            )

            Spacer(Modifier.width(12.dp))

            Column {

                Text(
                    text = "Promo Calculator",
                    color = PromoAccent,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Berikan diskon tanpa mengorbankan keuntungan.",
                    fontSize = 13.sp,
                    color = BuayaTextSecondary
                )
            }
        }

        Spacer(Modifier.height(22.dp))

        ProductionImportCard(
            onImport = { data ->

                hppInput = kotlin.math.ceil(
                    data.hpp
                ).toLong().toString()

                hargaNormalInput =
                    data.sellingPrice.toLong().toString()
            }
        )

        Spacer(Modifier.height(22.dp))

        // INPUT HPP DAN HARGA JUAL
        Row(
            horizontalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            PromoInput(
                label = "HPP per produk (Rp)",
                value = hppInput,
                onValueChange = { hppInput = it },
                modifier = Modifier.weight(1f)
            )

            PromoInput(
                label = "Harga jual normal (Rp)",
                value = hargaNormalInput,
                onValueChange = {
                    hargaNormalInput = it
                },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(16.dp))

        // TARGET KEUNTUNGAN
        PromoInput(
            label = "Target keuntungan minimum (Rp/pcs)",
            value = targetLabaInput,
            onValueChange = {
                targetLabaInput = it
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(6.dp))

        Text(
            text = "Keuntungan yang ingin tetap kamu dapatkan setelah diskon.",
            fontSize = 12.sp,
            color = BuayaTextSecondary
        )

        Spacer(Modifier.height(22.dp))

        // BATAS AMAN PROMO
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    BuayaPrimary,
                    RoundedCornerShape(16.dp)
                )
                .padding(16.dp)
        ) {

            Row(
                horizontalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                PromoResult(
                    label = "Harga jual minimum",
                    value = if (valid)
                        promoRupiah(hargaMinimum)
                    else "—",
                    modifier = Modifier.weight(1f),
                    valueColor = BuayaLime
                )

                PromoResult(
                    label = "Diskon maksimal",
                    value = if (
                        valid &&
                        hargaMinimum <= hargaNormal
                    ) {
                        promoPercent(diskonAman)
                    } else {
                        "—"
                    },
                    modifier = Modifier.weight(1f),
                    valueColor = BuayaLime
                )
            }

            if (valid && hargaMinimum > hargaNormal) {

                Spacer(Modifier.height(12.dp))

                Text(
                    text = "Harga jual normal belum memenuhi target keuntungan. Naikkan harga jual terlebih dahulu.",
                    color = Color(0xFFFFDAD6),
                    fontSize = 12.sp
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        HorizontalDivider(
            color = BuayaBorder
        )

        Spacer(Modifier.height(20.dp))

        // SIMULASI DISKON
        Text(
            text = "Simulasi diskon",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "Diskon yang diberikan",
                fontSize = 14.sp,
                modifier = Modifier.weight(1f)
            )

            Text(
                text = "$diskon%",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = PromoAccent
            )
        }

        Slider(
            value = diskon.toFloat(),
            onValueChange = {
                diskon = it.roundToInt()
            },
            valueRange = 0f..100f,
            colors = SliderDefaults.colors(
                thumbColor = PromoAccent,
                activeTrackColor = Color(0xFFD69A7D),
                inactiveTrackColor = PromoBackground
            )
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement =
                Arrangement.SpaceBetween
        ) {

            Text(
                text = "0%",
                fontSize = 12.sp,
                color = BuayaTextSecondary
            )

            Text(
                text = "50%",
                fontSize = 12.sp,
                color = BuayaTextSecondary
            )

            Text(
                text = "100%",
                fontSize = 12.sp,
                color = BuayaTextSecondary
            )
        }

        Spacer(Modifier.height(20.dp))

        // HASIL SIMULASI
        OutlinedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, BuayaBorder),
            colors = CardDefaults.outlinedCardColors(
                containerColor = BuayaSurface
            )
        ) {

            Column(
                modifier = Modifier.padding(16.dp)
            ) {

                Text(
                    text = "Harga setelah diskon",
                    fontSize = 13.sp,
                    color = BuayaTextSecondary
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = if (valid)
                        promoRupiah(hargaPromo)
                    else "—",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(16.dp))

                HorizontalDivider(
                    color = BuayaBorder
                )

                Spacer(Modifier.height(16.dp))

                Text(
                    text = if (laba >= 0)
                        "Keuntungan per produk"
                    else
                        "Kerugian per produk",
                    fontSize = 13.sp,
                    color = BuayaTextSecondary
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = if (valid)
                        promoRupiah(abs(laba))
                    else "—",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (valid) warnaStatus else BuayaTextSecondary
                )

                Spacer(Modifier.height(16.dp))

                Text(
                    text = statusPromo,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (valid)
                        warnaStatus
                    else BuayaTextSecondary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (valid)
                                warnaStatusBg
                            else Color(0xFFF1F1F1),
                            RoundedCornerShape(10.dp)
                        )
                        .padding(12.dp)
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        // DISTRIBUSI HARGA PROMO
        Text(
            text = "Distribusi harga promo",
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium
        )

        Spacer(Modifier.height(12.dp))

        val bagianHpp =
            if (valid && hargaPromo > 0) {
                (hpp / hargaPromo)
                    .coerceIn(0.0, 1.0)
                    .toFloat()
            } else {
                0f
            }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(16.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(BuayaBorder)
        ) {

            if (valid && hargaPromo > 0) {

                if (bagianHpp > 0f) {

                    Box(
                        modifier = Modifier
                            .weight(bagianHpp)
                            .fillMaxHeight()
                            .background(
                                Color(0xFF9DAABD)
                            )
                    )
                }

                if (bagianHpp < 1f) {

                    Box(
                        modifier = Modifier
                            .weight(1f - bagianHpp)
                            .fillMaxHeight()
                            .background(
                                BuayaSuccess
                            )
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement =
                Arrangement.SpaceBetween
        ) {

            Text(
                text = if (valid)
                    "● HPP ${promoRupiah(hpp)}"
                else "● HPP —",
                fontSize = 12.sp,
                color = Color(0xFF68778D)
            )

            Text(
                text = if (!valid) {
                    "—"
                } else if (laba >= 0) {
                    "● Laba ${promoRupiah(laba)}"
                } else {
                    "Rugi ${promoRupiah(abs(laba))}"
                },
                fontSize = 12.sp,
                color = if (laba >= 0)
                    BuayaSuccess
                else warnaMerah
            )
        }

        Spacer(Modifier.height(20.dp))

        // CATATAN
        Text(
            text = "ⓘ Perhitungan berdasarkan HPP dan target keuntungan per produk. Pastikan seluruh biaya telah dimasukkan ke dalam HPP.",
            fontSize = 12.sp,
            color = Color(0xFF465346),
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    ProductionBackground,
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
                Text("Cara menghitung promo")
            },
            text = {
                Text(
                    "Masukkan HPP, harga jual normal, dan target keuntungan minimum.\n\n" +
                            "Harga jual minimum = HPP + Target keuntungan.\n\n" +
                            "Geser slider untuk mencoba berbagai diskon dan melihat dampaknya terhadap keuntungan."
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
private fun PromoInput(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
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
                    input.length <= 12 &&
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
                focusedBorderColor = PromoAccent,
                unfocusedBorderColor = BuayaBorder,
                focusedContainerColor = BuayaSurface,
                unfocusedContainerColor = BuayaSurface
            )
        )
    }
}

// KOMPONEN HASIL
@Composable
private fun PromoResult(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = Color.Black
) {

    Column(modifier = modifier) {

        Text(
            text = label,
            fontSize = 12.sp,
            color = if (valueColor == BuayaLime) Color(0xFFD5E6D9) else BuayaTextSecondary
        )

        Spacer(Modifier.height(6.dp))

        Text(
            text = value,
            fontSize = 22.sp,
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
fun PromoCalculatorPreview() {

    HPPUMKMTheme {
        Surface(color = BuayaBackground) {
            PromoCalculatorScreen(onBack = {})
        }
    }
}

