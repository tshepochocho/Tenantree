package vc.codeblooded.tenantree.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import vc.codeblooded.tenantree.data.remote.*
import vc.codeblooded.tenantree.util.BaseUrlProvider
import vc.codeblooded.tenantree.util.TokenStore
import java.io.IOException

class AdminCommunicationsRepository private constructor(private val api: ApiService) {

    suspend fun send(
        audience: String,
        priority: String,
        title: String,
        content: String,
        scheduledAtUtc: String?
    ): AuthResult<CommunicationDetailDto> = guard {
        AuthResult.Success(api.sendBroadcast(BroadcastRequest(audience, priority, title, content, scheduledAtUtc)))
    }

    suspend fun history(page: Int = 1, pageSize: Int = 20): AuthResult<HistoryResponse> = guard {
        AuthResult.Success(api.commHistory(page = page, pageSize = pageSize))
    }

    suspend fun cancel(id: String): AuthResult<CommandResultDto> = guard {
        AuthResult.Success(api.cancelBroadcast(id))
    }

    suspend fun resend(id: String): AuthResult<CommunicationDetailDto> = guard {
        AuthResult.Success(api.resendBroadcast(id))
    }

    private suspend fun <T> guard(block: suspend () -> AuthResult<T>) =
        withContext(Dispatchers.IO) {
            try { block() }
            catch (e: IOException)    { AuthResult.Error(AuthError.Network(e.message)) }
            catch (e: HttpException)  {
                val msg = e.response()?.errorBody()?.string()
                when (e.code()) {
                    400 -> AuthResult.Error(AuthError.Validation(msg))
                    401 -> AuthResult.Error(AuthError.Unauthorized(msg))
                    in 500..599 -> AuthResult.Error(AuthError.Server(msg))
                    else -> AuthResult.Error(AuthError.Unknown("HTTP ${e.code()}"))
                }
            }
            catch (e: Exception)      { AuthResult.Error(AuthError.Unknown(e.message)) }
        }

    companion object {
        @Volatile private var INSTANCE: AdminCommunicationsRepository? = null
        fun get(context: Context): AdminCommunicationsRepository {
            return INSTANCE ?: synchronized(this) {
                val api = ApiService.create(BaseUrlProvider.get(context), TokenStore(context))
                AdminCommunicationsRepository(api).also { INSTANCE = it }
            }
        }
    }
}


