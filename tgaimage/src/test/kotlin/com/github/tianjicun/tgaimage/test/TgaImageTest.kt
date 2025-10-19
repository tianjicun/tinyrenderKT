package com.github.tianjicun.tgaimage.test

import com.github.tianjicun.tgaimage.TgaColor
import com.github.tianjicun.tgaimage.TgaImage
import com.github.tianjicun.tgaimage.readTgaFile
import com.github.tianjicun.tgaimage.readTgaHeader
import org.junit.jupiter.api.assertDoesNotThrow
import java.io.File
import java.io.FileInputStream
import kotlin.test.Test

class TgaImageTest {
    val filename = "..//assets//obj//african_head//african_head_nm.tga"

    @Test
    fun testFileHeaderRead() {
        FileInputStream(File(filename)).use { inputStream ->
            val header = inputStream.readTgaHeader().also {
                println("""
                    h = ${it.height}, w = ${it.width}, bpp = ${it.bitsPerPixel.toInt()},
                    dataTypeCode=${it.dataTypeCode.toInt()}
                    imageDescriptor=${it.imageDescriptor.toInt()}
                """.trimIndent())
            }
        }
    }

    @Test
    fun testFileRead() {
        assertDoesNotThrow {
            readTgaFile(filename)
        }
    }

    @Test
    fun testWriteToFile() {
        val frameBuffer = TgaImage(64, 64, 4, TgaColor(177, 195, 209, 255))
        frameBuffer.setColor(40, 40, TgaColor(240, 40, 40, 255))
        assertDoesNotThrow {
            frameBuffer.writeToFile("..//out//framebuffer_test.tga")
        }
    }
}