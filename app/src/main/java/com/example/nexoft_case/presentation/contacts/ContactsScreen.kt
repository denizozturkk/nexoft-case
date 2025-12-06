package com.example.nexoft_case.presentation.contacts

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.nexoft_case.R
import com.example.nexoft_case.domain.model.Contact
import com.example.nexoft_case.presentation.common.BottomSuccessMessage // Common paketindeki mesaj bileşeni
import com.example.nexoft_case.presentation.common.DeleteConfirmationSheet // Common paketindeki silme onayı
import com.example.nexoft_case.presentation.navigation.Screen
import com.example.nexoft_case.presentation.common.DynamicShadowImage
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactsScreen(
    navController: NavController,
    viewModel: ContactsViewModel = hiltViewModel()
) {
    val state = viewModel.state.value
    val searchHistory = viewModel.searchHistory.value
    var searchText by remember { mutableStateOf("") }

    var isSearchFocused by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    var revealedContactId by remember { mutableStateOf<String?>(null) }
    var showDeleteSheet by remember { mutableStateOf(false) }
    var contactToDelete by remember { mutableStateOf<Contact?>(null) }

    var successMessage by remember { mutableStateOf<String?>(null) }

    // Detay sayfasından dönerken getirilen mesajı yakala
    val savedStateHandle = navController.currentBackStackEntry?.savedStateHandle
    val msg = savedStateHandle?.get<String>("success_message")

    if (msg != null) {
        successMessage = msg
        savedStateHandle.remove<String>("success_message") // Mesajı tüket, tekrar gösterme
    }

    // Mesaj varsa 2 saniye gösterip kapat
    LaunchedEffect(successMessage) {
        if (successMessage != null) {
            delay(2000)
            successMessage = null
        }
    }

    LaunchedEffect(true) {
        viewModel.onEvent(ContactsEvent.LoadContacts)
    }

    Scaffold(
        containerColor = Color(0xFFF5F5F5)
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 39.dp, start = 16.dp, end = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Contacts",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )

                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable {
                                navController.navigate(Screen.AddContact.route)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.vector), // Plus icon
                            contentDescription = "Add Contact",
                            tint = Color.Unspecified,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(26.dp))

                // --- SEARCH BAR ---
                TextField(
                    value = searchText,
                    onValueChange = {
                        searchText = it
                        viewModel.onEvent(ContactsEvent.SearchContact(it))
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .onFocusChanged { isSearchFocused = it.isFocused },
                    placeholder = { Text("Search by name", color = Color.Gray) },
                    singleLine = true,
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray)
                    },
                    trailingIcon = if (searchText.isNotEmpty()) {
                        {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear",
                                tint = Color.Gray,
                                modifier = Modifier.clickable {
                                    searchText = ""
                                    viewModel.onEvent(ContactsEvent.SearchContact(""))
                                    // focusManager.clearFocus() // Klavyeyi kapatmak istersen aç
                                }
                            )
                        }
                    } else null,
                    shape = RoundedCornerShape(12.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        disabledContainerColor = Color.White,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                Box(modifier = Modifier.weight(1f)) {
                    when {
                        isSearchFocused && searchText.isEmpty() && searchHistory.isNotEmpty() -> {
                            SearchHistoryView(
                                history = searchHistory,
                                onClearAll = { viewModel.onEvent(ContactsEvent.ClearSearchHistory) },
                                onRemoveItem = { item -> viewModel.onEvent(ContactsEvent.RemoveFromHistory(item)) },
                                onItemClick = { item ->
                                    searchText = item
                                    viewModel.onEvent(ContactsEvent.SearchContact(item))
                                }
                            )
                        }


                        searchText.isNotEmpty() && state.contacts.isEmpty() -> {
                            NoResultView()
                        }

                        else -> {
                            if (state.contacts.isEmpty() && searchText.isEmpty()) {
                                EmptyStateView()
                            } else {
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    contentPadding = PaddingValues(bottom = 80.dp),
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    if (searchText.isNotEmpty()) {
                                        item {
                                            Text(
                                                text = "TOP NAME MATCHES",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = Color.Gray,
                                                modifier = Modifier.padding(start = 32.dp, bottom = 8.dp)
                                            )
                                        }
                                        items(state.contacts.values.flatten()) { contact ->
                                            ContactListRowItem(
                                                contact = contact,
                                                navController = navController,
                                                revealedContactId = revealedContactId,
                                                onReveal = { id -> revealedContactId = id },
                                                onEdit = { id ->
                                                    viewModel.onEvent(ContactsEvent.SaveSearchHistory(searchText))
                                                    navController.navigate(Screen.ContactDetail.createRoute(id))
                                                    revealedContactId = null
                                                },
                                                onDeleteRequest = { c ->
                                                    contactToDelete = c
                                                    showDeleteSheet = true
                                                    revealedContactId = null
                                                },
                                                onItemClick = { id ->
                                                    viewModel.onEvent(ContactsEvent.SaveSearchHistory(searchText))
                                                    navController.navigate(Screen.ContactDetail.createRoute(id))
                                                }
                                            )
                                            Divider(color = Color(0xFFF5F5F5), thickness = 1.dp, modifier = Modifier.padding(start = 92.dp, end = 16.dp))
                                        }
                                    } else {
                                        state.contacts.forEach { (letter, contactsList) ->
                                            item {
                                                AlphabetGroupCard(
                                                    letter = letter,
                                                    contacts = contactsList,
                                                    navController = navController,
                                                    revealedContactId = revealedContactId,
                                                    onReveal = { id -> revealedContactId = id },
                                                    onEdit = { id -> navController.navigate(Screen.ContactDetail.createRoute(id)); revealedContactId = null },
                                                    onDeleteRequest = { c -> contactToDelete = c; showDeleteSheet = true; revealedContactId = null },
                                                    onItemClick = { id -> navController.navigate(Screen.ContactDetail.createRoute(id)) }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (showDeleteSheet && contactToDelete != null) {
                DeleteConfirmationSheet(
                    onDismiss = { showDeleteSheet = false },
                    onConfirm = {
                        viewModel.onEvent(ContactsEvent.DeleteContact(contactToDelete!!.id))

                        showDeleteSheet = false
                        successMessage = "User is deleted!"
                    }
                )
            }
            BottomSuccessMessage(
                isVisible = successMessage != null,
                message = successMessage ?: ""
            )
        }
    }
}

@Composable
fun SearchHistoryView(
    history: List<String>,
    onClearAll: () -> Unit,
    onRemoveItem: (String) -> Unit,
    onItemClick: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .background(Color(0xFFF5F5F5))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "SEARCH HISTORY",
                style = MaterialTheme.typography.labelMedium,
                color = Color.Gray,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Clear All",
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFF0075FF),
                modifier = Modifier.clickable { onClearAll() }
            )
        }

        LazyColumn {
            items(history) { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White, shape = RoundedCornerShape(8.dp))
                        .padding(vertical = 12.dp, horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f).clickable { onItemClick(item) },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item,
                            fontSize = 16.sp,
                            color = Color.Black
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Remove",
                        tint = Color.Gray,
                        modifier = Modifier
                            .size(20.dp)
                            .clickable { onRemoveItem(item) }
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun NoResultView() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .background(Color(0xFFE0E0E0), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "No Result",
                tint = Color.White,
                modifier = Modifier.size(48.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "No Results",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "The user you are looking for could not be found.",
            fontSize = 14.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 32.dp)
        )
    }
}

@Composable
fun AlphabetGroupCard(
    letter: Char,
    contacts: List<Contact>,
    navController: NavController,
    revealedContactId: String?,
    onReveal: (String) -> Unit,
    onEdit: (String) -> Unit,
    onDeleteRequest: (Contact) -> Unit,
    onItemClick: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
        ) {
            Text(
                text = letter.toString(),
                modifier = Modifier.padding(horizontal = 20.dp),
                color = Color(0xFFBDBDBD),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Divider(color = Color(0xFFEEEEEE), thickness = 1.dp, modifier = Modifier.padding(horizontal = 16.dp))

            contacts.forEachIndexed { index, contact ->
                SwipeToRevealItem(
                    contact = contact,
                    isRevealed = revealedContactId == contact.id,
                    onReveal = { onReveal(contact.id) },
                    onCollapse = { if (revealedContactId == contact.id) onReveal("") },
                    onDeleteClick = { onDeleteRequest(contact) },
                    onEditClick = { onEdit(contact.id) },
                    onClick = { onItemClick(contact.id) }
                )

                if (index < contacts.size - 1) {
                    Divider(color = Color(0xFFF5F5F5), thickness = 1.dp, modifier = Modifier.padding(start = 76.dp, end = 16.dp))
                }
            }
        }
    }
}
@Composable
fun ContactListRowItem(
    contact: Contact,
    navController: NavController,
    revealedContactId: String?,
    onReveal: (String) -> Unit,
    onEdit: (String) -> Unit,
    onDeleteRequest: (Contact) -> Unit,
    onItemClick: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
    ) {
        SwipeToRevealItem(
            contact = contact,
            isRevealed = revealedContactId == contact.id,
            onReveal = { onReveal(contact.id) },
            onCollapse = { if (revealedContactId == contact.id) onReveal("") },
            onDeleteClick = { onDeleteRequest(contact) },
            onEditClick = { onEdit(contact.id) },
            onClick = { onItemClick(contact.id) }
        )
    }
}

@Composable
fun SwipeToRevealItem(
    contact: Contact,
    isRevealed: Boolean,
    onReveal: () -> Unit,
    onCollapse: () -> Unit,
    onDeleteClick: () -> Unit,
    onEditClick: () -> Unit,
    onClick: () -> Unit
) {
    var offsetX by remember { mutableFloatStateOf(0f) }
    val actionButtonWidth = 72.dp
    val maxRevealWidthPx = with(LocalDensity.current) { (actionButtonWidth * 2).toPx() }

    LaunchedEffect(isRevealed) {
        if (!isRevealed) {
            offsetX = 0f
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .background(Color.White)
    ) {
        if (offsetX < 0) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 16.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .width(actionButtonWidth)
                        .fillMaxHeight()
                        .background(Color(0xFF0075FF))
                        .clickable { onEditClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_edit_text),
                        contentDescription = "Edit",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .width(actionButtonWidth)
                        .fillMaxHeight()
                        .background(Color(0xFFFF3B30))
                        .clickable { onDeleteClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_delete),
                        contentDescription = "Delete",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .offset { IntOffset(offsetX.roundToInt(), 0) }
                .fillMaxWidth()
                .background(Color.White)
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragStart = { onReveal() },
                        onDragEnd = {
                            if (offsetX < -maxRevealWidthPx / 2) {
                                offsetX = -maxRevealWidthPx
                            } else {
                                offsetX = 0f
                                onCollapse()
                            }
                        },
                        onHorizontalDrag = { _, dragAmount ->
                            val newOffset = offsetX + dragAmount
                            offsetX = newOffset.coerceIn(-maxRevealWidthPx, 0f)
                        }
                    )
                }
        ) {
            ContactItem(contact = contact, onClick = onClick)
        }
    }
}
@Composable
fun ContactItem(contact: Contact, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .clickable { onClick() }
            .padding(vertical = 12.dp, horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (!contact.imageUrl.isNullOrEmpty()) {
            DynamicShadowImage(
                // HATA DÜZELTİLDİ: 'imageUrl' yerine 'model' yazıyoruz
                model = contact.imageUrl,
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
            )
        } else {
            Surface(
                shape = CircleShape,
                color = Color(0xFFF0F0F0),
                modifier = Modifier.size(50.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = Color.Gray
                    )
                }
            }
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(
                text = "${contact.firstName} ${contact.lastName}",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = Color.Black
            )
            if (contact.phoneNumber.isNotEmpty()) {
                Text(
                    text = contact.phoneNumber,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
            }
        }
    }
}

@Composable
fun EmptyStateView() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_no_contact),
            contentDescription = null,
            tint = Color.Unspecified,
            modifier = Modifier.size(150.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Create New Contact",
            color = Color(0xFF0075FF),
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center
        )
    }
}