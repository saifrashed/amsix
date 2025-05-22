package com.hva.amsix.ui.screens.app.datapods

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.TextFieldDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hva.amsix.data.api.util.Resource
import com.hva.amsix.data.model.response.datapod.DatapodResponse
import com.hva.amsix.ui.screens.UIViewModel
import com.hva.amsix.ui.screens.app.UserViewModel
import com.hva.amsix.util.Screen

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterialApi::class)
@Composable
fun CreateDatapodScreen(
    UIViewModel: UIViewModel,
    datapodViewModel: DatapodViewModel,
    userViewModel: UserViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),

    ) {

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    val datapod by datapodViewModel.createdDatapodResource.observeAsState()


    when (datapod) {
        is Resource.Success -> { // if creation is successfull we redirect the user to MAIN screen.
            LaunchedEffect(key1 = true) {
                (datapod as Resource.Success<DatapodResponse>).data?.let {
                    datapodViewModel.emptyCreatedDatapodResource()
                    UIViewModel.navigate(Screen.ReadDatapodScreen.withArgs(it.id))
                }
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        OutlinedTextField(
            value = title,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp, 6.dp),
            onValueChange = { title = it },
            label = {
                androidx.compose.material3.Text(
                    text = "title",
                    color = MaterialTheme.colorScheme.onBackground
                )
            },
            singleLine = true,
            colors = TextFieldDefaults.outlinedTextFieldColors(
                textColor = MaterialTheme.colorScheme.onSurface,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.secondary
            )
        )

        OutlinedTextField(
            value = description,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp, 6.dp),
            onValueChange = { description = it },
            label = {
                androidx.compose.material3.Text(
                    text = "Description",
                    color = MaterialTheme.colorScheme.onBackground
                )
            },
            singleLine = false,
            colors = TextFieldDefaults.outlinedTextFieldColors(
                textColor = MaterialTheme.colorScheme.onSurface,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.secondary
            )
        )


        Button(
            onClick = {
                if (title.isBlank() || description.isBlank()) {
                    UIViewModel.showSnackbar("Fields are empty")
                } else {
                    userViewModel.userResource.value?.data?.let {
                        datapodViewModel.createDatapod(
                            title,
                            description,
                            it.id.toInt()
                        )
                    }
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
            Text("Create")
        }
    }
}

