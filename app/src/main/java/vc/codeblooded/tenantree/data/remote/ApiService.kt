package vc.codeblooded.tenantree.data.remote

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.ResponseBody
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.*
import vc.codeblooded.tenantree.util.TokenStore

// ---------- AUTH ----------
data class LoginRequest(val email: String, val password: String)
data class LoginResponse(
    val accessToken: String,
    val expiresAtUtc: String,
    val roles: List<String>,
    val fullName: String?
)
data class RegisterRequest(val email: String, val password: String, val firstName: String, val lastName: String)
typealias RegisterResponse = LoginResponse
data class MeResponse(val email: String, val firstName: String?, val lastName: String?, val roles: List<String>)
data class GoogleLoginRequest(val idToken: String)

// ---------- ADMIN: DASHBOARD ----------
data class AdminSummaryDto(
    val totalUsers: Int,
    val totalProperties: Int,
    val totalUnits: Int,
    val occupancyPct: Double,
    val openMaintenance: Int,
    val arrearsTotal: Double,
    val recent: List<RecentItemDto>,
    val revenue6m: List<RevenuePointDto>
)
data class RecentItemDto(val id: String, val type: String, val title: String, val atUtc: String)
data class RevenuePointDto(val monthLabel: String, val revenue: Double)

// ---------- ADMIN: USERS ----------
data class PagedUsersResponse(val items: List<AdminUserDto>, val total: Int)
data class AdminUserDto(
    val id: String, val email: String, val fullName: String?, val isActive: Boolean,
    val roles: List<String>, val createdAtUtc: String, val lastLoginAtUtc: String?
)
data class BulkUsersRequest(val userIds: List<String>)
data class AssignRoleRequest(val userIds: List<String>, val role: String)
data class SimpleOkResponse(val ok: Boolean, val message: String?)
data class ResetPasswordResponse(val ok: Boolean, val tempPassword: String?)

// ---------- ADMIN: COMMS ----------
data class BroadcastRequest(
    val audience: String,   // all | tenants | managers | caretakers
    val priority: String,   // low | medium | high
    val title: String,
    val content: String,
    val scheduledAtUtc: String? = null
)

data class CommunicationDetailDto(
    val id: String,
    val audience: String,
    val priority: String,
    val title: String,
    val content: String,
    val status: String,
    val createdAtUtc: String,
    val scheduledAtUtc: String?,
    val sentAtUtc: String?,
    val cancelledAtUtc: String?,
    val recipients: Int,
    val opens: Int,
    val clicks: Int
)

data class CommandResultDto(val ok: Boolean, val message: String?)

data class HistoryItemDto(
    val id: String, val audience: String, val priority: String, val title: String,
    val status: String, val scheduledAtUtc: String?, val sentAtUtc: String?,
    val recipients: Int, val opens: Int, val clicks: Int
)
data class HistoryResponse(val items: List<HistoryItemDto>, val total: Int)

// ---------- CORE: Properties ----------
data class PropertyDto(
    val id: String,
    val name: String,
    val city: String?,
    val area: String?,
    val addressLine: String?,
    val status: String,
    val updatedAtUtc: String
)

data class CreatePropertyRequest(
    val name: String,
    val city: String?,
    val area: String?,
    val addressLine: String?,
    val status: String = "Active"
)

data class UpdatePropertyRequest(
    val name: String,
    val city: String?,
    val area: String?,
    val addressLine: String?,
    val status: String = "Active"
)

// ---------- ADMIN: REPORTS ----------
data class ReportFiltersDto(val from: String?, val to: String?, val propertyIds: List<String>?)
data class FinancialPointDto(val monthLabel: String, val revenue: Double, val arrears: Double)
data class OccupancyPointDto(val monthLabel: String, val occupancyPct: Double)
data class ReportsSummaryDto(
    val totalRevenue: Double,
    val avgOccupancyPct: Double,
    val arrearsTotal: Double,
    val revenuePoints: List<FinancialPointDto>,
    val occupancyPoints: List<OccupancyPointDto>
)

