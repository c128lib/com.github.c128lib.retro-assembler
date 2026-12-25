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
package com.github.c128lib.gradle

import com.github.c128lib.gradle.tasks.Build
import com.github.c128lib.gradle.tasks.Preprocess
import com.github.c128lib.rbt.compilers.kickass.adapters.`in`.gradle.Assemble
import com.github.c128lib.rbt.compilers.kickass.adapters.`in`.gradle.AssembleSpec
import com.github.c128lib.rbt.compilers.kickass.adapters.`in`.gradle.Clean
import com.github.c128lib.rbt.compilers.kickass.adapters.`in`.gradle.ResolveDevDeps
import com.github.c128lib.rbt.compilers.kickass.adapters.out.filedownload.DownloadKickAssemblerAdapter
import com.github.c128lib.rbt.compilers.kickass.adapters.out.gradle.DeleteFilesAdapter
import com.github.c128lib.rbt.compilers.kickass.adapters.out.gradle.KickAssembleAdapter
import com.github.c128lib.rbt.compilers.kickass.adapters.out.gradle.KickAssembleSpecAdapter
import com.github.c128lib.rbt.compilers.kickass.adapters.out.gradle.ReadVersionAdapter
import com.github.c128lib.rbt.compilers.kickass.adapters.out.gradle.SaveVersionAdapter
import com.github.c128lib.rbt.compilers.kickass.domain.KickAssemblerSettings
import com.github.c128lib.rbt.compilers.kickass.usecase.CleanBuildArtefactsUseCase
import com.github.c128lib.rbt.compilers.kickass.usecase.DownloadKickAssemblerUseCase
import com.github.c128lib.rbt.compilers.kickass.usecase.KickAssembleSpecUseCase
import com.github.c128lib.rbt.compilers.kickass.usecase.KickAssembleUseCase
import com.github.c128lib.rbt.compilers.sjasmplus.adapters.`in`.gradle.AssembleZ80
import com.github.c128lib.rbt.compilers.sjasmplus.adapters.`in`.gradle.ResolveSjasmPlus
import com.github.c128lib.rbt.compilers.sjasmplus.adapters.out.filedownload.DownloadSjasmPlusAdapter
import com.github.c128lib.rbt.compilers.sjasmplus.adapters.out.gradle.ReadVersionAdapter as ReadSjasmPlusVersionAdapter
import com.github.c128lib.rbt.compilers.sjasmplus.adapters.out.gradle.SaveVersionAdapter as SaveSjasmPlusVersionAdapter
import com.github.c128lib.rbt.compilers.sjasmplus.adapters.out.gradle.SjasmPlusAssembleAdapter
import com.github.c128lib.rbt.compilers.sjasmplus.domain.SjasmPlusSettings
import com.github.c128lib.rbt.compilers.sjasmplus.usecase.DownloadSjasmPlusUseCase
import com.github.c128lib.rbt.compilers.sjasmplus.usecase.SjasmPlusAssembleUseCase
import com.github.c128lib.rbt.dependencies.adapters.`in`.gradle.DownloadDependencies
import com.github.c128lib.rbt.dependencies.adapters.out.gradle.DownloadDependencyAdapter
import com.github.c128lib.rbt.dependencies.adapters.out.gradle.ReadDependencyVersionAdapter
import com.github.c128lib.rbt.dependencies.adapters.out.gradle.SaveDependencyVersionAdapter
import com.github.c128lib.rbt.dependencies.adapters.out.gradle.UntarDependencyAdapter
import com.github.c128lib.rbt.dependencies.usecase.ResolveGitHubDependencyUseCase
import com.github.c128lib.rbt.emulators.vice.adapters.out.gradle.RunTestOnViceAdapter
import com.github.c128lib.rbt.emulators.vice.usecase.RunTestOnViceUseCase
import com.github.c128lib.rbt.flows.adapters.`in`.gradle.FlowTasksGenerator
import com.github.c128lib.rbt.flows.adapters.`in`.gradle.FlowsExtension
import com.github.c128lib.rbt.processors.charpad.adapters.`in`.gradle.Charpad
import com.github.c128lib.rbt.processors.goattracker.adapters.`in`.gradle.Goattracker
import com.github.c128lib.rbt.processors.goattracker.adapters.out.gradle.ExecuteGt2RelocAdapter
import com.github.c128lib.rbt.processors.goattracker.usecase.PackSongUseCase
import com.github.c128lib.rbt.processors.image.adapters.`in`.gradle.ProcessImage
import com.github.c128lib.rbt.processors.image.adapters.out.file.VdcCharsetWriter
import com.github.c128lib.rbt.processors.image.adapters.out.file.Vic2CharsetWriter
import com.github.c128lib.rbt.processors.image.adapters.out.file.Vic2SpriteWriter
import com.github.c128lib.rbt.processors.image.adapters.out.png.ReadPngImageAdapter
import com.github.c128lib.rbt.processors.image.usecase.CutImageUseCase
import com.github.c128lib.rbt.processors.image.usecase.ExtendImageUseCase
import com.github.c128lib.rbt.processors.image.usecase.FlipImageUseCase
import com.github.c128lib.rbt.processors.image.usecase.ReadSourceImageUseCase
import com.github.c128lib.rbt.processors.image.usecase.ReduceResolutionUseCase
import com.github.c128lib.rbt.processors.image.usecase.SplitImageUseCase
import com.github.c128lib.rbt.processors.image.usecase.WriteImageUseCase
import com.github.c128lib.rbt.processors.spritepad.adapters.`in`.gradle.Spritepad
import com.github.c128lib.rbt.shared.domain.SemVer
import com.github.c128lib.rbt.shared.filedownload.FileDownloader
import com.github.c128lib.rbt.shared.gradle.TASK_ASM
import com.github.c128lib.rbt.shared.gradle.TASK_ASM_SPEC
import com.github.c128lib.rbt.shared.gradle.TASK_ASM_Z80
import com.github.c128lib.rbt.shared.gradle.TASK_BUILD
import com.github.c128lib.rbt.shared.gradle.TASK_CHARPAD
import com.github.c128lib.rbt.shared.gradle.TASK_CLEAN
import com.github.c128lib.rbt.shared.gradle.TASK_DEPENDENCIES
import com.github.c128lib.rbt.shared.gradle.TASK_GOATTRACKER
import com.github.c128lib.rbt.shared.gradle.TASK_IMAGE
import com.github.c128lib.rbt.shared.gradle.TASK_PREPROCESS
import com.github.c128lib.rbt.shared.gradle.TASK_RESOLVE_DEV_DEPENDENCIES
import com.github.c128lib.rbt.shared.gradle.TASK_RESOLVE_SJASMPLUS
import com.github.c128lib.rbt.shared.gradle.TASK_SPRITEPAD
import com.github.c128lib.rbt.shared.gradle.TASK_TEST
import com.github.c128lib.rbt.shared.gradle.dsl.EXTENSION_DSL_NAME
import com.github.c128lib.rbt.shared.gradle.dsl.PREPROCESSING_EXTENSION_DSL_NAME
import com.github.c128lib.rbt.shared.gradle.dsl.PreprocessingExtension
import com.github.c128lib.rbt.shared.gradle.dsl.RetroAssemblerPluginExtension
import com.github.c128lib.rbt.testing.a128spec.adapters.`in`.gradle.Test
import com.github.c128lib.rbt.testing.a128spec.usecase.Run128SpecTestUseCase
import java.io.File
import org.gradle.api.Plugin
import org.gradle.api.Project

