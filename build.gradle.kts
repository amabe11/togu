import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    // Kotlin y su plugin de compilador Compose deben tener la MISMA versión.
    kotlin("jvm") version "2.5.0"
    id("org.jetbrains.kotlin.plugin.compose") version "2.5.0"
    id("org.jetbrains.compose") version "1.13.0"
}

group = "mercadito"
version = "1.0.0"

repositories {
    mavenCentral()
    google()
}

dependencies {
    implementation(compose.desktop.currentOs)
    implementation(compose.material3)
    implementation(compose.materialIconsExtended)
    implementation("org.xerial:sqlite-jdbc:3.55.0.0")

    testImplementation(kotlin("test"))
}

kotlin {
    jvmToolchain(21)
}

tasks.test {
    useJUnitPlatform()
}

compose.desktop {
    application {
        mainClass = "mercadito.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Msi, TargetFormat.Exe, TargetFormat.Dmg, TargetFormat.Deb)
            packageName = "Mercadito"
            packageVersion = "1.0.0"
            // Sin java.sql el runtime recortado de la app empaquetada no trae JDBC y SQLite falla.
            modules("java.sql")
        }
    }
}
