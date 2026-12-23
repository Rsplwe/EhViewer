package com.ehviewer.core.ui.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.UIKit.UIImpactFeedbackGenerator
import platform.UIKit.UISelectionFeedbackGenerator

@Composable
actual fun rememberHapticFeedback(): HapticFeedback = remember { IosHapticFeedback() }

private class IosHapticFeedback : HapticFeedback {
    private val impact = UIImpactFeedbackGenerator()
    private val selection = UISelectionFeedbackGenerator()

    override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) = when (hapticFeedbackType) {
        HapticFeedbackType.MOVE -> selection.selectionChanged()
        HapticFeedbackType.START, HapticFeedbackType.END -> impact.impactOccurred()
    }
}
