@file:Suppress("ktlint:standard:property-naming")

package com.hippo.ehviewer

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.ehviewer.core.i18n.*
import com.ehviewer.core.i18n.MR
import com.ehviewer.core.ui.res.DimenResource
import com.ehviewer.core.ui.res.isAdvancedBlendModeSupported
import com.ehviewer.core.ui.res.stringArrayOf
import dev.icerock.moko.resources.desc.desc

// Classes named R are dropped when packaging Android libraries, so this has to be an alias
typealias R = SharedResources

/**
 * Platform independent counterpart of the resources that used to live in `res/values`.
 */
object SharedResources {
    val array get() = Arrays
    val color get() = Colors
    val dimen get() = Dimens

    object Arrays {
        val toplist_entries = stringArrayOf(
            MR.strings.toplist_alltime,
            MR.strings.toplist_pastyear,
            MR.strings.toplist_pastmonth,
            MR.strings.toplist_yesterday,
        )
        val toplist_values = listOf("11".desc(), "12".desc(), "13".desc(), "15".desc())
        val list_mode_entries = stringArrayOf(
            MR.strings.settings_eh_list_mode_detail,
            MR.strings.settings_eh_list_mode_thumb,
        )
        val list_mode_entry_values = intArrayOf(0, 1)
        val gallery_site_entries = stringArrayOf(
            MR.strings.site_e,
            MR.strings.site_ex,
        )
        val gallery_site_entry_values = intArrayOf(0, 1)
        val launch_page_entries = stringArrayOf(
            MR.strings.homepage,
            MR.strings.subscription,
            MR.strings.whats_hot,
            MR.strings.toplist,
        )
        val launch_page_entry_values = intArrayOf(0, 1, 2, 3)
        val detail_size_entries = stringArrayOf(
            MR.strings.settings_eh_detail_size_long,
            MR.strings.settings_eh_detail_size_short,
        )
        val detail_size_entry_values = intArrayOf(0, 1)
        val batch_torrent_pick_mode_entries = stringArrayOf(
            MR.strings.torrent_pick_largest_size,
            MR.strings.torrent_pick_latest_time,
        )
        val batch_torrent_pick_mode_values = intArrayOf(0, 1)
        val search_min_rating = stringArrayOf(
            MR.strings.any,
            MR.strings.star_2,
            MR.strings.star_3,
            MR.strings.star_4,
            MR.strings.star_5,
        )
        val multi_thread_download_entries = listOf("1".desc(), "3".desc(), "5".desc(), "7".desc())
        val multi_thread_download_entry_values = intArrayOf(1, 3, 5, 7)
        val download_delay_entries = listOf("0".desc(), "500".desc(), "1000".desc(), "1500".desc(), "2000".desc(), "3000".desc(), "4000".desc(), "5000".desc(), "10000".desc(), "20000".desc())
        val download_delay_entry_values = intArrayOf(0, 500, 1000, 1500, 2000, 3000, 4000, 5000, 10000, 20000)
        val preload_image_entries = listOf("3".desc(), "5".desc(), "7".desc(), "11".desc(), "13".desc(), "17".desc())
        val preload_image_entry_values = intArrayOf(3, 5, 7, 11, 13, 17)
        val read_cache_size_entries = listOf("320 MB".desc(), "640 MB".desc(), "1280 MB".desc(), "2560 MB".desc(), "5120 MB".desc())
        val read_cache_size_entry_values = intArrayOf(320, 640, 1280, 2560, 5120)
        val filter_entries = stringArrayOf(
            MR.strings.filter_title,
            MR.strings.filter_uploader,
            MR.strings.filter_tag,
            MR.strings.filter_tag_namespace,
            MR.strings.filter_commenter,
            MR.strings.filter_comment,
        )
        val tag_translation_metadata = arrayOf(
            "tag-translations-zh-rCN.json.sha1",
            "https://raw.githubusercontent.com/EhTagTranslation/DatabaseReleases/refs/heads/master/sha",
            "tag-translations-zh-rCN.json",
            "https://raw.githubusercontent.com/EhTagTranslation/DatabaseReleases/refs/heads/master/db.text.json",
        )
        val night_mode_entries = stringArrayOf(
            MR.strings.dark_theme_follow_system,
            MR.strings.dark_theme_off,
            MR.strings.dark_theme_on,
        )
        val night_mode_values = intArrayOf(-1, 1, 2)
        val download_sort_modes = stringArrayOf(
            MR.strings.added_time_desc,
            MR.strings.added_time_asc,
            MR.strings.uploaded_time_desc,
            MR.strings.uploaded_time_asc,
            MR.strings.title_asc,
            MR.strings.title_desc,
            MR.strings.page_count_asc,
            MR.strings.page_count_desc,
        )
        val download_state = stringArrayOf(
            MR.strings.download_all,
            MR.strings.download_state_none,
            MR.strings.download_state_wait,
            MR.strings.download_state_downloading,
            MR.strings.download_state_finish,
            MR.strings.download_state_failed,
        )
        val viewers_selector = stringArrayOf(
            MR.strings.label_default,
            MR.strings.left_to_right_viewer,
            MR.strings.right_to_left_viewer,
            MR.strings.vertical_viewer,
            MR.strings.webtoon_viewer,
            MR.strings.vertical_plus_viewer,
        )
        val reader_themes = stringArrayOf(
            MR.strings.black_background,
            MR.strings.gray_background,
            MR.strings.white_background,
            MR.strings.automatic_background,
        )
        val reader_themes_values = intArrayOf(1, 2, 0, 3)
        val color_filter_modes = listOfNotNull(
            MR.strings.label_default.desc(),
            MR.strings.filter_mode_multiply.desc(),
            MR.strings.filter_mode_screen.desc(),
            MR.strings.filter_mode_overlay.desc().takeIf { isAdvancedBlendModeSupported },
            MR.strings.filter_mode_lighten.desc().takeIf { isAdvancedBlendModeSupported },
            MR.strings.filter_mode_darken.desc().takeIf { isAdvancedBlendModeSupported },
        )
        val rotation_type = stringArrayOf(
            MR.strings.label_default,
            MR.strings.rotation_free,
            MR.strings.rotation_portrait,
            MR.strings.rotation_landscape,
            MR.strings.rotation_force_portrait,
            MR.strings.rotation_force_landscape,
            MR.strings.rotation_reverse_portrait,
        )
        val webtoon_nav = stringArrayOf(
            MR.strings.label_default,
            MR.strings.l_nav,
            MR.strings.kindlish_nav,
            MR.strings.edge_nav,
            MR.strings.right_and_left_nav,
            MR.strings.disabled_nav,
        )
        val invert_tapping_mode = stringArrayOf(
            MR.strings.tapping_inverted_none,
            MR.strings.tapping_inverted_horizontal,
            MR.strings.tapping_inverted_vertical,
            MR.strings.tapping_inverted_both,
        )
        val pager_nav = stringArrayOf(
            MR.strings.label_default,
            MR.strings.l_nav,
            MR.strings.kindlish_nav,
            MR.strings.edge_nav,
            MR.strings.right_and_left_nav,
            MR.strings.disabled_nav,
        )
        val double_page_entries = stringArrayOf(
            MR.strings.settings_read_double_page_never,
            MR.strings.settings_read_double_page_always,
            MR.strings.settings_read_double_page_landscape,
        )
        val image_scale_type = stringArrayOf(
            MR.strings.scale_type_fit_screen,
            MR.strings.scale_type_stretch,
            MR.strings.scale_type_fit_width,
            MR.strings.scale_type_fit_height,
            MR.strings.scale_type_original_size,
            MR.strings.scale_type_smart_fit,
        )
        val zoom_start = stringArrayOf(
            MR.strings.zoom_start_automatic,
            MR.strings.zoom_start_left,
            MR.strings.zoom_start_right,
            MR.strings.zoom_start_center,
        )
        val webtoon_side_padding = stringArrayOf(
            MR.strings.webtoon_side_padding_0,
            MR.strings.webtoon_side_padding_5,
            MR.strings.webtoon_side_padding_10,
            MR.strings.webtoon_side_padding_15,
            MR.strings.webtoon_side_padding_20,
            MR.strings.webtoon_side_padding_25,
        )
        val webtoon_side_padding_values = intArrayOf(0, 5, 10, 15, 20, 25)
        val update_frequency = stringArrayOf(
            MR.strings.update_frequency_never,
            MR.strings.update_frequency_daily,
            MR.strings.update_frequency_3days,
            MR.strings.update_frequency_weekly,
            MR.strings.update_frequency_biweekly,
            MR.strings.update_frequency_monthly,
        )
        val update_frequency_values = intArrayOf(0, 1, 3, 7, 14, 30)
    }

