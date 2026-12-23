plugins {
    kotlin("jvm") version "2.4.21"
    id("org.jetbrains.kotlin.plugin.compose") version "2.4.21"
    id("org.jetbrains.compose") version "1.13.0"
}

group = "com.hostRelay"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
    google()
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    implementation(project(":core"))
    implementation("org.jetbrains.compose.ui:ui:1.13.0")
    implementation("org.jetbrains.compose.foundation:foundation:1.13.0")
    implementation("org.jetbrains.compose.material3:material3:1.13.0")
    implementation("org.jetbrains.compose.material:material-icons-core:1.7.3")

    testImplementation(kotlin("test"))
}

compose.desktop {
    application {
        mainClass = "com.hostRelay.desktop.MainKt"
    }
}

tasks.test {
    useJUnitPlatform()
}

// NixOS
tasks.withType<JavaExec> {
    environment("_JAVA_AWT_WM_NONREPARENTING", "1")
    environment("LD_LIBRARY_PATH", "/run/opengl-driver/lib:/run/current-system/sw/share/nix-ld/lib")
}
