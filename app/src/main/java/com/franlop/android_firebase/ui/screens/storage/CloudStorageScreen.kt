package com.franlop.android_firebase.ui.screens.storage

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.franlop.android_firebase.utils.CloudStorageManager
import kotlinx.coroutines.launch

@Composable
fun CloudStorageScreen() {
    val context = LocalContext.current
    val storage = remember { CloudStorageManager() }
    val scope = rememberCoroutineScope()
    var images by remember { mutableStateOf<List<String>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }

    suspend fun refresh() {
        loading = true
        images = runCatching { storage.getUserImages() }.getOrElse {
            Toast.makeText(context, "Storage: ${it.message}", Toast.LENGTH_LONG).show()
            emptyList()
        }
        loading = false
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch {
            runCatching { storage.uploadFile("IMG_${System.currentTimeMillis()}.jpg", uri) }
                .onFailure { Toast.makeText(context, "Error al subir: ${it.message}", Toast.LENGTH_LONG).show() }
            refresh()
        }
    }

    LaunchedEffect(Unit) { refresh() }

    Box(Modifier.fillMaxSize()) {
        when {
            loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
            images.isEmpty() -> Text("No hay imágenes", Modifier.align(Alignment.Center))
            else -> LazyVerticalGrid(GridCells.Fixed(3), Modifier.fillMaxSize().padding(4.dp)) {
                items(images) { url ->
                    AsyncImage(
                        model = url,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.padding(2.dp).aspectRatio(1f)
                    )
                }
            }
        }
        FloatingActionButton(
            onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
        ) { Icon(Icons.Default.AddPhotoAlternate, contentDescription = "Subir imagen") }
    }
}
