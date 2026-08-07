plugins {
    java
    id("com.gradleup.shadow") version "9.6.1"
}

group = "net.whispersoflore"
version = "0.1.0-foundation"

// Real, currently-resolvable coordinates for the documented target baseline
// (docs/DEPENDENCIES.md: Paper 1.26.2 / Java 21+). Paper's own artifact
// versioning dropped the "1." prefix and moved from R0.1-SNAPSHOT to
// build-tagged releases (e.g. 26.2.build.98-stable) -- this is the real
// "Paper 1.26.2" artifact, not a placeholder. Bump via -P flags without
// touching this file when a newer stable build should be targeted.
val paperApiVersion: String by lazy { (findProperty("paperApiVersion") as String?) ?: "26.2.build.98-stable" }
val worldEditVersion: String by lazy { (findProperty("worldEditVersion") as String?) ?: "7.4.4" }
val luckPermsVersion: String by lazy { (findProperty("luckPermsVersion") as String?) ?: "5.5" }

// The real paper-api 26.2.build.98-stable artifact declares a minimum
// compatible JVM runtime of 25 (discovered empirically: Gradle refuses to
// resolve it against a Java 21 toolchain). docs/DEPENDENCIES.md currently
// says "Java 21+" -- that appears to be out of date for this Paper build
// and needs an owner decision; until then the toolchain targets what the
// dependency actually requires so the project can compile at all.
java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/") // Paper API, LuckPerms mirror
    maven("https://maven.enginehub.org/repo/") // WorldEdit
}

dependencies {
    // Required integrations per docs/DEPENDENCIES.md -- compileOnly because
    // WOLBuild must load and run its foundation without any of them present;
    // Phase 1 only detects presence through Bukkit's PluginManager, it does
    // not call into their APIs yet (that starts in Phase 2/3).
    compileOnly("io.papermc.paper:paper-api:$paperApiVersion")
    compileOnly("com.sk89q.worldedit:worldedit-bukkit:$worldEditVersion")
    compileOnly("net.luckperms:api:$luckPermsVersion")

    // Phase 2 storage (ADR-008): bundled, not compileOnly -- Paper does not
    // ship a JDBC SQLite driver, so it must be shaded into the plugin jar.
    implementation("org.xerial:sqlite-jdbc:3.53.2.1")

    testImplementation("io.papermc.paper:paper-api:$paperApiVersion")
    testImplementation("com.sk89q.worldedit:worldedit-bukkit:$worldEditVersion")
    testImplementation("net.luckperms:api:$luckPermsVersion")
    testImplementation(platform("org.junit:junit-bom:5.11.3"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation("org.mockito:mockito-core:5.23.0")
    testImplementation("org.mockito:mockito-junit-jupiter:5.23.0")
}

tasks {
    compileJava {
        options.encoding = "UTF-8"
        options.release.set(25)
    }

    test {
        useJUnitPlatform()
    }

    processResources {
        val props = mapOf("version" to project.version)
        inputs.properties(props)
        filesMatching("plugin.yml") {
            expand(props)
        }
    }

    named<com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar>("shadowJar") {
        archiveFileName.set("WOLBuild.jar")
        // Not relocated: Paper gives each plugin its own classloader, so a
        // solo sqlite-jdbc copy here won't collide with another plugin's
        // (same reasoning as the WOLStaff sibling project).
    }

    // The plain `jar` task's thin jar has no shaded sqlite-jdbc and is not a
    // usable Paper plugin artifact on its own; build/libs should only ever
    // contain the shadowJar fat jar.
    jar {
        enabled = false
    }

    build {
        dependsOn(shadowJar)
    }
}
