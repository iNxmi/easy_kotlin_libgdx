package com.nami.easy

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.ScreenAdapter
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.ui.Skin
import com.badlogic.gdx.utils.viewport.ScreenViewport

class MainMenuScreen(
    val main: Main
) : ScreenAdapter() {

    private lateinit var stage: Stage
    private lateinit var skin: Skin

    override fun show() {
        stage = Stage(ScreenViewport())
        Gdx.input.inputProcessor = stage

        skin = Skin(Gdx.files.internal("themes/cloud-form/cloud-form-ui.json"))

        val ui = MainMenuUI(
            skin,
            onPlay = {
                 main.screen = GameScreen(main)
            },
            onSettings = {
                println("Open settings")
            },
            onExit = {
                Gdx.app.exit()
            }
        )

        stage.addActor(ui)
    }

    override fun render(delta: Float) {
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)
        stage.act(delta)
        stage.draw()
    }

    override fun resize(width: Int, height: Int) {
        stage.viewport.update(width, height, true)
    }

    override fun dispose() {
        stage.dispose()
        skin.dispose()
    }

}
