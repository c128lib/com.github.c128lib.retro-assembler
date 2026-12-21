/*
MIT License

Copyright (c) 2018-2025 c64lib: The Ultimate Commodore 64 Library
Copyright (c) 2018-2025 Maciej Małecki

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
*/
package com.github.c128lib.rbt.processors.image.adapters.out.file

import com.github.c128lib.rbt.processors.image.domain.Image
import com.github.c128lib.rbt.shared.domain.Color
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import java.io.File
import java.nio.file.Files
import org.gradle.api.Project
import org.mockito.Mockito

class VdcCharsetWriterTest :
    BehaviorSpec({
      fun createTestImage(): Image {
        val image = Image(16, 16)

        image[0, 0] = Color(255, 255, 255, 255)
        image[7, 0] = Color(255, 255, 255, 255)
        image[15, 7] = Color(255, 255, 255, 255)
        image[15, 15] = Color(255, 255, 255, 255)

        return image
      }

      Given("a VdcCharsetWriter instance") {
        val project = Mockito.mock(Project::class.java)
        val writer = VdcCharsetWriter(project)

        When("writing a valid 16x16 image to a file") {
          val image = createTestImage()
          val outputFile = File.createTempFile("vdc_charset_", ".bin")
          outputFile.deleteOnExit()

          writer.write(image, outputFile, false)

          Then("it should write 4 chars with 16-byte VDC cell stride and zero padding") {
            val data = Files.readAllBytes(outputFile.toPath())

            data.size shouldBe 64
            // Char 0 (top-left)
            data[0] shouldBe 0b10000001.toByte()
            data[8] shouldBe 0
            data[15] shouldBe 0
            // Char 1 (top-right): pixel (15, 7) -> row 7 of char 1 -> index 16 + 7 = 23
            data[23] shouldBe 0b00000001.toByte()
            data[24] shouldBe 0
            // Char 3 (bottom-right): pixel (15, 15) -> row 7 of char 3 -> index 48 + 7 = 55
            data[55] shouldBe 0b00000001.toByte()
            data[63] shouldBe 0
          }
        }
      }
    })
