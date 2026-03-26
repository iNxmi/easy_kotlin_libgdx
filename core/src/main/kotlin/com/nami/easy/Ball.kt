package com.nami.easy

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.g2d.ParticleEffect
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.physics.box2d.*

class Ball(world: GameWorld) : Entity {

    companion object {
        const val RADIUS = 0.375f
        const val SPEED_MIN = 2.0f
        const val SPEED_MAX = 7.0f
    }

    private val particle: ParticleEffect = ParticleEffect()

    override var body: Body
        private set

    init {
        particle.load(
            Gdx.files.internal("particles/trail.p"),
            Gdx.files.internal("textures/particles")
        )
        particle.start()

        val bodyDef = BodyDef()
        bodyDef.type = BodyDef.BodyType.DynamicBody

        body = world.world.createBody(bodyDef)
        body.userData = this

        val shape = CircleShape()
        shape.radius = RADIUS

        val fixtureDef = FixtureDef()
        fixtureDef.shape = shape
        fixtureDef.density = 1f
        fixtureDef.friction = 0.0f
        fixtureDef.restitution = 1.0f

        body.createFixture(fixtureDef)
        shape.dispose()
    }

    fun render(batch: SpriteBatch) {
        particle.update(Gdx.graphics.deltaTime)
        particle.setPosition(position.x, position.y)

        val speed = body.linearVelocity.len()
        val t = (speed - SPEED_MIN) / (SPEED_MAX - SPEED_MIN)
        val color = Color()
        if (t < 0.5f) {
            color.set(Color.GREEN).lerp(Color.YELLOW, t / 0.5f)
        } else {
            color.set(Color.YELLOW).lerp(Color.RED, (t - 0.5f) / 0.5f)
        }

        particle.emitters.forEach { it.tint.colors = floatArrayOf(color.r, color.g, color.b, color.a) }

        batch.setColor(color)
        particle.draw(batch)
        batch.draw(Assets.ball, position.x - RADIUS, position.y - RADIUS, RADIUS * 2, RADIUS * 2)
        batch.setColor(Color.WHITE)
    }

}
