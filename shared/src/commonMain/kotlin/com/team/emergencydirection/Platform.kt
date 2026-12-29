package com.team.emergencydirection

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
