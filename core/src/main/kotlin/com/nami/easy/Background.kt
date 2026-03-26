package com.nami.easy

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import de.articdive.jnoise.core.api.functions.Interpolation
import de.articdive.jnoise.generators.noise_parameters.fade_functions.FadeFunction
import de.articdive.jnoise.pipeline.JNoise

class Background(
    private val width: Int,
    private val height: Int,

    private val primary: Color,
    private val secondary: Color,

    private val noise: JNoise = JNoise.newBuilder()
        .perlin(0, Interpolation.COSINE, FadeFunction.QUINTIC_POLY)
        .scale(0.1)
        .build()
) {

    var time: Float = 0f
        private set

    val pixmap = Pixmap(width, height, Pixmap.Format.RGBA8888)
    val texture = Texture(pixmap)

    fun update(delta: Float) {
        time += delta

        for (y in 0 until height)
            for (x in 0 until width) {
                val value = noise.evaluateNoise(
                    x.toDouble(),
                    y.toDouble(),
                    time.toDouble()
                ).toFloat()

                val color = Color()
                    .set(primary)
                    .lerp(secondary, (value + 1.0f) / 2.0f)

                pixmap.setColor(color)
                pixmap.drawPixel(x, y)
            }

        texture.draw(pixmap, 0, 0)
    }

}
