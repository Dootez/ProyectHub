package com.eneko.proyecthub

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform