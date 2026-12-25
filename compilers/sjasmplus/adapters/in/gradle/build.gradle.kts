plugins {
  id("rbt.adapter.inbound.gradle")
}

group = "io.github.c128lib.retro-assembler.compilers.sjasmplus.in"

dependencies {
  implementation(project(":compilers:sjasmplus"))
  implementation(project(":shared:gradle"))
  implementation(project(":shared:domain"))
}
