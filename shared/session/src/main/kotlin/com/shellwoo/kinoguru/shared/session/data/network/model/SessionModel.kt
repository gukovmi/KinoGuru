package com.shellwoo.kinoguru.shared.session.data.network.model

import com.google.gson.annotations.SerializedName

data class SessionModel(
    @SerializedName("session_id") val sessionId: String,
)
