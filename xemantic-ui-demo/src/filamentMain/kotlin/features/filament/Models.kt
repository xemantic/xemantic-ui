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

import com.xemantic.ui.mesh.Material
import com.xemantic.ui.mesh.columns
import com.xemantic.ui.mesh.matrixOf
import com.xemantic.ui.mesh.move
import io.github.erkko68.filament.Engine
import io.github.erkko68.filament.Entity
import io.github.erkko68.filament.EntityInstance
import io.github.erkko68.filament.LightManager
import io.github.erkko68.filament.MaterialInstance
import io.github.erkko68.filament.Scene
import io.github.erkko68.filament.gltfio.AssetConfiguration
import io.github.erkko68.filament.gltfio.AssetLoader
import io.github.erkko68.filament.gltfio.FilamentAsset
import io.github.erkko68.filament.gltfio.ResourceConfiguration
import io.github.erkko68.filament.gltfio.ResourceLoader
import io.github.erkko68.filament.gltfio.createUbershaderProvider
import org.openrndr.math.Matrix44

/**
 * The models of a [scene], each a glTF one, see [Illustration], loaded with the `gltfio` of Filament, as one from a file would be:
 * the materials of such a model come with `gltfio`, all but the [Glass], which has shaders of its own.
 */
internal class Models(
    private val engine: Engine,
    private val scene: Scene
) {

    private val materials = createUbershaderProvider(engine)

    private val loader = AssetLoader.create(AssetConfiguration(engine, materials, engine.entityManager))

    private val glassWorks = GlassWorks(engine)

    private val assets = mutableListOf<FilamentAsset>()

    private val lights = mutableListOf<Entity>()

    /** Adds the model of the [illustration] to the scene. */
    fun add(illustration: Illustration): Model {
        val asset = checkNotNull(loader.createAsset(illustration.model)) { "The model is not a glTF one" }
        assets += asset
        // uploads the vertices of the model, already in it
        val resources = ResourceLoader(ResourceConfiguration(engine))
        resources.loadResources(asset)
        resources.destroy()
        val glass = glaze(asset)
        scene.addEntities(asset.entities)
        val light = illustration.lamp?.let { light(it, asset) }
        return Model(illustration, asset, glass, light)
    }

    /** Gives what is of glass the materials of ours, and tells which one is of which kind. */
    private fun glaze(asset: FilamentAsset): Map<Glass, MaterialInstance> {
        val renderables = engine.renderableManager
        val glasses = mutableMapOf<Glass, MaterialInstance>()
        asset.renderableEntities.map(renderables::getInstance).forEach { part ->
            // each part has a single material
            val name = renderables.getMaterialInstanceAt(part, 0)?.name
            // the beer has no shadow, so theirs would be dots on the ground
            if (name == Bubble.name) renderables.setCastShadows(part, false)
            val glass = Glass.entries.find { it.material.name == name } ?: return@forEach
            renderables.setMaterialInstanceAt(part, 0, glasses.getOrPut(glass) { glassWorks.make(glass) })
            // it would be as dark as the one of something opaque
            renderables.setCastShadows(part, false)
        }
        return glasses
    }

    /** Has the [lamp] of the model shining in the scene. */
    private fun light(lamp: Lamp, asset: FilamentAsset): Entity {
        val transforms = engine.transformManager
        val group = transforms.getInstance(asset.getFirstEntityByName(lamp.group))
        withoutShadows(group)
        val light = engine.entityManager.create()
        lights += light
        val [red, green, blue] = Material(lamp.color).light.map(Double::toFloat)
        LightManager.Builder(LightManager.Type.POINT)
            .color(red, green, blue)
            .intensityCandela(lamp.intensity.toFloat())
            .falloff(REACH)
            .castShadows(true)
            .shadowOptions(LightManager.ShadowOptions().apply { mapSize = 1024 })
            .build(engine, light)
        // it goes wherever the group does
        transforms.create(light, group, move(lamp.at.x, lamp.at.y, lamp.at.z).columns)
        scene.addEntity(light)
        return light
    }

    private fun withoutShadows(group: EntityInstance) {
        val transforms = engine.transformManager
        val renderables = engine.renderableManager
        val part = transforms.getEntity(group)
        if (renderables.hasComponent(part)) renderables.setCastShadows(renderables.getInstance(part), false)
        val children = IntArray(transforms.getChildCount(group))
        // Filament ends the process when asked for none of them
        if (children.isEmpty()) return
        transforms.getChildren(group, children)
        children.forEach { withoutShadows(transforms.getInstance(it)) }
    }

    /** Destroys all the models, and what they are made of. */
    fun destroy() {
        lights.forEach {
            scene.remove(it)
            engine.destroy(it)
            engine.entityManager.destroy(it)
        }
        assets.forEach {
            scene.removeEntities(it.entities)
            loader.destroyAsset(it)
        }
        glassWorks.destroy()
        materials.destroyMaterials()
        AssetLoader.destroy(loader)
        materials.destroy()
    }

    /** A model in the scene. */
    inner class Model(
        val illustration: Illustration,
        private val asset: FilamentAsset,
        private val glass: Map<Glass, MaterialInstance>,
        private val light: Entity?
    ) {

        private val transforms = engine.transformManager

        /** Where the groups of the model are when nothing moves them, by their names. */
        private val places = illustration.motion(0.0).keys.associateWith { name ->
            matrixOf(transforms.getTransformAccurate(transforms.getInstance(asset.getFirstEntityByName(name))))
        }

        /** Has the whole model at the [place] in the scene. */
        fun put(place: Matrix44) {
            transforms.setTransform(transforms.getInstance(asset.root), place.columns)
        }

        /** Has each group of the model where it is after so many [seconds], and its lamp [strength] times as strong as it is on its own. */
        fun update(seconds: Double, strength: Double = 1.0) {
            illustration.motion(seconds).forEach { [name, transform] ->
                transforms.setTransform(
                    transforms.getInstance(asset.getFirstEntityByName(name)),
                    (places.getValue(name) * transform).columns
                )
            }
            illustration.lamp?.let { shine(it, it.brightness(seconds), strength) }
        }

        private fun shine(lamp: Lamp, brightness: Double, strength: Double) {
            val lights = engine.lightManager
            lights.setIntensityCandela(lights.getInstance(checkNotNull(light)), (lamp.intensity * brightness * strength).toFloat())
            // the glass around it is lit from within
            val [red, green, blue] = Material(lamp.color).light.map { (it * brightness * HAZE).toFloat() }
            glass[Glass.BULB]?.setParameter("glow", red, green, blue)
        }

    }

}

/** How far the light of a lamp gets, in meters: over all there is on the grid of the home scene. */
private const val REACH = 24f

/** How much of the light of a lamp is seen in the glass around it. */
private const val HAZE = 0.08
