#ifndef EHVIEWER_RUST_H
#define EHVIEWER_RUST_H

#include <stdbool.h>
#include <stdint.h>

// Keep in sync with src/ffi/ios.rs

// Message of the last failure on the current thread, valid until the next failure
const char *eh_last_error(void);

// Parsers replace the content of the buffer with the result in CBOR and return its size, or -1 on failure
int32_t eh_parse_fav(uint8_t *buffer, int32_t limit, int32_t capacity);
int32_t eh_parse_limit(uint8_t *buffer, int32_t limit, int32_t capacity);
int32_t eh_parse_gallery_info_list(uint8_t *buffer, int32_t limit, int32_t capacity);
int32_t eh_parse_gallery_detail(uint8_t *buffer, int32_t limit, int32_t capacity);
int32_t eh_parse_comments(uint8_t *buffer, int32_t limit, int32_t capacity);
int32_t eh_parse_previews(uint8_t *buffer, int32_t limit, int32_t capacity);
int32_t eh_parse_vote_tag(uint8_t *buffer, int32_t limit, int32_t capacity);
int32_t eh_parse_event_pane(uint8_t *buffer, int32_t limit, int32_t capacity);
int32_t eh_parse_torrent(uint8_t *buffer, int32_t limit, int32_t capacity);
int32_t eh_parse_fav_cat(uint8_t *buffer, int32_t limit, int32_t capacity);
int32_t eh_parse_archives(uint8_t *buffer, int32_t limit, int32_t capacity);
int32_t eh_parse_archives_with_funds(uint8_t *buffer, int32_t limit, int32_t capacity);
int32_t eh_parse_archive_url(uint8_t *buffer, int32_t limit, int32_t capacity);
int32_t eh_parse_profile_url(uint8_t *buffer, int32_t limit, int32_t capacity);
int32_t eh_parse_profile(uint8_t *buffer, int32_t limit, int32_t capacity);

bool eh_detect_border(const uint8_t *pixels, uint32_t width, uint32_t height, int32_t *out);
bool eh_has_qr_code(const uint8_t *pixels, uint32_t width, uint32_t height);

#endif /* EHVIEWER_RUST_H */
