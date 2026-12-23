package com.hippo.ehviewer.util

import io.ktor.client.call.body
import io.ktor.client.statement.HttpResponse
import io.ktor.http.HttpStatusCode
import io.ktor.http.isSuccess
import kotlinx.io.Source
import kotlinx.io.readString

suspend fun HttpResponse.bodyAsUtf8Text(): String {
    // Malformed byte sequences are replaced by the replacement character
    return body<Source>().readString()
}

fun HttpStatusCode.ensureSuccess() {
    if (!isSuccess()) throw Exception(toString())
}
