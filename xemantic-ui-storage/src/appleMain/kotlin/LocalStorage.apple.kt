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
package com.xemantic.ui.storage

import platform.Foundation.NSUserDefaults

public actual fun localStorage(name: String): LocalStorage = UserDefaultsLocalStorage(name)

/**
 * Reads and writes the persistent domain itself: read through `NSUserDefaults(suiteName)` a key missing
 * in the domain is looked up in the global one, and the keys of that would be listed too.
 */
private class UserDefaultsLocalStorage(
    private val name: String
) : PlatformLocalStorage() {

    private val defaults = NSUserDefaults.standardUserDefaults

    private fun domain(): Map<Any?, *> = defaults.persistentDomainForName(name) ?: emptyMap<Any?, Any?>()

    override fun names(): List<String> = domain().mapNotNull { (key, value) ->
        (key as? String).takeIf { value is String }
    }

    override fun read(key: String): String? = domain()[key] as? String

    override fun write(key: String, value: String) {
        defaults.setPersistentDomain(domain() + (key to value), forName = name)
    }

    override fun delete(key: String) {
        defaults.setPersistentDomain(domain() - key, forName = name)
    }

}
