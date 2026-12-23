package com.hippo.ehviewer.ui.reader

import androidx.compose.material3.SnackbarHostState
import com.ehviewer.core.model.GalleryInfo
import com.ehviewer.core.util.Context
import com.hippo.ehviewer.gallery.Page
import com.hippo.ehviewer.gallery.PageLoader

context(_: SnackbarHostState, ctx: Context, _: PageLoader)
expect suspend fun shareImage(page: Page, info: GalleryInfo? = null)

context(_: SnackbarHostState, ctx: Context, _: PageLoader)
expect suspend fun copy(page: Page)

context(_: SnackbarHostState, ctx: Context, loader: PageLoader)
expect suspend fun save(page: Page)

context(_: SnackbarHostState, _: Context, loader: PageLoader)
expect suspend fun saveTo(page: Page)
