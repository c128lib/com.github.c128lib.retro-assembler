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
package com.github.c128lib.rbt.compilers.sjasmplus.adapters.out.filedownload

import com.github.c128lib.rbt.compilers.sjasmplus.usecase.port.DownloadSjasmPlusPort
import com.github.c128lib.rbt.shared.filedownload.FileDownloader
import java.io.File
import java.net.URL
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.zip.ZipInputStream
import org.gradle.api.Project

class DownloadSjasmPlusAdapter(
    private val project: Project,
    private val downloader: FileDownloader
) : DownloadSjasmPlusPort {
  override fun download(url: URL, targetDir: String, executableName: String): File {
    val directory = project.file(targetDir).toPath()
    Files.createDirectories(directory)
    val targetExecutable = directory.resolve(executableName)
    if (url.path.lowercase().endsWith(".zip")) {
      val archivePath = directory.resolve("sjasmplus-download.zip")
      try {
        downloader.download(url, archivePath)
        extractExecutable(archivePath, targetExecutable, executableName)
      } finally {
        Files.deleteIfExists(archivePath)
      }
    } else {
      downloader.download(url, targetExecutable)
    }
    val file = targetExecutable.toFile()
    file.setExecutable(true)
    return file
  }

  private fun extractExecutable(
      archivePath: java.nio.file.Path,
      targetExecutable: java.nio.file.Path,
      executableName: String
  ) {
    ZipInputStream(Files.newInputStream(archivePath)).use { zip ->
      var entry = zip.nextEntry
      while (entry != null) {
        val entryFileName = File(entry.name).name
        if (!entry.isDirectory && entryFileName.equals(executableName, ignoreCase = true)) {
          Files.copy(zip, targetExecutable, StandardCopyOption.REPLACE_EXISTING)
          return
        }
        entry = zip.nextEntry
      }
    }
    throw IllegalStateException("Could not find '$executableName' inside archive '$archivePath'")
  }
}
