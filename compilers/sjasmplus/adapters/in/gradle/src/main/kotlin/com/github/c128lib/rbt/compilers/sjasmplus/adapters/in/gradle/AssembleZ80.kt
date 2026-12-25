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
package com.github.c128lib.rbt.compilers.sjasmplus.adapters.`in`.gradle

import com.github.c128lib.rbt.compilers.sjasmplus.usecase.SjasmPlusAssembleCommand
import com.github.c128lib.rbt.compilers.sjasmplus.usecase.SjasmPlusAssembleUseCase
import com.github.c128lib.rbt.shared.gradle.GROUP_BUILD
import com.github.c128lib.rbt.shared.gradle.dsl.RetroAssemblerPluginExtension
import java.io.File
import org.gradle.api.DefaultTask
import org.gradle.api.file.FileCollection
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.TaskAction
import org.gradle.api.tasks.util.PatternSet

open class AssembleZ80 : DefaultTask() {

  init {
    description = "Runs sjasmplus assembler over configured Z80 source files"
    group = GROUP_BUILD
  }

  @Input lateinit var extension: RetroAssemblerPluginExtension

  @Internal lateinit var sjasmPlusAssembleUseCase: SjasmPlusAssembleUseCase

  @TaskAction
  fun assemble() {
    val cfg = extension.sjasmplus
    val sources = sourceFiles()
    if (sources.isEmpty) {
      logger.info("No Z80 source files configured for sjasmplus")
      return
    }
    val outputDirFile = cfg.outputDir?.let { project.file(it).also { dir -> dir.mkdirs() } }
    sources.forEach { sourceFile ->
      val baseName = sourceFile.nameWithoutExtension
      val targetDir = outputDirFile ?: sourceFile.parentFile
      val outputFile = if (outputDirFile != null) File(outputDirFile, "$baseName.bin") else null
      val symbolsFile = if (cfg.generateSymbols) File(targetDir, "$baseName.sym") else null
      val listingFile = if (cfg.generateListing) File(targetDir, "$baseName.lst") else null
      sjasmPlusAssembleUseCase.apply(
          SjasmPlusAssembleCommand(
              libDirs = cfg.libDirs.map { project.file(it) },
              defines = cfg.defines.toList(),
              values = cfg.values,
              source = sourceFile,
              outputFile = outputFile,
              symbolsFile = symbolsFile,
              listingFile = listingFile,
              extraArgs = cfg.extraArgs))
    }
  }

  private fun sourceFiles(): FileCollection {
    val cfg = extension.sjasmplus
    if (cfg.srcDirs.isEmpty()) {
      return project.files()
    }
    return cfg.srcDirs
        .map { srcDir ->
          project
              .fileTree(srcDir)
              .matching(PatternSet().include(*cfg.includes).exclude(*cfg.excludes))
        }
        .reduce { acc, rightHand -> acc.plus(rightHand) }
  }
}
