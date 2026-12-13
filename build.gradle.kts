plugins {
    java
    id("gg.essential.loom") version "0.10.0.+"
    id("dev.architectury.architectury-pack200") version "0.1.3"
}

group = "com.anticheatdetector"
version = "1.0"

java { toolchain.languageVersion.set(JavaLanguageVersion.of(8)) }

loom {
    runConfigs { remove(getByName("server")) }
    forge { pack200Provider.set(dev.architectury.pack200.java.Pack200Adapter()) }
}

repositories { mavenCentral() }

dependencies {
    minecraft("com.mojang:minecraft:1.8.9")
    mappings("de.oceanlabs.mcp:mcp_stable:22-1.8.9")
    forge("net.minecraftforge:forge:1.8.9-11.15.1.2318-1.8.9")
}

tasks.withType<JavaCompile> { options.encoding = "UTF-8" }

// O jar não remapeado fica em build/dev para não ser confundido com o instalável.
tasks.jar {
    archiveClassifier.set("dev")
    destinationDirectory.set(layout.buildDirectory.dir("dev"))
}

val remapJar = tasks.named<net.fabricmc.loom.task.RemapJarTask>("remapJar") {
    dependsOn(tasks.jar)
    input.set(tasks.jar.get().archiveFile)
    archiveClassifier.set("")
}

tasks.assemble { dependsOn(remapJar) }
