# Changelog

All notable WOLBuild changes will be documented here. Release entries will follow the process in `docs/RELEASE_PROCESS.md` and use semantic versioning.

## Unreleased

### Documentation

- Established the WOLBuild documentation architecture for the Paper 1.26.2 / Java 25+ target.
- Defined platform requirements, permissions, API direction, feature specifications, UI workflows, ADRs, integration boundaries, testing, and release policy.
- Corrected the runtime baseline from Java 21+ to Java 25+ across all documentation after Phase 1 implementation showed the real `paper-api:26.2.build.98-stable` artifact requires a Java 25 toolchain (owner-approved).

### Implementation

- Phase 1: Core Plugin Foundation — Gradle project setup, Paper plugin bootstrap, module system, service registry, configuration framework, logging, WorldEdit/LuckPerms detection, API foundation.
