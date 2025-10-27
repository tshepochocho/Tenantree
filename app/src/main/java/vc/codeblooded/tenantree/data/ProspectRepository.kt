package vc.codeblooded.tenantree.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import vc.codeblooded.tenantree.data.remote.ApiService
import vc.codeblooded.tenantree.data.remote.ProspectApplicationRequestDto
import vc.codeblooded.tenantree.data.remote.ProspectApplicationResponseDto
import vc.codeblooded.tenantree.data.remote.ProspectApplicationStatusDto
import vc.codeblooded.tenantree.data.remote.ProspectListingPageDto
import vc.codeblooded.tenantree.data.remote.ProspectPropertyDetailDto
import vc.codeblooded.tenantree.util.BaseUrlProvider
import vc.codeblooded.tenantree.util.TokenStore
import java.io.IOException

class ProspectRepository private constructor(
    private val api: ApiService
) {

    suspend fun listings(
        city: String? = null,
        minBeds: Int? = null,
        page: Int = 1,
        pageSize: Int = 12
    ): Result<ProspectListingPageDto> = safe {
        api.prospectListings(city, minBeds, page, pageSize)
    }

    suspend fun listingDetail(propertyId: String): Result<ProspectPropertyDetailDto> = safe {
        api.prospectListingDetail(propertyId)
    }

    suspend fun applications(): Result<List<ProspectApplicationStatusDto>> = safe {
        api.prospectApplications()
    }

    suspend fun submitApplication(body: ProspectApplicationRequestDto): Result<ProspectApplicationResponseDto> = safe {
        api.submitProspectApplication(body)
    }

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
        private var INSTANCE: ProspectRepository? = null

        fun get(context: Context): ProspectRepository {
            return INSTANCE ?: synchronized(this) {
                val tokenStore = TokenStore(context)
                val baseUrl = BaseUrlProvider.get(context)
                val api = ApiService.create(baseUrl, tokenStore)
                ProspectRepository(api).also { INSTANCE = it }
            }
        }
    }
}

