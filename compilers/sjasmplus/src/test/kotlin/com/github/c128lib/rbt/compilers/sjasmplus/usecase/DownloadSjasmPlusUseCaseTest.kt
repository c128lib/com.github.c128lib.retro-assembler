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
package com.github.c128lib.rbt.compilers.sjasmplus.usecase

import com.github.c128lib.rbt.compilers.sjasmplus.usecase.port.DownloadSjasmPlusPort
import com.github.c128lib.rbt.compilers.sjasmplus.usecase.port.ReadVersionPort
import com.github.c128lib.rbt.compilers.sjasmplus.usecase.port.SaveVersionPort
import com.github.c128lib.rbt.shared.domain.SemVer
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import java.io.File
import java.net.URL

class DownloadSjasmPlusUseCaseTest :
    BehaviorSpec({
      given("Windows OS and no cached version") {
        var downloadedUrl: URL? = null
        var downloadedDir: String? = null
        var downloadedExe: String? = null
        var savedVersion: SemVer? = null

        val useCase =
            DownloadSjasmPlusUseCase(
                downloadPort =
                    object : DownloadSjasmPlusPort {
                      override fun download(
                          url: URL,
                          targetDir: String,
                          executableName: String
                      ): File {
                        downloadedUrl = url
                        downloadedDir = targetDir
                        downloadedExe = executableName
                        return File(targetDir, executableName)
                      }
                    },
                readVersionPort = object : ReadVersionPort {
                  override fun readVersion(file: String): SemVer? = null
                },
                saveVersionPort = object : SaveVersionPort {
                  override fun saveVersion(file: String, version: SemVer) {
                    savedVersion = version
                  }
                },
                osName = "Windows 11")

        `when`("apply is called with version 1.20.3") {
          val version = SemVer.fromString("1.20.3")
          useCase.apply(DownloadSjasmPlusCommand(version = version, workDir = ".ra"))

          then("it should download the Windows release zip and persist the version") {
            downloadedUrl.toString() shouldBe
                "https://github.com/z00m128/sjasmplus/releases/download/v1.20.3/sjasmplus-1.20.3.win.zip"
            downloadedDir shouldBe ".ra/asms/sjasmplus/1.20.3"
            downloadedExe shouldBe "sjasmplus.exe"
            savedVersion shouldBe version
          }
        }
      }

      given("a matching cached version") {
        var downloadCalls = 0
        val version = SemVer.fromString("1.20.3")

        val useCase =
            DownloadSjasmPlusUseCase(
                downloadPort =
                    object : DownloadSjasmPlusPort {
                      override fun download(
                          url: URL,
                          targetDir: String,
                          executableName: String
                      ): File {
                        downloadCalls++
                        return File(targetDir, executableName)
                      }
                    },
                readVersionPort = object : ReadVersionPort {
                  override fun readVersion(file: String): SemVer? = version
                },
                saveVersionPort = object : SaveVersionPort {
                  override fun saveVersion(file: String, version: SemVer) {}
                },
                osName = "Windows 11")

        `when`("apply is called without force") {
          useCase.apply(DownloadSjasmPlusCommand(version = version, workDir = ".ra"))

          then("it should skip downloading") { downloadCalls shouldBe 0 }
        }

        `when`("apply is called with force = true") {
          useCase.apply(
              DownloadSjasmPlusCommand(version = version, workDir = ".ra", force = true))

          then("it should download again") { downloadCalls shouldBe 1 }
        }
      }

      given("Linux OS") {
        var downloadedUrl: URL? = null
        var downloadedExe: String? = null
        val version = SemVer.fromString("1.20.3")

        val useCase =
            DownloadSjasmPlusUseCase(
                downloadPort =
                    object : DownloadSjasmPlusPort {
                      override fun download(
                          url: URL,
                          targetDir: String,
                          executableName: String
                      ): File {
                        downloadedUrl = url
                        downloadedExe = executableName
                        return File(targetDir, executableName)
                      }
                    },
                readVersionPort = object : ReadVersionPort {
                  override fun readVersion(file: String): SemVer? = null
                },
                saveVersionPort = object : SaveVersionPort {
                  override fun saveVersion(file: String, version: SemVer) {}
                },
                osName = "Linux")

        `when`("apply is called without downloadUrl") {
          then("it should throw UnsupportedOperationException") {
            shouldThrow<UnsupportedOperationException> {
              useCase.apply(DownloadSjasmPlusCommand(version = version, workDir = ".ra"))
            }
          }
        }

        `when`("apply is called with a custom downloadUrl") {
          useCase.apply(
              DownloadSjasmPlusCommand(
                  version = version,
                  workDir = ".ra",
                  downloadUrl = "https://example.org/sjasmplus-linux"))

          then("it should use the custom URL and non-Windows executable name") {
            downloadedUrl.toString() shouldBe "https://example.org/sjasmplus-linux"
            downloadedExe shouldBe "sjasmplus"
          }
        }
      }
    })
