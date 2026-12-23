package com.hippo.ehviewer.ktbuilder

import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.disk.DiskCache
import coil3.request.ImageRequest
import com.ehviewer.core.model.GalleryInfo
import com.ehviewer.core.model.GalleryPreview
import com.ehviewer.core.ui.res.platformContext
import com.ehviewer.core.util.Context
import com.hippo.ehviewer.coil.ehPreview
import com.hippo.ehviewer.coil.ehUrl
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

context(ctx: Context)
inline fun imageRequest(preview: GalleryPreview, builder: ImageRequest.Builder.() -> Unit = {}) = ImageRequest.Builder(ctx.platformContext).ehPreview(preview).apply(builder).build()
context(ctx: Context)
inline fun imageRequest(info: GalleryInfo, builder: ImageRequest.Builder.() -> Unit = {}) = ImageRequest.Builder(ctx.platformContext).ehUrl(info).apply(builder).build()
context(ctx: Context)
inline fun imageRequest(builder: ImageRequest.Builder.() -> Unit = {}) = ImageRequest.Builder(ctx.platformContext).apply(builder).build()
inline fun diskCache(builder: DiskCache.Builder.() -> Unit) = DiskCache.Builder().apply(builder).build()
inline fun Context.imageLoader(builder: ImageLoader.Builder.() -> Unit) = ImageLoader.Builder(platformContext).apply(builder).build()
suspend fun ImageRequest.execute() = SingletonImageLoader.get(context).execute(this)
fun ImageRequest.executeIn(scope: CoroutineScope) = scope.launch { execute() }
