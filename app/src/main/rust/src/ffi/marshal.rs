#![cfg(any(feature = "jvm", feature = "ios"))]

use crate::EhError;
use anyhow::{Result, ensure};
use serde::Serialize;
use std::io::Cursor;
use std::str::from_utf8_unchecked;
use tl::{ParserOptions, VDom};

pub fn parse_dom<F, R>(html: &str, options: ParserOptions, f: F) -> Result<R>
where
    F: Fn(&mut VDom, &str) -> Result<R>,
{
    let mut dom = tl::parse(html, options)?;
    ensure!(dom.version().is_some(), EhError::IpBanned(html.to_string()));
    f(&mut dom, html)
}

pub fn marshal_inplace<F, R>(buffer: &mut [u8], limit: usize, f: F) -> Result<i32>
where
    F: Fn(&str) -> Result<R>,
    R: Serialize,
{
    ensure!(limit > 0, "Empty response");

    // SAFETY: ktor client ensure html content is valid utf-8.
    let body = unsafe { from_utf8_unchecked(&buffer[..limit]) };
    match f(body) {
        Ok(value) => serialize_to_buffer(buffer, &value),
        Err(err) => {
            if let Some(value) = err.downcast_ref::<EhError>() {
                serialize_to_buffer(buffer, value)
            } else {
                Err(err)
            }
        }
    }
}

fn serialize_to_buffer<T: Serialize>(buffer: &mut [u8], value: &T) -> Result<i32> {
    let mut cursor = Cursor::new(buffer);
    serde_cbor::to_writer(&mut cursor, value)?;
    Ok(cursor.position() as i32)
}
