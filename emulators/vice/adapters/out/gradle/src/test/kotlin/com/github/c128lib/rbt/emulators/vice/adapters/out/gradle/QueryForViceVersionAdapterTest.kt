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

import com.github.c128lib.rbt.emulators.vice.domain.ViceException
import com.github.c128lib.rbt.shared.domain.SemVer
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe

class QueryForViceVersionAdapterTest :
    BehaviorSpec({
      given("VICE version output strings") {
        `when`("parsing two-part version like VICE 3.9") {
          val version = parseViceVersion("x128 (VICE 3.9)")

          then("it should parse with patch 0") { version shouldBe SemVer(3, 9, 0) }
        }

        `when`("parsing three-part version like VICE 3.7.1") {
          val version = parseViceVersion("x128 (VICE 3.7.1)")

          then("it should parse all three components") { version shouldBe SemVer(3, 7, 1) }
        }

        `when`("parsing invalid output") {
          then("it should throw ViceException") {
            shouldThrow<ViceException> { parseViceVersion("unknown output") }
          }
        }
      }
    })
