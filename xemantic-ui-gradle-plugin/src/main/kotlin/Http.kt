/*
 * Copyright 2026 Kazimierz Pogoda / Xemantic
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */


package com.xemantic.ui.gradle

import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse

/**
 * Google Fonts serves a font of chosen icons as WOFF2
 * only to a browser it recognizes, any other client gets TrueType.
 */
private const val BROWSER_USER_AGENT =
    "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/140.0.0.0 Safari/537.36"

/** Downloads what the [url] points to, as a browser would. */
internal fun httpGet(url: String): ByteArray {
    val http = HttpClient.newBuilder()
        .followRedirects(HttpClient.Redirect.NORMAL)
        .build()
    val request = HttpRequest.newBuilder(URI(url))
        .header("User-Agent", BROWSER_USER_AGENT)
        .build()
    val response = http.send(request, HttpResponse.BodyHandlers.ofByteArray())
    check(response.statusCode() == 200) {
        "GET $url responded with ${response.statusCode()}:\n${response.body().decodeToString().take(1000)}"
    }
    return response.body()
}