// ---------- ADMIN: QUEUE (NEW) ----------
data class PagedEscalationsResponse(val items: List<EscalationItemDto>, val total: Int)
data class EscalationItemDto(
    val id: String,
    val subject: String,
    val status: String,
    val priority: String,
    val customerName: String?,
    val customerEmail: String?,
    val createdAtUtc: String,
    val lastMessageAtUtc: String?,
    val assignedToName: String?,
    val lastMessagePreview: String?,
    val messageCount: Int
)
data class EscalationDetailDto(
    val id: String,
    val subject: String,
    val status: String,
    val priority: String,
    val customerName: String?,
    val customerEmail: String?,
    val customerPhone: String?,
    val propertyId: String?,
    val unitId: String?,
    val assignedToName: String?,
    val createdAtUtc: String,
    val updatedAtUtc: String,
    val messages: List<EscalationMessageDto>
)
data class EscalationMessageDto(
    val id: String,
    val senderType: String,
    val senderName: String?,
    val content: String,
    val createdAtUtc: String
)
data class AssignRequestDto(val assigneeId: String?, val assigneeName: String?)
data class ReplyRequestDto(val message: String)

// ---------- PROSPECT ----------
data class ProspectListingPageDto(
    val page: Int,
    val pageSize: Int,
    val total: Int,
    val items: List<ProspectListingSummaryDto>
)

data class ProspectListingSummaryDto(
    val propertyId: String,
    val unitId: String,
    val propertyName: String,
    val address: String,
    val city: String,
    val bedrooms: Int,
    val bathrooms: Int,
    val monthlyRent: Double?,
    val heroImageUrl: String?,
    val thumbnailImageUrl: String?,
    val propertyType: String,
    val tags: List<String> = emptyList(),
    val latitude: Double?,
    val longitude: Double?
)

data class ProspectPropertyDetailDto(
    val propertyId: String,
    val name: String,
    val address: String,
    val city: String,
    val status: String,
    val propertyType: String,
    val description: String,
    val amenities: List<String>,
    val heroImageUrl: String?,
    val galleryImageUrls: List<String>,
    val tags: List<String>,
    val latitude: Double?,
    val longitude: Double?,
    val startingRent: Double?,
    val units: List<ProspectUnitDto>
)

data class ProspectUnitDto(
    val unitId: String,
    val code: String,
    val bedrooms: Int,
    val bathrooms: Int,
    val sqFt: Int?,
    val monthlyRent: Double?,
    val status: String
)

data class ProspectApplicationStatusDto(
    val escalationId: String,
    val propertyId: String?,
    val unitId: String?,
    val subject: String,
    val status: String,
    val createdAtUtc: String,
    val lastMessageAtUtc: String?,
    val propertyName: String?,
    val unitCode: String?
)

data class ProspectDocumentUploadDto(
    val fileName: String?,
    val base64: String?
)

data class ProspectApplicationRequestDto(
    val propertyId: String,
    val unitId: String?,
    val fullName: String,
    val email: String,
    val phone: String?,
    val message: String?,
    val documents: List<ProspectDocumentUploadDto> = emptyList()
)

data class ProspectUploadedDocumentDto(
    val fileName: String,
    val url: String
)

data class ProspectApplicationResponseDto(
    val escalationId: String,
    val status: String,
    val documents: List<ProspectUploadedDocumentDto>
)

// ---------- TENANT ----------
data class TenantDashboardDto(
    val nextRentAmount: Double,
    val nextRentDueDate: String,
    val hasPendingPayment: Boolean,
    val openMaintenanceRequests: Int,
    val leaseStatus: String,
    val leaseExpirationDate: String,
    val currentProperty: TenantPropertySummary?,
    val recentActivity: List<TenantActivityDto>
)

