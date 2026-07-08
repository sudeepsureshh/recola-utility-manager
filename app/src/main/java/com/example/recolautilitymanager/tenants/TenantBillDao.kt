package com.example.recolautilitymanager.tenants

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TenantBillDao {

    @Insert
    suspend fun insertTenantBill(crossRef: TenantBillCrossRef)

    @Query("""
        SELECT tb.*, b.amount AS billAmount, b.billingMonth AS billMonth, s.type AS supplierType
        FROM tenant_bill tb
        INNER JOIN bills b ON tb.billId = b.billId
        INNER JOIN suppliers s ON b.supplierId = s.supplierId
        WHERE tb.tenantId = :tenantId
    """)
    fun getBillsForTenant(tenantId: Int): Flow<List<TenantBillWithBillInfo>>

    @Query("""
        SELECT * FROM tenant_bill
        WHERE billId = :billId
    """)
    fun getTenantsForBill(billId: Int): Flow<List<TenantBillCrossRef>>

    @Query("""
        UPDATE tenant_bill SET isPaid = :paid WHERE tenantId = :tenantId AND billId = :billId
    """)
    suspend fun updatePaymentStatus(tenantId: Int, billId: Int, paid: Boolean)


//    @Query("""
//    SELECT IFNULL(SUM(splitAmount), 0)
//    FROM tenant_bill
//    WHERE isPaid = 0
//""")
//    fun getTotalUnpaidAmount(): Flow<Double>

    @Query("""
  SELECT COALESCE(SUM(tb.splitAmount), 0)
FROM tenant_bill tb
INNER JOIN tenants t ON t.tenantId = tb.tenantId
INNER JOIN property_table p ON p.propertyId = t.propertyId
WHERE tb.isPaid = 0
  AND p.isArchived = 0

""")
    fun getTotalUnpaidAmount(): Flow<Double>


    @Query("""
    UPDATE tenant_bill 
    SET splitAmount = :newSplit
    WHERE tenantId = :tenantId AND billId = :billId
""")
    suspend fun updateSplitAmount(tenantId: Int, billId: Int, newSplit: Double)



    @Query("""
    SELECT IFNULL(SUM( tb.splitAmount - IFNULL(p.total_paid,0) ), 0)
    FROM tenant_bill tb
    LEFT JOIN (
        SELECT tenantId AS tTenant, billId AS tBill, SUM(amount) AS total_paid
        FROM payments
        GROUP BY tenantId, billId
    ) p ON tb.tenantId = p.tTenant AND tb.billId = p.tBill
    WHERE tb.tenantId = :tenantId
""")
    fun getTotalUnpaidForTenant(tenantId: Int): Flow<Double>


    @Query("SELECT IFNULL(splitAmount, 0) FROM tenant_bill WHERE tenantId = :tenantId AND billId = :billId LIMIT 1")
    suspend fun getSplitAmountSync(tenantId: Int, billId: Int): Double

    @Query("""
    SELECT 
        tb.tenantId,
        t.name AS tenantName,
        tb.splitAmount,
        tb.isPaid
    FROM tenant_bill tb
    INNER JOIN tenants t ON t.tenantId = tb.tenantId
    WHERE tb.billId = :billId
""")
    fun getTenantsForBills(billId: Int): Flow<List<TenantWithSplit>>






}