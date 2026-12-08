plugins {
    java
}

group = "me.hexedhero.pp"

// Build metadata (PinataParty version, patched targets) comes from
// tools/scripts/build-info.sh — this file only orchestrates. providers.exec
// runs the script at configuration time; a non-zero exit fails the build.
fun scriptOutput(vararg args: String): String =
    providers.exec {
        commandLine(listOf("bash", file("tools/scripts/build-info.sh").absolutePath, *args))
    }.standardOutput.asText.get().trim()

val detectedVersion = scriptOutput("version")
version = detectedVersion
val originalJar = file("libs/pinataparty/PinataParty-$detectedVersion.jar")
require(originalJar.exists()) { "PinataParty jar not found: ${originalJar.absolutePath} (build-info.sh validated exactly one jar in libs/pinataparty/)" }
val patchedJarName = "PinataParty-${detectedVersion}-folia-patched.jar"

val extractDir = layout.buildDirectory.dir("extracted")
val patchedClassesDir = layout.buildDirectory.dir("classes/java/main")

// ─── Dependencies ───
// Public libraries come from Maven (Gradle resolves transitives).
// The only local file dependency is the proprietary PinataParty jar:
//   - libs/pinataparty/PinataParty-<VER>.jar (auto-detected above)
repositories {
    mavenCentral()
    maven("https://maven.canvasmc.io/releases")
    maven("https://repo.helpch.at/releases") // PlaceholderAPI (official HelpChat repo)
    maven("https://libraries.minecraft.net/") // com.mojang transitives of canvas-api (brigadier)
    maven("https://repo.loohpjames.com/repository/") // VaultAPI (not on Central/JitPack)
}

dependencies {
    // Server API (Canvas — Folia fork; 26.1.2 line)
    compileOnly(libs.canvas.api)
    compileOnly(libs.bungeecord.chat)
    compileOnly(libs.jetbrains.annotations)

    // Plugin hooks (runtime providers are the plugins themselves)
    compileOnly(libs.vault.api)
    compileOnly(libs.placeholderapi)

    // Original PinataParty jar (local, proprietary — internal classes we reference)
    compileOnly(files(originalJar))

    // Votifier API — direct jar from the official NuVotifier GitHub release v2.7.3
    // (no usable Maven artifact publishes com.vexsoftware.votifier.model; vendored
    // under libs/votifier/). Compile-only; runtime provider is the Votifier plugin.
    compileOnly(files("libs/votifier/NuVotifier-2.7.3.jar"))

    compileOnly(libs.guava)
}

// Target source paths touched by patches (from build-info.sh)
val patchedFiles = scriptOutput("patched-files").lines().filter { it.isNotBlank() }

// Removed classes — original-jar copies excluded from Layer 1 entirely (feature removed)
val removedFiles = scriptOutput("removed-files").lines().filter { it.isNotBlank() }

// Resource override paths (Layer 3) — excluded from Layer 1 so overrides actually win
val resourceOverrides = scriptOutput("resource-overrides").lines().filter { it.isNotBlank() }.toSet()

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))

    sourceSets.main {
        java {
            srcDir("work/patched")
            patchedFiles.forEach { include(it) }
        }
    }
}

// ─── Compile Java ───
tasks.named<JavaCompile>("compileJava") {
    options.encoding = "UTF-8"
    inputs.files(fileTree("patches"))
}

// ─── Extract original JAR ───
val extractOriginalJar = tasks.register<Copy>("extractOriginalJar") {
    from(zipTree(originalJar))
    into(extractDir)
}

// ─── Standard Jar Task (Patched) ───
tasks.named<Jar>("jar") {
    dependsOn(extractOriginalJar)
    inputs.dir("patches")
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE

    archiveFileName.set(patchedJarName)

    // Layer 1: Original JAR minus patched/removed classes
    from(extractDir) {
        // Drop the shaded FoliaLib/bStats trees entirely (not even empty dir entries)
        exclude("me/hexedhero/pp/shaded")
        exclude("me/hexedhero/pp/shaded/**")
        (patchedFiles + removedFiles).forEach {
            val classPath = it.replace(".java", ".class")
            exclude(classPath)
            exclude(classPath.replace(".class", "\$*.class"))
        }
        resourceOverrides.forEach { exclude(it) }
    }

    // Layer 2: Patched classes (compiled versions override originals)
    from(patchedClassesDir)

    // Layer 3: Resource overrides (split config files)
    from("resources")
}
