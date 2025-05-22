package com.hva.amsix.ui.screens.app

import android.util.Log
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.hva.amsix.R
import com.hva.amsix.data.api.util.Resource
import com.hva.amsix.data.model.response.authentication.UserResponse

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterialApi::class)
@Composable
fun VisitProfileScreen(
    email: String,
    userViewModel: UserViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
) {

    val userResource: Resource<UserResponse>? by userViewModel.userByEmailResource.observeAsState()

    val scrollState: ScrollState = rememberScrollState(0)

    LaunchedEffect(key1 = true) {
        userViewModel.getUserByEmail(email)
    }

    when (userResource) {
        is Resource.Success -> {
            var firstname by rememberSaveable {
                mutableStateOf(
                    userResource?.data?.firstName ?: "-"
                )
            }
            var lastname by rememberSaveable {
                mutableStateOf(
                    userResource?.data?.lastName ?: "-"
                )
            }
            var email by rememberSaveable {
                mutableStateOf(
                    userResource?.data?.email ?: "-"
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(state = scrollState)
                    .background(MaterialTheme.colorScheme.background)
            ) {
                Box(modifier = Modifier.height(200.dp)) {
                    Image(
                        painter = rememberAsyncImagePainter(
                            userResource?.data?.profilePicture
                                ?: R.drawable.profile_default
                        ),
                        modifier = Modifier
                            .height(160.dp)
                            .width(160.dp)
                            .align(Alignment.Center)
                            .clip(CircleShape)
                            .background(Color.White),
                        contentDescription = "Profile Picture",
                        contentScale = ContentScale.Crop
                    )

                }
                Box(
                    modifier = Modifier
                        .height(52.dp)
                        .fillMaxWidth()
                ) {
                    androidx.compose.material3.Text(
                        text = "$firstname $lastname",
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier
                            .align(Alignment.TopCenter),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                    androidx.compose.material3.Text(
                        text = email,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                    )

                }

            }
        }
        is Resource.Error -> {
            Log.e("Error", "HUGE")
        }
    }
}