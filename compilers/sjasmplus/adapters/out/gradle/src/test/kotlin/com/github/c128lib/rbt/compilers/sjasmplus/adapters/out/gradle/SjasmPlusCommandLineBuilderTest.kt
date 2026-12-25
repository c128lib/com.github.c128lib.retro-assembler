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
package com.github.c128lib.rbt.compilers.sjasmplus.adapters.out.gradle

import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import java.io.File
import kotlin.io.path.absolutePathString

class SjasmPlusCommandLineBuilderTest :
    BehaviorSpec({
      given("SjasmPlusCommandLineBuilder with full options") {
        val libDir = File("libs").toPath()
        val source = File("src/main.z80").toPath()
        val output = File("build/main.bin").toPath()
        val symbols = File("build/main.sym").toPath()
        val listing = File("build/main.lst").toPath()

        `when`("build is called") {
          val args =
              SjasmPlusCommandLineBuilder()
                  .libDirs(listOf(libDir))
                  .defines(listOf("DEBUG"))
                  .values(mapOf("TARGET" to "C128"))
                  .outputFile(output)
                  .symbolsFile(symbols)
                  .listingFile(listing)
                  .extraArgs(listOf("--fullpath"))
                  .source(source)
                  .build()

          then("it should emit sjasmplus flags followed by the source file") {
            args shouldBe
                listOf(
                    "-I${libDir.absolutePathString()}",
                    "-DDEBUG",
                    "-DTARGET=C128",
                    "--raw=${output.absolutePathString()}",
                    "--sym=${symbols.absolutePathString()}",
                    "--lst=${listing.absolutePathString()}",
                    "--fullpath",
                    source.absolutePathString())
          }
        }
      }
    })
