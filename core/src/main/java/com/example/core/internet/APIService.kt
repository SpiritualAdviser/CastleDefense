package com.example.core.internet

import com.example.core.BuildConfig
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header

import retrofit2.http.PUT
import javax.inject.Inject

const val apiKey = BuildConfig.apiKey

interface APIService {

    @GET("7baa6397de9f")
    suspend fun getData(
    ): Response<PlayersDataServer>

    @PUT("7baa6397de9f")
    suspend fun postData(
        @Header("API-Key") auth: String = apiKey,
        @Body dataModal: PlayersDataServer
    )
}

class RetrofitClient @Inject constructor() {
    private var retrofit: Retrofit? = null
    private val baseUrl = "https://json.extendsclass.com/bin/"
    var apiService: APIService = getClient().create(APIService::class.java)

    private fun getClient(): Retrofit {
        if (retrofit == null) {
            retrofit = Retrofit.Builder()
                .baseUrl(baseUrl)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
        }
        return retrofit!!
    }
}



