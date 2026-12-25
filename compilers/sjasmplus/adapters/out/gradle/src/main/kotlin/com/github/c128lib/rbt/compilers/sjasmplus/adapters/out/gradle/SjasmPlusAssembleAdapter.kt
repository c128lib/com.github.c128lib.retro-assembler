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

import com.github.c128lib.rbt.compilers.sjasmplus.domain.SjasmPlusSettings
import com.github.c128lib.rbt.compilers.sjasmplus.usecase.port.SjasmPlusAssemblePort
import java.io.File
import org.gradle.api.Project

class SjasmPlusAssembleAdapter(
    private val project: Project,
    private val settings: SjasmPlusSettings
) : SjasmPlusAssemblePort {
  override fun assemble(
      libDirs: List<File>,
      defines: List<String>,
      values: Map<String, String>,
      source: File,
      outputFile: File?,
      symbolsFile: File?,
      listingFile: File?,
      extraArgs: List<String>
  ) {
    val args =
        SjasmPlusCommandLineBuilder()
            .libDirs(libDirs.map { it.toPath() })
            .defines(defines)
            .values(values)
            .outputFile(outputFile?.toPath())
            .symbolsFile(symbolsFile?.toPath())
            .listingFile(listingFile?.toPath())
            .extraArgs(settings.extraArgs + extraArgs)
            .source(source.toPath())
            .build()
    project.exec { spec ->
      spec.executable = settings.executable
      spec.args = args
      println("${settings.executable} ${args.joinToString(" ")}")
    }
  }
}
