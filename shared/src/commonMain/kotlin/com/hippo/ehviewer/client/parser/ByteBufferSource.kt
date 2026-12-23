package com.hippo.ehviewer.client.parser

import com.hippo.ehviewer.util.ByteBuffer
import com.hippo.ehviewer.util.readRemaining
import com.hippo.ehviewer.util.size
import com.hippo.ehviewer.util.truncate
import kotlinx.serialization.cbor.Cbor
import kotlinx.serialization.decodeFromByteArray

inline fun <reified T> unmarshalParsingAs(body: ByteBuffer, parser: (ByteBuffer, Int) -> Int): T {
    val cborBytes = parser(body, body.size)
    body.truncate(cborBytes)
    val array = body.readRemaining()
    return Cbor.decodeFromByteArray<T>(array)
}
