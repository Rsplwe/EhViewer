package com.hippo.ehviewer.ui.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import com.ehviewer.core.files.delete
import com.ehviewer.core.files.sendTo
import com.ehviewer.core.i18n.*
import com.ehviewer.core.i18n.R
import com.ehviewer.core.ui.res.stringResource
import com.ehviewer.core.util.Context
import com.ehviewer.core.util.launch
import com.ehviewer.core.util.logcat
import com.ehviewer.core.util.withIOContext
import com.hippo.ehviewer.EhDB
import com.hippo.ehviewer.Settings
import com.hippo.ehviewer.asMutableState
import com.hippo.ehviewer.client.EhEngine
import com.hippo.ehviewer.client.data.FavListUrlBuilder
import com.hippo.ehviewer.collectAsState
import com.hippo.ehviewer.ktor.isCronetAvailable
import com.hippo.ehviewer.ui.Screen
import com.hippo.ehviewer.ui.main.NavigationIcon
import com.hippo.ehviewer.ui.navigation.DestinationsNavigator
import com.hippo.ehviewer.ui.showRestartDialog
import com.hippo.ehviewer.util.AdsPlaceholderFile
import com.hippo.ehviewer.util.AppConfig
import com.hippo.ehviewer.util.ReadableTime
import com.hippo.ehviewer.util.createDocument
import com.hippo.ehviewer.util.displayPath
import com.hippo.ehviewer.util.dumpLog
import com.hippo.ehviewer.util.finishDocument
import com.hippo.ehviewer.util.getAppLanguage
import com.hippo.ehviewer.util.getLanguages
import com.hippo.ehviewer.util.isHardwareBitmapSupported
import com.hippo.ehviewer.util.openByDefaultSettings
import com.hippo.ehviewer.util.openDocument
import com.hippo.ehviewer.util.pickImage
import com.hippo.ehviewer.util.setAppLanguage
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.merge
import me.zhanghai.compose.preference.DropdownListPreference
import moe.tarsin.coroutines.runSuspendCatching
import moe.tarsin.snackbar
import moe.tarsin.string

