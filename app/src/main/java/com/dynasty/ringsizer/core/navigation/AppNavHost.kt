package com.dynasty.ringsizer.core.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.dynasty.ringsizer.core.common.sizing.MeasureMethod
import com.dynasty.ringsizer.features.calibration.presentation.CalibrationDoneScreen
import com.dynasty.ringsizer.features.calibration.presentation.CalibrationScreen
import com.dynasty.ringsizer.features.home.presentation.HomeScreen
import com.dynasty.ringsizer.features.measure.presentation.MatchRingScreen
import com.dynasty.ringsizer.features.measure.presentation.PaperStripMeasureScreen
import com.dynasty.ringsizer.features.measure.presentation.PaperStripStepsScreen
import com.dynasty.ringsizer.features.onboarding.presentation.WelcomeScreen
import com.dynasty.ringsizer.features.result.presentation.ResultScreen
import com.dynasty.ringsizer.features.saved.presentation.people.PeopleScreen
import com.dynasty.ringsizer.features.saved.presentation.profileedit.ProfileEditScreen
import com.dynasty.ringsizer.features.saved.presentation.savedsizes.SavedSizesScreen
import com.dynasty.ringsizer.features.saved.presentation.sizedetail.SizeDetailScreen
import com.dynasty.ringsizer.features.settings.presentation.about.AboutScreen
import com.dynasty.ringsizer.features.settings.presentation.export.ExportScreen
import com.dynasty.ringsizer.features.settings.presentation.settings.SettingsScreen
import com.dynasty.ringsizer.features.tools.domain.model.GuideArticles
import com.dynasty.ringsizer.features.tools.presentation.converter.ConverterScreen
import com.dynasty.ringsizer.features.tools.presentation.giftmode.GiftModeScreen
import com.dynasty.ringsizer.features.tools.presentation.guideandtools.GuideAndToolsScreen
import com.dynasty.ringsizer.features.tools.presentation.guidearticle.GuideArticleScreen
import com.dynasty.ringsizer.features.tools.presentation.widthguide.WidthGuideScreen

