package com.hva.amsix.ui.screens.app

import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color.Companion.White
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
import com.hva.amsix.ui.screens.auth.UserProfileViewModel
import com.hva.amsix.util.Screen
import com.hva.amsix.util.UriToFile

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterialApi::class)
@Composable
fun EditProfileScreen(
    UIViewModel: UIViewModel,
    userViewModel: UserViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    userProfileViewModel: UserProfileViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
) {

    val userResource: Resource<UserResponse>? by userViewModel.userResource.observeAsState()

    val scrollState: ScrollState = rememberScrollState(0)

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

            var zip by rememberSaveable { mutableStateOf(userResource?.data?.zip ?: "-") }
            var city by rememberSaveable { mutableStateOf(userResource?.data?.city ?: "-") }
            var state by rememberSaveable { mutableStateOf(userResource?.data?.state ?: "-") }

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


                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight()
                ) {
                    Row(modifier = Modifier.padding(top = 40.dp, start = 10.dp, end = 10.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        ) {
                            OutlinedTextField(
                                value = firstname,
                                modifier = Modifier
                                    .fillMaxWidth(),
                                onValueChange = { firstname = it },
                                label = {
                                    androidx.compose.material3.Text(
                                        "First Name",
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                },
                                singleLine = true,
                                colors = TextFieldDefaults.outlinedTextFieldColors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.secondary,
                                    textColor = MaterialTheme.colorScheme.onBackground
                                )
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        ) {
                            OutlinedTextField(
                                value = lastname,
                                modifier = Modifier
                                    .fillMaxWidth(),
                                onValueChange = { lastname = it },
                                label = { androidx.compose.material3.Text("Last Name",
                                    color = MaterialTheme.colorScheme.onBackground) },
                                singleLine = true,
                                colors = TextFieldDefaults.outlinedTextFieldColors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.secondary,
                                    textColor = MaterialTheme.colorScheme.onBackground
                                )
                            )
                        }
                    }

                    Row(modifier = Modifier.padding(top = 20.dp, start = 10.dp, end = 10.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        ) {
                            OutlinedTextField(
                                value = zip,
                                modifier = Modifier
                                    .fillMaxWidth(),
                                onValueChange = { zip = it },
                                label = { androidx.compose.material3.Text("ZIP",
                                    color = MaterialTheme.colorScheme.onBackground) },
                                singleLine = true,
                                colors = TextFieldDefaults.outlinedTextFieldColors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.secondary,
                                    textColor = MaterialTheme.colorScheme.onBackground
                                )
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        ) {
                            OutlinedTextField(
                                value = city,
                                modifier = Modifier
                                    .fillMaxWidth(),
                                onValueChange = { city = it },
                                label = { androidx.compose.material3.Text("City",
                                    color = MaterialTheme.colorScheme.onBackground) },
                                singleLine = true,
                                colors = TextFieldDefaults.outlinedTextFieldColors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.secondary,
                                    textColor = MaterialTheme.colorScheme.onBackground
                                )
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        ) {
                            OutlinedTextField(
                                value = state,
                                modifier = Modifier
                                    .fillMaxWidth(),
                                onValueChange = { state = it },
                                label = { androidx.compose.material3.Text("State",
                                    color = MaterialTheme.colorScheme.onBackground) },
                                singleLine = true,
                                colors = TextFieldDefaults.outlinedTextFieldColors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.secondary,
                                    textColor = MaterialTheme.colorScheme.onBackground
                                )
                            )
                        }
                    }

                    Divider(modifier = Modifier.height(15.dp), color = MaterialTheme.colorScheme.background)

                    androidx.compose.material3.Button(
                        onClick = {
                            userProfileViewModel.editUser(
                                firstname,
                                lastname,
                                zip,
                                city,
                                state
                            )
                            UIViewModel.showSnackbar("Profile Updated!")
                            UIViewModel.navigate(Screen.ProfileScreen.route)
                        },
                        shape = RoundedCornerShape(50.dp),
                        modifier = Modifier.padding(start = 20.dp, end = 20.dp).align(Alignment.CenterHorizontally)
                    ) {
                        androidx.compose.material3.Text(text = "Save Changes", fontSize = 16.sp)
                    }
                }
            }
        }
    }
}