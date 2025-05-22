package com.hva.amsix.ui.screens.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.*
import androidx.compose.material.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hva.amsix.data.api.util.Resource
import com.hva.amsix.ui.screens.UIViewModel
import com.hva.amsix.ui.screens.app.datapods.DatapodViewModel
import com.hva.amsix.util.Constants
import com.hva.amsix.util.Screen

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterialApi::class)
@Composable
fun MainScreen(
    UIViewModel: UIViewModel,
    scaffoldState: ScaffoldState,
    userViewModel: UserViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    datapodViewModel: DatapodViewModel
) {
    var tabIndex by remember { mutableStateOf(0) }
    val userResult by userViewModel.userResource.observeAsState()
    val datapodList by datapodViewModel.datapodsResource.observeAsState()
    val sharedDatapodList by datapodViewModel.sharedDatapodsResource.observeAsState()

    when (userResult) {
        is Resource.Success -> {
            LaunchedEffect(key1 = true) {
                datapodViewModel.getMyDatapods()
                datapodViewModel.getSharedDatapods()
            }
        }
        is Resource.Error -> { // if login is unsuccessfull we redirect the user to MAIN screen.
            LaunchedEffect(key1 = true) {
                UIViewModel.navigate(Screen.SigninScreen.route)
            }
        }
    }

    AppShellSearch(
        UIViewModel = UIViewModel,
        datapodViewModel = datapodViewModel,
        scaffoldState = scaffoldState
    ) {
        LazyColumn {
            item {
                TabRow(selectedTabIndex = tabIndex, indicator = {
                    TabRowDefaults.Indicator(
                        modifier = Modifier
                            .tabIndicatorOffset(it[tabIndex]),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        height = TabRowDefaults.IndicatorHeight * 1.5F
                    )
                }) {
                    Tab(
                        selected = tabIndex == 0,
                        onClick = { tabIndex = 0 },
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.surface)
                            .height(50.dp)
                    ) {
                        Text(text = "My Pods", color = MaterialTheme.colorScheme.onSurface)
                    }

                    Tab(
                        selected = tabIndex == 1,
                        onClick = { tabIndex = 1 },
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.surface)
                            .height(50.dp)
                    ) {
                        Text(
                            text = "Shared with me",
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            when (tabIndex) {
                0 -> items(datapodList?.data?.size ?: 0) { index ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End
                    ) {
                        Card(
                            modifier = Modifier.padding(10.dp, 10.dp, 10.dp, 0.dp),

                            onClick = {
                                datapodList?.data?.get(index)?.let {
                                    UIViewModel.navigate(Screen.ReadDatapodScreen.withArgs(it.id))
                                }
                            }
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant).padding(10.dp)
                            ) {
                                Row(modifier = Modifier.fillMaxWidth()) {

                                    Column(
                                        modifier = Modifier
                                            .weight(1f),
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        datapodList?.data?.get(index)?.let {
                                            Text(
                                                text = it.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }


                                datapodList?.data?.get(index)?.let {
                                    Text(
                                        text = it.description,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
                1 -> items(sharedDatapodList?.data?.size ?: 0) { index ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End
                    ) {
                        Card(
                            modifier = Modifier.padding(10.dp, 10.dp, 10.dp, 0.dp),
                            onClick = {
                                sharedDatapodList?.data?.get(index)?.let {
                                    UIViewModel.navigate(
                                        Screen.ReadDatapodScreen.withArgs(
                                            it.id
                                        )
                                    )
                                }
                            }
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant)
                                    .padding(10.dp)
                            ) {
                                Row(modifier = Modifier.fillMaxWidth()) {

                                    Column(
                                        modifier = Modifier
                                            .weight(1f),
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        sharedDatapodList?.data?.get(index)?.let {
                                            Text(
                                                text = it.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }


                                sharedDatapodList?.data?.get(index)?.let {
                                    Text(
                                        text = it.description,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


@OptIn(ExperimentalComposeUiApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AppShellSearch(
    UIViewModel: UIViewModel,
    datapodViewModel: DatapodViewModel,
    scaffoldState: ScaffoldState,
    content: @Composable() () -> Unit,
) {

    Scaffold(
        topBar = {
            val searchQueryState = rememberSaveable(stateSaver = TextFieldValue.Saver) {
                mutableStateOf(TextFieldValue(""))
            }
            val keyboardController = LocalSoftwareKeyboardController.current

            TextField(
                value = searchQueryState.value,
                onValueChange = { value ->
                    searchQueryState.value = value

                },
                modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface),
                textStyle = TextStyle(color = MaterialTheme.colorScheme.onSurface, fontSize = 18.sp),
                leadingIcon = {
                    androidx.compose.material.IconButton(onClick = {
                        if (searchQueryState.value.text != "") {
                            // search query
                            datapodViewModel.searchMyDatapods(searchQueryState.value.text)
                            datapodViewModel.searchSharedDatapods(searchQueryState.value.text)
                        } else {
                            // default
                            datapodViewModel.getMyDatapods()
                            datapodViewModel.getSharedDatapods()
                        }

                        searchQueryState.value = TextFieldValue("")

                        //based on @ExperimentalComposeUiApi - if this doesn't work in a newer version remove it
                        //no alternative in compose for hiding keyboard at time of writing
                        keyboardController?.hide()
                    }) {
                        androidx.compose.material.Icon(
                            Icons.Default.Search,
                            contentDescription = "",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .padding(16.dp)
                                .size(24.dp)
                        )
                    }
                },
                trailingIcon = {
                    if (searchQueryState.value != TextFieldValue("")) {
                        androidx.compose.material.IconButton(
                            onClick = {
                                searchQueryState.value =
                                    TextFieldValue("")
                            }
                        ) {
                            androidx.compose.material.Icon(
                                Icons.Default.Close,
                                tint = MaterialTheme.colorScheme.onSurface,
                                contentDescription = "",
                                modifier = Modifier
                                    .padding(16.dp)
                                    .size(24.dp)
                            )
                        }
                    }
                },
                placeholder = {
                    androidx.compose.material.Text(
                        text = "Search for pods...",
                        color = MaterialTheme.colorScheme.onSurface
                    )
                },
                singleLine = true,
                shape = RectangleShape,
                colors = TextFieldDefaults.textFieldColors(
                    textColor = Color.DarkGray,
                    cursorColor = Color.DarkGray,
                    leadingIconColor = Color.DarkGray,
                    trailingIconColor = Color.DarkGray,
                    backgroundColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    disabledIndicatorColor = Color.Transparent
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    UIViewModel.navigate(Screen.CreateDatapodScreen.route)
                },
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "icon",
                )
            }
        },
        scaffoldState = scaffoldState,
        bottomBar = {
            NavigationBar(modifier = Modifier.fillMaxWidth()) {
                NavigationBarItem(
                    label = { Text("Home") },
                    selected = UIViewModel.bottomNavIndex.collectAsState().value == Constants.HOME_ITEM,
                    onClick = {
                        UIViewModel.clickBottomNavItem(Constants.HOME_ITEM)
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
                    selected = UIViewModel.bottomNavIndex.collectAsState().value == Constants.MY_PROFILE_ITEM,
                    onClick = {
                        UIViewModel.clickBottomNavItem(Constants.MY_PROFILE_ITEM)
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
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .fillMaxHeight()
        ) { content() }
    }
}
