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
import java.net.URL

class DownloadSjasmPlusUseCase(
    private val downloadPort: DownloadSjasmPlusPort,
    private val readVersionPort: ReadVersionPort,
    private val saveVersionPort: SaveVersionPort,
    private val osName: String = System.getProperty("os.name", "")
) {

  fun apply(command: DownloadSjasmPlusCommand) {
    val targetDir = "${command.workDir}/asms/sjasmplus/${command.version}"
    val versionFile = "${command.workDir}/asms/sjasmplus/version"
    val executableName = executableNameForOs(osName)
    if (command.force || command.version != readVersionPort.readVersion(versionFile)) {
      val url = resolveDownloadUrl(command)
      downloadPort.download(url, targetDir, executableName)
      saveVersionPort.saveVersion(versionFile, command.version)
    }
  }

  private fun resolveDownloadUrl(command: DownloadSjasmPlusCommand): URL {
    command.downloadUrl?.let { return URL(it) }
    if (isWindows(osName)) {
      return URL(
          "https://github.com/z00m128/sjasmplus/releases/download/v${command.version}/sjasmplus-${command.version}.win.zip")
    }
    throw UnsupportedOperationException(
        "Automatic sjasmplus download is only available on Windows (no official prebuilt binary for '$osName'). " +
            "Set sjasmplus.executable to a local sjasmplus binary or provide sjasmplus.downloadUrl.")
  }

  companion object {
    fun isWindows(osName: String = System.getProperty("os.name", "")): Boolean =
        osName.lowercase().contains("win")

    fun executableNameForOs(osName: String = System.getProperty("os.name", "")): String =
        if (isWindows(osName)) "sjasmplus.exe" else "sjasmplus"

    fun executablePath(
        workDir: String,
        version: String,
        osName: String = System.getProperty("os.name", "")
    ): String = "$workDir/asms/sjasmplus/$version/${executableNameForOs(osName)}"
  }
}

data class DownloadSjasmPlusCommand(
    val version: SemVer,
    val workDir: String,
    val force: Boolean = false,
    val downloadUrl: String? = null
)
