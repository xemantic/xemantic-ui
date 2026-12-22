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

package com.xemantic.ui.demo.features.filament

import com.xemantic.ui.demo.Destination
import com.xemantic.ui.filament.FilamentCamera
import com.xemantic.ui.filament.FilamentContent
import io.github.erkko68.filament.Engine
import io.github.erkko68.filament.Scene
import kotlin.time.Duration
import kotlin.time.DurationUnit

/**
 * xemantic-ui-filament: an illustration standing under a [Sky],
 * the same code on the web and with Compose.
 */
class FeatureScene internal constructor(
    private val illustration: Illustration,
    engine: Engine,
    scene: Scene
) : FilamentContent {

    /** The illustration of a [feature]. */
    constructor(feature: Destination.Feature, engine: Engine, scene: Scene) : this(feature.illustration, engine, scene)

    private val models = Models(engine, scene)

    private val model = models.add(illustration)

    private val sky = Sky(engine, scene)

    override var camera: FilamentCamera = illustration.camera(0.0)
        private set

    override fun update(time: Duration) {
        sky.update(time)
        val seconds = time.toDouble(DurationUnit.SECONDS)
        camera = illustration.camera(seconds)
        model.update(seconds)
    }

    override fun destroy() {
        models.destroy()
        sky.destroy()
    }

}
