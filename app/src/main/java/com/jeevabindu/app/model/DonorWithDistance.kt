package com.jeevabindu.app.model

import com.jeevabindu.app.data.local.UserEntity

data class DonorWithDistance(
    val donor: UserEntity,
    val distanceKm: Double
)
