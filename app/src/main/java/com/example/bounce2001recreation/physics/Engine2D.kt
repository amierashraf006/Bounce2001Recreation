package com.example.bounce2001recreation.physics

import com.example.bounce2001recreation.data.models.BallState
import com.example.bounce2001recreation.data.models.LevelMap
import com.example.bounce2001recreation.data.models.TileType
import kotlin.math.abs

data class PhysicsResult(
    val updatedBall: BallState,
    val hitSpike: Boolean = false,
    val collectedRings: List<Pair<Int, Int>> = emptyList(), // List of (row, col) coordinates
    val reachedExit: Boolean = false
)

object Engine2D {

    // --- PHYSICS CONSTANTS (Tweak these to match the 2001 Nokia feel) ---
    private const val GRAVITY = 980f        // Pixels per second squared
    private const val TERMINAL_VELOCITY = 600f
    private const val MOVE_SPEED = 300f     // Horizontal travel velocity
    private const val JUMP_IMPULSE = -450f   // Upward launch velocity (negative is up)
    private const val BOUNCE_DAMPING = 0.5f  // Elasticity multiplier when hitting floors
    private const val MAX_JUMPS = 2

    /**
     * Updates the ball's position and velocity frame-by-frame based on clock delta.
     * @param oldState Current structural parameters of the ball
     * @param deltaTime Elapsed time since the last frame in seconds (e.g., 0.016s for 60FPS)
     * @param moveLeft Active input state for left movement
     * @param moveRight Active input state for right movement
     * @param attemptJump Active single-trigger input flag for jump mechanics
     */
    fun updateBall(
        oldState: BallState,
        deltaTime: Float,
        moveLeft: Boolean,
        moveRight: Boolean,
        attemptJump: Boolean,
        levelMap: LevelMap?,
        tileSize: Float // Scale factor: how many pixels wide/high a single grid tile is
    ): PhysicsResult {
        // 1. Calculate Target Horizontal Velocity
        var targetVelocityX = 0f
        if (moveLeft) targetVelocityX -= MOVE_SPEED
        if (moveRight) targetVelocityX += MOVE_SPEED

        // 2. Apply Gravity Acceleration
        val gravityDirection = if (oldState.isGravityInverted) -1f else 1f
        var targetVelocityY = oldState.velocityY + (GRAVITY * gravityDirection * deltaTime)

        // Clamp vertical speed to terminal velocity bounds
        if (abs(targetVelocityY) > TERMINAL_VELOCITY) {
            targetVelocityY = if (targetVelocityY > 0) TERMINAL_VELOCITY else -TERMINAL_VELOCITY
        }

        // 3. Handle Jump Command (Only if resting on the ground/ceiling depending on gravity)
        var currentJumpCount = oldState.jumpCount
        if (attemptJump && currentJumpCount < MAX_JUMPS){
            targetVelocityY = JUMP_IMPULSE * gravityDirection
            currentJumpCount++ //Consume 1 jump
        }

        // 4. Calculate Intended Displacement Vectors
        val nextX = oldState.xX + (targetVelocityX * deltaTime)
        val nextY = oldState.yY + (targetVelocityY * deltaTime)

        // 5. Run Level Geometry Collisions if Map Context Exists
        if (levelMap == null) {
            val movedBall = oldState.copy(
                xX = nextX,
                yY = nextY,
                velocityX = targetVelocityX,
                velocityY = targetVelocityY,
                jumpCount = currentJumpCount
            )
            return PhysicsResult(updatedBall = movedBall)
        }

        return resolveCollisions(
            x = nextX,
            y = nextY,
            vx = targetVelocityX,
            vy = targetVelocityY,
            radius = oldState.radius,
            map = levelMap,
            tileSize = tileSize,
            isSuperBall = oldState.isSuperBall,
            isGravityInverted = oldState.isGravityInverted,
            jumpCount = currentJumpCount
        )
    }

