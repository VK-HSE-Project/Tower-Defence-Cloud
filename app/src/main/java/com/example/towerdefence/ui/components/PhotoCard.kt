package com.example.towerdefence.ui.components
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import com.example.towerdefence.storage.media.PhotoMetadata
import coil3.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale



@Composable
fun PhotoCard(photo: PhotoMetadata) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            AsyncImage(
                model = photo.path,
                contentDescription = photo.fileName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .background(Color.LightGray)
            )

            Column(
                modifier = Modifier.padding(8.dp)
            ) {
                Text(
                    text = photo.fileName,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text("Размер: ${photo.size}")
            }
        }
    }
}