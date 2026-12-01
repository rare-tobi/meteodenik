package cz.utb.meteodenik.navigace

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import cz.utb.meteodenik.ui.detail.DetailObrazovka
import cz.utb.meteodenik.ui.mesta.SeznamMestObrazovka

@Composable
fun MeteoDenikNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Seznam,
        modifier = modifier
    ) {
        composable<Seznam> {
            SeznamMestObrazovka(
                onMestoKliknuto = { mestoId ->
                    navController.navigate(Detail(mestoId = mestoId)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable<Detail> {
            DetailObrazovka(
                onZpet = {
                    navController.navigateUp()
                }
            )
        }
    }
}
