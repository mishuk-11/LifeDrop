// LifeDrop/app/src/main/java/com/life.drop/ui/navigation/Screen.kt

sealed class Screen(val route: String) {
    object Splash : Screen("splash_screen")
    object Login : Screen("login_screen")
    object Home : Screen("home_screen") // The main dashboard
    object DonorSetup : Screen("donor_setup_screen")

    // NEW ROUTES FOR BOTTOM NAVIGATION AND ACTIONS
    object Requests : Screen("requests_screen") // Where users seek blood
    object Settings : Screen("settings_screen")
    object DonorCard : Screen("donor_card_screen") // The user's detailed profile/card

    // NEW ROUTE: My Seeking History
    object MySeeking : Screen("my_seeking_screen")
    object EditProfile : Screen("edit_profile_screen") // FIX: The missing definition is added here
}
