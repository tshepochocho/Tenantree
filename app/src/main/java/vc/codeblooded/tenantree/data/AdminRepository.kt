package vc.codeblooded.tenantree.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import vc.codeblooded.tenantree.data.remote.AdminSummaryDto
import vc.codeblooded.tenantree.data.remote.ApiService
import vc.codeblooded.tenantree.util.BaseUrlProvider
import vc.codeblooded.tenantree.util.TokenStore
import java.io.IOException

sealed class AdminResult<out T> {
    data class Success<T>(val data: T) : AdminResult<T>()
    data class Error(val error: AdminError) : AdminResult<Nothing>()
}

sealed class AdminError(open val message: String?) {
    data class Network(override val message: String?) : AdminError(message)
    data class Unauthorized(override val message: String?) : AdminError(message)
    data class Server(override val message: String?) : AdminError(message)
    data class Unknown(override val message: String?) : AdminError(message)
}

class AdminRepository private constructor(
    private val api: ApiService
) {
    suspend fun summary(): AdminResult<AdminSummaryDto> = ioGuard {
        val res = api.adminSummary()
        AdminResult.Success(res)
    }

    private suspend fun <T> ioGuard(block: suspend () -> AdminResult<T>): AdminResult<T> =
        withContext(Dispatchers.IO) {
            try {
                block()
            } catch (e: IOException) {
                AdminResult.Error(AdminError.Network(e.message ?: "Network error"))
            } catch (e: HttpException) {
                when (e.code()) {
                    401 -> AdminResult.Error(AdminError.Unauthorized("Unauthorized"))
                    in 500..599 -> AdminResult.Error(AdminError.Server("Server error"))
                    else -> AdminResult.Error(AdminError.Unknown("HTTP ${e.code()}"))
                }
            } catch (e: Exception) {
                AdminResult.Error(AdminError.Unknown(e.message ?: "Unexpected error"))
            }
        }

    companion object {
        @Volatile private var INSTANCE: AdminRepository? = null
        fun get(context: Context): AdminRepository {
            return INSTANCE ?: synchronized(this) {
                val tokenStore = TokenStore(context)
                val baseUrl = BaseUrlProvider.get(context)
                val api = ApiService.create(baseUrl, tokenStore)
                AdminRepository(api).also { INSTANCE = it }
            }
        }
    }
}
