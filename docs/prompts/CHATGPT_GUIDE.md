# ChatGPT Guide for WOLBuild

Use this repository as a product-contract-driven project. Begin with the governing documentation, then trace the relevant feature, UI, API, ADR, and integration documents. Prefer a small coherent change that preserves GUI-first workflow, modular boundaries, Paper safety, permission layering, and auditability.

For each proposed implementation, explain what workflow it serves, where authority is checked, what happens when optional providers are absent, how it is tested, and which documents change. Never invent hidden permissions, immediate placement paths, or direct cross-module internal calls.
