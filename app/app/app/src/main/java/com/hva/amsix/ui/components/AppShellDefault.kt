package com.hva.amsix.ui.components

import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Scaffold
import androidx.compose.material.ScaffoldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import com.hva.amsix.ui.screens.UIViewModel
import com.hva.amsix.util.Constants.HOME_ITEM
import com.hva.amsix.util.Constants.MY_PROFILE_ITEM
import com.hva.amsix.util.Screen


@OptIn(ExperimentalComposeUiApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AppShellDefault(
    title: String,
    UIViewModel: UIViewModel,
    scaffoldState: ScaffoldState,
    content: @Composable() () -> Unit
) {

    Scaffold(
        scaffoldState = scaffoldState,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        title,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {

                    if (title != "My Profile") {
                        IconButton(onClick = {
                            Log.d("Title:", title)

                            if (title == "Users") {
                                UIViewModel.goBack(true)
                            }else if (title == "Photo" ){
                                UIViewModel.goBack(true)
                                UIViewModel.goBack(true)

                            } else {
                                UIViewModel.navigate(Screen.MainScreen.route)
                            }
                        }) {
                            Icon(
                                imageVector = Icons.Filled.ArrowBack,
                                contentDescription = "Go Back"
                            )
                        }
                    }
                },
                actions = {
                    if (title == "My Profile") {
                        IconButton(onClick = {
                            UIViewModel.enableDarkmode()
                        }) {
                            Icon(
                                imageVector = Icons.Filled.DarkMode,
                                contentDescription = "Darkmode"
                            )
                        }
                    }
                }
            )
        },

        bottomBar = {
            NavigationBar(modifier = Modifier.fillMaxWidth()) {
                NavigationBarItem(
                    label = { Text("Home") },
                    selected = UIViewModel.bottomNavIndex.collectAsState().value == HOME_ITEM,
                    onClick = {
                        UIViewModel.clickBottomNavItem(HOME_ITEM)
                        UIViewModel.navigate(Screen.MainScreen.route)
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Filled.Home,
                            contentDescription = "Home"
                        )
                    }
                )
                NavigationBarItem(
                    label = { Text("My Profile") },
                    selected = UIViewModel.bottomNavIndex.collectAsState().value == MY_PROFILE_ITEM,
                    onClick = {
                        UIViewModel.clickBottomNavItem(MY_PROFILE_ITEM)
                        UIViewModel.navigate(Screen.ProfileScreen.route)
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = "My Profile"
                        )
                    }
                )
            }
        }
    ) { innerPadding -> Box(modifier = Modifier.padding(innerPadding)) { content() } }
}