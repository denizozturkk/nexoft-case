package com.example.nexoft_case.presentation.common

import android.graphics.drawable.BitmapDrawable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.palette.graphics.Palette
import coil.compose.AsyncImage
import coil.request.ImageRequest

@Composable
fun DynamicShadowImage(
    model: Any?, // String yerine Any? yaptık (Bitmap veya URL gelebilir)
    modifier: Modifier = Modifier
) {
    var shadowColor by remember { mutableStateOf(Color.Gray) }
    val context = LocalContext.current

    AsyncImage(
        model = ImageRequest.Builder(context)
            .data(model) // Her tür veriyi buraya veriyoruz
            .allowHardware(false) // Palette için gerekli
            .crossfade(true)
            .listener(onSuccess = { _, result ->
                val bitmap = (result.drawable as BitmapDrawable).bitmap
                Palette.from(bitmap).generate { palette ->
                    palette?.dominantSwatch?.rgb?.let { colorValue ->
                        shadowColor = Color(colorValue)
                    }
                }
            })
            .build(),
        contentDescription = null,
        modifier = modifier
            .shadow(
                elevation = 15.dp, // Gölge
                shape = CircleShape,
                spotColor = shadowColor,
                ambientColor = shadowColor
            )
            .clip(CircleShape)
    )
}