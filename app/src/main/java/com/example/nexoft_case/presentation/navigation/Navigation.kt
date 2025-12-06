package com.example.nexoft_case.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.nexoft_case.presentation.add_contact.AddContactScreen // Import etmeyi unutma
import com.example.nexoft_case.presentation.contact_detail.ContactDetailScreen
import com.example.nexoft_case.presentation.contacts.ContactsScreen

@Composable
fun Navigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.ContactsList.route // Uygulama buradan başlar
    ) {
        // 1. Ana Liste Ekranı
        composable(route = Screen.ContactsList.route) {
            ContactsScreen(navController = navController)
        }

        composable(route = Screen.ContactDetail.route) {
            ContactDetailScreen(navController = navController)
        }

        // 3. Ekleme Ekranı (BURAYI GÜNCELLEMELİSİN)
        composable(route = Screen.AddContact.route) {
            // Artık AddContactScreen hazır olduğu için buraya bağlıyoruz
            AddContactScreen(navController = navController)
        }
    }
}