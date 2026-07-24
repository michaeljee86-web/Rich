package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun AppIconView(
    iconDrawableName: String,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    cornerRadius: Dp = 14.dp,
    type: String = "App"
) {
    val context = LocalContext.current
    val resId = context.resources.getIdentifier(
        iconDrawableName,
        "drawable",
        context.packageName
    )

    val shape = RoundedCornerShape(cornerRadius)

    if (resId != 0) {
        Image(
            painter = painterResource(id = resId),
            contentDescription = "App Icon",
            modifier = modifier
                .size(size)
                .shadow(2.dp, shape)
                .clip(shape)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f), shape),
            contentScale = ContentScale.Crop
        )
    } else {
        // Fallback decorative gradient icon
        val gradient = if (type == "Game") {
            Brush.linearGradient(listOf(Color(0xFF8B5CF6), Color(0xFFEC4899)))
        } else {
            Brush.linearGradient(listOf(Color(0xFF0284C7), Color(0xFF06B6D4)))
        }

        Box(
            modifier = modifier
                .size(size)
                .shadow(2.dp, shape)
                .clip(shape)
                .background(gradient)
                .border(1.dp, Color.White.copy(alpha = 0.3f), shape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (type == "Game") Icons.Default.Gamepad else Icons.Default.PhoneAndroid,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(size * 0.5f)
            )
        }
    }
}
