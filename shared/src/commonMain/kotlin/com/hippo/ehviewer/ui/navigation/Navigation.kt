package com.hippo.ehviewer.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.NavOptionsBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import androidx.savedstate.read
import kotlin.io.encoding.Base64
import kotlinx.serialization.KSerializer
import kotlinx.serialization.cbor.Cbor

// A small subset of the Compose Destinations API, which has no multiplatform artifact

private const val ARGS = "args"
private val RouteEncoding = Base64.UrlSafe.withPadding(Base64.PaddingOption.ABSENT)

interface Direction {
    val route: String
}

abstract class Destination(val name: String) {
    abstract val routePattern: String
    internal abstract val hasArgs: Boolean

    @Composable
    internal abstract fun AnimatedVisibilityScope.Content(entry: NavBackStackEntry, navigator: DestinationsNavigator)
}

open class DirectionDestination(
    name: String,
    private val content: @Composable AnimatedVisibilityScope.(DestinationsNavigator) -> Unit,
) : Destination(name),
    Direction {
    final override val route get() = name
    final override val routePattern get() = name
    final override val hasArgs get() = false

    @Composable
    override fun AnimatedVisibilityScope.Content(entry: NavBackStackEntry, navigator: DestinationsNavigator) = content(navigator)
}

open class ArgsDestination<T>(
    name: String,
    private val serializer: KSerializer<T>,
    private val content: @Composable AnimatedVisibilityScope.(T, DestinationsNavigator) -> Unit,
) : Destination(name) {
    final override val routePattern get() = "$name/{$ARGS}"
    final override val hasArgs get() = true

    operator fun invoke(args: T): Direction = object : Direction {
        override val route = "$name/${RouteEncoding.encode(Cbor.encodeToByteArray(serializer, args))}"
    }

    @Composable
    override fun AnimatedVisibilityScope.Content(entry: NavBackStackEntry, navigator: DestinationsNavigator) {
        val args = remember(entry) {
            val encoded = requireNotNull(entry.arguments).read { getString(ARGS) }
            Cbor.decodeFromByteArray(serializer, RouteEncoding.decode(encoded))
        }
        content(args, navigator)
    }
}

class DestinationsNavigator(private val controller: NavController) {
    fun navigate(direction: Direction, builder: NavOptionsBuilder.() -> Unit = {}) = controller.navigate(direction.route, builder)

    fun popBackStack() = controller.popBackStack()
}

@Composable
fun NavHostController.rememberDestinationsNavigator() = remember(this) { DestinationsNavigator(this) }

@Composable
fun NavController.currentDestinationAsState(destinations: List<Destination>): State<Destination?> {
    val entry by currentBackStackEntryAsState()
    return remember(this) {
        derivedStateOf { entry?.destination?.route?.let { route -> destinations.find { it.routePattern == route } } }
    }
}

private typealias Ty = AnimatedContentTransitionScope<NavBackStackEntry>

abstract class NavHostAnimatedDestinationStyle {
    abstract val enterTransition: Ty.() -> EnterTransition
    abstract val exitTransition: Ty.() -> ExitTransition
    abstract val popEnterTransition: Ty.() -> EnterTransition
    abstract val popExitTransition: Ty.() -> ExitTransition
}

@Composable
fun DestinationsNavHost(
    destinations: List<Destination>,
    start: Direction,
    defaultTransitions: NavHostAnimatedDestinationStyle,
    navController: NavHostController,
) {
    val navigator = navController.rememberDestinationsNavigator()
    NavHost(
        navController = navController,
        startDestination = start.route,
        enterTransition = defaultTransitions.enterTransition,
        exitTransition = defaultTransitions.exitTransition,
        popEnterTransition = defaultTransitions.popEnterTransition,
        popExitTransition = defaultTransitions.popExitTransition,
    ) {
        destinations.forEach { destination ->
            composable(
                route = destination.routePattern,
                arguments = if (destination.hasArgs) [navArgument(ARGS) { type = NavType.StringType }] else [],
            ) { entry ->
                with(destination) { Content(entry, navigator) }
            }
        }
    }
}
