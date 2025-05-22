package com.hva.amsix.ui.screens.app

import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.IconButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.hva.amsix.R
import com.hva.amsix.data.api.util.Resource
import com.hva.amsix.data.model.response.authentication.UserResponse
import com.hva.amsix.ui.screens.UIViewModel
import com.hva.amsix.ui.screens.auth.AuthViewModel
import com.hva.amsix.ui.screens.auth.UserProfileViewModel
import com.hva.amsix.util.Screen
import com.hva.amsix.util.UriToFile

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterialApi::class)
@Composable
fun ProfileScreen(
    UIViewModel: UIViewModel,
    userViewModel: UserViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    authViewModel: AuthViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    userProfileViewModel: UserProfileViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
) {

    val userResource: Resource<UserResponse>? by userViewModel.userResource.observeAsState()

    val context = LocalContext.current
    val pickPictureLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { imageUri ->
        if (imageUri != null) {
            val file = UriToFile(context).getImageBody(imageUri)
            userViewModel.uploadProfilePicture(file)
            UIViewModel.showSnackbar("Successfully changed profile picture.")
        }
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
                            .background(Color(0xFFEAE1D9)),
                        contentDescription = "Profile Picture",
                        contentScale = ContentScale.Crop
                    )
                    IconButton(
                        onClick = {
                            pickPictureLauncher.launch("image/*")
                        },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.background)
                    ) {
                        androidx.compose.material3.Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }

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
                Row(
                    modifier = Modifier
                        .padding(top = 40.dp, start = 20.dp, end = 20.dp, bottom = 20.dp)
                ) {}
                Button(
                    onClick = {
                        UIViewModel.navigate(Screen.EditProfileScreen.route)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp, start = 20.dp, end = 20.dp, bottom = 16.dp)
                ) {
                    Text(text = "Edit Profile", fontSize = 16.sp)
                }
                Button(
                    onClick = {
                        authViewModel.logout()
                        UIViewModel.navigate(Screen.SigninScreen.route)
                    },
                    shape = RoundedCornerShape(50.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 20.dp)
                ) {
                    Text(text = "Logout", fontSize = 16.sp)
                }
            }
        }
    }
}