@Composable
fun AppNavHost(
    startDestination: Route,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable<Route.Welcome> {
            WelcomeScreen(
                onNavigateToCalibration = {
                    navController.navigate(
                        Route.Calibration(source = CalibrationSource.ONBOARDING)
                    )
                },
                onNavigateToHome = {
                    navController.navigate(Route.Home) {
                        popUpTo<Route.Welcome> { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable<Route.Calibration> { backStackEntry ->
            val route = backStackEntry.toRoute<Route.Calibration>()
            CalibrationScreen(
                source = route.source,
                onBackClick = { navController.popBackStack() },
                onFinished = { reference, pxPerMm ->
                    navController.navigate(
                        Route.CalibrationDone(
                            reference = reference,
                            source = route.source,
                            pxPerMm = pxPerMm
                        )
                    ) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable<Route.CalibrationDone> { backStackEntry ->
            val route = backStackEntry.toRoute<Route.CalibrationDone>()
            CalibrationDoneScreen(
                reference = route.reference,
                pxPerMm = route.pxPerMm,
                onContinueClick = {
                    when (route.source) {
                        CalibrationSource.ONBOARDING -> {
                            navController.navigate(Route.Home) {
                                popUpTo<Route.Welcome> { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                        else -> {
                            navController.popBackStack<Route.Calibration>(inclusive = true)
                        }
                    }
                },
                onRecalibrateClick = {
                    navController.popBackStack()
                }
            )
        }

        composable<Route.Home> {
            HomeScreen(
                onSettingsClick = {
                    navController.navigate(Route.Settings)
                },
                onCalibrateClick = {
                    navController.navigate(
                        Route.Calibration(source = CalibrationSource.HOME)
                    )
                },
                onSavedSizeClick = { id ->
                    navController.navigate(Route.SizeDetail(id))
                },
                onMatchRingClick = {
                    navController.navigate(Route.MatchRing)
                },
                onPaperStripClick = { skipSteps ->
                    if (skipSteps) {
                        navController.navigate(Route.PaperStripMeasure)
                    } else {
                        navController.navigate(Route.PaperStripSteps)
                    }
                },
                onSavedSizesClick = {
                    navController.navigate(Route.SavedSizes)
                },
                onGiftModeClick = {
                    navController.navigate(Route.GiftMode)
                },
                onGuideClick = {
                    navController.navigate(Route.GuideAndTools)
                }
            )
        }

        composable<Route.MatchRing> {
            MatchRingScreen(
                onBackClick = { navController.popBackStack() },
                onSeeResult = { diameterMm, isCalibrated ->
                    navController.navigate(
                        Route.Result(
                            diameterMm = diameterMm,
                            isCalibrated = isCalibrated,
                            method = MeasureMethod.MATCH_RING
                        )
                    )
                },
                onCalibrateClick = {
                    navController.navigate(
                        Route.Calibration(source = CalibrationSource.HOME)
                    )
                }
            )
        }

        composable<Route.PaperStripSteps> {
            PaperStripStepsScreen(
                onBackClick = { navController.popBackStack() },
                onReadyClick = {
                    navController.navigate(Route.PaperStripMeasure)
                }
            )
        }

        composable<Route.PaperStripMeasure> {
            PaperStripMeasureScreen(
                onBackClick = { navController.popBackStack() },
                onHowToClick = {
                    val popped = navController.popBackStack<Route.PaperStripSteps>(
                        inclusive = false
                    )
                    if (!popped) {
                        navController.navigate(Route.PaperStripSteps)
                    }
                },
                onSeeResult = { diameterMm, isCalibrated ->
                    navController.navigate(
                        Route.Result(
                            diameterMm = diameterMm,
                            isCalibrated = isCalibrated,
                            method = MeasureMethod.PAPER_STRIP
                        )
                    )
                },
                onCalibrateClick = {
                    navController.navigate(
                        Route.Calibration(source = CalibrationSource.HOME)
                    )
                }
            )
        }

        composable<Route.Result> { backStackEntry ->
            val route = backStackEntry.toRoute<Route.Result>()
            ResultScreen(
                diameterMm = route.diameterMm,
                isCalibrated = route.isCalibrated,
                method = route.method,
                onCloseClick = {
                    navController.popBackStack<Route.Home>(inclusive = false)
                },
                onShareClick = { data ->
                    navController.navigate(Route.Export.forInline(data))
                },
                onSnackbarViewClick = { sizeId ->
                    navController.navigate(Route.SizeDetail(sizeId))
                }
            )
        }

        composable<Route.SavedSizes> {
            SavedSizesScreen(
                onBackClick = { navController.popBackStack() },
                onSizeClick = { sizeId ->
                    navController.navigate(Route.SizeDetail(sizeId))
                },
                onPeopleClick = {
                    navController.navigate(Route.People)
                },
                onExportClick = { ids ->
                    navController.navigate(Route.Export.forSavedIds(ids))
                },
                onMeasureNowClick = {
                    navController.navigate(Route.Home) {
                        popUpTo<Route.Home> { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable<Route.SizeDetail> { backStackEntry ->
            val route = backStackEntry.toRoute<Route.SizeDetail>()
            SizeDetailScreen(
                sizeId = route.sizeId,
                onBackClick = { navController.popBackStack() },
                onMeasureAgainClick = { method ->
                    when (method) {
                        MeasureMethod.MATCH_RING -> {
                            navController.navigate(Route.MatchRing)
                        }
                        MeasureMethod.PAPER_STRIP -> {
                            navController.navigate(Route.PaperStripMeasure)
                        }
                    }
                },
                onShareClick = {
                    navController.navigate(Route.Export.forSingleSaved(route.sizeId))
                }
            )
        }

        composable<Route.People> {
            PeopleScreen(
                onBackClick = { navController.popBackStack() },
                onPersonClick = { personId ->
                    navController.navigate(Route.ProfileEdit(personId))
                },
                onAddPersonClick = {
                    navController.navigate(Route.ProfileEdit(null))
                }
            )
        }

        composable<Route.ProfileEdit> { backStackEntry ->
            val route = backStackEntry.toRoute<Route.ProfileEdit>()
            ProfileEditScreen(
                personId = route.personId,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable<Route.GiftMode> {
            GiftModeScreen(
                onBackClick = { navController.popBackStack() },
                onMeasureRingClick = {
                    navController.navigate(Route.MatchRing)
                },
                onSecretGuideClick = {
                    navController.navigate(
                        Route.GuideArticle(GuideArticles.ID_SECRET_SIZE)
                    )
                }
            )
        }

        composable<Route.GuideAndTools> {
            GuideAndToolsScreen(
                onBackClick = { navController.popBackStack() },
                onGuideClick = { articleId ->
                    navController.navigate(Route.GuideArticle(articleId))
                },
                onConverterClick = {
                    navController.navigate(Route.Converter)
                },
                onWidthGuideClick = {
                    navController.navigate(Route.WidthGuide)
                }
            )
        }

        composable<Route.GuideArticle> { backStackEntry ->
            val route = backStackEntry.toRoute<Route.GuideArticle>()
            GuideArticleScreen(
                articleId = route.articleId,
                onBackClick = { navController.popBackStack() },
                onRelatedClick = { articleId ->
                    navController.navigate(Route.GuideArticle(articleId))
                },
                onMeasureNowClick = {
                    navController.navigate(Route.Home) {
                        popUpTo<Route.Home> { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable<Route.Converter> {
            ConverterScreen(
                onBackClick = { navController.popBackStack() }
            )
        }

        composable<Route.WidthGuide> {
            WidthGuideScreen(
                onBackClick = { navController.popBackStack() }
            )
        }

        composable<Route.Export> { backStackEntry ->
            val route = backStackEntry.toRoute<Route.Export>()
            ExportScreen(
                sizeIds = route.sizeIds,
                inlineResult = route.toInlineResultData(),
                onBackClick = { navController.popBackStack() }
            )
        }

        composable<Route.Settings> {
            SettingsScreen(
                onBackClick = { navController.popBackStack() },
                onNavigateToCalibration = {
                    navController.navigate(
                        Route.Calibration(source = CalibrationSource.SETTINGS)
                    )
                },
                onNavigateToAbout = {
                    navController.navigate(Route.About)
                }
            )
        }

        composable<Route.About> {
            AboutScreen(
                onBackClick = { navController.popBackStack() }
            )
        }

        composable<Route.Placeholder> { backStackEntry ->
            val route = backStackEntry.toRoute<Route.Placeholder>()
            PlaceholderScreen(
                title = route.title,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}

@Composable
private fun PlaceholderScreen(
    title: String,
    onBackClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onBackClick,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.onBackground,
                contentColor = MaterialTheme.colorScheme.background
            )
        ) {
            Text(text = "Back")
        }
    }
}