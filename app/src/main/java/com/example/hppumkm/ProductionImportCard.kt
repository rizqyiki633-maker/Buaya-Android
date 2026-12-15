
package com.example.hppumkm

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.ceil

@Composable
fun ProductionImportCard(
    onImport: (ProductionData) -> Unit
) {

    val data = SharedProductionData.data

    val format = NumberFormat.getNumberInstance(
        Locale("id", "ID")
    ).apply {
        maximumFractionDigits = 0
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Color(0xFFF1F7ED),
                RoundedCornerShape(16.dp)
            )
            .padding(16.dp)
    ) {

        Text(
            "Data dari Production Lab",
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = Green
        )

        Spacer(Modifier.height(10.dp))

        if (data == null) {

            Text(
                "Belum ada data produksi tersimpan.",
                fontSize = 13.sp,
                color = TextGray
            )

            Spacer(Modifier.height(6.dp))

            Text(
                "Kamu tetap bisa mengisi data secara manual.",
                fontSize = 12.sp,
                color = TextGray
            )

        } else {

            Text(
                data.productName,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth()
            ) {

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        "HPP per produk",
                        fontSize = 12.sp,
                        color = TextGray
                    )

                    Text(
                        "Rp${format.format(ceil(data.hpp))}",
                        fontSize = 18.sp,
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
                        "Rp${format.format(data.sellingPrice)}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Text(
                "Jumlah produksi: " +
                        "${format.format(data.quantity)} pcs",
                fontSize = 13.sp,
                color = TextGray
            )

            Spacer(Modifier.height(4.dp))

            Text(
                "Total biaya: " +
                        "Rp${format.format(data.totalCost)}",
                fontSize = 13.sp,
                color = TextGray
            )

            Spacer(Modifier.height(16.dp))

            OutlinedButton(
                onClick = {
                    onImport(data)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            ) {

                Text(
                    "Gunakan data produksi",
                    color = Green
                )
            }
        }
    }
}
