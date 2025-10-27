package vc.codeblooded.tenantree.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import vc.codeblooded.tenantree.data.remote.ApiService
import vc.codeblooded.tenantree.data.remote.TenantAssistantSendRequest
import vc.codeblooded.tenantree.data.remote.TenantAssistantSendResponseDto
import vc.codeblooded.tenantree.data.remote.TenantAssistantThreadDto
import vc.codeblooded.tenantree.data.remote.TenantDashboardDto
import vc.codeblooded.tenantree.data.remote.TenantLeaseDetailDto
import vc.codeblooded.tenantree.data.remote.TenantLeaseSummaryDto
import vc.codeblooded.tenantree.data.remote.TenantMaintenanceCreateRequest
import vc.codeblooded.tenantree.data.remote.TenantMaintenanceDetailDto
import vc.codeblooded.tenantree.data.remote.TenantMaintenanceSummaryDto
import vc.codeblooded.tenantree.data.remote.TenantNotificationDto
import vc.codeblooded.tenantree.data.remote.TenantPayFastFormDto
import vc.codeblooded.tenantree.data.remote.TenantPayFastInitRequest
import vc.codeblooded.tenantree.data.remote.TenantPaymentHistoryItemDto
import vc.codeblooded.tenantree.data.remote.TenantPaymentOverviewDto
import vc.codeblooded.tenantree.data.remote.TenantProfileDto
import vc.codeblooded.tenantree.util.BaseUrlProvider
import vc.codeblooded.tenantree.util.TokenStore
import java.io.IOException

class TenantMobileRepository private constructor(
    private val api: ApiService
) {

    suspend fun dashboard(): Result<TenantDashboardDto> = safe { api.tenantDashboard() }

    suspend fun leases(): Result<List<TenantLeaseSummaryDto>> = safe { api.tenantLeases() }

    suspend fun leaseDetail(leaseId: String): Result<TenantLeaseDetailDto> = safe { api.tenantLeaseDetail(leaseId) }

    suspend fun paymentOverview(): Result<TenantPaymentOverviewDto> = safe { api.tenantPaymentOverview() }

    suspend fun paymentHistory(): Result<List<TenantPaymentHistoryItemDto>> = safe { api.tenantPaymentHistory() }

    suspend fun initiatePayFast(request: TenantPayFastInitRequest): Result<TenantPayFastFormDto> = safe {
        api.tenantInitiatePayFast(request)
    }

    suspend fun maintenanceRequests(): Result<List<TenantMaintenanceSummaryDto>> = safe {
        api.tenantMaintenance()
    }

    suspend fun maintenanceDetail(id: String): Result<TenantMaintenanceDetailDto> = safe {
        api.tenantMaintenanceDetail(id)
    }

    suspend fun createMaintenance(request: TenantMaintenanceCreateRequest): Result<TenantMaintenanceDetailDto> = safe {
        api.tenantCreateMaintenance(request)
    }

    suspend fun assistantThread(): Result<TenantAssistantThreadDto> = safe { api.tenantAssistantThread() }

    suspend fun assistantSend(request: TenantAssistantSendRequest): Result<TenantAssistantSendResponseDto> = safe {
        api.tenantAssistantSend(request)
    }

    suspend fun notifications(): Result<List<TenantNotificationDto>> = safe { api.tenantNotifications() }

    suspend fun profile(): Result<TenantProfileDto> = safe { api.tenantProfile() }

    private suspend fun <T> safe(block: suspend () -> T): Result<T> =
        withContext(Dispatchers.IO) {
            try {
                Result.success(block())
            } catch (io: IOException) {
                Result.failure(io)
            } catch (http: HttpException) {
                Result.failure(http)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    companion object {
        @Volatile
        private var INSTANCE: TenantMobileRepository? = null

        fun get(context: Context): TenantMobileRepository {
            return INSTANCE ?: synchronized(this) {
                val tokenStore = TokenStore(context)
                val baseUrl = BaseUrlProvider.get(context)
                val api = ApiService.create(baseUrl, tokenStore)
                TenantMobileRepository(api).also { INSTANCE = it }
            }
        }
    }
}

