
package com.example.hppumkm

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf

data class ProductionData(
    val productName: String,
    val totalCost: Double,
    val quantity: Long,
    val sellingPrice: Double,
    val hpp: Double
)

object SharedProductionData {

    var data by mutableStateOf<ProductionData?>(null)
        private set

    fun save(production: ProductionData) {
        data = production
    }

    fun clear() {
        data = null
    }
}
