package com.datereminder.util

object HashUtils {

    fun hashPassword(password: String): String {
        var hash = 0
        for (char in password) {
            hash = (hash shl 5) - hash + char.code
            hash = hash and hash
        }
        return kotlin.math.abs(hash).toString(16)
    }

    fun generateId(): String {
        return System.currentTimeMillis().toString() + (1..9).map {
            "abcdefghijklmnopqrstuvwxyz0123456789".random()
        }.joinToString("")
    }
}
