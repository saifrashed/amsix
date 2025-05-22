package com.hva.amsix.ui.screens.auth


import android.preference.PreferenceManager
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Checkbox
import androidx.compose.material.IconButton
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.TextFieldDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hva.amsix.R
import com.hva.amsix.data.api.util.Resource
import com.hva.amsix.data.model.response.authentication.LoginResponse
import com.hva.amsix.ui.screens.UIViewModel
import com.hva.amsix.util.Screen


@Composable
fun SigninScreen(
    UIViewModel: UIViewModel,
    authViewModel: AuthViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    var emailText by rememberSaveable { mutableStateOf("") }
    var passwordText by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    val loginResult by authViewModel.loginResource.observeAsState()

    val prefs = PreferenceManager.getDefaultSharedPreferences(LocalContext.current)
    var useBioAuth = prefs.getBoolean("use_bio_auth", false)

    remember {
        if (useBioAuth) {
            UIViewModel.launchBiometrics("Sign in")
        }
    }

    val changeBioAuthPreference = fun(bool: Boolean) {
        val editor = prefs.edit()
        editor.putBoolean("use_bio_auth", bool)
        editor.apply()
        useBioAuth = bool
    }

    when (loginResult) {
        is Resource.Success -> { // if login is successful we redirect the user to MAIN screen.
            prefs.edit().putString(
                "jwt_token",
                (loginResult as Resource.Success<LoginResponse>).data?.accessToken ?: ""
            ).apply()

            LaunchedEffect(key1 = true) {
                UIViewModel.navigate(Screen.MainScreen.route)
                UIViewModel.showSnackbar("Login Successful")
            }
        }

        is Resource.Error -> { // if login is unsuccessful we redirect the user to LOGIN screen.
            LaunchedEffect(key1 = true) {
                UIViewModel.showSnackbar("Login unsuccessful")
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        ClickableText(
            text = AnnotatedString("Sign up here"),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(20.dp),
            onClick = { UIViewModel.navigate(Screen.SignupScreen.route) },
            style = TextStyle(
                fontSize = 14.sp,
                textDecoration = TextDecoration.Underline,
            )
        )
    }

    Column(
        modifier = Modifier.padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = R.drawable.logo),
            contentDescription = "",
            modifier = Modifier
                .width(100.dp)
        )

        Spacer(modifier = Modifier.height(30.dp))
        Text(text = "Sign in", fontWeight = FontWeight.Bold, fontSize = 40.sp)
        OutlinedTextField(
            value = emailText,
            onValueChange = {
                if (!it.contains("\n"))
                    emailText = it
            },
            keyboardOptions = KeyboardOptions(
                autoCorrect = true,
                keyboardType = KeyboardType.Email),
            label = { Text("Email") },
            colors = TextFieldDefaults.outlinedTextFieldColors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.secondary
            ),
            modifier = Modifier.width(275.dp),
            maxLines = 1,
            singleLine = true
        )

        Spacer(modifier = Modifier.height(20.dp))
        OutlinedTextField(
            value = passwordText,
            onValueChange = { passwordText = it },
            label = { Text("Password") },
            singleLine = true,
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            trailingIcon = {
                val image = if (passwordVisible) Icons.Filled.Lock else Icons.Filled.Lock
                val description = if (passwordVisible) "Hide password" else "Show password"

                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(imageVector = image, description)
                }
            },
            colors = TextFieldDefaults.outlinedTextFieldColors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.secondary
            )
        )

        val (checkedState, onStateChange) = remember { mutableStateOf(useBioAuth) }

        Row(
            Modifier
                .height(56.dp)
                .toggleable(
                    value = checkedState,
                    onValueChange = {
                        onStateChange(!checkedState)
                        changeBioAuthPreference(!checkedState)
                    },
                    role = Role.Checkbox
                )
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = checkedState,
                onCheckedChange = null
            )
            Text(
                text = "Next time use fingerprint",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(start = 16.dp)
            )
        }

        Box(
            modifier = Modifier.padding(20.dp, 0.dp),
        ) {
            Button(
                onClick = {
                    authViewModel.login(emailText.trim(), passwordText)
                },
                shape = RoundedCornerShape(50.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(text = "Login")
            }
        }
    }
}