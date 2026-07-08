package com.example.recolautilitymanager.tenants

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
@Dao
interface TenantDao {

    @Insert
    suspend fun insertTenant(tenants: Tenants): Long

//    @Query("SELECT * FROM tenants WHERE propertyId = :propertyId")
//    fun getTenantsForProperty(propertyId: Int): Flow<List<Tenants>>

    @Query("""
    SELECT t.*
    FROM tenants t
    INNER JOIN property_table p 
        ON p.propertyId = t.propertyId
    WHERE t.propertyId = :propertyId
      AND p.isArchived = 0
""")
    fun getTenantsForProperty(propertyId: Int): Flow<List<Tenants>>


    @Query("SELECT * FROM tenants")
    fun getAllTenants(): Flow<List<Tenants>>


    @Query(
        """
    SELECT 
        t.tenantId AS tenantId,
        t.name AS tenantName,
        p.address AS propertyName,

        IFNULL(SUM(CASE WHEN tb.isPaid = 0 THEN tb.splitAmount ELSE 0 END), 0) AS amountDue,

        CASE 
            WHEN COUNT(tb.billId) = 0 THEN 1
            WHEN SUM(CASE WHEN tb.isPaid = 1 THEN 1 ELSE 0 END) = COUNT(tb.billId) THEN 1
            ELSE 0
        END AS isPaid,

        p.dueDate AS dueDateMillis

    FROM tenants t

    JOIN property_table p ON p.propertyId = t.propertyId

    LEFT JOIN tenant_bill tb ON tb.tenantId = t.tenantId
    WHERE p.isArchived = 0

    GROUP BY t.tenantId
    ORDER BY t.name ASC
"""
    )
    fun getTenantSummaries(): Flow<List<TenantSummary>>



    @Update
    suspend fun updateTenant(tenant: Tenants)

//    @Query("SELECT * FROM tenants WHERE tenantId = :tenantId LIMIT 1")
//    fun getTenantById(tenantId: Int): Flow<Tenants>

    @Query("""
SELECT t.*
FROM tenants t
INNER JOIN property_table p ON p.propertyId = t.propertyId
WHERE t.tenantId = :tenantId
  AND p.isArchived = 0
LIMIT 1
""")
    fun getTenantById(tenantId: Int): Flow<Tenants>



}