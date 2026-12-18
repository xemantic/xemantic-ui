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
package com.xemantic.ui.i18n

/**
 * The languages the user prefers, the most preferred one first,
 * as [BCP 47](https://www.rfc-editor.org/info/bcp47) language tags, like `pl` or `de-AT`:
 * the languages of the browser on the web, the locale of the Java runtime on the desktop,
 * and the preferred languages of the device on iOS.
 */
public expect fun preferredLanguages(): List<String>

/**
 * Picks the language to show an application in:
 * the first of the [preferred] languages which is one of the [supported] ones, or the language of which is,
 * as `de` is the one to show to a user preferring `de-AT`.
 *
 * ```kotlin
 * val language = pickLanguage(supported = listOf("en", "de", "pl"))
 * ```
 *
 * A language is picked once, for the whole application, and each of the [Translations] is asked for it:
 * picked for each of them apart, a text with fewer translations would show up in another language than the rest.
 *
 * A supported regional variant is picked only for a user preferring that very variant:
 * `pt-BR` is not shown to the one preferring `pt-PT`, nor to the one preferring just `pt`.
 * The tags are matched whatever their case, and `_` is taken for `-`.
 *
 * @param supported the languages the application is translated to, the first of them being the one
 *   shown when no preferred language is supported.
 * @param preferred the languages the user prefers, the most preferred one first, the ones of the platform by default.
 * @return one of the [supported] languages, as it is written there.
 * @throws IllegalArgumentException if no language is supported.
 */
public fun pickLanguage(
    supported: List<String>,
    preferred: List<String> = preferredLanguages()
): String {
    require(supported.isNotEmpty()) { "No supported language to pick from" }
    // reversed: of two tags differing only in the case, the first one is the one picked
    val byTag = supported.asReversed().associateBy { it.normalized() }
    preferred.forEach { language ->
        generateSequence(language.normalized()) { it.truncated() }
            .firstNotNullOfOrNull { byTag[it] }
            ?.let { return it }
    }
    return supported.first()
}

internal fun String.normalized(): String = replace('_', '-').lowercase()

/**
 * This language tag without its last subtag, as the lookup of
 * [RFC 4647](https://www.rfc-editor.org/rfc/rfc4647#section-3.4) shortens it, or `null` when nothing is left.
 */
private fun String.truncated(): String? {
    val shorter = substringBeforeLast('-', missingDelimiterValue = "")
    // a single letter, like the x of a private use, only introduces the subtag after it
    val singleton = shorter.length > 2 && shorter[shorter.length - 2] == '-'
    return (if (singleton) shorter.dropLast(2) else shorter).ifEmpty { null }
}
