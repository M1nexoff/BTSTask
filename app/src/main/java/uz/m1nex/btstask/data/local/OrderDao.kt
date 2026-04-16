package uz.m1nex.btstask.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface OrderDao {
    @Query("""
        SELECT * FROM orders
        WHERE orderLocationName LIKE '%' || :searchQuery || '%'
        ORDER BY
            ((destinationLat - :userLat) * (destinationLat - :userLat)) +
            ((destinationLng - :userLng) * (destinationLng - :userLng) * 0.57)
        ASC
        LIMIT :limit OFFSET :offset
    """)
    suspend fun getOrders(
        searchQuery: String,
        userLat: Double,
        userLng: Double,
        limit: Int,
        offset: Int
    ): List<OrderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity)

    @Query("DELETE FROM orders WHERE orderId = :orderId")
    suspend fun deleteOrderById(orderId: Int)
}