data class TenantPropertySummary(
    val propertyId: String,
    val name: String,
    val address: String,
    val city: String,
    val status: String,
    val monthlyRent: Double
)

data class TenantActivityDto(
    val type: String,
    val title: String,
    val description: String,
    val date: String
)

data class TenantLeaseSummaryDto(
    val leaseId: String,
    val unitId: String,
    val propertyId: String,
    val propertyName: String,
    val unitCode: String,
    val startDate: String,
    val endDate: String,
    val monthlyRent: Double,
    val status: String
)

data class TenantLeaseDetailDto(
    val leaseId: String,
    val propertyName: String,
    val unitCode: String,
    val startDate: String,
    val endDate: String,
    val monthlyRent: Double,
    val invoices: List<TenantInvoiceDto>
)

data class TenantInvoiceDto(
    val invoiceId: String,
    val reference: String,
    val dueDate: String,
    val amount: Double,
    val status: String
)

data class TenantPaymentOverviewDto(
    val invoiceId: String?,
    val amountDue: Double?,
    val dueDate: String?,
    val status: String,
    val isOverdue: Boolean,
    val outstandingBalance: Double,
    val lastPaymentAmount: Double?,
    val lastPaymentDate: String?
)

data class TenantPaymentHistoryItemDto(
    val invoiceId: String,
    val reference: String,
    val periodStart: String,
    val periodEnd: String,
    val dueDate: String,
    val amount: Double,
    val status: String,
    val payments: List<TenantPaymentDto>
)

data class TenantPaymentDto(
    val paymentId: String,
    val amount: Double,
    val method: String,
    val status: String,
    val createdAtUtc: String,
    val paidAtUtc: String?
)

data class TenantPayFastInitRequest(
    val amount: Double,
    val dueDate: String?,
    val invoiceId: String?,
    val itemDescription: String?
)

data class TenantPayFastFormDto(
    val merchantId: String,
    val merchantKey: String,
    val returnUrl: String,
    val cancelUrl: String,
    val notifyUrl: String,
    val nameFirst: String,
    val nameLast: String,
    val emailAddress: String,
    val paymentId: String,
    val amount: Double,
    val itemName: String,
    val itemDescription: String,
    val signature: String
)

data class TenantMaintenanceSummaryDto(
    val requestId: String,
    val title: String,
    val category: String,
    val status: String,
    val priority: String,
    val createdAtUtc: String,
    val updatedAtUtc: String,
    val imageUrls: List<String>
)

data class TenantMaintenanceDetailDto(
    val requestId: String,
    val title: String,
    val description: String,
    val category: String,
    val priority: String,
    val status: String,
    val location: String?,
    val createdAtUtc: String,
    val updatedAtUtc: String,
    val imageUrls: List<String>
)

data class TenantMaintenanceCreateRequest(
    val title: String?,
    val category: String,
    val description: String,
    val priority: String,
    val location: String?,
    val photos: List<String>
)

data class TenantAssistantThreadDto(
    val threadId: String,
    val messages: List<TenantAssistantMessageDto>,
    val quickActions: List<TenantAssistantQuickActionDto>
)

data class TenantAssistantMessageDto(
    val messageId: String,
    val sender: String,
    val senderName: String,
    val content: String,
    val createdAtUtc: String
)

data class TenantAssistantQuickActionDto(
    val actionId: String,
    val label: String
)

data class TenantAssistantSendRequest(
    val message: String?,
    val actionId: String?
)

data class TenantAssistantSendResponseDto(
    val threadId: String,
    val messages: List<TenantAssistantMessageDto>,
    val quickActions: List<TenantAssistantQuickActionDto>
)

data class TenantNotificationDto(
    val notificationId: String,
    val title: String,
    val content: String,
    val priority: String,
    val status: String,
    val createdAtUtc: String
)

