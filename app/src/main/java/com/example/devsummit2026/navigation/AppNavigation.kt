package com.example.devsummit2026.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.devsummit2026.ui.adaptive.AdaptiveScreen
import com.example.devsummit2026.ui.appfunctions.AppFunctionsScreen
import com.example.devsummit2026.ui.crashlytics.CrashlyticsMemoryScreen
import com.example.devsummit2026.ui.cronet.CronetUploadScreen
import com.example.devsummit2026.ui.features.AiFeatureListScreen
import com.example.devsummit2026.ui.features.ComposeFeatureListScreen
import com.example.devsummit2026.ui.features.FeatureListScreen
import com.example.devsummit2026.ui.features.SecurityFeatureListScreen
import com.example.devsummit2026.ui.framepacing.FramePacingComparisonScreen
import com.example.devsummit2026.ui.graphics.GraphicsAllInOneScreen
import com.example.devsummit2026.ui.home.HomeScreen
import com.example.devsummit2026.ui.litert.ImageClassificationScreen
import com.example.devsummit2026.ui.litert.LiteRtScreen
import com.example.devsummit2026.ui.litert.MeetBackgroundScreen
import com.example.devsummit2026.ui.location.OneTimeLocationScreen
import com.example.devsummit2026.ui.mlkit.TextRecognitionScreen
import com.example.devsummit2026.ui.pay.GooglePayDemoScreen
import com.example.devsummit2026.ui.qwen.QwenChatScreen
import com.example.devsummit2026.ui.qwenagent.QwenAgentScreen
import com.example.devsummit2026.ui.security.DeveloperVerificationScreen
import com.example.devsummit2026.ui.security.PlayIntegrityScreen
import com.example.devsummit2026.ui.security.SecurityFeaturesScreen
import com.example.devsummit2026.ui.security.SmsOtpComparisonScreen
import com.example.devsummit2026.ui.state.DerivedVsComputedStateScreen
import com.example.devsummit2026.ui.tracing.TracingBenchmarkScreen

@Composable
fun AppNavigation(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.FeatureList.route,
        modifier = modifier
    ) {
        // Home: Simple Categories List (AI, Compose, Security, Tracing)
        composable(Screen.FeatureList.route) {
            FeatureListScreen(
                onCategoryClick = { category ->
                    navController.navigate(category.route)
                }
            )
        }

        // Category 1: AI Features List
        composable(Screen.AiFeatures.route) {
            AiFeatureListScreen(
                onItemClick = { item ->
                    navController.navigate(item.route)
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        // Category 2: Compose Concepts List
        composable(Screen.ComposeFeatures.route) {
            ComposeFeatureListScreen(
                onItemClick = { item ->
                    navController.navigate(item.route)
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        // Compose Screen: Live Width/Height & Responsive List-to-Grid on Rotation
        composable(Screen.AdaptiveMediaQuery.route) {
            AdaptiveScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        // Compose Screen: UI Frame Pacing & JankStats
        composable(Screen.FramePacing.route) {
            FramePacingComparisonScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        // Compose Graphics Lab (All-in-One)
        composable(Screen.GraphicsAllInOne.route) {
            GraphicsAllInOneScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        // Compose State: Derived vs Computed State
        composable(Screen.DerivedVsComputedState.route) {
            DerivedVsComputedStateScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        // AI Feature Screens
        composable(Screen.Chat.route) {
            HomeScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.AppFunctions.route) {
            AppFunctionsScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.TextRecognition.route) {
            TextRecognitionScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.LiteRt.route) {
            LiteRtScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onItemClick = { route ->
                    navController.navigate(route)
                }
            )
        }

        composable(Screen.ImageClassification.route) {
            ImageClassificationScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.MeetBackgrounds.route) {
            MeetBackgroundScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.QwenChat.route) {
            QwenChatScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.QwenAgent.route) {
            QwenAgentScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        // Category 3: Security & Privacy Features List
        composable(Screen.SecurityFeaturesList.route) {
            SecurityFeatureListScreen(
                onItemClick = { item ->
                    navController.navigate(item.route)
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        // Subcategory: Advanced Protection Screen
        composable(Screen.SecurityFeatures.route) {
            SecurityFeaturesScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        // Subcategory: Play Integrity API Screen
        composable(Screen.PlayIntegrity.route) {
            PlayIntegrityScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        // Subcategory: SMS OTP: Old vs New Approach Screen
        composable(Screen.SmsVerification.route) {
            SmsOtpComparisonScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        // Subcategory: Developer Verification Screen
        composable(Screen.DeveloperVerification.route) {
            DeveloperVerificationScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        // Subcategory: Modern Privacy & One-Time Location Screen
        composable(Screen.OneTimeLocation.route) {
            OneTimeLocationScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        // Subcategory: Cronet & QUIC Connection Migration Screen
        composable(Screen.CronetUpload.route) {
            CronetUploadScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        // Performance & Coroutine Tracing Lab Screen
        composable(Screen.TracingBenchmark.route) {
            TracingBenchmarkScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        // Crashlytics Memory Lab Screen
        composable(Screen.CrashlyticsMemory.route) {
            CrashlyticsMemoryScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        // Google Pay Checkout Demo Screen
        composable(Screen.GooglePayDemo.route) {
            GooglePayDemoScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}