class RetroAssemblerPlugin : Plugin<Project> {

  override fun apply(project: Project) {

    val extension =
        project.extensions.create(EXTENSION_DSL_NAME, RetroAssemblerPluginExtension::class.java)

    val preprocessExtension =
        project.extensions.create(
            PREPROCESSING_EXTENSION_DSL_NAME, PreprocessingExtension::class.java)

    // Register flows DSL extension
    val flowsExtension = project.extensions.create("flows", FlowsExtension::class.java)

    project.afterEvaluate {
      // deps
      val resolveDevDeps =
          project.tasks.create(TASK_RESOLVE_DEV_DEPENDENCIES, ResolveDevDeps::class.java) { task ->
            task.extension = extension
            task.downloadKickAssemblerUseCase =
                DownloadKickAssemblerUseCase(
                    DownloadKickAssemblerAdapter(project, FileDownloader()),
                    ReadVersionAdapter(project),
                    SaveVersionAdapter(project))
          }
      val downloadDependencies =
          project.tasks.create(TASK_DEPENDENCIES, DownloadDependencies::class.java) { task ->
            task.extension = extension
            task.resolveGitHubDependencyUseCase =
                ResolveGitHubDependencyUseCase(
                    DownloadDependencyAdapter(project, extension, FileDownloader()),
                    UntarDependencyAdapter(project),
                    ReadDependencyVersionAdapter(project),
                    SaveDependencyVersionAdapter(project))
          }
      // preprocess
      val charpad =
          project.tasks.create(TASK_CHARPAD, Charpad::class.java) { task ->
            task.preprocessingExtension = preprocessExtension
          }
      val spritepad =
          project.tasks.create(TASK_SPRITEPAD, Spritepad::class.java) { task ->
            task.preprocessingExtension = preprocessExtension
          }
      val goattracker =
          project.tasks.create(TASK_GOATTRACKER, Goattracker::class.java) { task ->
            task.preprocessingExtension = preprocessExtension
            task.packSongUseCase = PackSongUseCase(ExecuteGt2RelocAdapter(project))
          }
      val image =
          project.tasks.create(TASK_IMAGE, ProcessImage::class.java) { task ->
            task.preprocessingExtension = preprocessExtension
            task.readSourceImageUseCase = ReadSourceImageUseCase(ReadPngImageAdapter())
            task.writeImageUseCase =
                WriteImageUseCase(
                    Vic2SpriteWriter(project),
                    Vic2CharsetWriter(project),
                    VdcCharsetWriter(project))
            task.cutImageUseCase = CutImageUseCase()
            task.extendImageUseCase = ExtendImageUseCase()
            task.splitImageUseCase = SplitImageUseCase()
            task.flipImageUseCase = FlipImageUseCase()
            task.reduceResolutionUseCase = ReduceResolutionUseCase()
          }
      val preprocess = project.tasks.create(TASK_PREPROCESS, Preprocess::class.java)

      preprocess.dependsOn(charpad, spritepad, goattracker, image)

      project.tasks.create(TASK_CLEAN, Clean::class.java) { task ->
        task.extension = extension
        task.cleanBuildArtefactsUseCase = CleanBuildArtefactsUseCase(DeleteFilesAdapter(project))
      }

      val kickAssVersion = SemVer.fromStringOrNull(extension.dialectVersion)
      val hasZ80Sources = extension.sjasmplus.srcDirs.isNotEmpty()
      if (kickAssVersion == null && !hasZ80Sources) {
        SemVer.fromString(extension.dialectVersion)
      }

      // z80 (sjasmplus)
      val resolveSjasmPlus =
          project.tasks.create(TASK_RESOLVE_SJASMPLUS, ResolveSjasmPlus::class.java) { task ->
            task.extension = extension
            task.downloadSjasmPlusUseCase =
                DownloadSjasmPlusUseCase(
                    DownloadSjasmPlusAdapter(project, FileDownloader()),
                    ReadSjasmPlusVersionAdapter(project),
                    SaveSjasmPlusVersionAdapter(project))
          }
      val sjasmPlusExecutable =
          extension.sjasmplus.executable?.takeIf { it.isNotBlank() }
              ?: project
                  .file(
                      DownloadSjasmPlusUseCase.executablePath(
                          extension.workDir, extension.sjasmplus.version))
                  .absolutePath
      val sjasmPlusSettings =
          SjasmPlusSettings(
              executable = sjasmPlusExecutable,
              version = SemVer.fromStringOrNull(extension.sjasmplus.version),
              extraArgs = extension.sjasmplus.extraArgs)
      val assembleZ80 =
          project.tasks.create(TASK_ASM_Z80, AssembleZ80::class.java) { task ->
            task.extension = extension
            task.sjasmPlusAssembleUseCase =
                SjasmPlusAssembleUseCase(SjasmPlusAssembleAdapter(project, sjasmPlusSettings))
          }
      assembleZ80.dependsOn(resolveSjasmPlus, downloadDependencies)

      // build
      val build = project.tasks.create(TASK_BUILD, Build::class.java)
      if (hasZ80Sources) {
        build.dependsOn(assembleZ80)
      }

      if (kickAssVersion != null) {
        // TODO Somehow, the ResolveDevDeps should give the settings. How!?
        val settings =
            KickAssemblerSettings(
                File("${extension.workDir}/asms/ka/${extension.dialectVersion}/KickAss.jar"),
                kickAssVersion)

        // sources
        val assemble =
            project.tasks.create(TASK_ASM, Assemble::class.java) { task ->
              task.extension = extension
              task.kickAssembleUseCase = KickAssembleUseCase(KickAssembleAdapter(project, settings))
            }
        assemble.dependsOn(resolveDevDeps, downloadDependencies, preprocess)

        // spec
        val assembleSpec =
            project.tasks.create(TASK_ASM_SPEC, AssembleSpec::class.java) { task ->
              task.extension = extension
              task.kickAssembleSpecUseCase =
                  KickAssembleSpecUseCase(KickAssembleSpecAdapter(project, settings))
            }
        assembleSpec.dependsOn(resolveDevDeps, downloadDependencies)
        val runSpec =
            project.tasks.create(TASK_TEST, Test::class.java) { task ->
              task.extension = extension
              task.run128SpecTestUseCase =
                  Run128SpecTestUseCase(
                      RunTestOnViceUseCase(RunTestOnViceAdapter(project, extension)))
            }
        runSpec.dependsOn(assembleSpec)

        build.dependsOn(assemble, runSpec)

        // Create KickAssembleUseCase for flow tasks that contain AssembleSteps
        val kickAssembleUseCase = KickAssembleUseCase(KickAssembleAdapter(project, settings))

        // Register generated flow tasks leveraging Gradle parallelization with dependency injection
        FlowTasksGenerator(project, flowsExtension.getFlows(), kickAssembleUseCase).registerTasks()
      }

      if (project.defaultTasks.isEmpty()) {
        project.defaultTasks.add(TASK_BUILD)
      }
    }
  }
}
