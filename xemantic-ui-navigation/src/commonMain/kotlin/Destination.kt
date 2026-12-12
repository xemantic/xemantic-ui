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

package com.xemantic.ui.navigation

/**
 * A place of the application the navigation leads to.
 *
 * @param label what the destination is called.
 * @param href where it is, like `/settings/`, or `#settings` within a single page.
 * @param icon the name of its [Material Symbols](https://fonts.google.com/icons) icon, like `settings`.
 */
public class Destination(
    public val label: String,
    public val href: String,
    public val icon: String
)

/**
 * The `aria-current` value of the destination at [href], the user being at [current]:
 * `page` when being there, `true` when being below it, like at `/settings/profile` for `/settings/`,
 * which makes it the active destination just the same, and `null` anywhere else.
 * The root (`/`) is never nested below, as everything is.
 * The query and the fragment of [current] count only when the [href] has any:
 * the user is at `/settings/` also with `/settings/?tab=keys#ssh`.
 */
internal fun ariaCurrent(
    href: String,
    current: String?
): String? {
    if (current == null) return null
    val place = if (href.none { it == '?' || it == '#' }) {
        current.substringBefore('#').substringBefore('?')
    } else {
        current
    }
    return when {
        place == href -> "page"
        href.trimEnd('/').isNotEmpty() && place.startsWith(
            if (href.endsWith("/")) href else "$href/"
        ) -> "true"
        else -> null
    }
}
