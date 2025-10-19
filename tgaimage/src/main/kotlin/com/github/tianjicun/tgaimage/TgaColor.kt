package com.github.tianjicun.tgaimage

const val GRAY_CHANNEL = 0
const val BLUE_CHANNEL = 0
const val GREEN_CHANNEL = 1
const val RED_CHANNEL = 2
const val ALPHA_CHANNEL = 3

class TgaColor(internal val bytes: ByteArray) {
    constructor(blue: Int, green: Int, red: Int, alpha: Int = 255, bpp: Int = Format.RGBA.bpp) : this(
        ByteArray(bpp) { channel ->
            when (channel) {
                GREEN_CHANNEL -> green.toByte()
                RED_CHANNEL -> red.toByte()
                ALPHA_CHANNEL -> alpha.toByte()
                else -> blue.toByte()
            }
        })

    constructor(gray: Int) : this(
        ByteArray(Format.GrayScale.bpp) { _ -> gray.toByte() })

    val bytesPerPixel: Int by lazy {
        bytes.size
    }

    val blue: Int by lazy {
        get(BLUE_CHANNEL)
    }

    val gray: Int by lazy {
        get(GRAY_CHANNEL)
    }

    val green: Int by lazy {
        get(GREEN_CHANNEL)
    }

    val red: Int by lazy {
        get(RED_CHANNEL)
    }

    val alpha: Int by lazy {
        get(ALPHA_CHANNEL)
    }

    operator fun get(channel: Int): Int {
        return bytes[channel].toColorInt()
    }

    operator fun set(channel: Int, value: Int) {
        bytes[channel] = value.toByte()
    }

    inline fun forEachChannel(block: TgaColor.(channel: Int, value: Int) -> Unit) {
        val maxChannel = if (bytesPerPixel == Format.GrayScale.bpp) GRAY_CHANNEL else RED_CHANNEL
        for (channel in GRAY_CHANNEL..maxChannel) {
            val value = get(channel)
            block(channel, value)
        }
    }
}

/**
 * Converts a byte to an integer in [0, 255]
 */
fun Byte.toColorInt(): Int {
    return toUByte().toInt()
}