
package com.example.hppumkm

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hppumkm.database.AppDatabase
import com.example.hppumkm.database.ProductWithIngredients
import java.text.NumberFormat
import java.util.Locale

private fun productRupiah(value: Double): String {
    val format = NumberFormat.getNumberInstance(
        Locale("id", "ID")
    )
    format.maximumFractionDigits = 0
    return "Rp${format.format(value)}"
}

@Composable
fun ProductsScreen(
    onBack: () -> Unit,
    onAddProduct: () -> Unit
) {

    val context = LocalContext.current

    val database = remember(context) {
        AppDatabase.getDatabase(context)
    }

    val productsFlow = remember(database) {
        database.productDao().getAllProducts()
    }

    val products by productsFlow.collectAsState(
        initial = emptyList()
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .systemBarsPadding()
            .padding(20.dp)
    ) {

        // HEADER
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            TextButton(onClick = onBack) {
                Text(
                    "‹",
                    fontSize = 30.sp,
                    color = Color.Black
                )
            }

            Text(
                "Produk Saya",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(20.dp))

        // RINGKASAN PRODUK
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    LightGreen,
                    RoundedCornerShape(16.dp)
                )
                .padding(20.dp)
        ) {

            Text(
                "Total produk tersimpan",
                fontSize = 13.sp,
                color = Green
            )

            Spacer(Modifier.height(8.dp))

            Text(
                "${products.size} Produk",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = DarkGreen
            )

            Text(
                "Kelola data produksi usahamu.",
                fontSize = 13.sp,
                color = TextGray
            )
        }

        Spacer(Modifier.height(20.dp))

        // DAFTAR PRODUK
        if (products.isEmpty()) {

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {

                Column(
                    horizontalAlignment =
                        Alignment.CenterHorizontally
                ) {

                    Text("📦", fontSize = 48.sp)

                    Spacer(Modifier.height(12.dp))

                    Text(
                        "Belum ada produk",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "Simpan produk dari Production Lab.",
                        fontSize = 13.sp,
                        color = TextGray
                    )
                }
            }

        } else {

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                items(
                    items = products,
                    key = { it.product.id }
                ) { item ->

                    SavedProductCard(item)
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = onAddProduct,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Green
            )
        ) {
            Text("+ Tambah produk")
        }
    }
}

@Composable
private fun SavedProductCard(
    item: ProductWithIngredients
) {

    val product = item.product

    val totalCost = item.ingredients.sumOf {
        it.cost.toDouble()
    }

    val hpp = if (product.quantity > 0) {
        totalCost / product.quantity
    } else {
        0.0
    }

    val revenue =
        product.quantity * product.sellingPrice.toDouble()

    val profit = revenue - totalCost

    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.outlinedCardColors(
            containerColor = Color.White
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Text(
                product.name,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                "${product.quantity} pcs per produksi",
                fontSize = 13.sp,
                color = TextGray
            )

            Spacer(Modifier.height(14.dp))

            HorizontalDivider()

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth()
            ) {

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        "HPP per pcs",
                        fontSize = 12.sp,
                        color = TextGray
                    )

                    Text(
                        productRupiah(hpp),
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        "Harga jual",
                        fontSize = 12.sp,
                        color = TextGray
                    )

                    Text(
                        productRupiah(
                            product.sellingPrice.toDouble()
                        ),
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        if (profit >= 0)
                            LightGreen
                        else
                            Color(0xFFFFEEEE),
                        RoundedCornerShape(12.dp)
                    )
                    .padding(12.dp)
            ) {

                Text(
                    if (profit >= 0)
                        "Estimasi keuntungan"
                    else
                        "Estimasi kerugian",
                    fontSize = 12.sp,
                    color = TextGray
                )

                Text(
                    productRupiah(
                        kotlin.math.abs(profit)
                    ),
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (profit >= 0)
                        Green
                    else
                        Color(0xFFC62828)
                )
            }
        }
    }
}
