plugins {
    id("rbt.domain")
}

group = "io.github.c128lib.retro-assembler"

dependencies {
    implementation(project(":shared:domain"))
    testImplementation(project(":flows:adapters:out:charpad"))
    testImplementation(project(":flows:adapters:out:spritepad"))
}
