package com.ehviewer.core.ui.util

import androidx.compose.ui.Modifier

/**
 * Prevents system gestures from intercepting touches within the element.
 */
expect fun Modifier.excludeSystemGesture(): Modifier
