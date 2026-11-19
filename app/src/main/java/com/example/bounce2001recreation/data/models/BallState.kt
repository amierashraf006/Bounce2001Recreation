package com.example.bounce2001recreation.data.models

data class BallState (
    val xX: Float = 0f,          // Grid or pixel X position (anchor: center)
    val yY: Float = 0f,          // Grid or pixel Y position (anchor: center)
    val radius: Float = 16f,     // Hitbox size (changes via pump items)
    val velocityX: Float = 0f,   // Current horizontal momentum
    val velocityY: Float = 0f,   // Current vertical momentum
    val isSuperBall: Boolean = false, // True if inflated/heavy status is active
    val isGravityInverted: Boolean = false,
    val jumpCount: Int = 0
)