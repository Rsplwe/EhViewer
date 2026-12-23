package moe.tarsin

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import com.ehviewer.core.ui.res.getString
import com.ehviewer.core.util.Context
import com.hippo.ehviewer.ui.MainActivity
import com.hippo.ehviewer.ui.navigation.DestinationsNavigator
import com.hippo.ehviewer.ui.navigation.Direction
import dev.icerock.moko.resources.StringResource

context(nav: DestinationsNavigator)
fun navigate(direction: Direction) = nav.navigate(direction)

context(ctx: Context)
fun string(id: StringResource) = ctx.getString(id)

context(ctx: Context)
fun string(id: StringResource, vararg args: Any) = ctx.getString(id, *args)

context(activity: MainActivity)
fun tip(message: String, useToast: Boolean = false) = activity.showTip(message, useToast)

context(_: MainActivity)
fun tip(id: StringResource, useToast: Boolean = false) = tip(string(id), useToast)

context(state: SnackbarHostState)
suspend fun snackbar(message: String, actionLabel: String? = null, withDismissAction: Boolean = false, duration: SnackbarDuration = if (actionLabel == null) SnackbarDuration.Short else SnackbarDuration.Indefinite) = state.showSnackbar(message, actionLabel, withDismissAction, duration)
