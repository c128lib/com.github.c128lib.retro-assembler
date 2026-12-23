plugins {
  id("rbt.domain")
}

group = "io.github.c128lib.retro-assembler"

dependencies {
  implementation(project(":emulators:vice"))
}
