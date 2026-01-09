package com.example.shwechaung.data

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Parcelize
@Serializable
data class LatexRecord(
    val id: Int = 0,
    val supplierName: String,
    val date: String,
    val totalLatexWeight: Double,
    val drcPercentage: Double,
    val totalDryLatexWeight: Double,
    val todayPrice: Double,
    val totalPay: Double
) : Parcelable