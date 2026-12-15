
package com.example.hppumkm

import androidx.compose.ui.draw.drawBehind
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hppumkm.ui.theme.*

@Composable
fun BuayaHomeScreen(
    onFeatureClick: (String) -> Unit
) {


    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BuayaBackground)
            .drawBehind {

                val w = size.width
                val h = size.height

                // DEKORASI POJOK KANAN ATAS
                val topWave = Path().apply {

                    moveTo(w * 0.48f, 0f)

                    cubicTo(
                        w * 0.60f, h * 0.08f,
                        w * 0.80f, h * 0.12f,
                        w, h * 0.20f
                    )

                    lineTo(w, 0f)
                    close()
                }

                drawPath(
                    path = topWave,
                    color = Color(0xFFDCE9BD)
                        .copy(alpha = 0.65f)
                )

                // DEKORASI POJOK KIRI BAWAH
                val bottomWave = Path().apply {

                    moveTo(0f, h * 0.80f)

                    cubicTo(
                        w * 0.18f, h * 0.86f,
                        w * 0.30f, h * 0.93f,
                        w * 0.52f, h
                    )

                    lineTo(0f, h)
                    close()
                }

                drawPath(
                    path = bottomWave,
                    color = Color(0xFFDCE9BD)
                        .copy(alpha = 0.65f)
                )
            }
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {


        Spacer(Modifier.height(12.dp))

        // HEADER LOGO
        Image(
            painter = painterResource(R.drawable.buaya_logo),
            contentDescription = "Logo BUAYA",
            modifier = Modifier
                .width(170.dp)
                .height(76.dp),
            contentScale = ContentScale.Fit
        )

        Spacer(Modifier.height(16.dp))

        // BANNER UTAMA
        BuayaHomeBanner()

        Spacer(Modifier.height(16.dp))

        // PRODUK SAYA
        BuayaProductCard(
            onClick = {
                onFeatureClick("Products")
            }
        )

        Spacer(Modifier.height(1.dp))

        // JUDUL FITUR
        Text(
            text = "Fitur untuk usahamu",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = BuayaPrimary
        )

        Spacer(Modifier.height(5.dp))

        // GRID BARIS PERTAMA
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            BuayaGridCard(
                title = "Hitung HPP",
                description = "Ketahui biaya produksi secara akurat",
                iconRes = R.drawable.ic_hpp,
                cardColor = ProductionBackground,
                iconColor = Color(0xFFD3E8C9),
                modifier = Modifier.weight(1f),
                onClick = {
                    onFeatureClick("Production Lab")
                }
            )

            BuayaGridCard(
                title = "Supplier Tracker",
                description = "Bandingkan harga bahan terbaik",
                iconRes = R.drawable.ic_supplier,
                cardColor = SupplierBackground,
                iconColor = Color(0xFFFCE5A5),
                modifier = Modifier.weight(1f),
                onClick = {
                    onFeatureClick("Supplier Tracker")
                }
            )
        }

        Spacer(Modifier.height(12.dp))

        // GRID BARIS KEDUA
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            BuayaGridCard(
                title = "Atur Promo",
                description = "Tentukan diskon yang menguntungkan",
                iconRes = R.drawable.ic_promo,
                cardColor = PromoBackground,
                iconColor = Color(0xFFFAD4BE),
                modifier = Modifier.weight(1f),
                onClick = {
                    onFeatureClick("Promo Calculator")
                }
            )

            BuayaGridCard(
                title = "Simulasi Jual",
                description = "Perkirakan keuntungan penjualan",
                iconRes = R.drawable.ic_sales,
                cardColor = SalesBackground,
                iconColor = Color(0xFFC7E5E5),
                modifier = Modifier.weight(1f),
                onClick = {
                    onFeatureClick("Sales Simulation")
                }
            )
        }

        Spacer(Modifier.height(22.dp))

        Text(
            text = "BUAYA — Bikin Usahamu Jaya",
            style = MaterialTheme.typography.bodySmall,
            color = BuayaTextSecondary,
            modifier = Modifier.align(
                Alignment.CenterHorizontally
            )
        )

        Spacer(Modifier.height(24.dp))
    }
}


// BANNER UTAMA

