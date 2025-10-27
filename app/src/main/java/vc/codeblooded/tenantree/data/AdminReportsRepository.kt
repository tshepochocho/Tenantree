package vc.codeblooded.tenantree.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.ResponseBody
import retrofit2.HttpException
import vc.codeblooded.tenantree.data.remote.ApiService
import vc.codeblooded.tenantree.data.remote.PropertyDto
import vc.codeblooded.tenantree.data.remote.ReportFiltersDto
import vc.codeblooded.tenantree.data.remote.ReportsSummaryDto
import vc.codeblooded.tenantree.util.BaseUrlProvider
import vc.codeblooded.tenantree.util.TokenStore
import java.io.IOException

class AdminReportsRepository private constructor(private val api: ApiService) {

    suspend fun properties(): AuthResult<List<PropertyDto>> = guard {
        AuthResult.Success(api.properties())
    }

    suspend fun summary(fromIso: String?, toIso: String?, propertyIds: List<String>?): AuthResult<ReportsSummaryDto> = guard {
        AuthResult.Success(api.reportsSummary(fromIso, toIso, propertyIds))
    }

    suspend fun exportPdf(fromIso: String?, toIso: String?, propertyIds: List<String>?): AuthResult<ByteArray> =
        withContext(Dispatchers.IO) {
            try {
                val body: ResponseBody = api.exportReportPdf(ReportFiltersDto(fromIso, toIso, propertyIds))
                AuthResult.Success(body.bytes())
            } catch (e: IOException) {
                AuthResult.Error(AuthError.Network(e.message))
            } catch (e: HttpException) {
                val msg = e.response()?.errorBody()?.string()
                when (e.code()) {
                    400 -> AuthResult.Error(AuthError.Validation(msg))
                    401 -> AuthResult.Error(AuthError.Unauthorized(msg))
                    in 500..599 -> AuthResult.Error(AuthError.Server(msg))
                    else -> AuthResult.Error(AuthError.Unknown("HTTP ${e.code()}"))
                }
            } catch (e: Exception) {
                AuthResult.Error(AuthError.Unknown(e.message))
            }
        }

    private suspend fun <T> guard(block: suspend () -> AuthResult<T>) = withContext(Dispatchers.IO) {
        try { block() }
        catch (e: IOException)   { AuthResult.Error(AuthError.Network(e.message)) }
        catch (e: HttpException) {
            val msg = e.response()?.errorBody()?.string()
            when (e.code()) {
                400 -> AuthResult.Error(AuthError.Validation(msg))
                401 -> AuthResult.Error(AuthError.Unauthorized(msg))
                in 500..599 -> AuthResult.Error(AuthError.Server(msg))
                else -> AuthResult.Error(AuthError.Unknown("HTTP ${e.code()}"))
            }
        }
        catch (e: Exception)     { AuthResult.Error(AuthError.Unknown(e.message)) }
    }

    companion object {
        @Volatile private var INSTANCE: AdminReportsRepository? = null
        fun get(context: Context): AdminReportsRepository {
            return INSTANCE ?: synchronized(this) {
                val api = ApiService.create(BaseUrlProvider.get(context), TokenStore(context))
                AdminReportsRepository(api).also { INSTANCE = it }
            }
        }
    }
}
