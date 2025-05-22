package com.hva.amsix.ui.screens.app.datapods

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Browser
import android.webkit.WebView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.MagnifierStyle.Companion.Default
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.*
import androidx.compose.material.MaterialTheme
import androidx.compose.material.ScaffoldState
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import coil.compose.rememberAsyncImagePainter
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.hva.amsix.R
import com.hva.amsix.data.api.util.Resource
import com.hva.amsix.data.model.response.datapod.DatapodUserResponse
import com.hva.amsix.data.model.response.datapod.OneDatapodResponse
import com.hva.amsix.ui.screens.UIViewModel
import com.hva.amsix.util.Constants
import com.hva.amsix.util.Screen
import com.hva.amsix.util.UriToFile
import java.nio.file.Files
import java.nio.file.Path
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.*


@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterialApi::class)
@Composable
fun ReadDatapodScreen(
    datapodId: Int,
    scaffoldState: ScaffoldState,
    UIViewModel: UIViewModel,
    datapodViewModel: DatapodViewModel
) {

    val datapod by datapodViewModel.datapodResource.observeAsState()
    val items by datapodViewModel.itemsResource.observeAsState()
//    val datapodBackground by datapodViewModel.datapodBackgroundResource.observeAsState()

    val context = LocalContext.current
    val pickPictureLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { imageUri ->
        if (imageUri != null) {
            val file = UriToFile(context).getImageBody(imageUri)
            datapodViewModel.uploadBackgroundPhoto(datapodId, file)
            UIViewModel.showSnackbar("Successfully changed background photo.")
        }
    }

    LaunchedEffect(key1 = true) {
        datapodViewModel.getOneDatapod(datapodId)
        datapodViewModel.getUsers(datapodId)
        datapodViewModel.getItems(datapodId)
    }

    AppShellDatapodRead(
        title = datapod?.data?.datapod?.title ?: "Datapod",
        datapodId = datapodId,
        UIViewModel = UIViewModel,
        datapodViewModel = datapodViewModel,
        scaffoldState = scaffoldState
    ) {
        val canEdit = listOf("Owner", "Manager")

        when (datapod) {
            is Resource.Success -> {
                Column {
                    (datapod as Resource.Success<OneDatapodResponse>).data?.datapod?.let {
                        Image(

                            painter = rememberAsyncImagePainter(
                                datapod?.data?.datapod?.backgroundPhoto
                                    ?: R.drawable.header
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                                .clickable {
                                    datapod?.data?.roleName.let { it ->
                                        if (canEdit.contains(it))
                                            pickPictureLauncher.launch("image/*")
                                        else
                                            UIViewModel.showSnackbar("You don't have permission.")
                                    }
                                },
                            contentDescription = "Datapod Background",
                            contentScale = ContentScale.Crop,

                            )

                        Spacer(Modifier.height(8.dp))
                        Text(
                            it.description,
                            style = MaterialTheme.typography.body1,
                            modifier = Modifier.padding(start = 8.dp, end = 8.dp),
                            color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(Modifier.height(8.dp))

                        Text(
                            text = "Created: " +
                                    LocalDateTime.parse(
                                        it.createdAt,
                                        DateTimeFormatter.ISO_DATE_TIME
                                    )
                                        .format(
                                            DateTimeFormatter.ofPattern(
                                                "dd MMMM yyyy",
                                                Locale("en-EN")
                                            )
                                        )
                                        .toString(),
                            style = MaterialTheme.typography.body2,
                            color = Color.LightGray,
                            modifier = Modifier.padding(start = 8.dp, end = 8.dp)
                        )


                        when (datapod) {
                            is Resource.Success -> {
                                LazyColumn(modifier = Modifier.padding(0.dp, 16.dp)) {
                                    items(items?.data?.size ?: 0) { index ->

                                        Divider()
                                        ListItem(
                                            modifier = Modifier.clickable {
                                                items?.data?.get(index)
                                                    ?.let { it1 ->
                                                        linkToWebpage(
                                                            context,
                                                            it1.fileUrl
                                                        )
                                                    }
                                            },
                                            text = {
                                                items?.data?.get(index)
                                                    ?.let { it1 ->
                                                        Text(
                                                            text = it1.filename,
                                                            color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground
                                                        )
                                                    }
                                            },
                                            secondaryText = {
                                                items?.data?.get(index)
                                                    ?.let { it1 ->
                                                        Text(
                                                            text = it1.mimetype,
                                                            color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground
                                                        )
                                                    }
                                            },
                                            trailing = {
                                                IconButton(
                                                    onClick = {
                                                        items?.data?.get(index)
                                                            ?.let { it1 ->
                                                                datapodViewModel.deleteItem(
                                                                    it1.id,
                                                                    datapodId
                                                                )
                                                            }
                                                    },
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Delete,
                                                        contentDescription = "Delete File",
                                                        tint = androidx.compose.material3.MaterialTheme.colorScheme.onBackground
                                                    )
                                                }
                                            },
                                        )
                                    }
                                }
                            }
                            else -> {
                                // if there are no files
                            }
                        }
                    }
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
        }
    }
}


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AppShellDatapodRead(
    title: String,
    datapodId: Int,
    UIViewModel: UIViewModel,
    datapodViewModel: DatapodViewModel,
    scaffoldState: ScaffoldState,
    content: @Composable() () -> Unit
) {

    val context = LocalContext.current

    val pickPictureLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { fileUri ->
        if (fileUri != null) {
            val file = UriToFile(context).getImageBody(fileUri)
            val path: Path = file.toPath()
            val mimeType: String = Files.probeContentType(path)

            datapodViewModel.uploadItem(file.name, mimeType, datapodId, file)
        }
    }

    val datapodMembersList by datapodViewModel.datapodUsersResponseResource.observeAsState()

    LaunchedEffect(key1 = true) {
        datapodViewModel.getUsers(datapodId)
    }

    Scaffold(
        scaffoldState = scaffoldState,
        floatingActionButton = {
            val padding = 16.dp
            var isVisible by remember { mutableStateOf(false) }
            Column() {
                AnimatedVisibility(
                    visible = isVisible,
                    enter = fadeIn(
                        // Overwrites the initial value of alpha to 0.4f for fade in, 0 by default
                        initialAlpha = 0.4f
                    ),
                    exit = fadeOut(
                        // Overwrites the default animation with tween
                        animationSpec = tween(durationMillis = 250)
                    )
                ) {
                    Column() {
                        FloatingActionButton(
                            onClick = {
                                pickPictureLauncher.launch("application/pdf")
                            },
                        ) {
                            Icon(
                                imageVector = Icons.Default.UploadFile,
                                contentDescription = "icon",
                            )
                        }
                        Spacer(Modifier.size(padding))
                        FloatingActionButton(
                            onClick = {
                                pickPictureLauncher.launch("video/*")
                            },
                        ) {
                            Icon(
                                imageVector = Icons.Default.Movie,
                                contentDescription = "icon",
                            )
                        }
                        Spacer(Modifier.size(padding))
                        FloatingActionButton(
                            onClick = {
                                pickPictureLauncher.launch("image/*")
                            },
                        ) {
                            Icon(
                                imageVector = Icons.Default.Image,
                                contentDescription = "icon",
                            )
                        }
                        Spacer(Modifier.size(padding))
                        FloatingActionButton(
                            onClick = {
                                UIViewModel.navigate(Screen.CameraScreen.withArgs(datapodId.toString()))
                            },
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhotoCamera,
                                contentDescription = "icon",
                            )
                        }
                        Spacer(Modifier.size(padding))
                    }
                }
                FloatingActionButton(
                    onClick = {
                        isVisible = !isVisible
                    },
                ) {
                    if (isVisible) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "icon",
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "icon",
                        )
                    }
                }
            }
        },
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    androidx.compose.material3.Text(
                        title,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { UIViewModel.goBack(true) }) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = "Go Back"
                        )
                    }
                },
                actions = {
                    when (datapodMembersList) {
                        is Resource.Success -> {
                            IconButton(onClick = {
                                UIViewModel.navigate(
                                    Screen.MembersDatapodScreen.withArgs(
                                        datapodId.toString()
                                    )
                                )
                            }) {
                                Row {
                                    Icon(
                                        imageVector = Icons.Filled.Person,
                                        contentDescription = "Members"
                                    )
                                    androidx.compose.material3.Text(
                                        text = (datapodMembersList as Resource.Success<List<DatapodUserResponse>>).data?.size
                                            .toString()
                                    )
                                }
                            }
                        }
                        else -> {
                            IconButton(onClick = {
                                UIViewModel.navigate(
                                    Screen.MembersDatapodScreen.withArgs(
                                        datapodId.toString()
                                    )
                                )
                            }) {
                                Row {
                                    Icon(
                                        imageVector = Icons.Filled.Person,
                                        contentDescription = "Members"
                                    )
                                    androidx.compose.material3.Text(
                                        text = "0"
                                    )
                                }
                            }
                        }
                    }
                }
            )
        },

        bottomBar = {
            NavigationBar(modifier = Modifier.fillMaxWidth()) {
                NavigationBarItem(
                    label = { androidx.compose.material3.Text("Home") },
                    selected = UIViewModel.bottomNavIndex.collectAsState().value == Constants.HOME_ITEM,
                    onClick = {
                        UIViewModel.clickBottomNavItem(Constants.HOME_ITEM)
                        UIViewModel.navigate(Screen.MainScreen.route)
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Filled.Home,
                            contentDescription = "test"
                        )
                    }
                )
                NavigationBarItem(
                    label = { androidx.compose.material3.Text("My Profile") },
                    selected = UIViewModel.bottomNavIndex.collectAsState().value == Constants.MY_PROFILE_ITEM,
                    onClick = {
                        UIViewModel.clickBottomNavItem(Constants.MY_PROFILE_ITEM)
                        UIViewModel.navigate(Screen.ProfileScreen.route)
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = "test"
                        )
                    }
                )
            }
        }
    ) { innerPadding -> Box(modifier = Modifier
        .padding(innerPadding)
        .background(androidx.compose.material3.MaterialTheme.colorScheme.background)
        .fillMaxHeight()) { content() } }
}

