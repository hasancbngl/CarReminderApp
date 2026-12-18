package com.hasancbngl.carreminderapp

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
