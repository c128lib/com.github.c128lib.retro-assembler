# Valutazioni e Roadmap di Porting — `io.github.c128lib.retro-assembler`

Documento di riferimento per tracciare il porting del plugin Gradle [c64lib/gradle-retro-assembler-plugin](https://github.com/c64lib/gradle-retro-assembler-plugin) verso una versione dedicata al **Commodore 128** (`io.github.c128lib.retro-assembler`, ex `com.github.c128lib.retro-assembler`).

- **Plugin di origine**: `com.github.c64lib.retro-assembler` (`v1.8.0`)
- **Plugin target**: `io.github.c128lib.retro-assembler`
- **Architettura**: esagonale (ports & adapters), Kotlin + Gradle
- **Stato attuale**: Porting C128 completato (Fase 0, Fase 1, Fase 2 incluso `CpuType.Z80`/valutazione multi-CPU, debito tecnico, documentazione, CI verde su `71cd2b6` e smoke test `io.github.c128lib.retro-assembler` superato); `0.1.0` in attesa di approvazione sul Gradle Plugin Portal

---

## 1. Compatibilità dei moduli esistenti

| Modulo / Dominio | Stato | Note |
| :--- | :--- | :--- |
| `compilers/kickass` | Compatibile | `KickAssembleAdapter` e `CommandLineBuilder` usano flag standard (`-libdir`, `-define`, `-o`, `-odir`, `-binfile`, `-vicesymbols`). Nessuna logica C64-specifica. |
| `compilers/sjasmplus` | Completato (branch `feat/z80-sjasmplus`) | Modulo Z80 con architettura esagonale (`SjasmPlusAssembleUseCase`, `DownloadSjasmPlusUseCase`), DSL `retroProject { sjasmplus { ... } }`, task `resolveSjasmPlus`/`asmZ80` e supporto progetti Z80-only senza `dialectVersion`. |
| `dependencies` | Compatibile | `ResolveGitHubDependencyUseCase` scarica archivi generici `https://github.com/{name}/archive/{version}.tar.gz`, quindi supporta già repository `c128lib/*`. |
| `processors/charpad` | Compatibile | Formato legato al VIC-II (40 colonne, compatibile C64/C128). |
| `processors/spritepad` | Compatibile | Formato legato al VIC-II (40 colonne, compatibile C64/C128). |
| `processors/goattracker` | Compatibile | Invoca `gt2reloc` per il chip SID (presente e compatibile anche su C128). |
| `processors/image` | Completato (VIC-II + VDC) | `Vic2CharsetWriter` (8×8 charset) e `Vic2SpriteWriter` (24×21 sprite, 64 byte) rinominati; aggiunto `VdcCharsetWriter` (16 byte/cella) con DSL `vdcCharset`. |
| `flows` | Compatibile | Orchestrazione generica basata su Gradle Workers API. |
| `shared` | Completato | `RetroAssemblerPluginExtension` con default `viceExecutable = "x128"`, DSL `x128 { ... }` (`X128Extension`) ed enum `X128Columns`, `VdcMemorySize`, `VideoStandard`. |
| `emulators/vice` | Completato | Default `x128`, flag CLI verificati su VICE 3.9, fix `QueryForViceVersionAdapter` (stdout/stderr + regex `X.Y`) e wiring opzioni `x128`. |
| `testing/128spec` | Completato | Modulo rinominato da `testing/64spec` (package `a128spec`, `Run128SpecTestUseCase`). Esegue test su VICE `x128` e parsea l'output PETSCII con regex `\((\d+)/(\d+)\)`. |
| `infra/gradle` | Completato | Entry point del plugin migrato a `group = "io.github.c128lib.retro-assembler"`, `id = "io.github.c128lib.retro-assembler"`, metadati Plugin Portal in `gradlePlugin {}`. |

---

## 2. Piano operativo di porting

### Fase 0 — Preparazione repository e baseline

- [x] Inizializzare il repository Git (già inizializzato su `master`, commit iniziale `ca8c655`). Collegamento al remote `c128lib` rinviato su decisione utente.
- [x] Verificare il build iniziale prima delle modifiche: `gradle-7.6.1 test --no-daemon` con JDK 21 → **BUILD SUCCESSFUL** (147 task, nessun test fallito). Nota: `build` si ferma su `:dependencies:spotlessKotlinCheck` per fine riga CRLF vs LF su Windows (`.gitattributes` imposta `eol=lf` solo per `gradlew`).
- [x] Decidere la versione iniziale del plugin C128: **`0.1.0`** (impostata in `build.gradle.kts`).
- [x] Definire il destino dell'URL di download di Kick Assembler: mantenere **`https://github.com/c64lib/asm-ka/releases/download/${command.version}/KickAss.jar`**.

### Fase 1 — MVP C128 (rebranding + `x128`)

#### 1.1 Identità Gradle e coordinate
- [x] Aggiornare `group` in `build.gradle.kts` (`com.github.c64lib` → `io.github.c128lib`, richiesto dal Gradle Plugin Portal).
- [x] Aggiornare `group` in tutti i `build.gradle.kts` dei sotto-moduli (`com.github.c64lib.retro-assembler...` → `io.github.c128lib.retro-assembler...`).
  - > **Attenzione**: in `infra/gradle/build.gradle.kts`, il task `copySubProjectClasses` filtra le dipendenze locali con `it.moduleGroup.startsWith(project.group.toString())`. Un `group` incoerente produce un JAR del plugin incompleto (`ClassNotFoundError` a runtime).
- [x] Aggiornare `infra/gradle/build.gradle.kts`:
  - `id = "io.github.c128lib.retro-assembler"`
  - `displayName` e `description` orientati al Commodore 128
  - `implementationClass = "com.github.c128lib.gradle.RetroAssemblerPlugin"`
  - `website`, `vcsUrl` (`c128lib/com.github.c128lib.retro-assembler`), `tags` (`mos8502`, `c128`, `vdc`)
- [x] Refactoring dei package `com.github.c64lib.*` → `com.github.c128lib.*` in sorgenti e test (254 file `.kt` e 49 directory rinominate). Successivamente riallineato anche `processors/spritepad` (`com.c64lib.*` → `com.c128lib.*`).

#### 1.2 Emulatore VICE (`x128`)
- [x] In `shared/gradle/.../dsl/RetroAssemblerPluginExtension.kt`, cambiato il default `var viceExecutable = "x64sc"` → `"x128"`.
- [x] In `emulators/vice/.../usecase/constants.kt`, cambiato `val defaultExecutable = "x64sc"` → `"x128"`.
- [x] In `emulators/vice/.../RunTestOnViceAdapter.kt`, verificati su `C:\Vice\bin\x128.exe` (VICE 3.9) tutti i flag CLI attualmente emessi:
  - `-warp`, `-verbose`, `-console`, `+confirmonexit`
  - `+drive8truedrive`, `-virtualdev8`, `+autostart-handle-tde`, `-fslongnames`, `+sound`
  - `-fs8`, `-autostart`, `-jamaction`, `-autostartprgmode`, `-moncommands`, `-chdir`
  - Tutti supportati e funzionanti; uscita pulita con codice `0` su `JAM` (`-jamaction 5`).
- [x] Verificato il comportamento di `x128` all'avvio in modalità nativa C128: `-40col` / `-80col` (non esiste `+80col`), `-go64` (modalità C64) / `+go64` (modalità C128 nativa, default).
- [x] Fix `QueryForViceVersionAdapter`: legge sia `standardOutput` sia `errorOutput` (per `x128 -version` su VICE 3.9 Windows) e corretta la regex per supportare versioni `X.Y` oltre a `X.Y.Z`. Aggiunto `QueryForViceVersionAdapterTest`.

#### 1.3 Framework di test (`testing/128spec`, ex `testing/64spec`)
- [x] Verificata compatibilità con `../128spec` (`lib/128spec.asm` v0.7.2):
  - **C128 nativo**: upstart BASIC a `$1c01`, chiamata `_SETBNK` (`$FF68`) prima di `_OPEN` su device `8` (`result_file_name + ",p,w"`).
  - **Variabili CLI**: legge `on_exit` (`jam` → `.byte $02`), `write_final_results_to_file` (`true` disabilita anche il prompt `Press SPACE to continue` in `it()`), e `result_file_name` — tutte già passate da `KickAssembleSpecAdapter`. Nota: `change_character_set = true` passato da `KickAssembleSpecAdapter` è ignorato da `128spec.asm` (default `"lowercase"`).
  - **Formato output**: `_print_result_numbers` scrive `(<passed>/<total>)<CR>`, compatibile con la regex `\((\d+)/(\d+)\)` di `Run128SpecTestUseCase`.
  - **VICE `-fs8` / `-virtualdev8`**: coerente con `_SETLFS #13, #8, #2`.
- [x] Eseguito test end-to-end su `x128` (VICE 3.9) con `KickAss.jar` 5.25 e flag esatti di `KickAssembleSpecAdapter` / `RunTestOnViceAdapter`:
  - `qs03-passing.spec.asm` → generato `qs03-passing.spec.specOut` (25 byte), output decodificato da `fromPetscii`: `ALL TESTS PASSED: (1/1)`, compatibile con la regex `\((\d+)/(\d+)\)`.
  - **Nota sui nomi file**: il carattere `_` nel nome del file (es. `qs03-passing_spec.asm`) viene convertito da VICE `fsdevice` in `¤` (`qs03-passing¤spec.specOut`) a causa del mapping PETSCII, quindi `resultFile(testSource)` funziona correttamente con file `*.spec.asm` privi di underscore.
- [x] Aggiornata la descrizione del task `Test.kt` verso `128spec` (`"Run tests written with 128spec (compatible with 64spec)"`) e completata la rinomina del modulo `testing/64spec` → `testing/128spec` (package `a128spec`, classe `Run128SpecTestUseCase`).

#### 1.4 Kick Assembler
- [x] Deciso di mantenere l'URL di `c64lib/asm-ka` in `compilers/kickass/.../DownloadKickAssemblerUseCase.kt`.
- [x] Verificato assemblaggio C128 (upstart `$1c01` e `128spec.asm`) con `KickAss.jar` `5.25`.

#### 1.5 Documentazione, licenza e verifica finale
- [x] Intestazione `LICENSE` mantenuta invariata per compatibilità con Spotless (`licenseHeaderFile(rootProject.file("LICENSE"))`).
- [x] Aggiornati `README.md`, `CLAUDE.md`, `CHANGES.adoc`, `doc/index.adoc` e `doc/concept/_04_requirements.adoc`.
- [x] Verificato `gradle-7.6.1 test :infra:gradle:jar --no-daemon` → **BUILD SUCCESSFUL** (150 task).
- [x] Testare il plugin su un progetto C128 consumatore reale (pubblicazione locale su `mavenLocal()` con `:infra:gradle:publishToMavenLocal` → risolto e verificato su Gradle 8.5 / JDK 21 con `asm` + `test` e default `viceExecutable = "x128"`: `ALL TESTS PASSED: (1/1)`, `Overall test report (1/1) Success`, `BUILD SUCCESSFUL`). Nota: su JDK 21 il progetto consumatore richiede script Kotlin (`.gradle.kts`) con Gradle 7.6.1 oppure Gradle 8.5 per script Groovy (`.gradle`).

---

### Fase 2 — Evoluzioni specifiche Commodore 128 (post-MVP)

- [x] **DSL dedicata a `x128`**: aggiunto blocco `x128 { ... }` in `RetroAssemblerPluginExtension` (`X128Extension`) ed enum `X128Columns`, `VdcMemorySize`, `VideoStandard` in `shared/domain`: `columns` (`-40col`/`-80col`), `go64` (`-go64`/`+go64`), `fullRamBanks` (`-c128fullbanks`/`+c128fullbanks`), `vdcMemory` (`-VDC16KB`/`-VDC64KB`), `videoStandard` (`-pal`/`-ntsc`), `model` (`-model`), `extraArgs`. Aggiunto `RunTestOnViceAdapterTest`.
- [x] **Supporto asset VDC (80 colonne)**: aggiunto `VdcCharsetWriter` (layout VDC 16 byte per cella: 8 byte bitmap + 8 byte padding), `WriteMethod.VDC_CHARSET`, DSL `vdcCharset { output = ... }` in `ImageTransformationExtension` e wiring in `ProcessImage` / `RetroAssemblerPlugin`. Aggiunto `VdcCharsetWriterTest`.
- [x] **Rinomina semantica writer VIC-II**: rinominati `C64CharsetWriter` → `Vic2CharsetWriter` e `C64SpriteWriter` → `Vic2SpriteWriter` (con relativi test e messaggi di errore VIC-II).
- [x] **Supporto multi-CPU / assembler aggiuntivi**: aggiunto `CpuType.Z80` in `flows/domain/config/ProcessorConfig.kt` e documentata la valutazione architetturale per un futuro modulo `compilers/<z80>` (vedi sezione 4.1).

---

## 3. Debito tecnico da valutare

Elementi rilevati nel repository attuale che potrebbero convenire sistemare durante il porting:

- [x] **Rimozione di `jcenter()`** da `build.gradle.kts`, `buildSrc/build.gradle.kts` e `buildSrc/src/main/kotlin/rbt.kotlin.gradle.kts` (repository dismesso).
- [x] **Aggiornamento stack di build**: `com.gradle.plugin-publish` aggiornato `0.14.0` → `1.2.1` (rimosso blocco deprecato `pluginBundle {}`, metadati migrati in `gradlePlugin {}`), Kotlin allineato `1.7.0` → `1.7.10` (coerente con Gradle 7.6), target Java mantenuto a `11` per compatibilità consumer JDK 11/17/21.
- [x] **Publishing repository locale hardcoded** in `infra/gradle/build.gradle.kts` (`../../../consuming/maven-repo`).
- [x] **Typo nel package** `shared.gradle.fllter` → `shared.gradle.filter` (`BinaryInterleaver.kt`, `Nybbler.kt` e relative importazioni/test).

---

## 4. Note strategiche: fork dedicato vs upstream

- Un **fork dedicato** (`io.github.c128lib.retro-assembler`) ha pieno senso se il plugin evolverà con funzionalità specifiche del Commodore 128 (es. `128spec`, VDC 80 colonne, opzioni `x128`/MMU, eventuale toolchain Z80).
- Se invece l'obiettivo rimane limitato al cambio di default (`x64sc` → `x128`) e rebranding, va tenuto presente il costo di manutenzione nel tempo per riallineare bugfix e aggiornamenti Gradle dal repository `c64lib`.

### 4.1 Valutazione supporto multi-CPU / Z80

Il Commodore 128 include anche una CPU **Zilog Z80** oltre al MOS 8502. L'architettura esagonale del repository permette di aggiungere un futuro assembler Z80 senza impattare `compilers/kickass`:

- **Stato attuale**: Implementato modulo `compilers/sjasmplus` (Z80) con DSL `sjasmplus { ... }`, download automatico Windows / eseguibile locale configurabile, task `resolveSjasmPlus` e `asmZ80`, supporto progetti Z80-only senza `dialectVersion`, test unitari e verifica E2E (`55c28e5`).
- **Struttura prevista per un futuro modulo `compilers/<z80>`**:
  - `compilers/<z80>/` (`domain` + `usecase` + porte `AssemblePort` / eventuali download)
  - `compilers/<z80>/adapters/in/gradle/` (task Gradle dedicati)
  - `compilers/<z80>/adapters/out/gradle/` (esecuzione binario CLI)
  - Registrazione in `settings.gradle.kts` e come dipendenza `compileOnly` in `infra/gradle/build.gradle.kts` (per evitare `ClassNotFoundError` a runtime nel JAR del plugin).
- **Assembler candidati da valutare in futuro** (non ancora fissato):
  - `sjasmplus` — diffuso, binario singolo, sintassi ricca per Z80.
  - `z88dk` / `z80asm` — toolchain completa orientata anche a CP/M e target C128.
  - `vasm` (`vasmz80_oldstyle` / `std`) — portabile e ben supportato.

---

## 5. Registro avanzamento

| Data | Fase / Attività | Stato | Note |
| :--- | :--- | :--- | :--- |
| 2026-12-19 | Analisi iniziale del repository e stesura valutazioni | Completata | Creato documento di riferimento |
| 2026-12-19 | Fase 0 — Preparazione repository e baseline | Completata | Git già init (`ca8c655`), remote rinviato; test baseline verdi con Gradle 7.6.1/JDK 21 (CRLF su Spotless); versione impostata a `0.1.0`; URL Kick Assembler mantenuto su `c64lib/asm-ka` (`6d98601`) |
| 2026-12-19 | Fase 1 — MVP C128 (rebranding + `x128`) | Quasi completata (codice) | Aggiornati 37 `build.gradle.kts`, 254 `.kt`, 49 directory, default VICE `x128`, `README.md`, `CLAUDE.md`; `test :infra:gradle:jar` verde (150 task). Committato (`4d18185`) |
| 2026-12-19 | Verifica compatibilità `128spec` | Completata (statica) | Verificato `../128spec` v0.7.2: compatibile con `KickAssembleSpecAdapter` (`on_exit`, `write_final_results_to_file`, `result_file_name`), upstart `$1c01`, `_SETBNK` su device 8 e regex `\((\d+)/(\d+)\)` |
| 2026-12-20 | Verifica runtime `x128` + test end-to-end `128spec` | Completata | Verificati tutti i flag CLI su `C:\Vice\bin\x128.exe` (VICE 3.9); assemblato e lanciato `qs03-passing.spec.asm` con `KickAss.jar` 5.25 → `qs03-passing.spec.specOut` decodificato come `ALL TESTS PASSED: (1/1)`. Rilevato mapping PETSCII `_` → `¤` nei nomi file e output `-version` su stderr in VICE 3.9 |
| 2026-12-21 | Pubblicazione `mavenLocal()` e test su progetto consumatore C128 | Completata | Eseguito `:infra:gradle:publishToMavenLocal` (0.1.0, Gradle 7.6.1/JDK 21). Creato progetto consumatore temporaneo Groovy su Gradle 8.5/JDK 21 con `id "com.github.c128lib.retro-assembler" version "0.1.0"` senza override di `viceExecutable`: task `asm` (`hello.prg`) e `test` (`passing.spec.asm` su `x128`) completati con `ALL TESTS PASSED: (1/1)` e `BUILD SUCCESSFUL` |
| 2026-12-21 | Fase 2 — DSL `x128`, VDC charset, rename VIC-II e fix residui Fase 1 | Completata | Aggiunti `X128Options.kt`, `X128Extension.kt`, wiring in `RunTestOnViceAdapter`, fix stderr/regex in `QueryForViceVersionAdapter`, rinomina `Vic2CharsetWriter`/`Vic2SpriteWriter`, nuovo `VdcCharsetWriter` (16 byte/cella) + DSL `vdcCharset`, descrizione task `128spec`; `:infra:gradle:clean test :infra:gradle:jar` verde (151 task) |
| 2026-12-23 | Pulizia debito tecnico | Completata | Rimossi `jcenter()` e repository Maven locale hardcoded; corretto typo package `shared.gradle.fllter` → `shared.gradle.filter` (`BinaryInterleaver.kt`, `Nybbler.kt`, import e test) |
| 2026-12-23 | Aggiornamento stack di build | Completata | `com.gradle.plugin-publish` `0.14.0` → `1.2.1` (migrazione `pluginBundle {}` → `gradlePlugin {}`), Kotlin allineato a `1.7.10`, Java target `11` confermato; `test :infra:gradle:jar` verde (150 task) |
| 2026-12-23 | Pulizia residui rebranding (punto 3) | Completata | Riallineati package/import `processors/spritepad` (`com.c64lib` → `com.c128lib`), rinominato modulo `testing/64spec` → `testing/128spec` (`a128spec`, `Run128SpecTestUseCase`), aggiunto `CpuType.MOS8502` e aggiornati `ImageTask.kt`/`FlowDsl.kt`, aggiunti `*.kt`/`*.kts text eol=lf` in `.gitattributes`; `test :infra:gradle:jar` verde (150 task) |
| 2026-12-23 | Aggiornamento documentazione (punto 2) | Completata | Aggiornati `CHANGES.adoc` (nuova sezione `0.1.0`), `CLAUDE.md`, `doc/concept/_04_requirements.adoc` e `doc/index.adoc` (`x128`, `128spec`, DSL `x128 { ... }`, `c128lib`) |
| 2026-12-23 | CI GitHub Actions e invio al Plugin Portal | Completata | Sostituito `.travis.yml` con `.github/workflows/ci.yml` (JDK 11/17/21) e `publish.yml`; migrati `group` e plugin `id` da `com.github.c128lib` a `io.github.c128lib` (policy Gradle Plugin Portal); eseguito `:infra:gradle:publishPlugins` (`0.1.0` inviato per approvazione) |
| 2026-12-24 | Cleanup Fase 3, fix CI `gradlew` e preparazione Z80 | Completata | Aggiornati test `flows` (`C64` → `C128`), `doc/index.adoc` e `doc/concept/_04_requirements.adoc`; impostato bit eseguibile `+x` su `gradlew` per GitHub Actions (`54ed4a4`); aggiunto `CpuType.Z80` e valutazione architetturale multi-CPU (sezione 4.1) |
| 2026-12-24 | Verifica CI e smoke test finale `io.github.c128lib.retro-assembler` | Completata | CI GitHub Actions verde su `71cd2b6` (JDK 11/17/21); pubblicato `:infra:gradle:publishToMavenLocal` (`0.1.0`, `BUILD SUCCESSFUL`) ed eseguito smoke test consumer con `id("io.github.c128lib.retro-assembler") version "0.1.0"`, DSL `x128 { ... }`, default `x128` e `128spec` (`qs03-passing.spec.asm`) → `ALL TESTS PASSED: (1/1)`, `BUILD SUCCESSFUL in 16s`. Corretto package `AssemblerType` in `README.md`. In attesa di approvazione `0.1.0` sul Gradle Plugin Portal |
| 2026-12-25 | Modulo Z80 `compilers/sjasmplus` (branch `feat/z80-sjasmplus`) | Completata | Aggiunti modulo `compilers/sjasmplus` (domain, usecase, adapter `in/gradle`, `out/gradle`, `out/filedownload`), DSL `sjasmplus { ... }`, task `resolveSjasmPlus`/`asmZ80`, test unitari e supporto progetti Z80-only senza `dialectVersion` (`55c28e5`). E2E consumer `z80-e2e` su `sjasmplus` `1.20.3` (download automatico + assemble) → `hello.bin` `3E 42 06 55 C9`, `hello.sym` `start: EQU 0x00001000`, `BUILD SUCCESSFUL in 32s` |
