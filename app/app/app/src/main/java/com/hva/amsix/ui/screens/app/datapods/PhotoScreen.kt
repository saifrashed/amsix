package com.hva.amsix.ui.screens.app.datapods

import android.graphics.BitmapFactory
import android.os.Build
import android.os.Environment
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.rememberImagePainter
import com.hva.amsix.ui.screens.UIViewModel
import com.hva.amsix.util.Screen
import java.io.File
import java.nio.file.Files
import java.nio.file.Path

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun PhotoScreen(
    datapodId: Int,
    lastPathSegment: String,
    uiViewModel: UIViewModel,
    datapodViewModel: DatapodViewModel
) {
    val context = LocalContext.current
    val photoFile = File(
        context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)
            .toString() + "/" + lastPathSegment
    )

    Column {
        Image(
            painter = rememberImagePainter(data = photoFile),
            contentDescription = "Just taken photo",
            modifier = Modifier
                .fillMaxWidth()
        )
        Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.SpaceEvenly) {
            Button(onClick = {
                val path: Path = photoFile.toPath()
                val mimeType: String = Files.probeContentType(path)


                datapodViewModel.uploadItem(photoFile.name, mimeType, datapodId, photoFile)
                uiViewModel.navigate(Screen.ReadDatapodScreen.withArgs(datapodId.toString()))
            }) {
                Icon(imageVector = Icons.Default.Check, contentDescription = "check")
            }
            Button(onClick = { uiViewModel.navigate(Screen.CameraScreen.withArgs(datapodId.toString())) }) {
                Icon(imageVector = Icons.Default.Cancel, contentDescription = "cancel")
            }
        }
    }
}