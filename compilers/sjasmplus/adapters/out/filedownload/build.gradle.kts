plugins {
  id("rbt.adapter.outbound.gradle")
}

group = "io.github.c128lib.retro-assembler.compilers.sjasmplus.out"

dependencies {
  implementation(project(":compilers:sjasmplus"))
  implementation(project(":shared:filedownload"))
}
