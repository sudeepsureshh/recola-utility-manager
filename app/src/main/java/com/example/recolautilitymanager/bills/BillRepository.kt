package com.example.recolautilitymanager.bills

import androidx.lifecycle.LiveData
import com.example.recolautilitymanager.tenants.TenantBillDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.util.concurrent.TimeUnit

class BillRepository(private val billDao: BillDao,private val tenantBillDao: TenantBillDao)  {

    private val MS_PER_DAY = 24 * 60 * 60 * 1000L
    suspend fun insertBill(bill: Bills): Long {
        return billDao.insertBill(bill)
    }
    fun getBillsForProperty(propertyId: Int) =
        billDao.getBillsForProperty(propertyId)

    fun getBillsForSupplier(supplierId: Int) =
        billDao.getBillsForSupplier(supplierId)

    fun getTenantCountForBill(billId: Int): Flow<Int> =
        tenantBillDao.getTenantsForBill(billId).map { it.size }

    fun getPropertyName(propertyId: Int) =
        billDao.getPropertyName(propertyId)
//
//    fun getBillsGroupedByProperty(): Flow<List<PropertyBillsGroup>> =
//        combine(
//            billDao.getPropertyBillSummary(),
//            billDao.getBillTypesForProperties()
//        ) { summaryList, billItems ->
//
//            summaryList.map { summary ->
//
//                val items = billItems
//                    .filter { it.propertyId == summary.propertyId }
//                    .map { BillItemUI(type = it.type, amount = it.amount) }
//
//                PropertyBillsGroup(
//                    propertyId = summary.propertyId,
//                    propertyName = summary.propertyName,
//                    totalAmount = summary.totalAmount,
//                    isOverdue = summary.isOverdue == 1,
//                    items = items
//                )
//            }
//        }

    fun getBillsGroupedByProperty(): Flow<List<PropertyBillsGroup>> =
        combine(
            billDao.getPropertyBillSummary(),   // returns List<PropertyBillSummaryDTO>
            billDao.getBillTypesForProperties() // returns raw items
        ) { summaryList, billItems ->
            val now = System.currentTimeMillis()
            summaryList.map { summary ->
                val dueMillis = summary.dueDateMillis
                val daysUntilDue: Long? = dueMillis?.let { ((it - now) / MS_PER_DAY) }
                val overdueByDate = dueMillis?.let { it < now } ?: false

                val items = billItems
                    .filter { it.propertyId == summary.propertyId }
                    .map { BillItemUI(type = it.type, amount = it.amount) }

                PropertyBillsGroup(
                    propertyId = summary.propertyId,
                    propertyName = summary.propertyName,
                    totalAmount = summary.totalAmount,
                    isOverdue = summary.isOverdue == 1 || overdueByDate,
                    items = items,
                    daysUntilDue = daysUntilDue,
                    dueDateMillis = dueMillis
                )
            }
        }


    fun getBillsWithType(propertyId: Int) =
        billDao.getBillsWithType(propertyId)
    suspend fun updateBill(bill: Bills) =
        billDao.updateBill(bill)
    fun getTotalBillsForProperty(propertyId: Int): Flow<Double> =
        billDao.getTotalBillsForProperty(propertyId)
    fun getBillById(billId: Int): LiveData<BillWithTypeDTO?> =
        billDao.getBillById(billId)

}


