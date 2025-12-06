package com.example.nexoft_case.presentation.add_contact

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.nexoft_case.R
import com.example.nexoft_case.presentation.common.BitmapUtils
import com.example.nexoft_case.presentation.common.ImageSelectionSheet
import com.example.nexoft_case.presentation.navigation.Screen
import com.example.nexoft_case.presentation.common.SaveSuccessAnimation

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddContactScreen(
    navController: NavController,
    viewModel: AddContactViewModel = hiltViewModel()
) {
    val state = viewModel.state.value
    val blueColor = Color(0xFF0075FF)
    val context = LocalContext.current

    // --- FOTOĞRAF SEÇİM STATE'LERİ ---
    var showImageSheet by remember { mutableStateOf(false) }
    var selectedBitmap by remember { mutableStateOf<Bitmap?>(null) }

    // 1. Galeri Launcher
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            val bitmap = if (Build.VERSION.SDK_INT < 28) {
                MediaStore.Images.Media.getBitmap(context.contentResolver, it)
            } else {
                val source = ImageDecoder.createSource(context.contentResolver, it)
                ImageDecoder.decodeBitmap(source)
            }
            // Resmi ekranda göster
            selectedBitmap = bitmap
            // Resmi Base64 yapıp ViewModel'e ver
            val base64String = BitmapUtils.bitmapToBase64(bitmap)
            viewModel.onEvent(AddContactEvent.EnteredImage(base64String))
        }
        showImageSheet = false
    }

    // 2. Kamera Launcher
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            selectedBitmap = bitmap
            val base64String = BitmapUtils.bitmapToBase64(bitmap)
            viewModel.onEvent(AddContactEvent.EnteredImage(base64String))
        }
        showImageSheet = false
    }

    // Hata Mesajı Gösterimi
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(state.error) {
        state.error?.let {
            snackbarHostState.showSnackbar(it)
        }
    }

    Scaffold(
        containerColor = Color(0xFFF5F5F5),
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // --- TOP BAR (Cancel - New Contact - Done) ---
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 30.dp, start = 16.dp, end = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Cancel",
                        color = blueColor,
                        fontSize = 17.sp,
                        modifier = Modifier
                            .clickable { navController.popBackStack() }
                            .padding(8.dp)
                    )

                    Text(
                        text = "New Contact",
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )

                    Text(
                        text = "Done",
                        color = if (state.isLoading) Color.Gray else blueColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        modifier = Modifier
                            .clickable {
                                if (!state.isLoading) {
                                    viewModel.onEvent(AddContactEvent.SaveContact)
                                }
                            }
                            .padding(8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(48.dp))

                // --- FOTOĞRAF ALANI (GÜNCELLENDİ) ---
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(100.dp)
                            // clip(CircleShape) buradaydı, sildik.
                            // Çünkü DynamicShadowImage kendi içinde zaten kırpıyor ve gölge veriyor.
                            .clickable { showImageSheet = true }
                    ) {
                        if (selectedBitmap != null) {
                            // ARTIK BURADA GÖLGELİ BİLEŞENİ KULLANIYORUZ
                            // model olarak 'selectedBitmap' veriyoruz
                            com.example.nexoft_case.presentation.common.DynamicShadowImage(
                                model = selectedBitmap,
                                modifier = Modifier.size(100.dp)
                            )
                        } else {
                            // Placeholder İkon (Gölgesiz)
                            Icon(
                                painter = painterResource(id = R.drawable.no_one),
                                contentDescription = "No One",
                                tint = Color.Unspecified,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Add Photo",
                        color = blueColor,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.clickable { showImageSheet = true }
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                // --- INPUT ALANLARI ---
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    CustomInput(
                        value = state.firstName,
                        onValueChange = { viewModel.onEvent(AddContactEvent.EnteredFirstName(it)) },
                        placeholder = "First Name"
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    CustomInput(
                        value = state.lastName,
                        onValueChange = { viewModel.onEvent(AddContactEvent.EnteredLastName(it)) },
                        placeholder = "Last Name"
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    CustomInput(
                        value = state.phoneNumber,
                        onValueChange = { viewModel.onEvent(AddContactEvent.EnteredPhoneNumber(it)) },
                        placeholder = "Phone Number",
                        keyboardType = KeyboardType.Phone
                    )
                }
            }

            // Loading
            if (state.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = blueColor)
                }
            }

            // Success Animation
            if (state.isSaved) {
                Surface(
                    color = Color.Black.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxSize()
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        SaveSuccessAnimation(
                            isVisible = state.isSaved,
                            onAnimationEnd = {
                                navController.navigate(Screen.ContactsList.route) {
                                    popUpTo(Screen.ContactsList.route) { inclusive = true }
                                }
                            }
                        )
                    }
                }
            }

            // --- FOTOĞRAF SEÇİM POPUP'I (BOTTOM SHEET) ---
            if (showImageSheet) {
                ImageSelectionSheet(
                    onDismiss = { showImageSheet = false },
                    onCameraClick = { cameraLauncher.launch() },
                    onGalleryClick = { galleryLauncher.launch("image/*") }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomInput(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp)),
        placeholder = { Text(placeholder, color = Color.Gray) },
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            disabledContainerColor = Color.White,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            focusedTextColor = Color.Black,
            unfocusedTextColor = Color.Black
        ),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType)
    )
}