data class TenantProfileDto(
    val fullName: String,
    val email: String,
    val phone: String?,
    val role: String,
    val notificationsEnabled: Boolean,
    val currentProperty: TenantProfilePropertyDto?,
    val quickLinks: List<TenantProfileQuickLinkDto>
)

data class TenantProfilePropertyDto(
    val propertyId: String,
    val propertyName: String,
    val unitCode: String,
    val address: String,
    val leaseEndDate: String
)

data class TenantProfileQuickLinkDto(
    val title: String,
    val route: String,
    val icon: String
)

interface ApiService {
    // Auth
    @POST("/api/auth/login") suspend fun login(@Body request: LoginRequest): LoginResponse
    @POST("/api/auth/register") suspend fun register(@Body request: RegisterRequest): RegisterResponse
    @GET("/api/auth/me") suspend fun me(): MeResponse
    @POST("/api/auth/google") suspend fun loginWithGoogle(@Body body: GoogleLoginRequest): LoginResponse

    // Admin dashboard
    @GET("/api/admin/stats") suspend fun adminSummary(): AdminSummaryDto

    // Admin users
    @GET("/api/admin/users")
    suspend fun adminUsers(
        @Query("query") query: String? = null,
        @Query("role") role: String? = null,
        @Query("active") active: Boolean? = null,
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 50
    ): PagedUsersResponse
    @POST("/api/admin/users/bulk/assign-role") suspend fun adminAssignRole(@Body body: AssignRoleRequest): SimpleOkResponse
    @POST("/api/admin/users/bulk/deactivate") suspend fun adminDeactivate(@Body body: BulkUsersRequest): SimpleOkResponse
    @POST("/api/admin/users/bulk/reactivate") suspend fun adminReactivate(@Body body: BulkUsersRequest): SimpleOkResponse
    @POST("/api/admin/users/{id}/reset-password") suspend fun adminResetPassword(@Path("id") id: String): ResetPasswordResponse

    // Admin comms
    @POST("/api/admin/communications")
    suspend fun sendBroadcast(@Body body: BroadcastRequest): CommunicationDetailDto
    @GET("/api/admin/communications")
    suspend fun commHistory(
        @Query("from") from: String? = null,
        @Query("to") to: String? = null,
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 20
    ): HistoryResponse
    @GET("/api/admin/communications/{id}")
    suspend fun getCommunication(@Path("id") id: String): CommunicationDetailDto
    @DELETE("/api/admin/communications/{id}")
    suspend fun cancelBroadcast(@Path("id") id: String): CommandResultDto
    @POST("/api/admin/communications/{id}/resend")
    suspend fun resendBroadcast(@Path("id") id: String): CommunicationDetailDto

    // Properties
    @GET("/api/core/properties") suspend fun properties(): List<PropertyDto>
    @GET("/api/core/properties/{id}") suspend fun property(@Path("id") id: String): PropertyDto
    @POST("/api/core/properties") suspend fun createProperty(@Body body: CreatePropertyRequest): PropertyDto
    @PUT("/api/core/properties/{id}") suspend fun updateProperty(@Path("id") id: String, @Body body: UpdatePropertyRequest): PropertyDto
    @DELETE("/api/core/properties/{id}") suspend fun deleteProperty(@Path("id") id: String)

    // Reports
    @GET("/api/admin/reports/summary")
    suspend fun reportsSummary(@Query("from") from: String? = null, @Query("to") to: String? = null, @Query("propertyIds") propertyIds: List<String>? = null): ReportsSummaryDto
    @POST("/api/admin/reports/export-pdf") @Streaming suspend fun exportReportPdf(@Body filters: ReportFiltersDto): ResponseBody

    // Queue (NEW)
    @GET("/api/admin/queue")
    suspend fun queueList(
        @Query("status") status: String? = "Open",
        @Query("priority") priority: String? = "All",
        @Query("query") query: String? = null,
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 20
    ): PagedEscalationsResponse