    object Colors {
        val navigation_next = Color(0xCB84E296)
        val navigation_prev = Color(0xCCFF7733)
        val navigation_menu = Color(0xCC95818D)
        val navigation_right = Color(0xCCA6CFD5)
        val navigation_left = Color(0xCC7D1128)
        val reader_background_dark = Color(0xFF202125)
    }

    object Dimens {
        val signinscreen_landscape_caption_frame_width = DimenResource(480.dp, television = 640.dp)
        val gallery_detail_card_landscape_width = DimenResource(480.dp, television = 608.dp)
        val keyline_margin = DimenResource(16.dp, sw600 = 24.dp)
        val single_max_width = DimenResource(260.dp, sw600 = 480.dp)
        val strip_item_padding = DimenResource(8.dp, sw600 = 12.dp)
        val gallery_list_interval = DimenResource(12.dp)
        val gallery_list_margin_h = DimenResource(12.dp, sw600 = 20.dp, sw720Land = 76.dp)
        val gallery_list_margin_v = DimenResource(4.dp)
        val gallery_grid_interval = DimenResource(4.dp)
        val gallery_list_column_width_long = DimenResource(480.dp)
        val gallery_list_column_width_short = DimenResource(320.dp)
        val search_layout_margin_v = DimenResource(4.dp)
        val search_category_padding_h get() = keyline_margin
        val search_category_padding_v get() = keyline_margin
        val search_category_title_height = DimenResource(24.dp)
        val image_search_max_size = DimenResource(240.dp)
        val strip_item_padding_v get() = strip_item_padding
        val gallery_detail_thumb_width = DimenResource(128.dp, television = 256.dp)
        val gallery_detail_thumb_height = DimenResource(192.dp, television = 192.dp)
    }
}
