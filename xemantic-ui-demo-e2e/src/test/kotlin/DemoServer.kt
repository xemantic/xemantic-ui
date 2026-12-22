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

package com.xemantic.ui.demo

import com.sun.net.httpserver.HttpServer
import java.net.InetAddress
import java.net.InetSocketAddress
import java.nio.file.Path
import kotlin.io.path.extension
import kotlin.io.path.fileSize
import kotlin.io.path.inputStream
import kotlin.io.path.isRegularFile

/**
 * Serves the bundled demo the way a single page application is to be served:
 * a file where there is one, and `index.html` at any other location, for the router to show what is there.
 *
 * @param distribution the folder of the bundled demo.
 */
internal class DemoServer(distribution: Path) : AutoCloseable {

    private val root = distribution.toAbsolutePath().normalize()

    private val server = HttpServer.create(InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0).apply {
        createContext("/") { exchange ->
            exchange.use { exchange ->
                val file = root.resolve(exchange.requestURI.path.removePrefix("/")).normalize()
                    .takeIf { it.startsWith(root) && it.isRegularFile() }
                    ?: root.resolve("index.html")
                exchange.responseHeaders.add("Content-Type", contentTypes[file.extension] ?: "application/octet-stream")
                exchange.sendResponseHeaders(200, file.fileSize())
                file.inputStream().use { it.copyTo(exchange.responseBody) }
            }
        }
        start()
    }

    /** Where the demo is, without the slash of its root. */
    val url: String = "http://localhost:${server.address.port}"

    override fun close() {
        server.stop(0)
    }

}

private val contentTypes = mapOf(
    "html" to "text/html; charset=utf-8",
    "js" to "text/javascript; charset=utf-8",
    "css" to "text/css; charset=utf-8",
    "wasm" to "application/wasm",
    "map" to "application/json",
    // a drawing served as anything else is no image to the browser, and a mask of it cuts out nothing
    "svg" to "image/svg+xml",
    "ico" to "image/x-icon",
    "png" to "image/png",
    "woff2" to "font/woff2"
)
