package com.jeevabindu.app.utils

data class EligibilityInput(
    val age: Int,
    val weight: Int,
    val daysSinceLastDonation: Int,
    val hasFeverOrCold: Boolean,
    val hasBpIssues: Boolean,
    val onMedication: Boolean,
    val recentSurgery: Boolean,
    val pregnantOrBreastfeeding: Boolean,
    val adequateSleep: Boolean
)

data class EligibilityResult(
    val eligible: Boolean,
    val reasons: List<String>
)

object EligibilityChecker {
    fun evaluate(input: EligibilityInput): EligibilityResult {
        val reasons = mutableListOf<String>()
        if (input.age < 18 || input.age > 65) reasons.add("Age must be between 18 and 65 years.")
        if (input.weight < 45) reasons.add("Weight must be at least 45 kg.")
        if (input.daysSinceLastDonation < 90) {
            reasons.add("Wait ${90 - input.daysSinceLastDonation} more days since last donation.")
        }
        if (input.hasFeverOrCold) reasons.add("Do not donate with fever, cold, or infection.")
        if (input.hasBpIssues) reasons.add("Consult a doctor for blood pressure issues before donating.")
        if (input.onMedication) reasons.add("Some medications require a waiting period before donation.")
        if (input.recentSurgery) reasons.add("Wait at least 6 months after major surgery.")
        if (input.pregnantOrBreastfeeding) reasons.add("Pregnant or breastfeeding individuals cannot donate.")
        if (!input.adequateSleep) reasons.add("Get adequate rest (7+ hours sleep) before donating.")
        return EligibilityResult(reasons.isEmpty(), reasons)
    }
}
