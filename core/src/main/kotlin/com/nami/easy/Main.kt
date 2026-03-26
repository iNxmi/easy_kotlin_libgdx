package com.nami.easy

import com.badlogic.gdx.ApplicationAdapter
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.graphics.Camera
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.math.MathUtils.cos
import com.badlogic.gdx.math.MathUtils.sin
import com.badlogic.gdx.math.Matrix4
import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.physics.box2d.*
import com.badlogic.gdx.utils.ScreenUtils
import kotlin.math.pow
import kotlin.random.Random
import kotlin.system.exitProcess

class Main : ApplicationAdapter() {

    val seed = System.currentTimeMillis()
    val random = Random(seed)

    private lateinit var debugRenderer: Box2DDebugRenderer
    private lateinit var camera: Camera
    private lateinit var world: GameWorld

    var score = 0.0f

    private lateinit var player: Player
    private val balls = mutableSetOf<Ball>()
    private val coins = mutableSetOf<Coin>()

    private lateinit var background: Background

    private val positions = setOf(
        Vector2(-6.0f, -6.0f),
        Vector2(6.0f, -6.0f),
        Vector2(-6.0f, 6.0f),
        Vector2(6.0f, 6.0f)
    )
    private var position = positions.random(random)
    private var destination: Vector2? = null
    private var moveStartMs: Long? = null
    private val movementMap = getMovementMap(positions)

    enum class Direction {
        UP, DOWN, LEFT, RIGHT
    }

    private fun getMovementMap(positions: Set<Vector2>): Map<Pair<Vector2, Direction>, Vector2> {
        val result = mutableMapOf<Pair<Vector2, Direction>, Vector2>()

        for (position in positions) {
            val up = positions.filter { it.x == position.x }.sortedBy { it.y }.firstOrNull { it.y > position.y }
            if (up != null)
                result[Pair(position, Direction.UP)] = up

            val down =
                positions.filter { it.x == position.x }.sortedByDescending { it.y }.firstOrNull { it.y < position.y }
            if (down != null)
                result[Pair(position, Direction.DOWN)] = down

            val left =
                positions.filter { it.y == position.y }.sortedByDescending { it.x }.firstOrNull { it.x < position.x }
            if (left != null)
                result[Pair(position, Direction.LEFT)] = left

            val right = positions.filter { it.y == position.y }.sortedBy { it.x }.firstOrNull { it.x > position.x }
            if (right != null)
                result[Pair(position, Direction.RIGHT)] = right
        }

        return result.toMap()
    }

    private lateinit var batch: SpriteBatch
    private lateinit var font: BitmapFont

    override fun create() {
        Assets.load()
        World.setVelocityThreshold(0.0f)

        batch = SpriteBatch()
        font = BitmapFont()

        val game = this
        world = GameWorld()
        world.world.setContactListener(object : ContactListener {
            override fun beginContact(contact: Contact) {
                val fixtureA = contact.fixtureA
                val fixtureB = contact.fixtureB

                val bodyA = fixtureA.body
                val bodyB = fixtureB.body

                if ((bodyA.userData is Player && bodyB.userData is Ball) || (bodyA.userData is Ball && bodyB.userData is Player)) {
                    println("game over!")
//                    exitProcess(0)
                }

                if ((bodyA.userData is Player && bodyB.userData is Coin) || (bodyA.userData is Player && bodyB.userData is Coin)) {
                    val coin = (bodyA.userData as? Coin ?: bodyB.userData) as Coin
                    coin.onCollect(game)

                    world.queue {
                        world.world.destroyBody(coin.body)
                        coins.remove(coin)
                    }
                }
            }

            override fun endContact(contact: Contact) {}
            override fun preSolve(contact: Contact, oldManifold: Manifold) {}
            override fun postSolve(contact: Contact, impulse: ContactImpulse) {}
        })

        debugRenderer = Box2DDebugRenderer()
        camera = OrthographicCamera(15.0f, 15.0f)

        createWall(world)

        player = Player(world.world, position)

        background = Background(
            width = 15,
            height = 15,
            primary = Color.GREEN,
            secondary = Color.BLUE
        )
    }

    fun spawnCoin() = world.queue {
        val index = random.nextInt(15)
        val coin = if (index <= 10)
            CoinCopper(world.world)
        else if (index <= 13)
            CoinSilver(world.world)
        else CoinGold(world.world)

        val rad: Float = random.nextFloat() * Math.PI.toFloat() * 2.0f
        coin.linearVelocity = Vector2(cos(rad), sin(rad)).scl(5.0f)

        coins.add(coin)
    }

