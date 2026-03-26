package com.nami.easy

import com.badlogic.gdx.physics.box2d.World

class CoinSilver(world: World) : Coin(world, Assets.coinsSilver) {

    override fun onCollect(game: GameScreen) {
        game.score *= 1.10f
    }

}
