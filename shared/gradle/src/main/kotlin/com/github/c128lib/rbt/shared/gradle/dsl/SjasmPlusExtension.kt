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
package com.github.c128lib.rbt.shared.gradle.dsl

const val DEFAULT_SJASMPLUS_VERSION = "1.20.3"

open class SjasmPlusExtension {
  var executable: String? = null
  var version: String = DEFAULT_SJASMPLUS_VERSION
  var downloadUrl: String? = null
  var srcDirs: Array<String> = emptyArray()
  var includes: Array<String> = arrayOf("**/*.z80", "**/*.asm")
  var excludes: Array<String> = arrayOf(".ra/**")
  var libDirs: Array<String> = emptyArray()
  var defines: Array<String> = emptyArray()
  var values: Map<String, String> = mapOf()
  var outputDir: String? = null
  var generateSymbols: Boolean = false
  var generateListing: Boolean = false
  var extraArgs: List<String> = emptyList()
}