fun linkToWebpage(context: Context, url: String) {
// on below line we are creating a variable for
    // package name and specifying package name as
    // package of chrome application.
    val package_name = "com.android.chrome"

    // on below line we are creating a variable for
    // our URL which we have to open in chrome tabs
    val URL = url

    // on below line we are creating a variable
    // for the activity and initializing it.
    val activity = (context as? Activity)

    // on below line we are creating a variable for
    // our builder and initializing it with
    // custom tabs intent
    val builder = CustomTabsIntent.Builder()

    // on below line we are setting show title
    // to true to display the title for
    // our chrome tabs.
    builder.setShowTitle(true)

    // on below line we are enabling instant
    // app to open if it is available.
    builder.setInstantAppsEnabled(true)

    // on below line we are setting tool bar color for our custom chrome tabs.
    builder.setToolbarColor(ContextCompat.getColor(context, R.color.white))

    // on below line we are creating a
    // variable to build our builder.
    val customBuilder = builder.build()

    // on below line we are checking if the package name is null or not.
    if (package_name != null) {
        // on below line if package name is not null
        // we are setting package name for our intent.
        customBuilder.intent.setPackage(package_name)

        // on below line we are calling launch url method
        // and passing url to it on below line.
        customBuilder.launchUrl(context, Uri.parse(URL))
    } else {
        // this method will be called if the
        // chrome is not present in user device.
        // in this case we are simply passing URL
        // within intent to open it.
        val i = Intent(Intent.ACTION_VIEW, Uri.parse(URL))

        // on below line we are calling start
        // activity to start the activity.
        activity?.startActivity(i)
    }
}