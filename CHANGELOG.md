# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/), and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

### **How to Use This Changelog**
This changelog documents all releases and notable changes. Use this to understand what's new, improved, or fixed in each version.

---

## [1.0.0] - 2026-03-21
### 🚀 Initial Release
- **Introduced** `LoadState` sealed class for managing data loading lifecycles with `Idle`, `Loading`, `Loaded`, and `Failure` states.
- **Introduced** `SaveState` sealed class for managing data saving lifecycles with `Idle`, `Saving`, `Saved`, and `Failure` states.
- **Introduced** `MutationState` sealed class for managing data mutation lifecycles with `Idle`, `Mutating`, `Mutated`, and `Failure` states, including `activeValue()` and `attemptedValue()` utilities.
- **Introduced** `ResourceState` sealed class combining loading and mutation states into a comprehensive state manager with `Idle`, `Loading`, `Loaded`, `LoadFailure`, `Saving`, `Saved`, and `SaveFailure` states.
- **Added** Kotlin contracts for smart casting support across all state classes.
- **Added** utility functions (`map`, `fold`, `onSuccess`, `onFailure`, etc.) for state transformation and handling.
- **Provided** Kotlin Multiplatform support targeting Android and iOS (arm64, simulatorArm64).
