plugins {
  id("rbt.kotlin")
}

group = "io.github.c128lib.retro-assembler.shared"

dependencies {
  implementation(gradleApi())
  implementation(project(":shared:domain"))
  implementation(project(":shared:processor"))
}
