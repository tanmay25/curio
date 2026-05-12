package com.curio.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.curio.app.ui.admin.AdminChangePinScreen
import com.curio.app.ui.admin.AdminChildProfileScreen
import com.curio.app.ui.admin.AdminDashboardScreen
import com.curio.app.ui.admin.AdminLoginScreen
import com.curio.app.ui.admin.AdminUsageConfigScreen
import com.curio.app.ui.admin.AdminVoiceConfigScreen
import com.curio.app.ui.admin.ConversationLogScreen
import com.curio.app.ui.admin.ProviderConfigScreen
import com.curio.app.ui.admin.SafetyConfigScreen
import com.curio.app.ui.kids.ChatScreen
import com.curio.app.ui.kids.HomeScreen
import com.curio.app.ui.kids.SubjectSelectionScreen
import com.curio.app.ui.theme.CurioTheme
import com.curio.app.util.NavRoutes
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CurioTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val navController = rememberNavController()
                    NavHost(
                        navController = navController,
                        startDestination = NavRoutes.HOME
                    ) {
                        composable(NavRoutes.HOME) {
                            HomeScreen(
                                onStartChat = { navController.navigate(NavRoutes.SUBJECT_SELECTION) },
                                onAdminAccess = { navController.navigate(NavRoutes.ADMIN_LOGIN) }
                            )
                        }
                        composable(NavRoutes.SUBJECT_SELECTION) {
                            SubjectSelectionScreen(
                                onSubjectSelected = { subject ->
                                    navController.navigate(NavRoutes.chatRoute(subject.name))
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(
                            route = NavRoutes.CHAT,
                            arguments = listOf(
                                navArgument("subject") { type = NavType.StringType }
                            )
                        ) {
                            ChatScreen(
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(NavRoutes.ADMIN_LOGIN) {
                            AdminLoginScreen(
                                onLoginSuccess = {
                                    navController.navigate(NavRoutes.ADMIN_DASHBOARD) {
                                        popUpTo(NavRoutes.ADMIN_LOGIN) { inclusive = true }
                                    }
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(NavRoutes.ADMIN_DASHBOARD) {
                            AdminDashboardScreen(
                                onProviderConfig = { navController.navigate(NavRoutes.ADMIN_PROVIDER_CONFIG) },
                                onSafetyConfig = { navController.navigate(NavRoutes.ADMIN_SAFETY_CONFIG) },
                                onConversationLog = { navController.navigate(NavRoutes.ADMIN_CONVERSATION_LOG) },
                                onChangePin = { navController.navigate(NavRoutes.ADMIN_CHANGE_PIN) },
                                onVoiceConfig = { navController.navigate(NavRoutes.ADMIN_VOICE_CONFIG) },
                                onUsageConfig = { navController.navigate(NavRoutes.ADMIN_USAGE_CONFIG) },
                                onChildProfile = { navController.navigate(NavRoutes.ADMIN_CHILD_PROFILE) },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(NavRoutes.ADMIN_PROVIDER_CONFIG) {
                            ProviderConfigScreen(
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(NavRoutes.ADMIN_SAFETY_CONFIG) {
                            SafetyConfigScreen(
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(NavRoutes.ADMIN_CONVERSATION_LOG) {
                            ConversationLogScreen(
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(NavRoutes.ADMIN_CHANGE_PIN) {
                            AdminChangePinScreen(
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(NavRoutes.ADMIN_VOICE_CONFIG) {
                            AdminVoiceConfigScreen(
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(NavRoutes.ADMIN_USAGE_CONFIG) {
                            AdminUsageConfigScreen(
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(NavRoutes.ADMIN_CHILD_PROFILE) {
                            AdminChildProfileScreen(
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
