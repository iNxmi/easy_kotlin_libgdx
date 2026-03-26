package com.nami.easy

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.Animation
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.g2d.TextureRegion
import com.badlogic.gdx.physics.box2d.*

private const val RADIUS = 0.5f

abstract class Coin(world: World, texture: Texture) : Entity {

    private val region = TextureRegion.split(texture, 16, 16)
    private val animation: Animation<TextureRegion> = Animation(0.25f, *region[0])
    private var stateTime = 0f

    override lateinit var body: Body
        protected set

    init {
        animation.playMode = Animation.PlayMode.LOOP

        val bodyDef = BodyDef()
        bodyDef.type = BodyDef.BodyType.DynamicBody

        body = world.createBody(bodyDef)
        body.userData = this

        val shape = CircleShape()
        shape.radius = RADIUS

        val fixtureDef = FixtureDef().apply {
            this.shape = shape
            density = 0.0001f
            friction = 0.0f
            restitution = 0.1f
        }

        body.createFixture(fixtureDef)
        shape.dispose()
    }

    abstract fun onCollect(game: GameScreen)

    fun render(batch: SpriteBatch) {
        stateTime += Gdx.graphics.deltaTime
        val frame = animation.getKeyFrame(stateTime)
        batch.draw(frame, position.x - RADIUS, position.y - RADIUS, RADIUS * 2, RADIUS * 2)
    }

}
