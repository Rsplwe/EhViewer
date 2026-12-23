package com.ehviewer.core.ui.util

import androidx.compose.runtime.Composable
import platform.UIKit.UIInterfaceOrientationMask
import platform.UIKit.UIInterfaceOrientationMaskAll
import platform.UIKit.UIViewController

@Composable
actual fun rememberSystemUiController(): SystemUiController = IosSystemUiController

/**
 * Holds what the root view controller has to report to the system. That one is written in Swift, as
 * Kotlin can't override members declared in Objective-C categories.
 */
object IosSystemUiController : SystemUiController {
    var rootViewController: UIViewController? = null
        private set
    private var onChange: () -> Unit = {}

    fun attach(controller: UIViewController, onChange: () -> Unit) {
        rootViewController = controller
        this.onChange = onChange
    }

    // System bars can always be revealed by swiping on iOS
    override var showTransientSystemBarsBySwipe = true

    override var isStatusBarVisible = true
        set(value) {
            field = value
            onChange()
        }

    override var isNavigationBarVisible = true
        set(value) {
            field = value
            onChange()
        }

    override var statusBarDarkContentEnabled = true
        set(value) {
            field = value
            onChange()
        }

    var supportedOrientations: UIInterfaceOrientationMask = UIInterfaceOrientationMaskAll
        set(value) {
            field = value
            onChange()
        }

    /**
     * Covers the content in the app switcher.
     */
    var hideContentWhenInactive = false
}
