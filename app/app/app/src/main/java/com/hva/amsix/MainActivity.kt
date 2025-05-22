package com.hva.amsix

import android.Manifest
import android.annotation.SuppressLint
import android.app.KeyguardManager
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.preference.PreferenceManager
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.RequiresApi
import androidx.compose.material.Scaffold
import androidx.compose.material.ScaffoldState
import androidx.compose.material.rememberScaffoldState
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.hva.amsix.data.api.util.Resource
import com.hva.amsix.ui.components.AppShellDefault
import com.hva.amsix.ui.screens.UIViewModel
import com.hva.amsix.ui.screens.app.*
import com.hva.amsix.ui.screens.app.datapods.*
import com.hva.amsix.ui.screens.auth.AuthViewModel
import com.hva.amsix.ui.screens.auth.PinLockScreen
import com.hva.amsix.ui.screens.auth.SigninScreen
import com.hva.amsix.ui.screens.auth.SignupScreen
import com.hva.amsix.ui.theme.AMSIXTheme
import com.hva.amsix.util.Screen
import com.hva.amsix.util.SessionManager
import kotlinx.coroutines.launch
import java.io.File
import java.util.concurrent.Executors

class MainActivity : ComponentActivity() {

    private var cancellationSignal: CancellationSignal? = null


    @RequiresApi(Build.VERSION_CODES.Q)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val enableDarkMode = remember { mutableStateOf(false) }
            AMSIXTheme(enableDarkMode) {
                AMSIXApp(enableDarkMode, { launchBiometric() })
            }
        }
    }


    private val authenticationCallback: BiometricPrompt.AuthenticationCallback =
        @RequiresApi(Build.VERSION_CODES.P)
        object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult?) {
                super.onAuthenticationSucceeded(result)
                Toast.makeText(this@MainActivity, "Authentication Succeeded", Toast.LENGTH_SHORT)
                    .show()
                val token = PreferenceManager.getDefaultSharedPreferences(this@MainActivity)
                    .getString("jwt_token", null)
                if (token != null) {
                    SessionManager(this@MainActivity).saveAuthToken(token)
                    Log.d("Token", token.toString())
                }

                val viewModel = ViewModelProvider(this@MainActivity)[UIViewModel::class.java]
                viewModel.navigate(Screen.MainScreen.route)
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence?) {
                super.onAuthenticationError(errorCode, errString)
                Toast.makeText(
                    this@MainActivity,
                    "Authentication Error: $errString",
                    Toast.LENGTH_SHORT
                ).show()
            }

            override fun onAuthenticationHelp(helpCode: Int, helpString: CharSequence?) {
                super.onAuthenticationHelp(helpCode, helpString)
            }
        }

    fun checkBiometricSupport(): Boolean {
        val keyGuardManager = getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager

        if (!keyGuardManager.isDeviceSecure) {
            return true
        }
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.USE_BIOMETRIC
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return false
        }

        return packageManager.hasSystemFeature(PackageManager.FEATURE_FINGERPRINT)
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun launchBiometric() {
        if (checkBiometricSupport()) {
            val biometricPrompt = BiometricPrompt.Builder(this)
                .apply {
                    setTitle("AMSIX")
                    setSubtitle("Log in to your datapods")
                    setConfirmationRequired(false)
                    setNegativeButton("Cancel", mainExecutor, { _, _ ->
                        Toast.makeText(
                            this@MainActivity,
                            "Authentication Cancelled",
                            Toast.LENGTH_SHORT
                        ).show()
                    })
                }.build()

            biometricPrompt.authenticate(
                getCancellationSignal(),
                mainExecutor,
                authenticationCallback
            )
        }
    }

    private fun getCancellationSignal(): CancellationSignal {
        cancellationSignal = CancellationSignal()
        cancellationSignal?.setOnCancelListener {
            Toast.makeText(this, "Authentication Cancelled Signal", Toast.LENGTH_SHORT).show()
        }

        return cancellationSignal as CancellationSignal
    }
}


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AMSIXApp(
    enableDarkMode: MutableState<Boolean>,
    launchBiometrics: () -> Unit,
    UIViewModel: UIViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    authViewModel: AuthViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    datapodViewModel: DatapodViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    val navController = rememberNavController()
    val scaffoldState: ScaffoldState = rememberScaffoldState()
    val scope = rememberCoroutineScope()
    val prefs = PreferenceManager.getDefaultSharedPreferences(LocalContext.current)

    NavHost(navController, UIViewModel, scaffoldState, authViewModel, datapodViewModel)

    LaunchedEffect(key1 = true) {
        UIViewModel.sharedFlow.collect { event ->
            when (event) {
                is UIViewModel.UIEvents.ShowSnackbar -> {
                    scope.launch {
                        scaffoldState.snackbarHostState.showSnackbar(
                            event.message,
                        )
                    }
                }
                is UIViewModel.UIEvents.Navigate -> {
                    navController.navigate(event.route)
                }
                is UIViewModel.UIEvents.GoBack -> {
                    navController.popBackStack()
                }
                is UIViewModel.UIEvents.LaunchBiometrics -> {
                    launchBiometrics()
                }
                is UIViewModel.UIEvents.EnableDarkMode -> {
                    val editor = prefs.edit()
                    editor.putBoolean("dark_mode_enabled", !enableDarkMode.value)
                    editor.apply()

                    enableDarkMode.value = !enableDarkMode.value
                }
            }
        }
    }
}


