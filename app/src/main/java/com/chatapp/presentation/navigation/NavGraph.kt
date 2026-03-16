package com.chatapp.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.chatapp.presentation.auth.AuthViewModel
import com.chatapp.presentation.auth.LoginScreen
import com.chatapp.presentation.auth.RegisterScreen
import com.chatapp.presentation.chat.ChatScreen
import com.chatapp.presentation.contacts.ContactsScreen
import com.chatapp.presentation.conversations.ConversationsScreen
import com.chatapp.presentation.groups.CreateGroupScreen
import com.chatapp.presentation.profile.ProfileScreen

object Route {
    const val LOGIN        = "login"
    const val REGISTER     = "register"
    const val CONVERSATIONS= "conversations"
    const val CHAT         = "chat/{conversationId}/{recipientId}/{isGroup}"
    const val CONTACTS     = "contacts"
    const val PROFILE      = "profile"
    const val CREATE_GROUP = "createGroup"

    fun chat(convId: String, recipientId: String, isGroup: Boolean) =
        "chat/$convId/$recipientId/$isGroup"
}

@Composable
fun NavGraph() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = hiltViewModel()
    val isLoggedIn by authViewModel.isLoggedIn.collectAsStateWithLifecycle()

    NavHost(
        navController    = navController,
        startDestination = if (isLoggedIn) Route.CONVERSATIONS else Route.LOGIN
    ) {
        composable(Route.LOGIN) {
            LoginScreen(
                onNavigateToRegister    = { navController.navigate(Route.REGISTER) },
                onLoginSuccess          = {
                    navController.navigate(Route.CONVERSATIONS) {
                        popUpTo(Route.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        composable(Route.REGISTER) {
            RegisterScreen(
                onNavigateToLogin       = { navController.popBackStack() },
                onRegisterSuccess       = {
                    navController.navigate(Route.CONVERSATIONS) {
                        popUpTo(Route.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        composable(Route.CONVERSATIONS) {
            ConversationsScreen(
                onNavigateToChat     = { convId, uid, isGroup ->
                    navController.navigate(Route.chat(convId, uid, isGroup))
                },
                onNavigateToContacts = { navController.navigate(Route.CONTACTS) },
                onNavigateToProfile  = { navController.navigate(Route.PROFILE) },
                onNavigateToGroup    = { navController.navigate(Route.CREATE_GROUP) }
            )
        }

        composable(
            route = Route.CHAT,
            arguments = listOf(
                navArgument("conversationId") { type = NavType.StringType },
                navArgument("recipientId")    { type = NavType.StringType },
                navArgument("isGroup")        { type = NavType.BoolType  }
            )
        ) { backStack ->
            val convId      = backStack.arguments?.getString("conversationId") ?: ""
            val recipientId = backStack.arguments?.getString("recipientId")    ?: ""
            val isGroup     = backStack.arguments?.getBoolean("isGroup")       ?: false
            ChatScreen(
                conversationId = convId,
                recipientId    = recipientId,
                isGroup        = isGroup,
                onBack         = { navController.popBackStack() }
            )
        }

        composable(Route.CONTACTS) {
            ContactsScreen(
                onStartChat = { uid ->
                    // Conversation ID will be resolved by ViewModel
                    navController.navigate(Route.chat("", uid, false))
                },
                onBack      = { navController.popBackStack() }
            )
        }

        composable(Route.PROFILE) {
            ProfileScreen(
                onLogout = {
                    navController.navigate(Route.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onBack   = { navController.popBackStack() }
            )
        }

        composable(Route.CREATE_GROUP) {
            CreateGroupScreen(
                onGroupCreated = { convId ->
                    navController.navigate(Route.chat(convId, "", true)) {
                        popUpTo(Route.CONVERSATIONS)
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }
    }
}
