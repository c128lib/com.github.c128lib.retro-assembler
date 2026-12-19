# Gradle Retro Assembler Plugin (Commodore 128)

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)

This is a Gradle plugin forked from [c64lib/gradle-retro-assembler-plugin](https://github.com/c64lib/gradle-retro-assembler-plugin) for building Assembly projects targeting the **Commodore 128** (MOS 8502 / 65xx family).

Currently, the plugin supports [Kick Assembler](http://theweb.dk/KickAssembler/Main.html#frontpage) as the ASM dialect and uses VICE `x128` as the default emulator executable.

Plugin ID: `com.github.c128lib.retro-assembler`

Kick Assembler is still downloaded from `https://github.com/c64lib/asm-ka/releases/download/{version}/KickAss.jar`.

## Status

See [PORTING_C128.md](PORTING_C128.md) for the porting roadmap, compatibility notes, and progress log.

## Upstream Documentation

The original upstream documentation (c64lib) is available at:

https://c64lib.github.io/gradle-retro-assembler-plugin/
