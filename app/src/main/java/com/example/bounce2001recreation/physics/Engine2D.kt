package com.example.bounce2001recreation.physics

import com.example.bounce2001recreation.data.models.BallState
import com.example.bounce2001recreation.data.models.LevelMap
import com.example.bounce2001recreation.data.models.TileType
import kotlin.math.abs

object Engine2D {

    // --- PHYSICS CONSTANTS (Tweak these to match the 2001 Nokia feel) ---
    private const val GRAVITY = 980f        // Pixels per second squared
    private const val TERMINAL_VELOCITY = 600f
    private const val MOVE_SPEED = 300f     // Horizontal travel velocity
    private const val JUMP_IMPULSE = -450f   // Upward launch velocity (negative is up)
    private const val BOUNCE_DAMPING = 0.5f  // Elasticity multiplier when hitting floors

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
    ): BallState {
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
        if (attemptJump) {
            // For now, allow simple continuous impulse mapping.
            // Dev 5 will integrate structured surface evaluations later.
            targetVelocityY = JUMP_IMPULSE * gravityDirection
        }

        // 4. Calculate Intended Displacement Vectors
        val nextX = oldState.xX + (targetVelocityX * deltaTime)
        val nextY = oldState.yY + (targetVelocityY * deltaTime)

        // 5. Run Level Geometry Collisions if Map Context Exists
        if (levelMap == null) {
            return oldState.copy(
                xX = nextX,
                yY = nextY,
                velocityX = targetVelocityX,
                velocityY = targetVelocityY
            )
        }

        return resolveCollisions(
            nextX, nextY,
            targetVelocityX, targetVelocityY,
            oldState.radius, levelMap, tileSize, oldState.isGravityInverted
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
        isGravityInverted: Boolean
    ): BallState {
        var finalX = x
        var finalY = y
        var finalVx = vx
        var finalVy = vy

        // Simple bounding box envelope around the ball coordinates
        val leftTile = ((x - radius) / tileSize).toInt()
        val rightTile = ((x + radius) / tileSize).toInt()
        val topTile = ((y - radius) / tileSize).toInt()
        val bottomTile = ((y + radius) / tileSize).toInt()

        // Loop through surrounding overlapping tiles to evaluate obstacles
        for (row in topTile..bottomTile) {
            for (col in leftTile..rightTile) {
                // Ensure boundaries fall within map indices
                if (row in 0 until map.heightInTiles && col in 0 until map.widthInTiles) {
                    val tileType = map.grid.getOrNull(row)?.getOrNull(col) ?: TileType.EMPTY

                    if (tileType == TileType.BRICK) {
                        // Determine overlap dimension depths to evaluate intercept vectors
                        val tileLeft = col * tileSize
                        val tileTop = row * tileSize

                        // Rudimentary block intersection correction
                        if (vy > 0 && (y + radius) > tileTop && (y - radius) < tileTop) {
                            // Hit floor block
                            finalY = tileTop - radius
                            finalVy = if (!isGravityInverted) -finalVy * BOUNCE_DAMPING else 0f
                        } else if (vy < 0 && (y - radius) < (tileTop + tileSize) && (y + radius) > tileTop) {
                            // Hit ceiling block
                            finalY = tileTop + tileSize + radius
                            finalVy = if (isGravityInverted) -finalVy * BOUNCE_DAMPING else 0f
                        }
                    }
                }
            }
        }

        return BallState(
            xX = finalX,
            yY = finalY,
            radius = radius,
            velocityX = finalVx,
            velocityY = finalVy,
            isGravityInverted = isGravityInverted
        )
    }
}