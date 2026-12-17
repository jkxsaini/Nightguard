package com.example.nightguard.navigation

import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.nightguard.screens.*

@Composable
fun NightguardNavHost(navController: NavHostController) {
    val context = LocalContext.current

    fun openDialer(phoneNumber: String) {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phoneNumber"))
        context.startActivity(intent)
    }

    NavHost(navController = navController, startDestination = "Main") {
        composable("Main") {
            MainScreen(
                onShareLocationClick = { contact ->
                    val encodedContact = Uri.encode(contact)
                    navController.navigate("Tracking/$encodedContact")
                },
                onFakeCallClick = { navController.navigate("FakeCall") },
                onNavigateToProfile = { navController.navigate("UserProfile") },
                onEmergencyShake = { navController.navigate("AlarmScreen") }
            )
        }

        composable(
            route = "Tracking/{contactName}",
            arguments = listOf(navArgument("contactName") { type = NavType.StringType })
        ) { backStackEntry ->
            val contactName = backStackEntry.arguments?.getString("contactName") ?: "Mama"
            TrackingScreen(
                contactName = contactName,
                onStopTracking = { navController.popBackStack() },
                onFakeCallClick = { navController.navigate("FakeCall") },
                onPoliceCallClick = { openDialer("110") },
                onSosClick = {
                    val encodedContact = Uri.encode(contactName)
                    navController.navigate("SOS/$encodedContact")
                },
                onShakeTriggered = { navController.navigate("AlarmScreen") }
            )
        }

        composable("FakeCall") {
            FakeCallScreen(
                onAcceptCall = { navController.popBackStack() },
                onDeclineCall = { navController.popBackStack() }
            )
        }

        composable(
            route = "SOS/{contactName}",
            arguments = listOf(navArgument("contactName") { type = NavType.StringType })
        ) { backStackEntry ->
            val contactName = backStackEntry.arguments?.getString("contactName") ?: "Mama"
            SOSScreen(
                contactName = contactName,
                onFalseAlarmClick = { navController.popBackStack() },
                onSafeClick = { navController.popBackStack("Main", inclusive = false) },
                onPoliceClick = { openDialer("110") }
            )
        }

        composable("AlarmScreen") {
            AlarmScreen(
                onFalseAlarmClick = { navController.popBackStack() },
                onSafeClick = { navController.popBackStack() },
                onPoliceClick = { openDialer("110") },
                onTimeout = {
                    navController.popBackStack()
                    navController.navigate("SOS/Mama")
                }
            )
        }

        composable("UserProfile") {
            UserProfileScreen(onBackToHome = { navController.popBackStack() })
        }
    }
}