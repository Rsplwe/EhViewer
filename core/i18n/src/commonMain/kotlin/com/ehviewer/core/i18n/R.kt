package com.ehviewer.core.i18n

// Classes named R are dropped when packaging Android libraries, so this has to be an alias
typealias R = I18nResources

object I18nResources {
    val string = MR.strings
    val plurals = MR.plurals
}
