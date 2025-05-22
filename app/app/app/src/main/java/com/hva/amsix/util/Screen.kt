package com.hva.amsix.util

/**
 * Screen metadata for Main section.
 */
sealed class Screen(val route: String) {

    // auth screens
    object SigninScreen : Screen("signin")
    object SignupScreen : Screen("signup")
    object PinLockScreen : Screen("pinlock")

    // top level screens
    object MainScreen : Screen("main")
    object SettingScreen : Screen("settings")
    object ProfileScreen : Screen("profile")
    object EditProfileScreen : Screen("edit-profile")


    // datapod screens
    object CreateDatapodScreen : Screen("create-datapod")
    object ReadDatapodScreen : Screen("read-datapod")
    object MembersDatapodScreen : Screen("members-datapod")

    object CameraScreen : Screen("camera")
    object PhotoScreen : Screen("photo")

    object VisitProfileScreen : Screen("visit-profile")

    // append arguments to route
    fun withArgs(vararg args: String): String {
        return buildString {
            append(route)
            args.forEach { arg ->
                append("/$arg")
            }
        }
    }
}
