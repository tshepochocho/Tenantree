package vc.codeblooded.tenantree.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import vc.codeblooded.tenantree.data.remote.*
import vc.codeblooded.tenantree.util.BaseUrlProvider
import vc.codeblooded.tenantree.util.TokenStore
import java.io.IOException

class AdminQueueRepository private constructor(private val api: ApiService) {

    suspend fun list(status: String?, priority: String?, query: String?, page: Int, pageSize: Int): AuthResult<PagedEscalationsResponse> = guard {
        AuthResult.Success(api.queueList(status, priority, query, page, pageSize))
    }

    suspend fun detail(id: String): AuthResult<EscalationDetailDto> = guard {
        AuthResult.Success(api.queueDetail(id))
    }

    suspend fun assign(id: String, name: String?): AuthResult<SimpleOkResponse> = guard {
        AuthResult.Success(api.queueAssign(id, AssignRequestDto(null, name)))
    }

    suspend fun reply(id: String, message: String): AuthResult<SimpleOkResponse> = guard {
        AuthResult.Success(api.queueReply(id, ReplyRequestDto(message)))
    }

    suspend fun resolve(id: String): AuthResult<SimpleOkResponse> = guard {
        AuthResult.Success(api.queueResolve(id))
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
        @Volatile private var INSTANCE: AdminQueueRepository? = null
        fun get(context: Context): AdminQueueRepository {
            return INSTANCE ?: synchronized(this) {
                val api = ApiService.create(BaseUrlProvider.get(context), TokenStore(context))
                AdminQueueRepository(api).also { INSTANCE = it }
            }
        }
    }
}
