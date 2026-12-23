#![cfg(feature = "ios")]

use crate::ffi::marshal::{marshal_inplace, parse_dom};
use crate::img::border::DetectBorder;
use crate::img::core::{ImageConsumer, Rgba8888};
use crate::img::qr_code::QrCode;
use crate::parser::api::parse_vote_tag;
use crate::parser::archive::{parse_archive_url, parse_archives, parse_archives_with_funds};
use crate::parser::config::parse_fav_cat;
use crate::parser::detail::{parse_comments, parse_event_pane, parse_gallery_detail};
use crate::parser::detail::{parse_pages, parse_preview_list};
use crate::parser::fav::parse_fav;
use crate::parser::home::parse_limit;
use crate::parser::list::parse_info_list;
use crate::parser::profile::{parse_profile, parse_profile_url};
use crate::parser::torrent::parse_torrent_list;
use anyhow::{Context, Result, anyhow};
use image::ImageBuffer;
use serde::Serialize;
use std::cell::RefCell;
use std::ffi::{CString, c_char};
use std::ptr::null;
use std::slice::{from_raw_parts, from_raw_parts_mut};
use tl::{ParserOptions, VDom};

thread_local! {
    // False positive on Android, which CI checks with all features
    #[allow(clippy::missing_const_for_thread_local)]
    static LAST_ERROR: RefCell<Option<CString>> = const { RefCell::new(None) };
}

/// Message of the last failure on the current thread, valid until the next failure.
#[unsafe(no_mangle)]
pub extern "C" fn eh_last_error() -> *const c_char {
    LAST_ERROR.with_borrow(|e| e.as_ref().map_or(null(), |s| s.as_ptr()))
}

fn or_set_error<R>(result: Result<R>, default: R) -> R {
    result.unwrap_or_else(|err| {
        LAST_ERROR.set(CString::new(format!("{err}").replace('\0', " ")).ok());
        default
    })
}

/// # Safety
/// `ptr` must point to `capacity` writable bytes, the first `limit` of which are valid UTF-8.
unsafe fn parse_raw<F, R>(ptr: *mut u8, limit: i32, capacity: i32, f: F) -> i32
where
    F: Fn(&str) -> Result<R>,
    R: Serialize,
{
    let buffer = unsafe { from_raw_parts_mut(ptr, capacity as usize) };
    or_set_error(marshal_inplace(buffer, limit as usize, f), -1)
}

unsafe fn parse_with_options<F, R>(ptr: *mut u8, limit: i32, capacity: i32, options: ParserOptions, f: F) -> i32
where
    F: Fn(&mut VDom, &str) -> Result<R>,
    R: Serialize,
{
    unsafe { parse_raw(ptr, limit, capacity, |html| parse_dom(html, options, &f)) }
}

macro_rules! export_parser {
    ($name:ident, $options:expr, $f:expr) => {
        #[unsafe(no_mangle)]
        pub unsafe extern "C" fn $name(ptr: *mut u8, limit: i32, capacity: i32) -> i32 {
            unsafe { parse_with_options(ptr, limit, capacity, $options, $f) }
        }
    };
    ($name:ident, $f:expr) => {
        export_parser!($name, ParserOptions::default(), $f);
    };
}

export_parser!(eh_parse_fav, |dom, _| parse_fav(dom, dom.parser()));
export_parser!(eh_parse_limit, |dom, _| parse_limit(dom, dom.parser()).context("Can't parse Limit"));
export_parser!(eh_parse_gallery_info_list, |dom, _| parse_info_list(dom, dom.parser()));
export_parser!(eh_parse_gallery_detail, ParserOptions::default().track_ids(), |dom, html| { parse_gallery_detail(dom, html).map(|detail| (detail, parse_event_pane(dom, dom.parser()))) });
export_parser!(eh_parse_comments, ParserOptions::default().track_ids(), |dom, _| parse_comments(dom));
export_parser!(eh_parse_previews, ParserOptions::default().track_ids(), |dom, _| { Ok((parse_preview_list(dom, dom.parser())?, parse_pages(dom, dom.parser())?)) });
export_parser!(eh_parse_event_pane, |dom, _| Ok(parse_event_pane(dom, dom.parser())));
export_parser!(eh_parse_torrent, |dom, _| parse_torrent_list(dom, dom.parser()));
export_parser!(eh_parse_fav_cat, |_, body| Ok(parse_fav_cat(body)));
export_parser!(eh_parse_archives, |dom, html| parse_archives(dom, dom.parser(), html));
export_parser!(eh_parse_archives_with_funds, |dom, html| parse_archives_with_funds(dom, dom.parser(), html));
export_parser!(eh_parse_archive_url, |dom, html| parse_archive_url(dom, dom.parser(), html));
export_parser!(eh_parse_profile_url, |dom, _| parse_profile_url(dom, dom.parser()));
export_parser!(eh_parse_profile, |dom, _| parse_profile(dom, dom.parser()));

/// # Safety
/// See [parse_raw].
#[unsafe(no_mangle)]
pub unsafe extern "C" fn eh_parse_vote_tag(ptr: *mut u8, limit: i32, capacity: i32) -> i32 {
    unsafe { parse_raw(ptr, limit, capacity, parse_vote_tag) }
}

/// # Safety
/// `pixels` must point to `width * height` tightly packed 32-bit pixels.
unsafe fn use_pixels<R, F: ImageConsumer<R>>(pixels: *const u8, width: u32, height: u32, f: F) -> Result<R> {
    let slice = unsafe { from_raw_parts(pixels, width as usize * height as usize * 4) };
    let image = ImageBuffer::<Rgba8888, _>::from_raw(width, height, slice).ok_or_else(|| anyhow!("Invalid image size"))?;
    f.apply(&image)
}

/// # Safety
/// See [use_pixels]. `out` must point to 4 writable integers.
#[unsafe(no_mangle)]
pub unsafe extern "C" fn eh_detect_border(pixels: *const u8, width: u32, height: u32, out: *mut i32) -> bool {
    let result = unsafe { use_pixels(pixels, width, height, DetectBorder) }.map(|rect| {
        unsafe { from_raw_parts_mut(out, 4) }.copy_from_slice(&rect);
        true
    });
    or_set_error(result, false)
}

/// # Safety
/// See [use_pixels].
#[unsafe(no_mangle)]
pub unsafe extern "C" fn eh_has_qr_code(pixels: *const u8, width: u32, height: u32) -> bool {
    or_set_error(unsafe { use_pixels(pixels, width, height, QrCode) }, false)
}
