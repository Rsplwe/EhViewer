package com.hippo.ehviewer.ui.settings

import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.AnnotatedString
import com.ehviewer.core.preferences.PrefDelegate
import com.ehviewer.core.ui.component.RollingNumber
import com.ehviewer.core.ui.component.rememberIntPrefSliderState
import com.ehviewer.core.ui.res.LocalContext
import com.ehviewer.core.ui.res.integerArrayResource
import com.ehviewer.core.ui.res.stringArrayResource
import com.ehviewer.core.ui.res.stringResource
import com.hippo.ehviewer.ui.navigation.DestinationsNavigator
import com.hippo.ehviewer.ui.navigation.DirectionDestination
import com.hippo.ehviewer.ui.openBrowser
import com.hippo.ehviewer.util.ProgressDialog
import dev.icerock.moko.resources.StringResource
import dev.icerock.moko.resources.desc.StringDesc
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.launch
import me.zhanghai.compose.preference.DropdownListPreference
import me.zhanghai.compose.preference.IntSliderPreference
import me.zhanghai.compose.preference.Preference
import me.zhanghai.compose.preference.SwitchPreference

@Composable
fun PreferenceHeader(
    icon: ImageVector,
    title: StringResource,
    childRoute: DirectionDestination,
    navigator: DestinationsNavigator,
) {
    Preference(
        title = { Text(text = stringResource(title)) },
        icon = { Icon(imageVector = icon, contentDescription = null) },
        onClick = { navigator.navigate(childRoute) },
    )
}

@Composable
fun Preference(title: String, summary: String? = null, onClick: () -> Unit = {}) {
    Preference(
        title = { Text(title) },
        summary = summary?.let { { Text(it) } },
        onClick = onClick,
    )
}

@Composable
fun SwitchPreference(title: String, summary: String? = null, state: MutableState<Boolean>, enabled: Boolean = true) {
    SwitchPreference(
        state = state,
        title = { Text(title) },
        summary = summary?.let { { Text(it) } },
        enabled = enabled,
    )
}

@Composable
fun IntSliderPreference(maxValue: Int, minValue: Int = 0, step: Int = maxValue - minValue - 1, title: String, summary: String? = null, pref: PrefDelegate<Int>, enabled: Boolean = true, display: (Int) -> Int = { it }) {
    val state = rememberIntPrefSliderState(pref, minValue..maxValue, step)
    IntSliderPreference(
        state = state,
        title = { Text(title) },
        enabled = enabled,
        summary = summary?.let { { Text(it) } },
        valueText = {
            RollingNumber(
                number = display(state.value),
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.bodyLarge,
                length = 5,
            )
        },
    )
}

@Composable
fun UrlPreference(title: String, url: String) = with(LocalContext.current) {
    Preference(title, url) { openBrowser(url) }
}

@Composable
fun HtmlPreference(title: String, summary: AnnotatedString? = null, onClick: () -> Unit = {}) {
    Preference(
        title = { Text(title) },
        summary = summary?.let { { Text(summary) } },
        onClick = onClick,
    )
}

@Composable
fun SimpleMenuPreferenceInt(title: String, summary: String? = null, entry: List<StringDesc>, entryValueRes: IntArray, state: MutableState<Int>) {
    val entryArray = stringArrayResource(id = entry)
    val valuesArray = integerArrayResource(id = entryValueRes)
    check(entryArray.size == valuesArray.size)
    val map = remember {
        val iter = entryArray.iterator()
        valuesArray.associateWith { iter.next() }
    }
    DropdownListPreference(
        state = state,
        items = map,
        title = { Text(title) },
        summary = { Text(summary ?: map[state.value].orEmpty()) },
    )
}

@Composable
fun WorkPreference(title: String, summary: String? = null, work: suspend CoroutineScope.() -> Unit) {
    val coroutineScope = rememberCoroutineScope { Dispatchers.IO }
    var completed by remember { mutableStateOf(true) }
    if (!completed) {
        ProgressDialog()
    }
    Preference(title = title, summary = summary) {
        completed = false
        coroutineScope.launch(block = work).invokeOnCompletion { completed = true }
    }
}

/**
 * [select] is expected to show some system interface and return the result, [work] processes it.
 */
@Composable
fun <T> LauncherPreference(title: String, summary: String? = null, select: suspend () -> T, work: suspend CoroutineScope.(T) -> Unit) {
    val coroutineScope = rememberCoroutineScope { Dispatchers.IO }
    var completed by remember { mutableStateOf(true) }
    if (!completed) {
        ProgressDialog()
    }
    Preference(title = title, summary = summary) {
        coroutineScope.launch {
            val result = select()
            completed = false
            work(result)
        }.invokeOnCompletion { completed = true }
    }
}
