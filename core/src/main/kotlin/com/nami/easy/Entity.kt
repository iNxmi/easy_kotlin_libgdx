package com.nami.easy

import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.physics.box2d.Body

interface Entity {

    val body: Body

    var position: Vector2
        get() = body.position
        set(position) = body.setTransform(position, body.angle)

    var linearVelocity: Vector2
        get() = body.linearVelocity
        set(linearVelocity) {
            body.linearVelocity = linearVelocity
        }

    val mass: Float
        get() = body.mass

}
