package com.jeevabindu.app.utils

object BloodCompatibility {
    private val canReceiveFrom = mapOf(
        "A+" to listOf("A+", "A-", "O+", "O-"),
        "A-" to listOf("A-", "O-"),
        "B+" to listOf("B+", "B-", "O+", "O-"),
        "B-" to listOf("B-", "O-"),
        "AB+" to listOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"),
        "AB-" to listOf("A-", "B-", "AB-", "O-"),
        "O+" to listOf("O+", "O-"),
        "O-" to listOf("O-")
    )

    fun compatibleDonors(recipient: String): List<String> =
        canReceiveFrom[recipient.uppercase().replace(" ", "")] ?: emptyList()

    fun isCompatible(recipient: String, donor: String): Boolean =
        compatibleDonors(recipient).contains(donor.uppercase())
}
