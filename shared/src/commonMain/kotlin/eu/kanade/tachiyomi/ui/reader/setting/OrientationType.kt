package eu.kanade.tachiyomi.ui.reader.setting

import androidx.compose.ui.graphics.vector.ImageVector
import com.ehviewer.core.i18n.*
import com.ehviewer.core.i18n.R
import com.ehviewer.core.ui.icons.EhIcons
import com.ehviewer.core.ui.icons.reader.Landscape
import com.ehviewer.core.ui.icons.reader.LandscapeLocked
import com.ehviewer.core.ui.icons.reader.Portrait
import com.ehviewer.core.ui.icons.reader.PortraitLocked
import com.ehviewer.core.ui.icons.reader.ScreenRotation
import dev.icerock.moko.resources.StringResource

enum class OrientationType(
    override val prefValue: Int,
    override val stringRes: StringResource,
    override val icon: ImageVector,
) : PreferenceType {
    DEFAULT(0, R.string.label_default, EhIcons.Reader.ScreenRotation),
    FREE(1, R.string.rotation_free, EhIcons.Reader.ScreenRotation),
    PORTRAIT(2, R.string.rotation_portrait, EhIcons.Reader.Portrait),
    LANDSCAPE(3, R.string.rotation_landscape, EhIcons.Reader.Landscape),
    LOCKED_PORTRAIT(4, R.string.rotation_force_portrait, EhIcons.Reader.PortraitLocked),
    LOCKED_LANDSCAPE(5, R.string.rotation_force_landscape, EhIcons.Reader.LandscapeLocked),
    REVERSE_PORTRAIT(6, R.string.rotation_reverse_portrait, EhIcons.Reader.Portrait),
    ;

    companion object {
        fun fromPreference(preference: Int): OrientationType = entries.find { it.prefValue == preference } ?: DEFAULT
    }
}
