package org.example.kodeopolis

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform