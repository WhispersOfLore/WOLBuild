# ADR-002: Modular Layered Architecture

## Problem

The platform must grow without feature coupling or a monolithic plugin manager.

## Decision

Use core, API, modules, integrations, plugin delivery, and storage layers with one-way dependencies.

## Reasoning

Bounded modules support independent testing, optional capability, and future extensions.

## Alternatives considered

A single plugin package was rejected for coupling; microservices were rejected because Paper-local workflows do not justify their operational cost.

## Consequences

Cross-module work uses services/events, not internal access. New architectural boundaries require review and documentation.

## Engineering Implications

Module contracts define lifecycle, capability, configuration, permission, event, repository, and shutdown responsibilities. Dependency injection composes implementations at the plugin boundary; tests target contracts. Cross-cutting world work returns through Paper-safe delivery adapters, and storage/provider types never leak into feature APIs.
