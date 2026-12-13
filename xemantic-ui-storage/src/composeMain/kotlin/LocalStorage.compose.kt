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
 * The storage of an application which is not in a browser, where nothing like the origin of a page tells
 * the applications of a device apart: the [name] does, so it is to be the one only this application uses,
 * like the reversed domain name `com.example.app`.
 *
 * On the desktop it is a node of the preferences of the user (`java.util.prefs.Preferences`),
 * where a key has 80 characters at most, and a value 8192.
 * On iOS it is a domain of the user defaults (`NSUserDefaults`), the ones of the application itself
 * when the name is its bundle identifier: defaults which are no text are not seen, and never changed.
 *
 * @param name the name of the storage, the same name giving the same storage.
 */
public expect fun localStorage(name: String): LocalStorage
