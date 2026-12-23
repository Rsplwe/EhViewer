package com.hippo.ehviewer.ui.destinations

import com.hippo.ehviewer.client.data.ListUrlBuilder
import com.hippo.ehviewer.ui.login.SignInScreen
import com.hippo.ehviewer.ui.login.WebViewSignInScreen
import com.hippo.ehviewer.ui.navigation.ArgsDestination
import com.hippo.ehviewer.ui.navigation.Destination
import com.hippo.ehviewer.ui.navigation.Direction
import com.hippo.ehviewer.ui.navigation.DirectionDestination
import com.hippo.ehviewer.ui.reader.ReaderScreen
import com.hippo.ehviewer.ui.reader.ReaderScreenArgs
import com.hippo.ehviewer.ui.screen.DownloadsScreen
import com.hippo.ehviewer.ui.screen.FavouritesScreen
import com.hippo.ehviewer.ui.screen.GalleryCommentsScreen
import com.hippo.ehviewer.ui.screen.GalleryDetailScreen
import com.hippo.ehviewer.ui.screen.GalleryDetailScreenArgs
import com.hippo.ehviewer.ui.screen.GalleryListScreen
import com.hippo.ehviewer.ui.screen.HistoryScreen
import com.hippo.ehviewer.ui.screen.HomePageScreen
import com.hippo.ehviewer.ui.screen.ImageSearchScreen
import com.hippo.ehviewer.ui.screen.ProgressScreen
import com.hippo.ehviewer.ui.screen.SubscriptionScreen
import com.hippo.ehviewer.ui.screen.ToplistScreen
import com.hippo.ehviewer.ui.screen.WhatshotScreen
import com.hippo.ehviewer.ui.settings.AboutScreen
import com.hippo.ehviewer.ui.settings.AdvancedScreen
import com.hippo.ehviewer.ui.settings.DownloadScreen
import com.hippo.ehviewer.ui.settings.EhScreen
import com.hippo.ehviewer.ui.settings.FilterScreen
import com.hippo.ehviewer.ui.settings.LicenseScreen
import com.hippo.ehviewer.ui.settings.MyTagsScreen
import com.hippo.ehviewer.ui.settings.PrivacyScreen
import com.hippo.ehviewer.ui.settings.SettingsScreen
import com.hippo.ehviewer.ui.settings.UConfigScreen
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

object AboutScreenDestination : DirectionDestination("AboutScreen", { AboutScreen(it) })

object AdvancedScreenDestination : DirectionDestination("AdvancedScreen", { AdvancedScreen(it) })

object DownloadScreenDestination : DirectionDestination("DownloadScreen", { DownloadScreen(it) })

object EhScreenDestination : DirectionDestination("EhScreen", { EhScreen(it) })

object FilterScreenDestination : DirectionDestination("FilterScreen", { FilterScreen(it) })

object LicenseScreenDestination : DirectionDestination("LicenseScreen", { LicenseScreen(it) })

object MyTagsScreenDestination : DirectionDestination("MyTagsScreen", { MyTagsScreen(it) })

object PrivacyScreenDestination : DirectionDestination("PrivacyScreen", { PrivacyScreen(it) })

object SettingsScreenDestination : DirectionDestination("SettingsScreen", { SettingsScreen(it) })

object UConfigScreenDestination : DirectionDestination("UConfigScreen", { UConfigScreen(it) })

object DownloadsScreenDestination : DirectionDestination("DownloadsScreen", { DownloadsScreen(it) })

object FavouritesScreenDestination : DirectionDestination("FavouritesScreen", { FavouritesScreen(it) })

object HistoryScreenDestination : DirectionDestination("HistoryScreen", { HistoryScreen(it) })

object HomePageScreenDestination : DirectionDestination("HomePageScreen", { HomePageScreen(it) })

object ImageSearchScreenDestination : DirectionDestination("ImageSearchScreen", { ImageSearchScreen(it) })

object SubscriptionScreenDestination : DirectionDestination("SubscriptionScreen", { SubscriptionScreen(it) })

object ToplistScreenDestination : DirectionDestination("ToplistScreen", { ToplistScreen(it) })

object WhatshotScreenDestination : DirectionDestination("WhatshotScreen", { WhatshotScreen(it) })

object SignInScreenDestination : DirectionDestination("SignInScreen", { SignInScreen(it) })

object WebViewSignInScreenDestination : DirectionDestination("WebViewSignInScreen", { WebViewSignInScreen(it) })

object GalleryDetailScreenDestination : ArgsDestination<GalleryDetailScreenArgs>("GalleryDetailScreen", GalleryDetailScreenArgs.serializer(), { args, navigator -> GalleryDetailScreen(args, navigator) })

object GalleryListScreenDestination : ArgsDestination<ListUrlBuilder>("GalleryListScreen", ListUrlBuilder.serializer(), { args, navigator -> GalleryListScreen(args, navigator) })

object ReaderScreenDestination : ArgsDestination<ReaderScreenArgs>("ReaderScreen", ReaderScreenArgs.serializer(), { args, navigator -> ReaderScreen(args, navigator) })

object GalleryCommentsScreenDestination : ArgsDestination<Long>("GalleryCommentsScreen", Long.serializer(), { gid, navigator -> GalleryCommentsScreen(gid, navigator) })

@Serializable
data class ProgressScreenArgs(val gid: Long, val token: String, val page: Int)

object ProgressScreenDestination : ArgsDestination<ProgressScreenArgs>(
    "ProgressScreen",
    ProgressScreenArgs.serializer(),
    { (gid, token, page), navigator -> ProgressScreen(gid, token, page, navigator) },
) {
    operator fun invoke(gid: Long, token: String, page: Int): Direction = invoke(ProgressScreenArgs(gid, token, page))
}

val AllDestinations: List<Destination> = [
    AboutScreenDestination,
    AdvancedScreenDestination,
    DownloadScreenDestination,
    EhScreenDestination,
    FilterScreenDestination,
    LicenseScreenDestination,
    MyTagsScreenDestination,
    PrivacyScreenDestination,
    SettingsScreenDestination,
    UConfigScreenDestination,
    DownloadsScreenDestination,
    FavouritesScreenDestination,
    HistoryScreenDestination,
    HomePageScreenDestination,
    ImageSearchScreenDestination,
    SubscriptionScreenDestination,
    ToplistScreenDestination,
    WhatshotScreenDestination,
    SignInScreenDestination,
    WebViewSignInScreenDestination,
    GalleryDetailScreenDestination,
    GalleryListScreenDestination,
    ReaderScreenDestination,
    GalleryCommentsScreenDestination,
    ProgressScreenDestination,
]
