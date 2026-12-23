package eu.kanade.tachiyomi.ui.reader.setting

import androidx.compose.ui.graphics.vector.ImageVector
import dev.icerock.moko.resources.StringResource

interface PreferenceType {
    val prefValue: Int

    val stringRes: StringResource

    val icon: ImageVector
}
