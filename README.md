# Gradle Retro Assembler Plugin (Commodore 128)

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)

This is a Gradle plugin forked from [c64lib/gradle-retro-assembler-plugin](https://github.com/c64lib/gradle-retro-assembler-plugin) for building Assembly projects targeting the **Commodore 128** (MOS 8502 / 65xx family).

Currently, the plugin supports [Kick Assembler](http://theweb.dk/KickAssembler/Main.html#frontpage) for MOS 8502 / 65xx, [sjasmplus](https://github.com/z00m128/sjasmplus) for Z80, and uses VICE `x128` as the default emulator executable.

Plugin ID: `io.github.c128lib.retro-assembler`

Kick Assembler is still downloaded from `https://github.com/c64lib/asm-ka/releases/download/{version}/KickAss.jar`.

## Quick Start (Commodore 128)

```kotlin
plugins {
    id("io.github.c128lib.retro-assembler") version "0.1.0"
}

retroProject {
    dialect = com.github.c128lib.retroassembler.domain.AssemblerType.KickAssembler
    // viceExecutable defaults to "x128"
    // spec = ... // 128spec / 64spec compatible tests

    x128 {
        columns = com.github.c128lib.rbt.shared.domain.X128Columns.COL_80
        go64 = false
        fullRamBanks = true
        vdcMemory = com.github.c128lib.rbt.shared.domain.VdcMemorySize.KB_64
        videoStandard = com.github.c128lib.rbt.shared.domain.VideoStandard.PAL
        // model = "c128"
        // extraArgs = listOf("-moncommands", "symbols.vs")
    }
}
```

### VDC Charset Export

The image preprocessor supports exporting 8×8 character sets in VDC 16-byte stride format (8 bitmap bytes + 8 padding bytes):

```kotlin
preprocess {
    image {
        // ...
        vdcCharset {
            output = file("build/generated/charset-vdc.bin")
        }
    }
}
```

### Z80 Assembly (`sjasmplus`)

You can assemble Z80 source files alongside MOS 8502 code or in a standalone Z80-only project (without setting `dialectVersion`):

```kotlin
retroProject {
    sjasmplus {
        srcDirs = arrayOf("src/z80")
        outputDir = "build/z80"
        // version = "1.20.3"
        // executable = "/path/to/sjasmplus" // required on non-Windows unless downloadUrl is set
        // downloadUrl = "https://example.org/sjasmplus.zip"
        generateSymbols = true
        generateListing = true
        defines = arrayOf("DEBUG")
        values = mapOf("LOAD_ADDR" to "0x1000")
    }
}
```

Tasks:
- `resolveSjasmPlus`: downloads `sjasmplus` automatically on Windows (or from `downloadUrl`) when `executable` is not configured.
- `asmZ80`: assembles configured Z80 source files into `.bin` (plus optional `.sym` and `.lst`). Included in `build` whenever `sjasmplus.srcDirs` is non-empty.

### Automated Tests (`128spec`)

The `test` task runs `*.spec.asm` files written with `128spec` (compatible with `64spec`) on VICE `x128`. Avoid underscores (`_`) in spec filenames, as VICE `fsdevice` maps them to `¤` in PETSCII output filenames.

## Status

See [PORTING_C128.md](PORTING_C128.md) for the porting roadmap, compatibility notes, and progress log.

## Documentation

The documentation (deployed via GitHub Pages) is available at:

https://c128lib.github.io/com.github.c128lib.retro-assembler/

The original upstream documentation (c64lib) is available at:

https://c64lib.github.io/gradle-retro-assembler-plugin/
