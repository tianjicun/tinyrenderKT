package com.github.tianjicun.tgaimage

import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.nio.ByteBuffer

internal const val INFO = true

class TgaImage(
    val width: Int, val height: Int, val bytesPerPixel: Int, arr: ByteArray
) {
    private val buffer: ByteBuffer = ByteBuffer.wrap(arr)

    constructor(
        width: Int,
        height: Int,
        bytesPerPixel: Int = Format.GrayScale.bpp,
        defaultColor: TgaColor,
    ) : this(
        width,
        height,
        bytesPerPixel,
        ByteArray(width * height * bytesPerPixel),
    ) {
        buffer.position(0)
        repeat(width * height) {
            buffer.put(defaultColor.bytes)
        }
    }

    fun setColor(x: Int, y: Int, color: TgaColor) {
        ensureCoordinates(x, y)
        check(color.bytesPerPixel <= bytesPerPixel) {
            "Color bpp specified (${color.bytesPerPixel}) isn't compatible with image bpp: $bytesPerPixel"
        }
        val index = coordinatesToIndex(x, y)
        buffer.put(index, color.bytes)
    }

    fun getColor(x: Int, y: Int): TgaColor {
        ensureCoordinates(x, y)
        val index = coordinatesToIndex(x, y)
        val arr = ByteArray(bytesPerPixel).also {
            buffer.get(index, it)
        }
        return TgaColor(arr)
    }

    fun writeToFile(filename: String, vFlip: Boolean = false, rle: Boolean = false) {
        val footer = "TRUEVISION-XFILE.\u0000".toByteArray(charset = Charsets.US_ASCII)
        val header = TgaHeader(
            width = width,
            height = height,
            bitsPerPixel = bytesPerPixel shl 3,
            dataTypeCode = if (bytesPerPixel == Format.GrayScale.bpp) {
                if (rle) 11 else 3
            } else {
                if (rle) 10 else 2
            },
            imageDescriptor = if (vFlip) 0x00 else 0x20,
        )
        val file = File(filename).also {
            if (!it.parentFile.exists()) it.parentFile.mkdirs()
        }
        FileOutputStream(file).use { os ->
            header.writeTo(os)
            if (rle) {
                TODO("Not implemented")
            } else {
                os.write(buffer.array())
                // Developer and extension area
                os.write(ByteArray(8))
                os.write(footer)
            }
        }
    }

    fun flipVertically() {
        val rowBytes = width * bytesPerPixel
        val u = ByteArray(rowBytes)
        val b = ByteArray(rowBytes)
        for (i in 0 until height / 2) {
            val j = rowBytes * i
            val k = rowBytes * (height - 1 - i)
            buffer.get(j, u)
            buffer.get(k, b)
            buffer.put(j, b)
            buffer.put(k, u)
        }
    }

    fun flipHorizontally() {
        val l = ByteArray(bytesPerPixel)
        val r = ByteArray(bytesPerPixel)
        for (i in 0 until height) {
            val k = width * bytesPerPixel * i
            for (j in 0 until width / 2) {
                val m = j * bytesPerPixel + k
                val n = (width - j - 1) * bytesPerPixel + k
                buffer.get(m, l)
                buffer.get(n, r)
                buffer.put(m, r)
                buffer.put(n, l)
            }
        }
    }

    private fun coordinatesToIndex(x: Int, y: Int): Int {
        return (y * width + x) * bytesPerPixel
    }

    private fun ensureCoordinates(x: Int, y: Int) {
        check(x in 0 until width && y in 0 until height) {
            "Coordinates specified ($x, $y) are out of image boundary ($width, $height)"
        }
    }
}

fun readTgaFile(filename: String): TgaImage {
    val file = File(filename)
    check(file.exists() && file.isFile) {
        "Invalid TGA file: $filename"
    }
    return readTgaFile(file)
}

fun readTgaFile(file: File): TgaImage {
    FileInputStream(file).use { inputStream ->
        val header = inputStream.readTgaHeader()
        val w = header.width.toInt()
        val h = header.height.toInt()
        val bpp: Int = header.bitsPerPixel shr 3
        check(w > 0 && h > 0 && bpp in Format.entries.map(Format::bpp)) {
            "Invalid header info: width=$w, height=$h, bpp=$bpp"
        }
        if (INFO) println("TGA header info: width=$w, height=$h, bpp=${bpp shl 3}")
        val buffer = ByteArray(bpp * w * h)
        when (header.dataTypeCode) {
            3, 2 -> {
                inputStream.read(buffer)
            }

            10, 11 -> {
                val pixelCount = w * h
                var currentPixel = 0
                var currentByte = 0
                val colorBuffer = ByteArray(bpp)
                val arr = ByteArray(1)
                do {
                    inputStream.read(arr)
                    val chunkHeader = arr[0]
                    if (chunkHeader.takeHighestOneBit() < 0) {
                        inputStream.read(colorBuffer)
                        val ch = chunkHeader.toColorInt() - 128
                        for (i in 0..ch) {
                            for (j in 0 until bpp) buffer[currentByte++] = colorBuffer[j]
                            currentPixel++
                        }
                    } else {
                        for (i in 0..chunkHeader) {
                            inputStream.read(colorBuffer)
                            for (j in 0 until bpp) buffer[currentByte++] = colorBuffer[j]
                            currentPixel++
                        }
                    }
                } while (currentPixel < pixelCount)
            }

            else -> {
                if (INFO) println("Unknown dataTypeCode ${header.dataTypeCode}")
            }
        }
        val image = TgaImage(w, h, bpp, buffer)
        if (header.imageDescriptor and 0x20 == 0) image.flipVertically()
        else if (header.imageDescriptor and 0x10 != 0) image.flipHorizontally()
        return image
    }
}