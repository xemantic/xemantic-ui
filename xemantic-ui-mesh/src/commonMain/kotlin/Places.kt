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

package com.xemantic.ui.mesh

import org.openrndr.math.Matrix44
import org.openrndr.math.Vector2
import org.openrndr.math.Vector3
import org.openrndr.math.transforms.translate

/** A point of the plane facing whoever looks at the model, or [z] in front of it. */
public fun point(x: Double, y: Double, z: Double = 0.0): Vector3 = Vector3(x, y, z)

/** The place this far to the right, up, and to the front. */
public fun move(x: Double = 0.0, y: Double = 0.0, z: Double = 0.0): Matrix44 = Matrix44.translate(x, y, z)

/** The place [at] a point of the plane facing whoever looks at the model, or [z] in front of it. */
public fun move(at: Vector2, z: Double = 0.0): Matrix44 = move(at.x, at.y, z)
