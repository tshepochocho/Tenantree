package vc.codeblooded.tenantree.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import vc.codeblooded.tenantree.data.remote.*
import vc.codeblooded.tenantree.util.BaseUrlProvider
import vc.codeblooded.tenantree.util.TokenStore
import java.io.IOException

class AdminUsersRepository private constructor(private val api: ApiService) {

    suspend fun list(query: String?, role: String?, active: Boolean?, page: Int, pageSize: Int)
            : AuthResult<PagedUsersResponse> = guard {
        AuthResult.Success(api.adminUsers(query, role, active, page, pageSize))
    }

    suspend fun assignRole(ids: List<String>, role: String)
            : AuthResult<SimpleOkResponse> = guard {
        AuthResult.Success(api.adminAssignRole(AssignRoleRequest(ids, role)))
    }

    suspend fun deactivate(ids: List<String>)
            : AuthResult<SimpleOkResponse> = guard {
        AuthResult.Success(api.adminDeactivate(BulkUsersRequest(ids)))
    }

    suspend fun reactivate(ids: List<String>)
            : AuthResult<SimpleOkResponse> = guard {
        AuthResult.Success(api.adminReactivate(BulkUsersRequest(ids)))
    }

    suspend fun resetPassword(id: String)
            : AuthResult<ResetPasswordResponse> = guard {
        AuthResult.Success(api.adminResetPassword(id))
    }

    private suspend fun <T> guard(block: suspend () -> AuthResult<T>) =
        withContext(Dispatchers.IO) {
            try {
                block()
            } catch (e: IOException) {
                AuthResult.Error(AuthError.Network(e.message ?: "Network error"))
            } catch (e: HttpException) {
                val code = e.code()
                val msg = e.response()?.errorBody()?.string()
                when (code) {
                    400 -> AuthResult.Error(AuthError.Validation(msg))
                    401 -> AuthResult.Error(AuthError.Unauthorized(msg))
                    in 500..599 -> AuthResult.Error(AuthError.Server(msg))
                    else -> AuthResult.Error(AuthError.Unknown("HTTP $code"))
                }
            } catch (e: Exception) {
                AuthResult.Error(AuthError.Unknown(e.message))
            }
        }

    companion object {
        @Volatile private var INSTANCE: AdminUsersRepository? = null
        fun get(context: Context): AdminUsersRepository {
            return INSTANCE ?: synchronized(this) {
                val api = ApiService.create(BaseUrlProvider.get(context), TokenStore(context))
                AdminUsersRepository(api).also { INSTANCE = it }
            }
        }
    }
}
