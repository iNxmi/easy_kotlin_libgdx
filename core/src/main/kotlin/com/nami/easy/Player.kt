package com.nami.easy

import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.physics.box2d.*

private const val SIZE = 1.0f

class Player(world: World, position: Vector2): Entity {

    override var body: Body
        private set

    init {
        val bodyDef = BodyDef()
        bodyDef.type = BodyDef.BodyType.StaticBody
        bodyDef.position.set(position)

        body = world.createBody(bodyDef)
        body.userData = this

        val shape = PolygonShape()
        shape.setAsBox(SIZE / 2.0f, SIZE / 2.0f)

        val fixtureDef = FixtureDef()
        fixtureDef.shape = shape
        fixtureDef.isSensor = true

        body.createFixture(fixtureDef)
        shape.dispose()
    }

    fun render(batch: SpriteBatch) =
        batch.draw(Assets.player, position.x - (SIZE / 2.0f), position.y - (SIZE / 2.0f), SIZE, SIZE)

}