@SuppressLint("UnrememberedMutableState")
@RequiresApi(Build.VERSION_CODES.O)
@Composable
private fun NavHost(
    navController: NavHostController,
    UIViewModel: UIViewModel,
    scaffoldState: ScaffoldState,
    authViewModel: AuthViewModel,
    datapodViewModel: DatapodViewModel
) {
    //TODO: Er moet een call gedaan worden, VOORDAT de applicatie is gestart; dus HOE want Main functie kan niet suspend / async zijn
    //OF opslaan in Shared Preferences (MAAR niet zeker of JWT valid is)
    //OF wachten tot de call complete is voor laden (MAAR Error = altijd doorsturen naar login)
    LaunchedEffect(key1 = true) {
        authViewModel.checkUserLogin()
    }

    val userResult by authViewModel.userResource.observeAsState()

    //Set MainScreen as default
    var startDestination: String = Screen.MainScreen.route

    when (userResult) {
        is Resource.Success -> { // if login is successful we redirect the user to MAIN screen.
            startDestination = Screen.MainScreen.route
        }
        is Resource.Error -> { // if login is unsuccessful we redirect the user to LOGIN screen.
            startDestination = Screen.MainScreen.route
        }
    }

    Log.e("StartDestination = ", startDestination)

    androidx.navigation.compose.NavHost(
        navController,
        startDestination = startDestination,
    ) {

        // Sign in screen
        composable(Screen.SigninScreen.route) {
            Scaffold(
                scaffoldState = scaffoldState,
                content = {
                    SigninScreen(UIViewModel)
                }
            )
        }

        // Sign up screen
        composable(Screen.SignupScreen.route) {
            Scaffold(
                scaffoldState = scaffoldState,
                content = {
                    SignupScreen(UIViewModel)
                }
            )
        }

        // Sign up screen
        composable(Screen.PinLockScreen.route) {
            Scaffold(
                scaffoldState = scaffoldState,
                content = {
                    PinLockScreen(UIViewModel)
                }
            )
        }

        // Main screen
        composable(Screen.MainScreen.route) {
            MainScreen(UIViewModel, scaffoldState, datapodViewModel = datapodViewModel)
        }

        //Settings screen
        composable(Screen.SettingScreen.route) {
            AppShellDefault("Settings", UIViewModel, scaffoldState) {
                SettingScreen(UIViewModel)
            }
        }

        //Profile screen
        composable(Screen.ProfileScreen.route) {
            AppShellDefault("My Profile", UIViewModel, scaffoldState) {
                ProfileScreen(UIViewModel)
            }
        }

        //Edit Profile screen
        composable(Screen.EditProfileScreen.route) {
            AppShellDefault("Edit Profile", UIViewModel, scaffoldState) {
                EditProfileScreen(UIViewModel)
            }
        }

        //Visit Profile screen
        composable(Screen.VisitProfileScreen.route + "/{email}") { navBackStackEntry ->
            /* Extracting the email from the route */
            val email = navBackStackEntry.arguments?.getString("email")
            /* We check if is null */
            email?.let {
                AppShellDefault("Profile", UIViewModel, scaffoldState) {
                    VisitProfileScreen(email)
                }
            }
        }

        // Create Datapod screen
        composable(Screen.CreateDatapodScreen.route) {
            AppShellDefault("Create Datapod", UIViewModel, scaffoldState) {
                CreateDatapodScreen(UIViewModel, datapodViewModel)
            }
        }

        // Read Datapod screen
        composable(Screen.ReadDatapodScreen.route + "/{datapodId}") { navBackStackEntry ->
            /* Extracting the id from the route */
            val datapodId = navBackStackEntry.arguments?.getString("datapodId")
            /* We check if is null */
            datapodId?.let {
                ReadDatapodScreen(datapodId = datapodId.toInt(), scaffoldState, UIViewModel, datapodViewModel)
            }
        }

        // Members Datapod screen
        composable(Screen.MembersDatapodScreen.route + "/{datapodId}") { navBackStackEntry ->
            /* Extracting the id from the route */
            val datapodId = navBackStackEntry.arguments?.getString("datapodId")
            /* We check if is null */
            datapodId?.let {
                AppShellDefault("Users", UIViewModel, scaffoldState) {
                    MembersDatapodScreen(datapodId = datapodId.toInt(), UIViewModel = UIViewModel, datapodViewModel = datapodViewModel)
                }
            }
        }


        // Camera screen
        composable(Screen.CameraScreen.route + "/{datapodId}") { navBackStackEntry ->
            val datapodId = navBackStackEntry.arguments?.getString("datapodId")

            AppShellDefault("Camera", UIViewModel, scaffoldState) {

                if (datapodId != null) {
                    CameraScreen(
                        datapodId = datapodId.toInt(),
                        executor = Executors.newSingleThreadExecutor(),
                        uiViewModel = UIViewModel
                    )
                }
            }
        }

        // Camera screen
        composable(Screen.PhotoScreen.route + "/{datapodId}/{lastPathSegment}") { navBackStackEntry ->
            val lastPathSegment = navBackStackEntry.arguments?.getString("lastPathSegment")
            val datapodId = navBackStackEntry.arguments?.getString("datapodId")
            lastPathSegment?.let {
                AppShellDefault("Photo", UIViewModel, scaffoldState) {
                    if (datapodId != null) {
                        PhotoScreen(datapodId = datapodId.toInt(), lastPathSegment = lastPathSegment.toString(), uiViewModel = UIViewModel, datapodViewModel = datapodViewModel)
                    }
                }
            }
        }
        // the rest...
    }


}
