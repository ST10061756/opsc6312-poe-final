package com.example.exploreo.data

import android.content.Context
import android.util.Log
import com.example.exploreo.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

private const val INSIGHTS_TIMEOUT_SECONDS = 15L

data class LocalInsightDto(
    val id: String? = null,
    val title: String? = null,
    val city: String? = null,
    val province: String? = null,
    val summary: String? = null,
    val startDate: String? = null,
    val endDate: String? = null,
    val price: String? = null,
    val bookingUrl: String? = null,
    val tags: List<String>? = null,
    val imageUrl: String? = null,
)

data class LocalInsightsResponse(
    val insights: List<LocalInsightDto>? = emptyList()
)

interface ExploreoInsightsApi {
    @GET("insights")
    suspend fun getInsights(
        @Query("country") country: String = "za",
        @Query("limit") limit: Int = 10
    ): LocalInsightsResponse
}

data class LocalInsight(
    val id: String,
    val title: String,
    val city: String?,
    val province: String?,
    val summary: String?,
    val startDate: String?,
    val endDate: String?,
    val price: String?,
    val bookingUrl: String?,
    val tags: List<String>,
    val imageUrl: String?
)

class InsightsRepository(context: Context) {
    private val resources = context.resources
    private val baseUrl = resources.getString(R.string.exploreo_api_base_url)
    private val api: ExploreoInsightsApi? = buildApiIfConfigured(baseUrl)

    suspend fun fetchInsights(country: String = "za", limit: Int = 10): Result<List<LocalInsight>> {
        return withContext(Dispatchers.IO) {
            val service = api ?: return@withContext Result.success(fallbackInsights)
            try {
                val response = service.getInsights(country = country, limit = limit)
                val mapped = response.insights.orEmpty()
                    .mapNotNull { dto ->
                        val title = dto.title ?: return@mapNotNull null
                        val id = dto.id ?: title.lowercase().replace("\\s+".toRegex(), "-")
                        LocalInsight(
                            id = id,
                            title = title,
                            city = dto.city,
                            province = dto.province,
                            summary = dto.summary,
                            startDate = dto.startDate,
                            endDate = dto.endDate,
                            price = dto.price,
                            bookingUrl = dto.bookingUrl,
                            tags = dto.tags.orEmpty(),
                            imageUrl = dto.imageUrl
                        )
                    }
                if (mapped.isNotEmpty()) {
                    Result.success(mapped)
                } else {
                    Result.success(fallbackInsights)
                }
            } catch (error: Exception) {
                Log.w("InsightsRepository", "Falling back to bundled insights", error)
                Result.success(fallbackInsights)
            }
        }
    }

    private fun buildApiIfConfigured(url: String): ExploreoInsightsApi? {
        if (url.isBlank() || url.contains("YOUR_PROJECT_ID", ignoreCase = true)) return null
        val safeUrl = if (url.endsWith("/")) url else "$url/"
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        val client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .callTimeout(INSIGHTS_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .connectTimeout(INSIGHTS_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(INSIGHTS_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(safeUrl)
            .addConverterFactory(GsonConverterFactory.create())
            .client(client)
            .build()
            .create(ExploreoInsightsApi::class.java)
    }

    companion object {
        private val fallbackInsights = listOf(
            LocalInsight(
                id = "cape-town-food-safari",
                title = "Cape Town Night Food Safari",
                city = "Cape Town",
                province = "Western Cape",
                summary = "Join a chef-led tasting through Woodstock with street food, craft beer, and live music.",
                startDate = "Every Thu & Sat",
                endDate = null,
                price = "From R650",
                bookingUrl = "https://www.getyourguide.com/-t12345/",
                tags = listOf("Foodie", "Nightlife", "Small groups"),
                imageUrl = "https://images.unsplash.com/photo-1527169402691-feff5539e52c?auto=format&fit=crop&w=800&q=80"
            ),
            LocalInsight(
                id = "drakensberg-sunrise",
                title = "Drakensberg Amphitheatre Sunrise Hike",
                city = "Royal Natal",
                province = "KwaZulu-Natal",
                summary = "Guided 6km hike culminating in a sunrise coffee ceremony overlooking the Amphitheatre.",
                startDate = "Daily departures",
                endDate = null,
                price = "R480 pp",
                bookingUrl = "https://www.viator.com/tours/drakensberg-sunrise",
                tags = listOf("Adventure", "Wellness"),
                imageUrl = "https://images.unsplash.com/photo-1500530855697-b586d89ba3ee?auto=format&fit=crop&w=800&q=80"
            ),
            LocalInsight(
                id = "joburg-art-hop",
                title = "Johannesburg Inner-City Art Hop",
                city = "Johannesburg",
                province = "Gauteng",
                summary = "Discover mural art, micro-roasteries, and rooftop sundowners with a local curator.",
                startDate = "Selected weekends",
                endDate = null,
                price = "R350 pp",
                bookingUrl = "https://jozifestivaloflights.co.za/",
                tags = listOf("Culture", "Urban"),
                imageUrl = "https://images.unsplash.com/photo-1500534314209-a25ddb2bd429?auto=format&fit=crop&w=800&q=80"
            )
        )
    }
}


