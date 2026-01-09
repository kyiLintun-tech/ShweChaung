package com.example.shwechaung.data

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Parcelize
@Serializable
data class User(
    val id: Int = 1,
    val username: String = "Admin",
    val password: String = "123456",
    val role: String = "Admin"
) : Parcelable