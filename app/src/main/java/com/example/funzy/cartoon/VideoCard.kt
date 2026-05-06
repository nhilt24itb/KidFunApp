package com.example.funzy.cartoon

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.funzy.model.CartoonVideo
import com.example.funzy.utils.SessionManager



@Composable
fun VideoCard(video: CartoonVideo, onClick: () -> Unit, onDelete: () -> Unit) {
    val context = LocalContext.current
    val isAdmin = remember { SessionManager.getInstance(context).isAdmin() }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column {
            // Ảnh Thumbnail tự động từ YouTube ID (do PHP nối link)
            AsyncImage(
                model = video.thumbnailUrl,
                contentDescription = video.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
                contentScale = ContentScale.Crop
            )

            // Phần tiêu đề video
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFC2EAFF))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = video.title,
                    color = Color(0xFF00BAFF),
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium ,
                    modifier = Modifier.weight(1f) // Text sẽ chiếm không gian còn lại
                )
                if (isAdmin){
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, "Delete", tint = Color.Red)
                    }
                }



            }
        }
    }
}