@Composable
private fun BuayaHomeBanner() {

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF174C3C),
                        Color(0xFF356744),
                        Color(0xFF91B94D)
                    )
                )
            )
    ) {

        // DEKORASI BACKGROUND BANNER
        Canvas(
            modifier = Modifier.matchParentSize()
        ) {

            val w = size.width
            val h = size.height

            val wave = Path().apply {

                moveTo(w * 0.40f, h)

                cubicTo(
                    w * 0.65f, h * 0.80f,
                    w * 0.52f, h * 0.20f,
                    w * 0.75f, h * .28f
                )

                cubicTo(
                    w * 0.90f, h * 0.30f,
                    w * .85f, h * 0.05f,
                    w, h * 0.02f
                )

                lineTo(w, h)
                close()
            }

            drawPath(
                path = wave,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFC4ED55).copy(alpha = 0.65f),
                        Color(0xFF8CB847).copy(alpha = 0.35f)
                    )
                )
            )

            // LENGKUNGAN KEDUA
            val bottomWave = Path().apply {

                moveTo(w * 0.62f, h)

                cubicTo(
                    w * 0.75f, h * 0.55f,
                    w * 0.90f, h * 0.70f,
                    w, h * 0.60f
                )

                lineTo(w, h)
                close()
            }

            drawPath(
                path = bottomWave,
                color = BuayaPrimary.copy(alpha = 0.20f)
            )
        }

        // KONTEN BANNER
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Column(
                modifier = Modifier.weight(1.5f)
            ) {

                Text(
                    text = "Kelola usaha mudah,",
                    fontSize = 30.sp,
                    lineHeight = 25.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Text(
                    text = "untung lebih terarah.",
                    fontSize = 15.sp,
                    lineHeight = 25.sp,
                    fontWeight = FontWeight.Bold,
                    color = BuayaLime
                )

                Spacer(Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .width(180.dp)
                        .height(3.dp)
                        .background(
                            Color.White,
                            RoundedCornerShape(5.dp)
                        )
                )

                Spacer(Modifier.height(15.dp))

                Text(
                    text = "Hitung biaya, atur harga, dan rencanakan penjualan usaha.",
                    fontSize = 10.sp,
                    lineHeight = 10.sp,
                    color = Color.White
                )
            }

            Image(
                painter = painterResource(
                    R.drawable.buaya_mascot
                ),
                contentDescription = "Maskot BUAYA",
                modifier = Modifier
                    .weight(1f)
                    .height(165.dp),
                contentScale = ContentScale.Fit
            )
        }
    }
}


// KARTU PRODUK SAYA
@Composable
private fun BuayaProductCard(
    onClick: () -> Unit
) {

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = BuayaSurface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {

        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(47.dp)
                    .background(
                        Color(0xFFE3EDB8),
                        RoundedCornerShape(14.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {

                Image(
                    painter = painterResource(
                        R.drawable.ic_products
                    ),
                    contentDescription = null,
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = "Produk Saya",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = BuayaText
                )

                Text(
                    text = "Lihat dan kelola produk usahamu",
                    fontSize = 12.sp,
                    color = BuayaTextSecondary
                )
            }

            Text(
                text = "›",
                fontSize = 28.sp,
                color = BuayaPrimary
            )
        }
    }
}


// KARTU FITUR GRID 2x2

@Composable
private fun BuayaGridCard(
    title: String,
    description: String,
    iconRes: Int,
    cardColor: Color,
    iconColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {

    Card(
        onClick = onClick,
        modifier = modifier.height(124.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = cardColor
        ),
        border = BorderStroke(
            1.5.dp,
            Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {

        Box(
            modifier = Modifier.fillMaxSize()
        ) {

            // DEKORASI LENGKUNGAN ORGANIK
            Canvas(
                modifier = Modifier.matchParentSize()
            ) {

                val w = size.width
                val h = size.height

                val wave = Path().apply {

                    moveTo(w * 0.42f, h)

                    cubicTo(
                        w * 0.40f, h * 0.90f,
                        w * 0.70f, h * 0.92f,
                        w * 0.80f, h * 0.72f
                    )

                    cubicTo(
                        w * 0.88f, h * 0.55f,
                        w * 0.96f, h * 0.55f,
                        w, h * 0.55f
                    )

                    lineTo(w, h)
                    close()
                }

                drawPath(
                    path = wave,
                    color = iconColor.copy(alpha = 0.85f)
                )
            }

            // KONTEN KARTU
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .background(
                            iconColor,
                            RoundedCornerShape(12.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {

                    Image(
                        painter = painterResource(iconRes),
                        contentDescription = null,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Spacer(Modifier.width(8.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = title,
                        fontSize = 14.sp,
                        lineHeight = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = BuayaText
                    )

                    Spacer(Modifier.height(4.dp))

                    Text(
                        text = description,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        color = BuayaTextSecondary
                    )
                }
            }
        }
    }
}


// PREVIEW
@Preview(
    showBackground = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun BuayaHomePreview() {

    HPPUMKMTheme {
        BuayaHomeScreen(
            onFeatureClick = {}
        )
    }
}
