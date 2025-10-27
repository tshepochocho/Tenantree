package vc.codeblooded.tenantree.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import vc.codeblooded.tenantree.data.remote.*
import vc.codeblooded.tenantree.util.BaseUrlProvider
import vc.codeblooded.tenantree.util.TokenStore
import java.io.IOException

sealed class AuthResult<out T> {
    data class Success<T>(val data: T) : AuthResult<T>()
    data class Error(val error: AuthError) : AuthResult<Nothing>()
}

sealed class AuthError(open val message: String?) {
    data class Network(override val message: String?) : AuthError(message)
    data class Unauthorized(override val message: String?) : AuthError(message)
    data class Validation(override val message: String?) : AuthError(message)
    data class Server(override val message: String?) : AuthError(message)
    data class Unknown(override val message: String?) : AuthError(message)
}

class AuthRepository private constructor(
    private val api: ApiService,
    private val tokenStore: TokenStore
) {

    suspend fun login(email: String, password: String): AuthResult<LoginResponse> =
        ioGuard {
            val res = api.login(LoginRequest(email, password))
            persistToken(res)
            AuthResult.Success(res)
        }

    suspend fun register(
        email: String,
        password: String,
        first: String,
        last: String
    ): AuthResult<RegisterResponse> =
        ioGuard {
            val res = api.register(RegisterRequest(email, password, first, last))
            persistToken(res)
            AuthResult.Success(res)
        }

    suspend fun loginWithGoogle(idToken: String): AuthResult<LoginResponse> =
        ioGuard {
            val res = api.loginWithGoogle(GoogleLoginRequest(idToken))
            persistToken(res)
            AuthResult.Success(res)
        }

    suspend fun me(): AuthResult<MeResponse> =
        ioGuard {
            val res = api.me()
            AuthResult.Success(res)
        }

    fun currentToken(): String? = tokenStore.getToken()

    fun logout() = tokenStore.clear()

    private fun persistToken(res: LoginResponse) {
        val rolesCsv = res.roles.joinToString(",")
        tokenStore.save(
            token = res.accessToken,
            expiresAtUtc = res.expiresAtUtc,
            rolesCsv = rolesCsv
        )
    }

    private suspend fun <T> ioGuard(block: suspend () -> AuthResult<T>): AuthResult<T> =
        withContext(Dispatchers.IO) {
            try {
                block()
            } catch (e: IOException) {
                AuthResult.Error(AuthError.Network(e.message ?: "Network error"))
            } catch (e: HttpException) {
                val code = e.code()
                val msg = e.response()?.errorBody()?.string()
                when (code) {
                    400 -> AuthResult.Error(AuthError.Validation(msg ?: "Bad request"))
                    401 -> AuthResult.Error(AuthError.Unauthorized(msg ?: "Unauthorized"))
                    in 500..599 -> AuthResult.Error(AuthError.Server(msg ?: "Server error"))
                    else -> AuthResult.Error(AuthError.Unknown(msg ?: "HTTP $code"))
                }
            } catch (e: Exception) {
                AuthResult.Error(AuthError.Unknown(e.message ?: "Unexpected error"))
            }
        }

    companion object {
        @Volatile private var INSTANCE: AuthRepository? = null

        fun get(context: Context): AuthRepository {
            return INSTANCE ?: synchronized(this) {
                val tokenStore = TokenStore(context)
                val baseUrl = BaseUrlProvider.get(context)
                val api = ApiService.create(baseUrl, tokenStore)
                AuthRepository(api, tokenStore).also { INSTANCE = it }
            }
        }
    }
}
