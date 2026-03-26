package com.nami.easy

import com.badlogic.gdx.Game

class Main : Game() {

    override fun create() {
        setScreen(MainMenuScreen(this))
    }

}
