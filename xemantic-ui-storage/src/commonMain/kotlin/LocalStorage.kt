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

/**
 * What an application keeps on the device of its user, to find it there the next time it starts:
 * a map of texts, as the [local storage](https://developer.mozilla.org/en-US/docs/Web/API/Window/localStorage)
 * of a browser is, which is the measure of what every platform can keep.
 *
 * ```kotlin
 * storage["theme"] = "DARK"
 * val theme = storage["theme"]
 * storage -= "theme"
 * ```
 *
 * It is read, and written, at once, with no suspending: a preference can be known before anything is displayed.
 * Each call goes to the storage of the platform, nothing is cached here, and the entries come in no order to count on.
 * It is made for a handful of short texts, like the preferences of a user,
 * and it is to be used from the thread of the user interface.
 */
public interface LocalStorage : MutableMap<String, String>

/**
 * A [LocalStorage] made of the four things a platform has to do,
 * all the rest of a map being built here on top of them.
 */
internal abstract class PlatformLocalStorage : AbstractMutableMap<String, String>(), LocalStorage {

    /** The keys there are now. */
    protected abstract fun names(): List<String>

    protected abstract fun read(key: String): String?

    protected abstract fun write(key: String, value: String)

    protected abstract fun delete(key: String)

    override val size: Int get() = names().size

    override fun isEmpty(): Boolean = names().isEmpty()

    override fun containsKey(key: String): Boolean = read(key) != null

    override fun get(key: String): String? = read(key)

    override fun put(key: String, value: String): String? {
        val previous = read(key)
        write(key, value)
        return previous
    }

    override fun remove(key: String): String? {
        val previous = read(key)
        if (previous != null) delete(key)
        return previous
    }

    override fun clear() {
        names().forEach { delete(it) }
    }

    override val entries: MutableSet<MutableMap.MutableEntry<String, String>> =
        object : AbstractMutableSet<MutableMap.MutableEntry<String, String>>() {

            override val size: Int get() = names().size

            override fun add(element: MutableMap.MutableEntry<String, String>): Boolean {
                val changes = read(element.key) != element.value
                if (changes) write(element.key, element.value)
                return changes
            }

            // what is there when the iteration starts: the storage may be changed meanwhile, by another tab even
            override fun iterator() = object : MutableIterator<MutableMap.MutableEntry<String, String>> {

                private val stored = names().mapNotNull { key ->
                    read(key)?.let { Entry(key, it) }
                }.iterator()

                private var last: Entry? = null

                override fun hasNext() = stored.hasNext()

                override fun next() = stored.next().also { last = it }

                override fun remove() {
                    delete(checkNotNull(last) { "No entry to remove" }.key)
                    last = null
                }

            }

        }

    private inner class Entry(
        override val key: String,
        value: String
    ) : MutableMap.MutableEntry<String, String> {

        override var value: String = value
            private set

        override fun setValue(newValue: String): String {
            val previous = value
            write(key, newValue)
            value = newValue
            return previous
        }

        override fun equals(other: Any?) = other is Map.Entry<*, *> && other.key == key && other.value == value

        override fun hashCode() = key.hashCode() xor value.hashCode()

        override fun toString() = "$key=$value"

    }

}
