package com.nami.easy

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Texture

object Assets {

    lateinit var ball: Texture
    lateinit var player: Texture

    lateinit var coinsBlank: Texture
    lateinit var coinsCopper: Texture
    lateinit var coinsGold: Texture
    lateinit var coinsSilver: Texture

    fun load() {
        ball = Texture(Gdx.files.internal("textures/ball.png"))
        player = Texture(Gdx.files.internal("textures/skins/carl.png"))

        coinsBlank = Texture(Gdx.files.internal("textures/coins/blank.png"))
        coinsCopper = Texture(Gdx.files.internal("textures/coins/copper.png"))
        coinsGold = Texture(Gdx.files.internal("textures/coins/gold.png"))
        coinsSilver = Texture(Gdx.files.internal("textures/coins/silver.png"))
    }

    fun dispose() {
        ball.dispose()
        player.dispose()
    }

}
