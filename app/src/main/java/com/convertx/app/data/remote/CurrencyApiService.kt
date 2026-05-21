package com.convertx.app.data.remote

import com.convertx.app.data.remote.dto.CurrencyRateResponse
import retrofit2.http.GET
import retrofit2.http.Path

interface CurrencyApiService {

    @GET("v6/latest/{base}")
    suspend fun getRates(
        @Path("base") baseCurrency: String = "USD"
    ): CurrencyRateResponse
}