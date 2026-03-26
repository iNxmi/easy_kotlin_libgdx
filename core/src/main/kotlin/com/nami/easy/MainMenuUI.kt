package com.nami.easy

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Skin
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener

class MainMenuUI(
    private val skin: Skin,
    val onPlay: () -> Unit,
    val onSettings: () -> Unit,
    val onExit: () -> Unit
) : Table() {

    init {

        val font = BitmapFont()
        skin.add("default-font", font)

// Label style MUST reference the font
        val labelStyle = Label.LabelStyle()
        labelStyle.font = font
        labelStyle.fontColor = Color.WHITE
        skin.add("default", labelStyle)

        setFillParent(true)

        val title = Label("My Game", skin)
        title.setFontScale(2f)

        val playButton = TextButton("Play", skin)
        val settingsButton = TextButton("Settings", skin)
        val exitButton = TextButton("Exit", skin)

        add(title).padBottom(40f)
        row()

        add(playButton).width(200f).pad(10f)
        row()

        add(settingsButton).width(200f).pad(10f)
        row()

        add(exitButton).width(200f).pad(10f)

        // Listeners
        playButton.onClick { onPlay() }
        settingsButton.onClick { onSettings() }
        exitButton.onClick { onExit() }
    }
}

fun Actor.onClick(action: () -> Unit) {
    addListener(object : ClickListener() {
        override fun clicked(event: InputEvent?, x: Float, y: Float) {
            action()
        }
    })
}
