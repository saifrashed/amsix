package com.hva.amsix.ui.screens.app.datapods

import android.app.DatePickerDialog
import android.icu.text.SimpleDateFormat
import android.icu.util.Calendar
import android.os.Build
import android.util.Log
import android.widget.DatePicker
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Update
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color.Companion.Black
import androidx.compose.ui.graphics.Color.Companion.Transparent
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.PopupProperties
import com.hva.amsix.data.api.util.Resource
import com.hva.amsix.data.model.response.role.RoleResponse
import com.hva.amsix.ui.screens.UIViewModel
import com.hva.amsix.util.Screen
import kotlinx.coroutines.launch
import java.util.*

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterialApi::class)
@Composable
fun MembersDatapodScreen(
    datapodId: Int,
    datapodViewModel: DatapodViewModel,
    UIViewModel: UIViewModel
) {
    val datapodMembersList by datapodViewModel.datapodUsersResponseResource.observeAsState()
    val roles by datapodViewModel.rolesResource.observeAsState()

    var isDisabled by remember { mutableStateOf(true) }
    var selectedUser by remember { mutableStateOf(0) }
    var email by remember { mutableStateOf("") }

    val coroutineScope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(initialValue = ModalBottomSheetValue.Hidden,
        confirmStateChange = { it != ModalBottomSheetValue.HalfExpanded })

    // Initializing a Calendar
    val expireDateCalendar = Calendar.getInstance()
    expireDateCalendar.time = Date()

    LaunchedEffect(key1 = true) {
        datapodViewModel.getUsers(datapodId)
    }

    // Fetching the Local Context
    val mContext = LocalContext.current

    when (datapodMembersList) {
        is Resource.Success -> {
            val canEdit = listOf("Owner", "Manager")

            if (datapodMembersList?.data?.get(0)?.let { canEdit.contains(it.roleName) } == true) {
                isDisabled = false
            }

            LazyColumn(modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .fillMaxHeight()) {
                items(datapodMembersList?.data?.size ?: 0) { index ->

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp, 6.dp)
                            .clickable(onClick = {
                                selectedUser = index
                                coroutineScope.launch {
                                    if (sheetState.isVisible) sheetState.hide()
                                    else sheetState.show()
                                }
                            }),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        datapodMembersList?.data?.get(index)?.let {
                            Text(
                                textAlign = TextAlign.Center,
                                text = it.user.email,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onBackground)
                        }

                        var disableDropdown = false

                        val isManager = datapodMembersList?.data?.get(0)?.roleName == "Manager"
                        val withOwner = datapodMembersList?.data?.get(index)?.roleName == "Owner"

                        if (isManager && withOwner) {
                            disableDropdown = true
                        }

                        Row {
                            datapodMembersList?.data?.get(index)?.roleName?.let {
                                DropdownMenu(
                                    roles?.data,
                                    it,
                                    datapodMembersList?.data?.get(selectedUser)?.roleExpireDate,
                                    disableDropdown || isDisabled,
                                    datapodMembersList?.data?.get(index)!!.userId.toInt(),
                                    datapodId,
                                    datapodViewModel,
                                    UIViewModel
                                )
                            }
                        }
                    }
                }

                if (!isDisabled) {
                    item {
                        OutlinedTextField(
                            value = email,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp, 6.dp)
                                ,
                            onValueChange = { email = it },
                            keyboardOptions = KeyboardOptions(
                                autoCorrect = true,
                                keyboardType = KeyboardType.Email),
                            label = {
                                androidx.compose.material3.Text(
                                    text = "Email",
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            },
                            singleLine = true,
                            colors = TextFieldDefaults.outlinedTextFieldColors(
                                textColor = MaterialTheme.colorScheme.onSurface,
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.secondary,
                            )
                        )
                    }

                    item {
                        Button(
                            onClick = {
                                try {
                                    datapodViewModel.addUser(datapodId, email.trim())
                                    email = ""
                                } catch (e: Exception) {
                                    Log.e("DatapodMembersScreen", e.message ?: "Invalid input")
                                }
                            },
                            contentPadding = ButtonDefaults.ContentPadding,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp, 6.dp),
                        ) {
                            Icon(
                                Icons.Filled.Add,
                                contentDescription = "Localized description",
                                modifier = Modifier.size(ButtonDefaults.IconSize)
                            )
                            Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                            androidx.compose.material3.Text("Add User")
                        }
                    }
                }
            }
        }
        is Resource.Loading -> {
            LoadingIndicator()
        }
    }

    ModalBottomSheetLayout(
        sheetState = sheetState,  sheetContent = {

            Column(
                modifier = Modifier.background(MaterialTheme.colorScheme.surface).padding(32.dp)
            ) {

                val expirationDate = datapodMembersList?.data?.get(selectedUser)?.roleExpireDate;
                var disableButton = false
                var dateButton = false;
                val isManager = datapodMembersList?.data?.get(0)?.roleName == "Manager"
                val withOwner = datapodMembersList?.data?.get(selectedUser)?.roleName == "Owner"
                if (withOwner) {
                    dateButton = true;
                }
                if (isManager && withOwner) {
                    disableButton = true
                }

                datapodMembersList?.data?.get(selectedUser)?.user?.let {
                    Text(
                        text = it.email, style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface
                    )
                }

                if (expirationDate !== null) {
                    Text(
                        text = "Expiration date: " + SimpleDateFormat("d MMMM").format(
                            expirationDate.time
                        ), style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                } else {
                    Text(
                        text = "No expiration date", style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.height(32.dp))


                Button(
                    onClick = {
                        datapodMembersList?.data?.get(selectedUser)?.user?.email?.let {
                            Screen.VisitProfileScreen.withArgs(
                                it
                            )
                        }?.let {
                            coroutineScope.launch {
                                if (sheetState.isVisible) sheetState.hide()
                                else sheetState.show()
                            }
                            UIViewModel.navigate(it)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(backgroundColor = MaterialTheme.colorScheme.tertiary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        Icons.Filled.Home,
                        contentDescription = "Localized description",
                        modifier = Modifier.size(ButtonDefaults.IconSize),
                        tint = MaterialTheme.colorScheme.onTertiary
                    )
                    Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                    androidx.compose.material3.Text("Visit Profile", color = MaterialTheme.colorScheme.onTertiary)
                }


                if (!isDisabled) {
                    if (!dateButton) {
                        Button(
                            onClick = {
                                datapodMembersList?.data?.get(selectedUser)?.user?.id?.let {
                                    // Declaring DatePickerDialog and setting
                                    // initial values as current values (present year, month and day)
                                    DatePickerDialog(
                                        mContext,
                                        { _: DatePicker, mYear: Int, mMonth: Int, mDayOfMonth: Int ->
                                            datapodMembersList?.data?.get(selectedUser)?.roleName?.let { roleName ->
                                                datapodViewModel.updateUser(
                                                    datapodId,
                                                    it.toInt(),
                                                    roleName,
                                                    Date(mYear - 1900, mMonth, mDayOfMonth)
                                                )
                                                selectedUser = 0
                                            }
                                            UIViewModel.showSnackbar("Updating Expiration Date...")
                                        },
                                        expireDateCalendar.get(Calendar.YEAR),
                                        expireDateCalendar.get(Calendar.MONTH),
                                        expireDateCalendar.get(Calendar.DAY_OF_MONTH)
                                    ).show()
                                }

                                coroutineScope.launch {
                                    if (sheetState.isVisible) sheetState.hide()
                                    else sheetState.show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(backgroundColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                Icons.Filled.Update,
                                contentDescription = "Localized description",
                                modifier = Modifier.size(ButtonDefaults.IconSize),
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                            androidx.compose.material3.Text("Update Expiration Date", color = MaterialTheme.colorScheme.onPrimary)
                        }
                    }
                    if (!disableButton) {
                        Button(
                            onClick = {
                                datapodMembersList?.data?.get(selectedUser)?.user?.id?.let {
                                    datapodViewModel.deleteUser(
                                        datapodId, it.toInt()
                                    )
                                }
                                UIViewModel.showSnackbar("Deleting User...")
                                selectedUser = 0
                                coroutineScope.launch {
                                    if (sheetState.isVisible) sheetState.hide()
                                    else sheetState.show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(backgroundColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                Icons.Filled.Delete,
                                contentDescription = "Localized description",
                                modifier = Modifier.size(ButtonDefaults.IconSize),
                                tint = MaterialTheme.colorScheme.onError
                            )
                            Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                            androidx.compose.material3.Text("Delete", color = MaterialTheme.colorScheme.onError)
                        }
                    }
                }
            }
        }, modifier = Modifier.fillMaxSize()
    ) {

    }
}

@Composable
fun LoadingIndicator() {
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

@Composable
fun DropdownMenu(
    list: List<RoleResponse>?, // Menu Options
    defaultSelected: String, // Default Selected Option on load
    expirationDate: Date?,
    isDisabled: Boolean,
    userId: Int,
    datapodId: Int,
    datapodViewModel: DatapodViewModel,
    UIViewModel: UIViewModel,
) {
    var expand by remember { mutableStateOf(false) }
    var stroke by remember { mutableStateOf(1) }
    Box(
        Modifier
            .padding(8.dp)
            .border(
                border = if (!isDisabled) BorderStroke(
                    stroke.dp,
                    MaterialTheme.colorScheme.onBackground,
                ) else BorderStroke(stroke.dp, Transparent),
                shape = if (!isDisabled) RoundedCornerShape(4.dp) else RoundedCornerShape(0.dp)
            )
            .clickable {
                expand = !isDisabled
                stroke = if (!isDisabled) if (expand) 2 else 1 else 0
            }, contentAlignment = Alignment.Center
    ) {

        Text(
            text = defaultSelected,
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)
        )

        DropdownMenu(
            expanded = expand, onDismissRequest = {
                expand = false
                stroke = if (expand) 2 else 1
            }, properties = PopupProperties(
                focusable = false,
                dismissOnBackPress = true,
                dismissOnClickOutside = true,
            ), modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(2.dp)
                .fillMaxWidth(.4f)
        ) {
            if (list != null) {
                list.forEachIndexed { index, item ->
                    DropdownMenuItem(onClick = {
                        expand = false
                        stroke = if (expand) 2 else 1
                        datapodViewModel.updateUser(
                            datapodId, userId, item.name, expirationDate
                        )
                    }) {
                        Text(
                            text = item.name,
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

    }
}
