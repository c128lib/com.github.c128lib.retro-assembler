plugins {
  id("rbt.adapter.inbound.gradle")
}

group = "io.github.c128lib.retro-assembler.dependencies.in"

dependencies {
  implementation(project(":shared:domain"))
  implementation(project(":shared:gradle"))
  implementation(project(":dependencies"))
}
