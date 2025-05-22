package com.hva.amsix.ui.screens.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hva.amsix.data.api.util.Resource
import com.hva.amsix.data.model.response.authentication.UserResponse
import com.hva.amsix.ui.screens.UIViewModel
import com.hva.amsix.ui.screens.auth.AuthViewModel
import com.hva.amsix.util.Screen

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterialApi::class)
@Composable
fun SettingScreen(
    UIViewModel: UIViewModel,
    userViewModel: UserViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    authViewModel: AuthViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
) {

    val userResource: Resource<UserResponse>? by userViewModel.userResource.observeAsState()

    LaunchedEffect(key1 = true, block = {
        userViewModel.getUser()
    })

    Column(
        modifier = Modifier.padding(15.dp, 15.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when (userResource) {
            is Resource.Success -> {
                Button(
                    onClick = {
                        authViewModel.logout()
                        UIViewModel.navigate(Screen.SigninScreen.route)
                    },
                    shape = RoundedCornerShape(50.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text(text = "Logout")
                }
            }
            is Resource.Loading -> {
                Column(
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxSize()
                ) {
                    CircularProgressIndicator(
                        color = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
            else -> {
                Button(
                    onClick = {
                        authViewModel.logout()
                        UIViewModel.navigate(Screen.SigninScreen.route)
                    },
                    shape = RoundedCornerShape(50.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text(text = "Logout")
                }
            }
        }
    }
}

