
package com.example.hppumkm

import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import com.example.hppumkm.ui.theme.HPPUMKMTheme
import com.example.hppumkm.ui.theme.BuayaBackground
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Warna utama aplikasi
val Green = Color(0xFF287A40)
val LightGreen = Color(0xFFEAF4E8)
val DarkGreen = Color(0xFF204C2B)
val TextGray = Color(0xFF777777)

// Titik awal aplikasi

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )

        setContent {
            HppApp()
        }
    }
}


// Navigasi utama
@Composable
fun HppApp() {

    var currentScreen by rememberSaveable {
        mutableStateOf("Home")
    }

    val stateHolder = rememberSaveableStateHolder()

    HPPUMKMTheme {

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = BuayaBackground
        ) {

            stateHolder.SaveableStateProvider(
                key = currentScreen
            ) {

                when (currentScreen) {

                    "Home" -> BuayaHomeScreen(
                        onFeatureClick = {
                            currentScreen = it
                        }
                    )

                    "Products" -> ProductsScreen(
                        onBack = {
                            currentScreen = "Home"
                        },
                        onAddProduct = {
                            currentScreen = "Production Lab"
                        }
                    )

                    "Production Lab" -> ProductionLabScreen(
                        onBack = {
                            currentScreen = "Home"
                        }
                    )

                    "Supplier Tracker" -> SupplierTrackerScreen(
                        onBack = {
                            currentScreen = "Home"
                        }
                    )

                    "Promo Calculator" -> PromoCalculatorScreen(
                        onBack = {
                            currentScreen = "Home"
                        }
                    )

                    "Sales Simulation" -> SalesSimulationScreen(
                        onBack = {
                            currentScreen = "Home"
                        }
                    )

                    else -> FeatureScreen(
                        title = currentScreen,
                        onBack = {
                            currentScreen = "Home"
                        }
                    )
                }
            }
        }
    }
}

// Halaman utama
@Composable
fun HomeScreen(
    onFeatureClick: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {

        Text(
            text = "HPP UMKM",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Green
        )

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "Halo, Sobat UMKM!",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Kelola usahamu dengan lebih mudah.",
            fontSize = 14.sp,
            color = TextGray
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Banner utama
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    LightGreen,
                    RoundedCornerShape(20.dp)
                )
                .padding(20.dp)
        ) {
            Text(
                text = "ASISTEN BISNIS UMKM",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = Green
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Hitung cepat & Akurat.",
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                color = DarkGreen
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Penghitung biaya dan potensi keuntungan.",
                fontSize = 14.sp,
                color = DarkGreen
            )
        }

        Spacer(modifier = Modifier.height(28.dp))


        OutlinedCard(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    onFeatureClick("Products")
                },
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.outlinedCardColors(
                containerColor = Color.White
            )
        ) {

            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .background(
                            LightGreen,
                            RoundedCornerShape(12.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text("📦", fontSize = 24.sp)
                }

                Spacer(Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        "Produk Saya",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "Lihat dan kelola produk tersimpan",
                        fontSize = 12.sp,
                        color = TextGray
                    )
                }

                Text(
                    "›",
                    fontSize = 26.sp,
                    color = Green
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        Text(
            text = "Fitur utama",
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Baris fitur pertama
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FeatureCard(
                title = "Production Lab",
                description = "Hitung biaya produksi dan HPP",
                icon = "🧮",
                modifier = Modifier.weight(1f),
                onClick = {
                    onFeatureClick("Production Lab")
                }
            )

            FeatureCard(
                title = "Supplier Tracker",
                description = "Bandingkan harga bahan",
                icon = "📦",
                modifier = Modifier.weight(1f),
                onClick = {
                    onFeatureClick("Supplier Tracker")
                }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Baris fitur kedua
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FeatureCard(
                title = "Promo Calculator",
                description = "Tentukan diskon yang aman",
                icon = "🏷️",
                modifier = Modifier.weight(1f),
                onClick = {
                    onFeatureClick("Promo Calculator")
                }
            )

            FeatureCard(
                title = "Sales Simulation",
                description = "Simulasikan keuntungan",
                icon = "📊",
                modifier = Modifier.weight(1f),
                onClick = {
                    onFeatureClick("Sales Simulation")
                }
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Asisten usaha dalam genggaman.",
            color = TextGray,
            fontSize = 12.sp,
            modifier = Modifier.align(
                Alignment.CenterHorizontally
            )
        )
    }
}

// Komponen kartu fitur
@Composable
fun FeatureCard(
    title: String,
    description: String,
    icon: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    OutlinedCard(
        modifier = modifier
            .height(174.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.outlinedCardColors(
            containerColor = Color.White
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(
                        LightGreen,
                        RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = icon,
                    fontSize = 23.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = description,
                fontSize = 12.sp,
                color = TextGray
            )
        }
    }
}

// Halaman sementara untuk setiap fitur
@Composable
fun FeatureScreen(
    title: String,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(20.dp)
    ) {
        TextButton(onClick = onBack) {
            Text("← Kembali")
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = title,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Fitur sedang dikembangkan.",
            color = TextGray
        )
    }
}

// Preview tanpa emulator
@Preview(
    showBackground = true,
    showSystemUi = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
fun AppPreview() {
    HppApp()
}
