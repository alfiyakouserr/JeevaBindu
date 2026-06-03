package com.jeevabindu.app.navigation

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object Dashboard : Screen("dashboard")
    data object DonorRegistration : Screen("donor_registration")
    data object EmergencyRequest : Screen("emergency_request")
    data object DonorsList : Screen("donors_list")
    data object NearbyDonorsMap : Screen("nearby_donors_map")
    data object DonorDetail : Screen("donor_detail/{phone}") {
        fun createRoute(phone: String) = "donor_detail/$phone"
    }
    data object AlertSent : Screen("alert_sent/{count}") {
        fun createRoute(count: Int) = "alert_sent/$count"
    }
    data object Health : Screen("health")
    data object Settings : Screen("settings")
    data object Admin : Screen("admin")
}
