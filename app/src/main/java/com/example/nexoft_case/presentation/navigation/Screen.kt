package com.example.nexoft_case.presentation.navigation

sealed class Screen(val route: String) {
    object ContactsList : Screen("contacts_list")
    object ContactDetail : Screen("contact_detail/{contactId}") {
        fun createRoute(contactId: String) = "contact_detail/$contactId"
    }
    object AddContact : Screen("add_contact")
}