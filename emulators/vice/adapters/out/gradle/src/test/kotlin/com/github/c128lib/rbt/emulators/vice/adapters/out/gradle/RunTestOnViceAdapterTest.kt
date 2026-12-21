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
package com.github.c128lib.rbt.emulators.vice.adapters.out.gradle

import com.github.c128lib.rbt.emulators.vice.usecase.port.ViceParameters
import com.github.c128lib.rbt.shared.domain.VdcMemorySize
import com.github.c128lib.rbt.shared.domain.VideoStandard
import com.github.c128lib.rbt.shared.domain.X128Columns
import com.github.c128lib.rbt.shared.gradle.dsl.RetroAssemblerPluginExtension
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import java.io.File

class RunTestOnViceAdapterTest :
    BehaviorSpec({
      val testFile = File("/tmp/spec/test.prg")
      val monFile = File("/tmp/spec/test.vs")
      val params = ViceParameters(testToRun = testFile, monCommandsFile = monFile)

      given("default RetroAssemblerPluginExtension") {
        val extension = RetroAssemblerPluginExtension()

        `when`("buildViceCommandLine is called") {
          val cmd = buildViceCommandLine(extension, params)

          then("it should use x128 executable and omit unset x128 switches") {
            cmd.first() shouldBe "x128"
            cmd shouldNotContain "-80col"
            cmd shouldNotContain "-40col"
            cmd shouldNotContain "-go64"
            cmd shouldNotContain "+go64"
            cmd shouldNotContain "-c128fullbanks"
            cmd shouldNotContain "-VDC64KB"
            cmd shouldNotContain "-pal"
          }
        }
      }

      given("RetroAssemblerPluginExtension with x128 options configured") {
        val extension = RetroAssemblerPluginExtension()
        extension.x128.apply {
          columns = X128Columns.COL_80
          go64 = false
          fullRamBanks = true
          vdcMemory = VdcMemorySize.KB_64
          videoStandard = VideoStandard.PAL
          model = "c128dcr"
          extraArgs = listOf("-VDCdsize")
        }

        `when`("buildViceCommandLine is called") {
          val cmd = buildViceCommandLine(extension, params)

          then("it should include all configured x128 flags") {
            cmd shouldContainAll
                listOf("-80col", "+go64", "-c128fullbanks", "-VDC64KB", "-pal", "-model", "c128dcr")
            cmd.last() shouldBe "-VDCdsize"
          }
        }
      }
    })
