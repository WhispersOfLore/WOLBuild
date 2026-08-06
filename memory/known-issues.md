# Known Issues

## Java toolchain: resolved — Java 25+ is the confirmed target

Previously flagged as an open owner decision: the documented "Java 21+" target conflicted with the real `paper-api:26.2.build.98-stable` artifact, which requires a Java 25 toolchain. The owner confirmed **Java 25+** as the real target (2026-08-06). All documentation (`README.md`, `CURRENT_STATE.md`, `docs/PRODUCT_REQUIREMENTS.md`, `docs/ARCHITECTURE_AUDIT.md`, `docs/DEPENDENCIES.md`, `docs/RELEASE_PROCESS.md`, `docs/FAQ.md`, `docs/CODING_STANDARDS.md`, `VISION_2030.md`, `docs/references/Paper-1.21.6.md`, `docs/references/Minecraft-1.21.6.md`, `CHANGELOG.md`, `docs/ARCHITECTURE_REVIEW.md`) now reads Java 25+. No further action needed; only JDK 21 is installed on this dev machine, but Gradle's foojay resolver auto-downloads JDK 25 on build.

## No MockBukkit-equivalent live-server test yet

There's no MockBukkit (or similar) release for a Paper API version published the same day as Phase 1's session. `WOLBuildBootstrapTest` verifies the same lifecycle code path (`WOLBuildBootstrap`) against a fake `PluginContext` instead of a real/simulated server -- this now also exercises a real (temp-file) SQLite connection through the full enable/disable cycle, which is a meaningfully stronger check than Phase 1 had, but it is still not a live Paper server boot. Revisit once a compatible MockBukkit release exists.

## sqlite-jdbc native-access JVM warning

`./gradlew test` and any real run print a JVM warning ("A restricted method in java.lang.System has been called ... by org.sqlite.SQLiteJDBCLoader ... Use --enable-native-access=ALL-UNNAMED"). This is sqlite-jdbc loading its native library; harmless today, but future JDKs will block restricted native access by default. Revisit if/when a JDK enforces this and the plugin needs `--enable-native-access` wired into its startup (this is a Paper/launcher-level JVM flag, not something WOLBuild's own build can set for the server operator).