    /**
     * Bounding box check comparing ball radius limits against level map rows/cols.
     */
    private fun resolveCollisions(
        x: Float, y: Float,
        vx: Float, vy: Float,
        radius: Float,
        map: LevelMap,
        tileSize: Float,
        isGravityInverted: Boolean,
        jumpCount: Int,
        isSuperBall: Boolean
    ): PhysicsResult {
        var finalX = x
        var finalY = y
        var finalVx = vx
        var finalVy = vy
        var finalJumpCount = jumpCount

        var hitSpike = false
        var reachedExit = false
        val collectedRings = mutableListOf<Pair<Int, Int>>()

        // Simple bounding box envelope around the ball coordinates
        val leftTile = ((finalX - radius) / tileSize).toInt()
        val rightTile = ((finalX + radius) / tileSize).toInt()
        val topTile = ((finalY - radius) / tileSize).toInt()
        val bottomTile = ((finalY + radius) / tileSize).toInt()

        // Loop through surrounding overlapping tiles to evaluate obstacles
        for (row in topTile..bottomTile) {
            for (col in leftTile..rightTile) {
                // Ensure boundaries fall within map indices
                if (row in 0 until map.heightInTiles && col in 0 until map.widthInTiles) {
                    val tileType = map.grid.getOrNull(row)?.getOrNull(col) ?: TileType.EMPTY

                    when(tileType){
                        TileType.BRICK,
                        TileType.GRASSDIRT_FLOAT,
                        TileType.GRASSDIRT_FLOAT_LEFT,
                        TileType.GRASSDIRT_FLOAT_RIGHT,
                        TileType.TREEBARK,
                        TileType.DIRT -> {
                            val tileLeft = col * tileSize
                            val tileRight = tileLeft + tileSize
                            val tileTop = row * tileSize
                            val tileBottom = tileTop + tileSize

                            // Calculate overlap on all 4 sides using live finalX / finalY
                            val overlapLeft = (finalX + radius) - tileLeft
                            val overlapRight = tileRight - (finalX - radius)
                            val overlapTop = (finalY + radius) - tileTop
                            val overlapBottom = tileBottom - (finalY - radius)

                            // Only resolve if the ball is actually penetrating this brick
                            if (overlapLeft > 0f && overlapRight > 0f && overlapTop > 0f && overlapBottom > 0f) {
                                val minOverlapX = minOf(overlapLeft, overlapRight)
                                val minOverlapY = minOf(overlapTop, overlapBottom)

                                // Push out along the shallowest axis so walls & floors work simultaneously
                                if (minOverlapX < minOverlapY) {
                                    if (overlapLeft < overlapRight) {
                                        // Hit left side of brick (moving right)
                                        finalX = tileLeft - radius
                                    } else {
                                        // Hit right side of brick (moving left)
                                        finalX = tileRight + radius
                                    }
                                    finalVx = 0f
                                } else {
                                    if (overlapTop < overlapBottom) {
                                        // Hit top of brick (floor)
                                        finalY = tileTop - radius
                                        finalVy = if (!isGravityInverted) -finalVy * BOUNCE_DAMPING else 0f
                                        if (!isGravityInverted) finalJumpCount = 0
                                    } else {
                                        // Hit bottom of brick (ceiling)
                                        finalY = tileBottom + radius
                                        finalVy = if (isGravityInverted) -finalVy * BOUNCE_DAMPING else 0f
                                        if (isGravityInverted) finalJumpCount = 0
                                    }
                                }
                            }
                        }

                        TileType.GRASSDIRT_SLANTED_LEFT -> {
                            val tileLeft = col * tileSize
                            val tileRight = tileLeft + tileSize
                            val tileTop = row * tileSize
                            val tileBottom = tileTop + tileSize

                            if (finalX >= tileLeft && finalX <= tileRight) {
                                val localX = finalX - tileLeft
                                val surfaceY = tileBottom - localX
                                if (finalY + radius >= surfaceY && finalY - radius <= tileBottom) {
                                    finalY = surfaceY - radius
                                    finalVy = if (!isGravityInverted) -finalVy * BOUNCE_DAMPING else 0f
                                    if (!isGravityInverted) finalJumpCount = 0
                                }
                            }
                        }

                        TileType.GRASSDIRT_SLANTED_RIGHT -> {
                            val tileLeft = col * tileSize
                            val tileRight = tileLeft + tileSize
                            val tileTop = row * tileSize
                            val tileBottom = tileTop + tileSize

                            if (finalX >= tileLeft && finalX <= tileRight) {
                                val localX = finalX - tileLeft
                                val surfaceY = tileTop + localX
                                if (finalY + radius >= surfaceY && finalY - radius <= tileBottom) {
                                    finalY = surfaceY - radius
                                    finalVy = if (!isGravityInverted) -finalVy * BOUNCE_DAMPING else 0f
                                    if (!isGravityInverted) finalJumpCount = 0
                                }
                            }
                        }
                        TileType.SPIKE -> {
                            // Trigger hazard flag so Dev 5 can subtract a life and respawn the ball
                            hitSpike = true
                        }

                        TileType.GOLD_RING -> {
                            // Record the (row, col) of the ring so Dev 5 can add points and change this tile to EMPTY
                            collectedRings.add(Pair(row, col))
                        }

                        TileType.LEVEL_EXIT -> {
                            reachedExit = true
                        }

                        else -> { /* EMPTY or unhandled tiles */ }
                    }
                }
            }
        }

        val updatedBall = BallState(
            xX = finalX,
            yY = finalY,
            radius = radius,
            velocityX = finalVx,
            velocityY = finalVy,
            isSuperBall = isSuperBall,
            isGravityInverted = isGravityInverted,
            jumpCount = finalJumpCount
        )
        return PhysicsResult(
            updatedBall = updatedBall,
            hitSpike = hitSpike,
            collectedRings = collectedRings,
            reachedExit = reachedExit
        )
    }
}