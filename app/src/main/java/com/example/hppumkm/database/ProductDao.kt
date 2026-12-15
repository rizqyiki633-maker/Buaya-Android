
package com.example.hppumkm.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

data class ProductWithIngredients(
    @Embedded
    val product: ProductEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "productId"
    )
    val ingredients: List<IngredientEntity>
)

@Dao
interface ProductDao {

    @Insert
    suspend fun insertProduct(
        product: ProductEntity
    ): Long

    @Insert
    suspend fun insertIngredients(
        ingredients: List<IngredientEntity>
    )

    @Update
    suspend fun updateProduct(
        product: ProductEntity
    )

    @Delete
    suspend fun deleteProduct(
        product: ProductEntity
    )

    @Query("DELETE FROM ingredients WHERE productId = :productId")
    suspend fun deleteIngredients(
        productId: Long
    )

    @Transaction
    @Query("SELECT * FROM products ORDER BY updatedAt DESC")
    fun getAllProducts(): Flow<List<ProductWithIngredients>>

    @Transaction
    @Query("SELECT * FROM products WHERE id = :productId")
    suspend fun getProductById(
        productId: Long
    ): ProductWithIngredients?

    @Transaction
    suspend fun saveNewProduct(
        product: ProductEntity,
        ingredients: List<IngredientEntity>
    ): Long {

        val productId = insertProduct(product)

        insertIngredients(
            ingredients.map {
                it.copy(
                    id = 0,
                    productId = productId
                )
            }
        )

        return productId
    }

    @Transaction
    suspend fun updateProductWithIngredients(
        product: ProductEntity,
        ingredients: List<IngredientEntity>
    ) {

        updateProduct(
            product.copy(
                updatedAt = System.currentTimeMillis()
            )
        )

        deleteIngredients(product.id)

        insertIngredients(
            ingredients.map {
                it.copy(
                    id = 0,
                    productId = product.id
                )
            }
        )
    }
}
