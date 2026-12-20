# Singleton Pattern Exercise — Shared Language Settings

## System Requirement

A desktop sales application must allow the operator to change the language while the application is running. The order and reporting modules must use the selected language for every new document, without requiring a restart or separate configuration for each module.

## Problem to Solve

Each module creates its own `Settings` object at startup. When the operator changes the language from Portuguese to English, the settings screen updates its own object. The order and reporting modules still read from their original copies and continue generating documents in Portuguese.

## Acceptance Criterion

- **Given** both modules are open and the current language is Portuguese,
- **When** the operator changes the language to English,
- **Then** the next order document and the next report must both be generated in English.

## Applying the Singleton Pattern

The application runs in a single process. Implement `Settings` as a Singleton so that `Settings.getInstance()` always returns the same object. The settings screen updates the language on that object, and each module reads the current language when it generates a document.
