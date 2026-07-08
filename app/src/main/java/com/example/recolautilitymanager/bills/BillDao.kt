package com.example.recolautilitymanager.bills

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
@Dao
interface BillDao {

    @Insert
    suspend fun insertBill(bill: Bills): Long

    @Query("SELECT * FROM bills WHERE supplierId = :supplierId")
    fun getBillsForSupplier(supplierId: Int): Flow<List<Bills>>

    @Query(
        """
    SELECT 
        p.propertyId AS propertyId,
        p.address AS propertyName,
        p.dueDate AS dueDateMillis,
        COALESCE(SUM(b.amount), 0) AS totalAmount,

        CASE
            WHEN p.dueDate IS NOT NULL
                 AND p.dueDate < (CAST(strftime('%s','now') AS INTEGER) * 1000)
            THEN 1
            ELSE 0
        END AS isOverdue
    FROM bills b
    INNER JOIN property_table p ON p.propertyId = b.propertyId
    WHERE p.isArchived = 0
    GROUP BY p.propertyId
    ORDER BY p.address ASC
    """
    )
    fun getPropertyBillSummary(): Flow<List<PropertyBillSummaryDTO>>

    @Query(
        """
    SELECT 
        b.propertyId,
        s.type AS type,
        b.amount
    FROM bills b
    INNER JOIN suppliers s ON s.supplierId = b.supplierId
    ORDER BY b.propertyId
    """
    )
    fun getBillTypesForProperties(): Flow<List<BillItemRawDTO>>

    @Query("""
    SELECT 
        billId,
        supplierId,
        propertyId,
        amount,
        billingMonth,
        billDate,
        notes,
        remainderDate,
        billImage
    FROM bills
    WHERE propertyId = :propertyId
""")
    fun getBillsForProperty(propertyId: Int): Flow<List<Bills>>

    @Query("SELECT address FROM property_table WHERE propertyId = :propertyId")
    fun getPropertyName(propertyId: Int): Flow<String>

    @Query("""
    SELECT COUNT(*) 
    FROM tenant_bill 
    WHERE billId = :billId
""")
    fun getTenantCountForBill(billId: Int): Flow<Int>

    @Query("""
    SELECT 
        b.billId,
        b.amount,
        b.billingMonth,
        b.billDate,
        b.propertyId,
        b.supplierId,
        s.type AS supplierType
    FROM bills b
    INNER JOIN suppliers s ON s.supplierId = b.supplierId
    INNER JOIN property_table p ON p.propertyId = b.propertyId
WHERE b.propertyId = :propertyId
  AND p.isArchived = 0
""")
    fun getBillsWithType(propertyId: Int): Flow<List<BillWithTypeDTO>>

    @Update
    suspend fun updateBill(bill: Bills)

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM bills WHERE propertyId = :propertyId")
    fun getTotalBillsForProperty(propertyId: Int): Flow<Double>

    @Query(
        """
        SELECT
            b.billId AS billId,
            b.amount AS amount,
            b.billingMonth AS billingMonth,
            b.billDate AS billDate,
            b.propertyId AS propertyId,
            b.supplierId AS supplierId,
            s.type AS supplierType
        FROM bills b
        LEFT JOIN suppliers s ON b.supplierId = s.supplierId
        WHERE b.billId = :billId
        LIMIT 1
        """
    )
    fun getBillById(billId: Int): LiveData<BillWithTypeDTO?>










}