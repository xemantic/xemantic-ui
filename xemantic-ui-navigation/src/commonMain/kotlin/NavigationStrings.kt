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
 * The texts of the navigation itself, next to the labels of its destinations, which are the ones of the application.
 * None of them is displayed: they are what a screen reader calls the parts of the navigation.
 *
 * Each property is named after its English text, so that the code using it reads as what is shown,
 * and each language is an instance of its own, like
 * [enNavigationStrings][com.xemantic.ui.navigation.i18n.enNavigationStrings]:
 * a text missing in a translation does not compile.
 *
 * @param `Main navigation` what the navigation is called, the rail as well as the drawer.
 * @param Menu what the button opening the navigation drawer is called, and the one expanding the rail.
 * @param Back what the back arrow of the top app bar is called, leading from a destination to the one it is below.
 * @see com.xemantic.ui.navigation.i18n.translations
 */
@Suppress("PropertyName")
public class NavigationStrings(
    public val `Main navigation`: String,
    public val Menu: String,
    public val Back: String
) {

    /** What the translations are asked for: `NavigationStrings.translations`, written by the build out of the languages. */
    public companion object

}
