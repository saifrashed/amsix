package com.hva.amsix.ui.screens.auth

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material.*
import androidx.compose.material.MaterialTheme.typography
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Face
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.hva.amsix.R
import com.hva.amsix.ui.screens.UIViewModel


const val pinSize = 4
const val password = "2580"

@OptIn(
    ExperimentalMaterialApi::class,
    ExperimentalFoundationApi::class
)
@Composable
fun PinLockScreen(UIViewModel: UIViewModel) {
    var inputPin = remember { mutableStateListOf<Int>() }
    val error = remember { mutableStateOf<String>("") }
    val showSuccess = remember { mutableStateOf(false) }

    val context = LocalContext.current

    // Calculation logic should reside in view model or presenter
    if (inputPin.size == 4) {
        if (inputPin.joinToString("") == password) {
            showSuccess.value = true
            error.value = ""
        } else {
            inputPin.clear()
            error.value = "Wrong pin, Please retry!"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(50.dp))

        Icon(
            imageVector = Icons.Outlined.Lock,
            contentDescription = "",
        )

        Text(
            text = "Enter pin to unlock", style = typography.h6, modifier = Modifier
                .padding(16.dp)
        )

        if (showSuccess.value) {
            Text("Success")
        } else {
            // PIN ICONS
            Row {
                (0 until pinSize).forEach {
                    Icon(
                        painter = if (inputPin.size > it) painterResource(id = R.drawable.ic_baseline_circle_24) else painterResource(
                            id = R.drawable.ic_outline_circle_24
                        ),
                        contentDescription = it.toString(),
                        modifier = Modifier.padding(8.dp),
                    )
                }
            }
        }

        Text(
            text = error.value,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.padding(16.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement
                .SpaceEvenly
        ) {
            (1..3).forEach {
                PinKeyItem(onClick = { inputPin.add(it) }) {
                    Text(text = it.toString(), style = typography.h6)
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement
                .SpaceEvenly
        ) {
            (4..6).forEach {
                PinKeyItem(onClick = { inputPin.add(it) }) {
                    Text(text = it.toString(), style = typography.h6)
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement
                .SpaceEvenly
        ) {
            (7..9).forEach {
                PinKeyItem(onClick = { inputPin.add(it) }) {
                    Text(
                        text = it.toString(), style = typography.h6, modifier = Modifier
                            .padding(4.dp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp), horizontalArrangement =
            Arrangement
                .SpaceEvenly, verticalAlignment = Alignment.CenterVertically
        ) {

            Icon(
                imageVector = Icons.Outlined.Face,
                contentDescription = "",
                modifier = Modifier.clickable {
                    // launch biometric prompt
                }
            )

            PinKeyItem(
                onClick = { inputPin.add(0) }, modifier = Modifier.padding(
                    horizontal = 16
                        .dp, vertical = 8.dp
                )
            ) {
                Text(
                    text = "0", style = typography.h6, modifier = Modifier
                        .padding(4.dp)
                )
            }
            Icon(
                imageVector = Icons.Outlined.Delete,
                contentDescription = "",
                modifier = Modifier.clickable {
                    if (inputPin.isNotEmpty()) {
                        inputPin.removeLast()
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun PinKeyItem(
    onClick: () -> Unit,
    modifier: Modifier = Modifier.padding(8.dp),
    shape: Shape = androidx.compose.material.MaterialTheme.shapes.small.copy(CornerSize(percent = 50)),
    backgroundColor: Color = MaterialTheme.colorScheme.onPrimary,
    contentColor: Color = contentColorFor(backgroundColor),
    elevation: Dp = 4.dp,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier.clickable { onClick.invoke() },
        shape = shape,
        color = backgroundColor,
        contentColor = contentColor,
        tonalElevation = elevation,
    ) {
        CompositionLocalProvider(LocalContentAlpha provides contentColor.alpha) {
            ProvideTextStyle(MaterialTheme.typography.displayMedium) {
                Box(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 64.dp, minHeight = 64.dp),
                    contentAlignment = Alignment.Center
                ) { content() }
            }
        }
    }
}
