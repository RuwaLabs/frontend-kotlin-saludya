package pe.edu.upc.saludya.main

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import pe.edu.upc.saludya.features.checkin.presentation.navigation.checkInNavGraph
import pe.edu.upc.saludya.features.configuration.presentation.navigation.configurationNavGraph
import pe.edu.upc.saludya.features.home.presentation.navigation.homeNavGraph
import pe.edu.upc.saludya.features.notifications.presentation.navigation.notificationsNavGraph
import pe.edu.upc.saludya.features.patientreservations.presentation.navigation.patientReservationsNavGraph
import pe.edu.upc.saludya.navigation.HomeGraph
import pe.edu.upc.saludya.navigation.OfferAcceptedDestination
import pe.edu.upc.saludya.navigation.OfferDetailDestination
import pe.edu.upc.saludya.navigation.OfferRejectedDestination
import pe.edu.upc.saludya.navigation.navigateToAppDestination
import pe.edu.upc.saludya.features.reassignment.presentation.offerdetail.OfferDetailScreen

@Composable
fun MainScreen(onSessionEnded: () -> Unit = {}) {

    val viewModel: MainViewModel = hiltViewModel()
    val sessionEnded by viewModel.sessionEnded.collectAsState()

    LaunchedEffect(sessionEnded) {
        if (sessionEnded) {
            viewModel.expireSession()
            onSessionEnded()
        }
    }

    val navController = rememberNavController()

    Scaffold(
        bottomBar = { MainNavigationBar(navController) }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = HomeGraph,
            modifier = Modifier.padding(innerPadding)
        ) {
            homeNavGraph(navController)
            notificationsNavGraph(navController)
            patientReservationsNavGraph(navController)
            checkInNavGraph(navController)
            configurationNavGraph(navController, onSessionEnded)

            composable<OfferDetailDestination> { entry ->
                val route = entry.toRoute<OfferDetailDestination>()
                OfferDetailScreen(
                    offerId = route.offerId,
                    onBackClick = { navController.popBackStack() },
                    onAccepted = { navController.navigate(OfferAcceptedDestination) },
                    onRejected = { navController.navigate(OfferRejectedDestination) },
                    onDestinationClick = { navController.navigateToAppDestination(it) },
                )
            }
        }
    }
}