@Composable
fun AnimatedVisibilityScope.AdvancedScreen(navigator: DestinationsNavigator) = Screen(navigator) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    fun launchSnackbar(message: String) = launch { snackbar(message) }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(id = R.string.settings_advanced)) },
                navigationIcon = { NavigationIcon() },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { paddingValues ->
        Column(modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection).verticalScroll(rememberScrollState()).padding(paddingValues)) {
            SwitchPreference(
                title = stringResource(id = R.string.settings_advanced_save_parse_error_body),
                summary = stringResource(id = R.string.settings_advanced_save_parse_error_body_summary),
                state = Settings.saveParseErrorBody.asMutableState(),
            )
            val stripAds = Settings.stripExtraneousAds.asMutableState()
            SwitchPreference(
                title = stringResource(id = R.string.settings_block_extraneous_ads),
                state = stripAds,
            )
            AnimatedVisibility(visible = stripAds.value) {
                LauncherPreference(
                    title = stringResource(id = R.string.settings_ads_placeholder),
                    select = { pickImage() },
                ) { image ->
                    withIOContext {
                        if (image != null) {
                            image sendTo AdsPlaceholderFile
                        } else {
                            AdsPlaceholderFile.delete()
                        }
                    }
                }
            }
            SwitchPreference(
                title = stringResource(id = R.string.settings_advanced_save_crash_log),
                summary = stringResource(id = R.string.settings_advanced_save_crash_log_summary),
                state = Settings.saveCrashLog.asMutableState(),
            )
            val dumpLogError = stringResource(id = R.string.settings_advanced_dump_logcat_failed)
            LauncherPreference(
                title = stringResource(id = R.string.settings_advanced_dump_logcat),
                summary = stringResource(id = R.string.settings_advanced_dump_logcat_summary),
                select = { createDocument("application/zip", "log-" + ReadableTime.getFilenamableTime() + ".zip") },
            ) { file ->
                file?.run {
                    runCatching {
                        dumpLog(file)
                        finishDocument(file)
                        launchSnackbar(string(R.string.settings_advanced_dump_logcat_to, file.displayPath.orEmpty()))
                    }.onFailure {
                        launchSnackbar(dumpLogError)
                        logcat(it)
                    }
                }
            }
            SimpleMenuPreferenceInt(
                title = stringResource(id = R.string.settings_advanced_read_cache_size),
                entry = com.hippo.ehviewer.R.array.read_cache_size_entries,
                entryValueRes = com.hippo.ehviewer.R.array.read_cache_size_entry_values,
                state = Settings.readCacheSize.asMutableState(),
            )
            var currentLanguage by remember { mutableStateOf(getAppLanguage()) }
            val languages = remember { getLanguages() }
            DropdownListPreference(
                value = currentLanguage,
                onValueChange = {
                    setAppLanguage(it)
                    currentLanguage = it
                },
                items = languages,
                title = { Text(stringResource(id = R.string.settings_advanced_app_language_title)) },
                summary = { Text(languages[currentLanguage].orEmpty()) },
            )
            if (isCronetAvailable) {
                val enableCronet = Settings.enableCronet.asMutableState()
                SwitchPreference(
                    title = "Enable Cronet",
                    state = enableCronet,
                )
                AnimatedVisibility(enableCronet.value) {
                    SwitchPreference(
                        title = stringResource(id = R.string.settings_advanced_enable_quic),
                        state = Settings.enableQuic.asMutableState(),
                    )
                }
                LaunchedEffect(Unit) {
                    merge(
                        Settings.enableCronet.changesFlow(),
                        Settings.enableQuic.changesFlow(),
                    ).collectLatest {
                        showRestartDialog()
                    }
                }
            }
            if (isHardwareBitmapSupported) {
                IntSliderPreference(
                    maxValue = 16384,
                    step = 3,
                    title = stringResource(id = R.string.settings_advanced_hardware_bitmap_threshold),
                    summary = stringResource(id = R.string.settings_advanced_hardware_bitmap_threshold_summary),
                    pref = Settings.hardwareBitmapThreshold,
                )
            }
            SwitchPreference(
                title = stringResource(id = R.string.preload_thumb_aggressively),
                state = Settings.preloadThumbAggressively.asMutableState(),
            )
            SwitchPreference(
                title = stringResource(id = R.string.desktop_site),
                summary = stringResource(id = R.string.desktop_site_summary),
                state = Settings.desktopSite.asMutableState(),
            )
            val exportFailed = stringResource(id = R.string.settings_advanced_export_data_failed)
            LauncherPreference(
                title = stringResource(id = R.string.settings_advanced_export_data),
                summary = stringResource(id = R.string.settings_advanced_export_data_summary),
                select = { createDocument("application/octet-stream", ReadableTime.getFilenamableTime() + ".db") },
            ) { file ->
                file?.let {
                    runCatching {
                        EhDB.exportDB(file)
                        finishDocument(file)
                        launchSnackbar(string(R.string.settings_advanced_export_data_to, file.displayPath.orEmpty()))
                    }.onFailure {
                        logcat(it)
                        launchSnackbar(exportFailed)
                    }
                }
            }
            val importFailed = stringResource(id = R.string.cant_read_the_file)
            val importSucceed = stringResource(id = R.string.settings_advanced_import_data_successfully)
            LauncherPreference(
                title = stringResource(id = R.string.settings_advanced_import_data),
                summary = stringResource(id = R.string.settings_advanced_import_data_summary),
                select = { openDocument("application/octet-stream") },
            ) { file ->
                file?.let {
                    runCatching {
                        EhDB.importDB(file)
                        launchSnackbar(importSucceed)
                    }.onFailure {
                        logcat(it)
                        launchSnackbar(importFailed)
                    }
                }
            }
            val hasSignedIn by Settings.hasSignedIn.collectAsState()
            if (hasSignedIn) {
                val backupNothing = stringResource(id = R.string.settings_advanced_backup_favorite_nothing)
                val backupFailed = stringResource(id = R.string.settings_advanced_backup_favorite_failed)
                val backupSucceed = stringResource(id = R.string.settings_advanced_backup_favorite_success)
                Preference(
                    title = stringResource(id = R.string.settings_advanced_backup_favorite),
                    summary = stringResource(id = R.string.settings_advanced_backup_favorite_summary),
                ) {
                    val favListUrlBuilder = FavListUrlBuilder()
                    var favTotal = 0
                    var favIndex = 0
                    tailrec suspend fun doBackup() {
                        val result = EhEngine.getFavorites(favListUrlBuilder.build())
                        if (result.galleryInfoList.isEmpty()) {
                            launchSnackbar(backupNothing)
                        } else {
                            if (favTotal == 0) favTotal = result.countArray.sum()
                            favIndex += result.galleryInfoList.size
                            val status = "($favIndex/$favTotal)"
                            EhDB.putLocalFavorites(result.galleryInfoList)
                            launchSnackbar(string(R.string.settings_advanced_backup_favorite_start, status))
                            if (result.next != null) {
                                delay(Settings.downloadDelay.value.milliseconds)
                                favListUrlBuilder.setIndex(result.next, true)
                                doBackup()
                            }
                        }
                    }
                    launch {
                        runSuspendCatching {
                            doBackup()
                        }.onSuccess {
                            launchSnackbar(backupSucceed)
                        }.onFailure {
                            logcat(it)
                            launchSnackbar(backupFailed)
                        }
                    }
                }
            }
            Preference(title = stringResource(id = R.string.open_by_default)) {
                openByDefaultSettings()
            }
        }
    }
}
