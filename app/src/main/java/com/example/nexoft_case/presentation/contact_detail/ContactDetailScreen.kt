package com.example.nexoft_case.presentation.contact_detail

import android.graphics.ImageDecoder
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.nexoft_case.R
import com.example.nexoft_case.presentation.common.DeleteConfirmationSheet
import com.example.nexoft_case.presentation.common.DynamicShadowImage
import com.example.nexoft_case.presentation.common.ImageSelectionSheet


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactDetailScreen(
    navController: NavController,
    viewModel: ContactDetailViewModel = hiltViewModel()
) {
    val state = viewModel.state.value
    val blueColor = Color(0xFF0075FF)
    val context = LocalContext.current

    var isEditing by remember { mutableStateOf(false) }
    var menuExpanded by remember { mutableStateOf(false) }
    var showDeleteSheet by remember { mutableStateOf(false) }
    var showImageSheet by remember { mutableStateOf(false) }

    var tfFirstName by remember { mutableStateOf(state.firstName) }
    var tfLastName by remember { mutableStateOf(state.lastName) }
    var tfPhone by remember { mutableStateOf(state.phoneNumber) }

    // --- LAUNCHER TANIMLARI ---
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
            viewModel.onEvent(ContactDetailEvent.EnteredImage(bitmap))
        }
        showImageSheet = false
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            viewModel.onEvent(ContactDetailEvent.EnteredImage(bitmap))
        }
        showImageSheet = false
    }
    // ---------------------------

    LaunchedEffect(state) {
        if (!isEditing) {
            tfFirstName = state.firstName
            tfLastName = state.lastName
            tfPhone = state.phoneNumber
        }
    }

    LaunchedEffect(state.isDeleted) {
        if (state.isDeleted) {
            navController.previousBackStackEntry?.savedStateHandle?.set("success_message", "User is deleted!")
            navController.popBackStack()
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5)),
        containerColor = Color(0xFFF5F5F5)
    ) { padding ->

        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                // --- TOP BAR ---
                if (isEditing) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 30.dp, start = 16.dp, end = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Cancel", color = blueColor, fontSize = 17.sp, modifier = Modifier.clickable {
                            isEditing = false
                            tfFirstName = state.firstName
                            tfLastName = state.lastName
                            tfPhone = state.phoneNumber
                            viewModel.onEvent(ContactDetailEvent.EnteredImage(null)) // Seçilen resmi iptal et
                        })
                        Text("Edit Contact", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        Text("Done", color = blueColor, fontWeight = FontWeight.Bold, fontSize = 17.sp, modifier = Modifier.clickable {
                            viewModel.onEvent(ContactDetailEvent.UpdateContact(tfFirstName, tfLastName, tfPhone))
                            navController.previousBackStackEntry?.savedStateHandle?.set("success_message", "User is updated!")
                            navController.popBackStack()
                        })
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 30.dp, start = 16.dp, end = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(40.dp).clip(CircleShape).background(Color.White).clickable { navController.popBackStack() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.ArrowBack, "Back", tint = Color.Black)
                        }

                        Box {
                            IconButton(onClick = { menuExpanded = true }) {
                                Icon(Icons.Default.MoreVert, "Options", tint = Color.Black)
                            }
                            MaterialTheme(shapes = MaterialTheme.shapes.copy(extraSmall = RoundedCornerShape(16.dp))) {
                                DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }, modifier = Modifier.background(Color.White).padding(8.dp)) {
                                    DropdownMenuItem(text = { Row(verticalAlignment = Alignment.CenterVertically) { Text("Edit", color = Color.Black); Spacer(Modifier.weight(1f)); Icon(painterResource(R.drawable.ic_edit_text), null, tint = Color.Black, modifier = Modifier.size(20.dp)) } }, onClick = { menuExpanded = false; isEditing = true }, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp))
                                    DropdownMenuItem(text = { Row(verticalAlignment = Alignment.CenterVertically) { Text("Delete", color = Color.Red); Spacer(Modifier.weight(1f)); Icon(painterResource(R.drawable.ic_delete), null, tint = Color.Red, modifier = Modifier.size(20.dp)) } }, onClick = { menuExpanded = false; showDeleteSheet = true }, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp))
                                }
                            }
                        }
                    }
                }

                // --- CONTENT (FOTOĞRAF) ---
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 49.dp, start = 24.dp, end = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(100.dp)
                            .clip(CircleShape)
                            .clickable(enabled = isEditing) { showImageSheet = true }
                    ) {
                        if (state.newSelectedBitmap != null) {
                            DynamicShadowImage(model = state.newSelectedBitmap, modifier = Modifier.fillMaxSize())
                        } else if (!state.imageUrl.isNullOrEmpty()) {
                            DynamicShadowImage(model = state.imageUrl, modifier = Modifier.fillMaxSize())
                        } else {
                            Icon(painterResource(R.drawable.no_one), null, tint = Color.Unspecified, modifier = Modifier.fillMaxSize())
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Change Photo",
                        color = if (isEditing) blueColor else blueColor.copy(alpha = 0.5f),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.clickable(enabled = isEditing) { showImageSheet = true }
                    )

                    Spacer(modifier = Modifier.height(32.dp))
                    DetailInput(tfFirstName, { tfFirstName = it }, "First Name", isEditing)
                    Spacer(Modifier.height(12.dp))
                    DetailInput(tfLastName, { tfLastName = it }, "Last Name", isEditing)
                    Spacer(Modifier.height(12.dp))
                    DetailInput(tfPhone, { tfPhone = it }, "Phone Number", isEditing, KeyboardType.Phone)
                }
            }

            if (showDeleteSheet) {
                DeleteConfirmationSheet(
                    onDismiss = { showDeleteSheet = false },
                    onConfirm = { viewModel.onEvent(ContactDetailEvent.DeleteContact) }
                )
            }

            if (showImageSheet) {
                ImageSelectionSheet(
                    onDismiss = { showImageSheet = false },
                    onCameraClick = { cameraLauncher.launch(null) }, // DÜZELTME: null parametresi eklendi
                    onGalleryClick = { galleryLauncher.launch("image/*") }
                )
            }

            if (state.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = blueColor)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailInput(value: String, onValueChange: (String) -> Unit, label: String, isEnabled: Boolean, keyboardType: KeyboardType = KeyboardType.Text) {
    TextField(value = value, onValueChange = onValueChange, enabled = isEnabled, modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)), placeholder = { Text(label, color = Color.Gray) }, colors = TextFieldDefaults.colors(focusedContainerColor = Color.White, unfocusedContainerColor = Color.White, disabledContainerColor = Color.White, focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent, disabledIndicatorColor = Color.Transparent, focusedTextColor = Color.Black, unfocusedTextColor = Color.Black, disabledTextColor = Color.Black), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = keyboardType))
}