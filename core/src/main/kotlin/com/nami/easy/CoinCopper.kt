package com.nami.easy

import com.badlogic.gdx.physics.box2d.World

class CoinCopper(world: World) : Coin(world, Assets.coinsCopper) {

    override fun onCollect(game: GameScreen) {
        game.score += 50.0f
    }

}
