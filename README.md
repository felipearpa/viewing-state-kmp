# viewing-state-kmp

A Kotlin Multiplatform library for managing common UI state transitions.

## Overview

The **viewing-state-kmp** package provides sealed classes to handle common view state transitions:

- **`LoadState`** — Idle, Loading, Loaded, Failure
- **`SaveState`** — Idle, Saving, Saved, Failure
- **`MutationState`** — Idle, Mutating, Mutated, Failure (with original/updated tracking)
- **`ResourceState`** — Idle, Loading, Loaded, LoadFailure, Saving, Saved, SaveFailure

## Platforms

- Android (JVM 17, minSdk 28, compileSdk 35)
- iOS Arm64
- iOS Simulator Arm64

## Installation

Add the JitPack repository to your `settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    repositories {
        maven { url = uri("https://jitpack.io") }
    }
}
```

Then add the dependency to your `build.gradle.kts`:

```kotlin
implementation("com.github.felipearpa:viewing-state-kmp:main-SNAPSHOT")
```

Or use a specific tag version:

```kotlin
implementation("com.github.felipearpa:viewing-state-kmp:<tag>")
```

## Quick Example

```kotlin
class MyViewModel : ViewModel() {
    private val _state = MutableStateFlow<LoadState<MyData>>(LoadState.Idle)
    val state: StateFlow<LoadState<MyData>> = _state.asStateFlow()

    fun fetchData() {
        viewModelScope.launch {
            _state.value = LoadState.Loading
            try {
                val result = repository.fetchData()
                _state.value = LoadState.Loaded(result)
            } catch (exception: Exception) {
                _state.value = LoadState.Failure(exception)
            }
        }
    }
}
```

## Documentation

Full documentation is available at the [project site](https://felipearpa.github.io/viewing-state-kmp/).

## Contributing

If you would like to contribute, please open a pull request or submit an issue. We are happy to review your changes or ideas!

## License

This project is licensed under the [MIT License](LICENSE).
