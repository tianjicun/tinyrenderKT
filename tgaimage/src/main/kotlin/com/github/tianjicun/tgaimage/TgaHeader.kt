package com.github.tianjicun.tgaimage

import java.io.InputStream
import java.io.OutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

private const val HEADER_SIZE = 18

class TgaHeader(data: ByteArray) {
    private val buffer: ByteBuffer = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN)

    constructor(
        idLength: Int = 0,
        colorMapType: Int = 0,
        dataTypeCode: Int = 0,
        colorMapOrigin: Int = 0,
        colorMapLength: Int = 0,
        colorMapDepth: Int = 0,
        xOrigin: Int = 0,
        yOrigin: Int = 0,
        width: Int,
        height: Int,
        bitsPerPixel: Int,
        imageDescriptor: Int = 0,
    ) : this(
        byteArrayOf(
            idLength.toByte(),
            colorMapType.toByte(),
            dataTypeCode.toByte(),
            colorMapOrigin.toByte(),
            (colorMapOrigin shr 8).toByte(),
            colorMapLength.toByte(),
            (colorMapLength shr 8).toByte(),
            colorMapDepth.toByte(),
            xOrigin.toByte(),
            (xOrigin shr 8).toByte(),
            yOrigin.toByte(),
            (yOrigin shr 8).toByte(),
            width.toByte(),
            (width shr 8).toByte(),
            height.toByte(),
            (height shr 8).toByte(),
            bitsPerPixel.toByte(),
            imageDescriptor.toByte(),
        )
    )

    val idLength: Int by lazy {
        buffer.get(0).toInt()
    }

    val colorMapType: Int by lazy {
        buffer.get(1).toInt()
    }

    val dataTypeCode: Int by lazy {
        buffer.get(2).toInt()
    }

    val colorMapOrigin: Short by lazy {
        buffer.getShort(3)
    }

    val colorMapLength: Short by lazy {
        buffer.getShort(5)
    }

    val colorMapDepth: Int by lazy {
        buffer.get(7).toInt()
    }

    val xOrigin: Short by lazy {
        buffer.getShort(8)
    }

    val yOrigin: Short by lazy {
        buffer.getShort(10)
    }

    val width: Short by lazy {
        buffer.getShort(12)
    }

    val height: Short by lazy {
        buffer.getShort(14)
    }

    val bitsPerPixel: Int by lazy {
        buffer.get(16).toInt()
    }

    val imageDescriptor: Int by lazy {
        buffer.get(17).toInt()
    }

    fun writeTo(os: OutputStream) {
        os.write(buffer.array())
    }
}

fun InputStream.readTgaHeader(): TgaHeader {
    return TgaHeader(readNBytes(HEADER_SIZE))
}