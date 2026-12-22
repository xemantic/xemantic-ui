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

private val iconName = Regex("^[a-z0-9_]+$")

private val axisTag = Regex("^[A-Za-z]{4}$")

private val axisValue = Regex("^-?[0-9.]+(\\.\\.-?[0-9.]+)?$")

private val fontFaceRule = Regex("""@font-face\s*\{[^}]*}""")

private val woff2Source = Regex("""url\(([^)]+)\) format\('woff2'\)""")

/** Fails unless each of the [icons] is a name, before it becomes a part of a URL or of a path. */
internal fun requireIconNames(icons: Collection<String>) {
    val invalid = icons.filterNot { iconName.matches(it) }
    require(invalid.isEmpty()) {
        "Not the names of Material Symbols icons, like dark_mode: ${invalid.joinToString()}"
    }
}

/**
 * The URL of the Google Fonts CSS describing the [family] font
 * reduced to the [icons] and the [axes].
 */
internal fun materialSymbolsUrl(
    api: String,
    family: String,
    axes: Map<String, String>,
    icons: Collection<String>
): String {
    require(icons.isNotEmpty()) {
        "No icons to generate the font of, list them in the icons property of the task"
    }
    requireIconNames(icons)
    axes.forEach { (tag, value) ->
        require(axisTag.matches(tag) && axisValue.matches(value)) {
            "Not an axis of a font, like FILL of 0..1: $tag of $value"
        }
    }
    // Google Fonts answers with 400 unless the axes are listed
    // lowercase tags first, and the icons alphabetically
    val sortedAxes = axes.toSortedMap(
        compareBy<String> { it.first().isUpperCase() }.thenBy { it }
    )
    return buildString {
        append(api)
        append("?family=")
        append(family.replace(" ", "+"))
        if (sortedAxes.isNotEmpty()) {
            append(":")
            append(sortedAxes.keys.joinToString(","))
            append("@")
            append(sortedAxes.values.joinToString(","))
        }
        // the icons are not shown at all until the font is there,
        // instead of their names showing up as text
        append("&display=block&icon_names=")
        append(icons.sorted().joinToString(","))
    }
}

/** The URL of the WOFF2 font the Google Fonts [css] refers to. */
internal fun woff2Url(css: String): String =
    woff2Source.find(css)?.groupValues?.get(1)
        ?: error("No woff2 font in the Google Fonts response:\n$css")

/**
 * The `@font-face` rule of the Google Fonts [css],
 * referring to the font under the [fontPath] instead.
 */
internal fun fontFace(css: String, fontPath: String): String {
    val rule = fontFaceRule.find(css)?.value
        ?: error("No @font-face rule in the Google Fonts response:\n$css")
    return woff2Source.replace(rule) { "url($fontPath) format('woff2')" }
}
