/*
 * Copyright 2022 Tarsin Norbin
 *
 * This file is part of EhViewer
 *
 * EhViewer is free software: you can redistribute it and/or
 * modify it under the terms of the GNU General Public License as
 * published by the Free Software Foundation, either version 3 of the
 * License, or (at your option) any later version.
 *
 * EhViewer is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY
 * or FITNESS FOR A PARTICULAR PURPOSE. See the GNU General Public License for
 * more details.
 *
 * You should have received a copy of the GNU General Public License along with
 * EhViewer. If not, see <https://www.gnu.org/licenses/>.
 */

#ifndef EHVIEWER_EHVIEWER_H
#define EHVIEWER_EHVIEWER_H

#include <stdbool.h>
#include <stdint.h>

#define EH_UNUSED(x) (void)x

#ifdef __ANDROID__
#include <android/log.h>
#define LOGV(...) __android_log_print(ANDROID_LOG_VERBOSE, LOG_TAG ,__VA_ARGS__)
#define LOGD(...) __android_log_print(ANDROID_LOG_DEBUG, LOG_TAG ,__VA_ARGS__)
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG ,__VA_ARGS__)
#define LOGW(...) __android_log_print(ANDROID_LOG_WARN, LOG_TAG ,__VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG ,__VA_ARGS__)
#define LOGF(...) __android_log_print(ANDROID_LOG_FATAL, LOG_TAG ,__VA_ARGS__)
#else
#include <stdio.h>
#define LOGI(...) (fprintf(stderr, LOG_TAG ": " __VA_ARGS__), fputc('\n', stderr))
#define LOGE(...) LOGI(__VA_ARGS__)
#endif

int eh_open_archive(int fd, int64_t size, bool sort_entries);
void *eh_extract_to_buffer(int index, int64_t *out_size);
void eh_release_buffer(void *addr);
void eh_close_archive(void);
bool eh_need_password(void);
bool eh_provide_password(const char *str);
const char *eh_get_extension(int index);
bool eh_extract_to_fd(int index, int fd);
void eh_archive_fd_batch(const int *fd_batch, const char *const *names, int arc_fd, int size);

#define madvise_log_if_error(addr, len, advice) \
if (madvise(addr, len, advice))                 \
    LOGE("%s%p%s%zu%s%d%s%s%s", "madvise addr:", addr, "len:", len, "with advice ", advice, " failed with error: ", strerror(errno), ", Ignored")

#endif /* EHVIEWER_EHVIEWER_H */
