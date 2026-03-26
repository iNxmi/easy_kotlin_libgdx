package com.nami.easy

import com.badlogic.gdx.physics.box2d.World

class CoinGold(world: World) : Coin(world, Assets.coinsGold) {

    override fun onCollect(game: GameScreen) {
        game.spawnCoin()
        game.spawnCoin()
        game.spawnCoin()
        game.spawnCoin()
        game.spawnCoin()
    }

}
