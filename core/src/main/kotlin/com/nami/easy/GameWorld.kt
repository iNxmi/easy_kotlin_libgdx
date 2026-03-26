package com.nami.easy

import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.physics.box2d.World

class GameWorld {

    val world = World(Vector2(0.0f, 0.0f), true)

    private val queue = mutableListOf<() -> Unit>()
    fun queue(unit: () -> Unit) = queue.add(unit)

    fun step() {
        world.step(1.0f / 60.0f, 6, 2)
        queue.forEach { it() }
        queue.clear()
    }

}
