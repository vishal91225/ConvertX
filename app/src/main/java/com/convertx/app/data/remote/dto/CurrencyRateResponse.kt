package com.convertx.app.data.remote.dto

import com.google.gson.annotations.SerializedName

data class CurrencyRateResponse(
    @SerializedName("result") val result: String,
    @SerializedName("base_code") val baseCode: String,
    @SerializedName("rates") val rates: Map<String, Double>,
    @SerializedName("time_last_update_unix") val timeLastUpdate: Long = 0L
)