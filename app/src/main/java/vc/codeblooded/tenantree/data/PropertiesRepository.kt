package vc.codeblooded.tenantree.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import vc.codeblooded.tenantree.data.remote.ApiService
import vc.codeblooded.tenantree.data.remote.PropertyDto
import vc.codeblooded.tenantree.data.remote.CreatePropertyRequest
import vc.codeblooded.tenantree.data.remote.UpdatePropertyRequest
import vc.codeblooded.tenantree.util.BaseUrlProvider
import vc.codeblooded.tenantree.util.TokenStore
import java.io.IOException

class PropertiesRepository private constructor(
    private val api: ApiService
) {
    suspend fun list(): AuthResult<List<PropertyDto>> = guard { api.properties() }
    suspend fun get(id: String): AuthResult<PropertyDto> = guard { api.property(id) }
    suspend fun create(req: CreatePropertyRequest): AuthResult<PropertyDto> = guard { api.createProperty(req) }
    suspend fun update(id: String, req: UpdatePropertyRequest): AuthResult<PropertyDto> = guard { api.updateProperty(id, req) }
    suspend fun delete(id: String): AuthResult<Unit> = guard {
        api.deleteProperty(id)
    }

    private suspend fun <T> guard(block: suspend () -> T): AuthResult<T> =
        withContext(Dispatchers.IO) {
            try {
                AuthResult.Success(block())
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

    companion object {
        @Volatile private var INSTANCE: PropertiesRepository? = null
        fun get(context: Context): PropertiesRepository =
            INSTANCE ?: synchronized(this) {
                val base = BaseUrlProvider.get(context)
                val api = ApiService.create(base, TokenStore(context))
                PropertiesRepository(api).also { INSTANCE = it }
            }
    }
}
