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

import java.nio.file.Path
import kotlin.io.path.absolutePathString

internal class SjasmPlusCommandLineBuilder {

  private val args: MutableList<String> = mutableListOf()

  fun libDirs(libDirs: List<Path>): SjasmPlusCommandLineBuilder {
    libDirs.forEach { libDir -> args.add("-I${libDir.absolutePathString()}") }
    return this
  }

  fun defines(defines: List<String>): SjasmPlusCommandLineBuilder {
    defines.forEach { define -> args.add("-D$define") }
    return this
  }

  fun values(values: Map<String, String>): SjasmPlusCommandLineBuilder {
    values.entries.forEach { (name, value) -> args.add("-D$name=$value") }
    return this
  }

  fun outputFile(outputFile: Path?): SjasmPlusCommandLineBuilder {
    outputFile?.let { args.add("--raw=${it.absolutePathString()}") }
    return this
  }

  fun symbolsFile(symbolsFile: Path?): SjasmPlusCommandLineBuilder {
    symbolsFile?.let { args.add("--sym=${it.absolutePathString()}") }
    return this
  }

  fun listingFile(listingFile: Path?): SjasmPlusCommandLineBuilder {
    listingFile?.let { args.add("--lst=${it.absolutePathString()}") }
    return this
  }

  fun extraArgs(extraArgs: List<String>): SjasmPlusCommandLineBuilder {
    args.addAll(extraArgs)
    return this
  }

  fun source(source: Path): SjasmPlusCommandLineBuilder {
    args.add(source.absolutePathString())
    return this
  }

  fun build(): List<String> = args.toList()
}
