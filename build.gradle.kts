import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar

plugins {
    id("java-library")
    id("org.allaymc.gradle.plugin") version "0.2.1"
    id("com.gradleup.shadow") version "9.3.1"
}

group = "org.allaymc.viallay"
description = "Plugin that brings Via*™ tech to Allay!"
version = "0.1.0"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

allay {
    api = "0.23.0"

    plugin {
        entrance = ".ViAllay"
        authors = listOf("_MylesC", "creeper123123321", "Gerrygames", "kennytv", "Matsv", "EnZaXD", "RK_01", "daoge_cmd")
        website = "https://github.com/AllayMC/ViAllay"
    }
}

repositories {
    maven("https://repo.viaversion.com")
    maven("https://maven.lenni0451.net/everything")
    maven("https://libraries.minecraft.net")
    maven("https://jitpack.io")
}

dependencies {
    compileOnly(group = "org.projectlombok", name = "lombok", version = "1.18.34")
    annotationProcessor(group = "org.projectlombok", name = "lombok", version = "1.18.34")

    // Okaeri config (YAML implementation)
    implementation("eu.okaeri:okaeri-configs-yaml-snakeyaml:5.0.5")

    // ViaVersion stack
    implementation("com.viaversion:viaversion-common:5.7.2-SNAPSHOT")
    implementation("com.viaversion:viabackwards-common:5.7.1")
    implementation("com.viaversion:viarewind-common:4.0.14")
    implementation("net.raphimc:ViaLegacy:3.0.13")
    implementation("net.raphimc:ViaBedrock:0.0.25-SNAPSHOT")

    // Netty and networking
    implementation("net.raphimc.netminecraft:all:3.1.5-SNAPSHOT") {
        exclude(group = "com.google.code.gson", module = "gson")
    }
    implementation("dev.kastle.netty:netty-transport-raknet:1.6.1") {
        exclude(group = "io.netty")
    }
}

tasks.withType<ShadowJar> {
    archiveClassifier.set("shaded")
    relocate("com.viaversion", "org.allaymc.viallay.libs.viaversion")
    relocate("net.raphimc", "org.allaymc.viallay.libs.raphimc")
}

tasks.build {
    dependsOn(tasks.withType<ShadowJar>())
}
