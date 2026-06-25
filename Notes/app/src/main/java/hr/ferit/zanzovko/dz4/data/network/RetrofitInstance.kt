package hr.ferit.zanzovko.dz4.data.network

import hr.ferit.zanzovko.dz4.data.TokenProvider
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

object RetrofitInstance {

    private const val BASE_URL = "https://ada-taskie-backend.osc-fr1.scalingo.io/"

    fun create(tokenProvider: TokenProvider): TaskApiService {
        val json = Json {
            ignoreUnknownKeys = true // ako server doda polja, ne pukne
        }

        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        // Interceptor koji na svaki zahtjev lijepi token (ako postoji)
        val authInterceptor = okhttp3.Interceptor { chain ->
            val original = chain.request()
            val token = tokenProvider.token
            val request = if (token != null) {
                original.newBuilder()
                    .header("Authorization", "Bearer $token")
                    .build()
            } else {
                original
            }
            chain.proceed(request)
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(logging)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(TaskApiService::class.java)
    }
}
