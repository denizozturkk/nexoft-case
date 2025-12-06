package com.example.nexoft_case.presentation.common

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect // Eklendi: Yan etkileri yönetmek için
import androidx.compose.runtime.getValue       // Eklendi: 'by' keyword'ü için şart
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.nexoft_case.R

@Composable
fun SaveSuccessAnimation(isVisible: Boolean, onAnimationEnd: () -> Unit) {
    // R.raw.done dosyasını yükle [cite: 21]
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.done))

    val progress by animateLottieCompositionAsState(
        composition = composition,
        isPlaying = isVisible,
        iterations = 1 // Sadece 1 kere oyna
    )

    // Side Effect Yönetimi: Progress değiştiğinde kontrol et
    LaunchedEffect(progress) {
        // Animasyon sonuna geldiğinde (1f = %100) ve görünürse callback'i tetikle
        if (isVisible && progress == 1f) {
            onAnimationEnd()
        }
    }

    if (isVisible) {
        LottieAnimation(
            composition = composition,
            progress = { progress },
            modifier = Modifier.size(200.dp)
        )
    }
}