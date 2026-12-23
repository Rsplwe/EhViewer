package com.ehviewer.core.ui.res

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import coil3.PlatformContext
import com.ehviewer.core.ui.res.getString
import com.ehviewer.core.ui.res.getStringArray
import com.ehviewer.core.util.Context
import dev.icerock.moko.resources.PluralsResource
import dev.icerock.moko.resources.StringResource
import dev.icerock.moko.resources.compose.localized
import dev.icerock.moko.resources.compose.pluralStringResource as mokoPluralStringResource
import dev.icerock.moko.resources.compose.stringResource as mokoStringResource
import dev.icerock.moko.resources.desc.PluralFormatted
import dev.icerock.moko.resources.desc.Resource
import dev.icerock.moko.resources.desc.ResourceFormatted
import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc

class DimenResource(
    private val default: Dp,
    private val sw600: Dp? = null,
    private val sw720Land: Dp? = null,
    private val television: Dp? = null,
) {
    // Same precedence as the Android resource qualifiers
    fun resolve(config: ScreenConfig) = sw720Land?.takeIf { config.smallestWidthDp >= 720 && config.isLandscape }
        ?: sw600?.takeIf { config.smallestWidthDp >= 600 }
        ?: television?.takeIf { config.isTelevision }
        ?: default
}

class ScreenConfig(val smallestWidthDp: Int, val isLandscape: Boolean, val isTelevision: Boolean)

@Composable
expect fun currentScreenConfig(): ScreenConfig

expect val isAdvancedBlendModeSupported: Boolean

expect fun StringDesc.resolve(context: Context): String

fun Context.getString(id: StringResource) = StringDesc.Resource(id).resolve(this)

fun Context.getString(id: StringResource, vararg args: Any) = StringDesc.ResourceFormatted(id, *args).resolve(this)

fun Context.getQuantityString(id: PluralsResource, quantity: Int, vararg args: Any) = StringDesc.PluralFormatted(id, quantity, *args).resolve(this)

@Composable
fun stringResource(id: StringResource) = mokoStringResource(id)

@Composable
fun stringResource(id: StringResource, vararg formatArgs: Any) = mokoStringResource(id, *formatArgs)

@Composable
fun pluralStringResource(id: PluralsResource, count: Int, vararg formatArgs: Any) = mokoPluralStringResource(id, count, *formatArgs)

fun stringArrayOf(vararg resources: StringResource): List<StringDesc> = resources.map { it.desc() }

fun Context.getStringArray(id: List<StringDesc>) = Array(id.size) { id[it].resolve(this) }

@Composable
fun stringArrayResource(id: List<StringDesc>) = Array(id.size) { id[it].localized() }

@Composable
@ReadOnlyComposable
fun integerArrayResource(id: IntArray) = id

@Composable
fun dimensionResource(id: DimenResource) = id.resolve(currentScreenConfig())

@Composable
@ReadOnlyComposable
fun colorResource(id: Color) = id

expect val LocalContext: ProvidableCompositionLocal<Context>

expect val Context.platformContext: PlatformContext
