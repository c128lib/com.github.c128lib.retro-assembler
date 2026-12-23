plugins {
    id("rbt.kotlin")
}

group = "io.github.c128lib.retro-assembler"

dependencies {
    implementation(project(":shared:domain"))
    implementation(project(":shared:processor"))
}