    fun spawnBall() = world.queue {
        val ball = Ball(world)
        ball.position = Vector2(0f, 0f)

        val rad: Float = random.nextFloat() * Math.PI.toFloat() * 2.0f
        ball.linearVelocity = Vector2(sin(rad), cos(rad)).scl(
            random.nextFloat() * (Ball.SPEED_MAX - Ball.SPEED_MIN) + Ball.SPEED_MIN
        )

        balls.add(ball)
    }

    fun createWall(world: GameWorld) {
        val bodyDef = BodyDef()
        bodyDef.type = BodyDef.BodyType.StaticBody

        val body = world.world.createBody(bodyDef)

        val shape = ChainShape()
        shape.createLoop(
            floatArrayOf(
                -6.5f, -6.5f,
                6.5f, -6.5f,
                6.5f, 6.5f,
                -6.5f, 6.5f
            )
        )

        val fixtureDef = FixtureDef()
        fixtureDef.shape = shape

        body.createFixture(fixtureDef)
        shape.dispose()
    }

    private var startTime = System.currentTimeMillis()
    private var lastScoreTime = System.currentTimeMillis()
    private var lastCoinTime = System.currentTimeMillis()
    private var lastBallTime = System.currentTimeMillis()
    override fun render() {
        if ((System.currentTimeMillis() - lastScoreTime) > 1000) {
            score += 10
            lastScoreTime += 1000
        }

        val timeCoin = coins.size * coins.size + 3
        if ((System.currentTimeMillis() - lastCoinTime) / 1000 > timeCoin) {
            spawnCoin()
            lastCoinTime += timeCoin * 1000
        }

        val timeBall = balls.size * balls.size * balls.size + 5
        if ((System.currentTimeMillis() - lastBallTime) / 1000 > timeBall) {
            spawnBall()
            lastBallTime += timeBall * 1000
        }

        if (destination == null) {
            val direction = Vector2()
            if (Gdx.input.isKeyPressed(Input.Keys.W)) direction.add(0.0f, 1.0f)
            if (Gdx.input.isKeyPressed(Input.Keys.S)) direction.add(0.0f, -1.0f)
            if (Gdx.input.isKeyPressed(Input.Keys.A)) direction.add(-1.0f, 0.0f)
            if (Gdx.input.isKeyPressed(Input.Keys.D)) direction.add(1.0f, 0.0f)

            if (direction.len() == 1.0f) {
                val dir = when (direction) {
                    Vector2(0.0f, 1.0f) -> Direction.UP
                    Vector2(0.0f, -1.0f) -> Direction.DOWN
                    Vector2(-1.0f, 0.0f) -> Direction.LEFT
                    Vector2(1.0f, 0.0f) -> Direction.RIGHT
                    else -> null
                }

                if (dir != null) {
                    val dest = movementMap[Pair(player.position, dir)]
                    if (dest != null) {
                        destination = dest
                        moveStartMs = System.currentTimeMillis()
                    }
                }
            }
        }

        ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1.0f)
        world.step()

        if (destination != null) {
            val durationPerMeter = 40.0f
            val duration = Vector2(destination).sub(position).len() * durationPerMeter
            val value = ((System.currentTimeMillis() - moveStartMs!!).toFloat() / duration).coerceIn(0.0f, 1.0f)
            val t = (1.0 - (1.0 - value).pow(3.0)).toFloat()
            player.position = Vector2(position).lerp(destination, t)
            if (value == 1.0f) {
                position = destination!!
                destination = null
                moveStartMs = null
            }
        } else {
            player.position = position
        }

        camera.update()

        background.update(Gdx.graphics.deltaTime)

        batch.apply {
            begin()

            projectionMatrix = camera.combined

            draw(background.texture, -7.5f, -7.5f, 15f, 15f)

            player.render(this)

            for (ball in balls) {
                setColor(1f, 0f, 0f, 1f)
                ball.render(this)
            }
            setColor(1f, 1f, 1f, 1f)

            for (coin in coins)
                coin.render(this)

            projectionMatrix = Matrix4().setToOrtho2D(
                0f, 0f,
                Gdx.graphics.width.toFloat(),
                Gdx.graphics.height.toFloat()
            )

            val energy = balls.sumOf {
                0.5f * it.mass * it.linearVelocity.len().toDouble().pow(2.0)
            } + coins.sumOf {
                0.5f * it.mass * it.linearVelocity.len().toDouble().pow(2.0)
            }

            font.draw(this, "Score=$score", 16f, 64f)
            font.draw(this, "Time=${(System.currentTimeMillis() - startTime) / 1000.0f}", 16f, 48f)
            font.draw(this, "FPS=${1.0f / Gdx.graphics.deltaTime}", 16f, 32f)
            font.draw(this, "Total Projectile Energy=$energy", 16f, 16f)

            end()
        }

//        debugRenderer.render(world, camera.combined)
    }

    override fun dispose() {
        world.world.dispose()
        Assets.dispose()
    }

}
