package com.github.tianjicun.tinyrenderer

val logger = Log()

private const val DEBUG = false
private const val INFO = true

class Log {
    fun d(msg: String, t: Throwable? = null) {
        if (DEBUG) {
            println(msg)
            t?.printStackTrace()
        }
    }

    fun i(msg: String) {
        if (INFO) {
            println(msg)
        }
    }

    fun w(msg: String, t: Throwable? = null) {
        System.err.println("Warning: $msg")
        t?.printStackTrace()
    }
}