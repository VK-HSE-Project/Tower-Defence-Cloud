package com.example.towerdefence.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.example.towerdefence.storage.media.PhotoMetadata
import com.example.towerdefence.storage.media.PhotoMetadataExtractor
import com.example.towerdefence.storage.media.TestPhotoRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.unit.dp
import com.example.towerdefence.ui.components.PhotoCard
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxSize

@Composable
fun PhotoTestScreen() {
    val context = LocalContext.current
    val repo = remember(context) { TestPhotoRepository(context) }
    val extractor = remember(context) { PhotoMetadataExtractor(context) }

    var photos by remember {
        mutableStateOf(emptyList<PhotoMetadata>())
    }

    LaunchedEffect(Unit) {
        photos = withContext(Dispatchers.IO) {
            extractor.extractAll(repo.getPhotos())
        }
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(photos) { data ->
            PhotoCard(data)
        }
    }

}