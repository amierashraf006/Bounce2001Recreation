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
        var targetVelocityX = oldState.velocityX
        val accel = 1500f * deltaTime

        if (moveLeft) {
            targetVelocityX = (targetVelocityX - accel).coerceAtLeast(-MOVE_SPEED)
        } else if (moveRight) {
            targetVelocityX = (targetVelocityX + accel).coerceAtMost(MOVE_SPEED)
        } else {
            // Gentle friction when no buttons are pressed (allows rolling down slopes)
            targetVelocityX *= 0.92f
            if (abs(targetVelocityX) < 6.5f) targetVelocityX = 0f
        }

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
            currentJumpCount++ //Con // sume 1 jump
            com.example.bounce2001recreation.ui.audio.SoundManager.playJump()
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
            jumpCount = currentJumpCount,
            deltaTime = deltaTime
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
        isSuperBall: Boolean,
        deltaTime: Float

    ): PhysicsResult {
        var finalX = x
        var finalY = y
        var finalVx = vx
        var finalVy = vy
        var finalJumpCount = jumpCount
        var finalIsGravityInverted = isGravityInverted

        var hitWater = false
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
                                if (minOverlapX < minOverlapY && finalY >= tileTop) {
                                    // Side wall hit (only trigger if ball center isn't already above the ledge!)
                                    if (overlapLeft < overlapRight) {
                                        finalX = tileLeft - radius
                                    } else {
                                        finalX = tileRight + radius
                                    }
                                    finalVx = 0f
                                } else {
                                    // Floor / ceiling hit (allows rolling smoothly onto flat ledges from slopes!)
                                    if (overlapTop < overlapBottom) {
                                        finalY = tileTop - radius
                                        finalVy = if (!finalIsGravityInverted) -finalVy * BOUNCE_DAMPING else 0f
                                        if (!finalIsGravityInverted) finalJumpCount = 0
                                    } else {
                                        finalY = tileBottom + radius
                                        finalVy = if (finalIsGravityInverted) -finalVy * BOUNCE_DAMPING else 0f
                                        if (finalIsGravityInverted) finalJumpCount = 0
                                    }
                                }
                            }
                        }

                        TileType.GRASSDIRT_SLANTED_LEFT -> {
                            val tileLeft = col * tileSize
                            val tileRight = tileLeft + tileSize
                            val tileTop = row * tileSize
                            val tileBottom = tileTop + tileSize

                            // On a '/' slope, the ball touches the ramp slightly to the right of its center
                            val contactX = finalX + (radius * 0.707f)

                            if (contactX >= tileLeft && finalX - radius <= tileRight) {
                                val localX = (contactX - tileLeft).coerceIn(0f, tileSize)
                                val surfaceY = tileBottom - localX
                                // Match the circle's bottom-right edge to the ramp surface
                                val ballContactY = finalY + (radius * 0.707f)

                                if (ballContactY >= surfaceY && finalY - radius <= tileBottom) {
                                    finalY = surfaceY - (radius * 0.707f)
                                    finalVy = if (!finalIsGravityInverted) -finalVy * BOUNCE_DAMPING else 0f
                                    if (!finalIsGravityInverted) {
                                        finalJumpCount = 0
                                        finalVx -= GRAVITY * 0.7f * deltaTime
                                    }
                                }
                            }
                        }

                        TileType.GRASSDIRT_SLANTED_RIGHT -> {
                            val tileLeft = col * tileSize
                            val tileRight = tileLeft + tileSize
                            val tileTop = row * tileSize
                            val tileBottom = tileTop + tileSize

                            // On a '\' slope, the ball touches the ramp slightly to the left of its center
                            val contactX = finalX - (radius * 0.707f)

                            if (finalX + radius >= tileLeft && contactX <= tileRight) {
                                val localX = (contactX - tileLeft).coerceIn(0f, tileSize)
                                val surfaceY = tileTop + localX
                                // Match the circle's bottom-left edge to the ramp surface
                                val ballContactY = finalY + (radius * 0.707f)

                                if (ballContactY >= surfaceY && finalY - radius <= tileBottom) {
                                    finalY = surfaceY - (radius * 0.707f)
                                    finalVy = if (!finalIsGravityInverted) -finalVy * BOUNCE_DAMPING else 0f
                                    if (!finalIsGravityInverted) {
                                        finalJumpCount = 0
                                        finalVx += GRAVITY * 0.7f * deltaTime
                                    }
                                }
                            }
                        }

                        TileType.WATER -> {
                            val tileLeft = col * tileSize
                            val tileRight = tileLeft + tileSize
                            val tileTop = row * tileSize
                            val tileBottom = tileTop + tileSize

                            // Check if the ball is actually overlapping this water tile
                            if (finalX + radius > tileLeft && finalX - radius < tileRight &&
                                finalY + radius > tileTop && finalY - radius < tileBottom) {

                                // Only apply water physics once per frame (in case the ball touches 2 water tiles)
                                if (!hitWater) {
                                    hitWater = true

                                    // 1. How deep is the ball in the water? (0.0 = surface, 1.0 = fully underwater)
                                    val submerged = (((finalY + radius) - tileTop) / (radius * 2f)).coerceIn(0f, 1f)

                                    // 2. Ball buoyancy (~2.2x GRAVITY so it floats comfortably at the surface)
                                    val buoyancy = (GRAVITY * 2.2f) * submerged * deltaTime
                                    finalVy += if (!finalIsGravityInverted) -buoyancy else buoyancy

                                    // 3. Water drag so it slows down and settles on top
                                    finalVx *= 0.92f
                                    finalVy *= 0.88f

                                    // 4. Allow jumping from the water
                                    finalJumpCount = 0
                                }
                            }
                        }

                        TileType.GRAVITY_UP -> {
                            val tileLeft = col * tileSize
                            val tileRight = tileLeft + tileSize
                            val tileTop = row * tileSize
                            val tileBottom = tileTop + tileSize

                            if (finalX + radius > tileLeft && finalX - radius < tileRight &&
                                finalY + radius > tileTop && finalY - radius < tileBottom) {

                                if (!finalIsGravityInverted) {
                                    finalIsGravityInverted = true
                                    finalJumpCount = 0 // Reset jump so player can jump off ceiling once they reach it
                                }
                            }
                        }

                        TileType.GRAVITY_DOWN -> {
                            val tileLeft = col * tileSize
                            val tileRight = tileLeft + tileSize
                            val tileTop = row * tileSize
                            val tileBottom = tileTop + tileSize

                            if (finalX + radius > tileLeft && finalX - radius < tileRight &&
                                finalY + radius > tileTop && finalY - radius < tileBottom) {

                                if (finalIsGravityInverted) {
                                    finalIsGravityInverted = false
                                    finalJumpCount = 0 // Reset jump so player can jump once back on the floor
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
        // 2. SCREEN / MAP BOUNDARY CHECK (Option 2: Bottom edge kills & respawns)
        val mapWidth = map.widthInTiles * tileSize
        val mapHeight = map.heightInTiles * tileSize

        // Keep inside Left & Right edges
        if (finalX < radius) {
            finalX = radius
            finalVx = 0f
        } else if (finalX > mapWidth - radius) {
            finalX = mapWidth - radius
            finalVx = 0f
        }

        // Keep inside Top edge (ceiling)
        if (finalY < radius) {
            finalY = radius
            finalVy = if (finalIsGravityInverted) -finalVy * BOUNCE_DAMPING else 0f
            if (finalIsGravityInverted) finalJumpCount = 0
        }

        // Bottom edge: Trigger death/respawn once the ball completely falls past the bottom
        if (finalY - radius > mapHeight) {
            hitSpike = true
        }

        val updatedBall = BallState(
            xX = finalX,
            yY = finalY,
            radius = radius,
            velocityX = finalVx,
            velocityY = finalVy,
            isSuperBall = isSuperBall,
            isGravityInverted = finalIsGravityInverted,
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