    @GET("/api/admin/queue/{id}") suspend fun queueDetail(@Path("id") id: String): EscalationDetailDto
    @POST("/api/admin/queue/{id}/assign") suspend fun queueAssign(@Path("id") id: String, @Body body: AssignRequestDto): SimpleOkResponse
    @POST("/api/admin/queue/{id}/reply") suspend fun queueReply(@Path("id") id: String, @Body body: ReplyRequestDto): SimpleOkResponse
    @POST("/api/admin/queue/{id}/resolve") suspend fun queueResolve(@Path("id") id: String): SimpleOkResponse

    // Prospect
    @GET("/api/prospect/listings")
    suspend fun prospectListings(
        @Query("city") city: String? = null,
        @Query("minBeds") minBeds: Int? = null,
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 12
    ): ProspectListingPageDto

    @GET("/api/prospect/listings/{propertyId}")
    suspend fun prospectListingDetail(@Path("propertyId") propertyId: String): ProspectPropertyDetailDto

    @GET("/api/prospect/applications")
    suspend fun prospectApplications(): List<ProspectApplicationStatusDto>

    @POST("/api/prospect/applications")
    suspend fun submitProspectApplication(@Body body: ProspectApplicationRequestDto): ProspectApplicationResponseDto

    // Tenant mobile
    @GET("/api/tenant/dashboard")
    suspend fun tenantDashboard(): TenantDashboardDto

    @GET("/api/tenant/leases")
    suspend fun tenantLeases(): List<TenantLeaseSummaryDto>

    @GET("/api/tenant/leases/{leaseId}")
    suspend fun tenantLeaseDetail(@Path("leaseId") leaseId: String): TenantLeaseDetailDto

    @GET("/api/tenant/payments/overview")
    suspend fun tenantPaymentOverview(): TenantPaymentOverviewDto

    @GET("/api/tenant/payments/history")
    suspend fun tenantPaymentHistory(): List<TenantPaymentHistoryItemDto>

    @POST("/api/tenant/payments/payfast")
    suspend fun tenantInitiatePayFast(@Body body: TenantPayFastInitRequest): TenantPayFastFormDto

    @GET("/api/tenant/maintenance")
    suspend fun tenantMaintenance(): List<TenantMaintenanceSummaryDto>

    @GET("/api/tenant/maintenance/{requestId}")
    suspend fun tenantMaintenanceDetail(@Path("requestId") requestId: String): TenantMaintenanceDetailDto

    @POST("/api/tenant/maintenance")
    suspend fun tenantCreateMaintenance(@Body body: TenantMaintenanceCreateRequest): TenantMaintenanceDetailDto

    @GET("/api/tenant/assistant/thread")
    suspend fun tenantAssistantThread(): TenantAssistantThreadDto

    @POST("/api/tenant/assistant/messages")
    suspend fun tenantAssistantSend(@Body body: TenantAssistantSendRequest): TenantAssistantSendResponseDto

    @GET("/api/tenant/notifications")
    suspend fun tenantNotifications(): List<TenantNotificationDto>

    @GET("/api/tenant/profile")
    suspend fun tenantProfile(): TenantProfileDto

    companion object {
        fun create(baseUrl: String, tokenStore: TokenStore, debugLogs: Boolean = true): ApiService {
            val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
            val authInterceptor = Interceptor { chain ->
                val token = tokenStore.getToken()
                val req = if (!token.isNullOrBlank()) chain.request().newBuilder().addHeader("Authorization", "Bearer $token").build() else chain.request()
                chain.proceed(req)
            }
            val logging = HttpLoggingInterceptor().apply { level = if (debugLogs) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE }
            val client = OkHttpClient.Builder().addInterceptor(authInterceptor).addInterceptor(logging).build()
            val retrofit = Retrofit.Builder().baseUrl(if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/").addConverterFactory(MoshiConverterFactory.create(moshi)).client(client).build()
            return retrofit.create(ApiService::class.java)
        }
    }
}



