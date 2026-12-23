package com.hippo.ehviewer.client.parser

import com.hippo.ehviewer.Settings
import com.hippo.ehviewer.client.exception.ParseException
import com.hippo.ehviewer.util.ByteBuffer

object UserConfigParser {

    fun parse(body: ByteBuffer) = runCatching {
        val favCat = unmarshalParsingAs<Array<String>>(body, ::parseFavCat)
        Settings.favCat = favCat
    }.onFailure {
        throw ParseException("Can't parse user config", it)
    }
}
