---
title: LoadState
layout: default
parent: API Reference
nav_order: 1
---

# LoadState&lt;Value&gt;
{: .no_toc }

Represents the different states involved in loading data of type `Value`.
{: .fs-6 .fw-300 }

## Table of contents
{: .no_toc .text-delta }

1. TOC
{:toc}

---

## States

### Idle

Represents the idle state, before any data has been loaded.

```kotlin
val idleState = LoadState.Idle
```

### Loading

Represents the loading state, indicating that data is currently being loaded.

```kotlin
val loadingState = LoadState.Loading
```

### Loaded&lt;Value&gt;

Represents the loaded state of data. Supports the `invoke()` operator to access the value directly.

```kotlin
val loadedState = LoadState.Loaded("Hello")
val value = loadedState() // "Hello"
```

### Failure

Represents the failure state, containing an exception. Supports the `invoke()` operator to access the exception directly.

```kotlin
val failureState = LoadState.Failure(RuntimeException("Something went wrong"))
val exception = failureState() // RuntimeException
```

---

## State Checks

All state check functions use Kotlin contracts for smart casting.

### isIdle()

```kotlin
val state = LoadState.Idle
state.isIdle() // true
```

### isLoading()

```kotlin
val state = LoadState.Loading
state.isLoading() // true
```

### isLoaded()

```kotlin
val state = LoadState.Loaded(Unit)
state.isLoaded() // true
```

### isFailure()

```kotlin
val state = LoadState.Failure(RuntimeException())
state.isFailure() // true
```

---

## Reactive Callbacks

### onIdle

Executes the given block if the current state is `Idle`.

```kotlin
val state = LoadState.Idle
state.onIdle { println("Idle state reached") }
// Output: Idle state reached
```

### onLoading

Executes the given block if the current state is `Loading`.

```kotlin
val state = LoadState.Loading
state.onLoading { println("Loading state reached") }
// Output: Loading state reached
```

### onLoaded

Executes the given block with the loaded value if the current state is `Loaded`.

```kotlin
val state = LoadState.Loaded("data")
state.onLoaded { value -> println("Loaded: $value") }
// Output: Loaded: data
```

### onFailure

Executes the given block with the exception if the current state is `Failure`.

```kotlin
val state = LoadState.Failure(RuntimeException("error"))
state.onFailure { throwable -> println("Failed: ${throwable.message}") }
// Output: Failed: error
```

---

## Value Access

### valueOrNull()

Returns the value if `Loaded`, or `null` otherwise.

```kotlin
LoadState.Loaded("value").valueOrNull()  // "value"
LoadState.Failure(RuntimeException()).valueOrNull()  // null
```

### valueOrThrow()

Returns the value if `Loaded`, or throws `IllegalStateException`.

```kotlin
LoadState.Loaded("value").valueOrThrow()  // "value"
LoadState.Failure(RuntimeException()).valueOrThrow()  // throws IllegalStateException
```

---

## Exception Access

### exceptionOrNull()

Returns the exception if `Failure`, or `null` otherwise.

```kotlin
LoadState.Failure(RuntimeException()).exceptionOrNull()  // RuntimeException
LoadState.Loaded(Unit).exceptionOrNull()  // null
```

### exceptionOrThrow()

Returns the exception if `Failure`, or throws `IllegalStateException`.

```kotlin
LoadState.Failure(RuntimeException()).exceptionOrThrow()  // RuntimeException
LoadState.Loaded(Unit).exceptionOrThrow()  // throws IllegalStateException
```

---

## Transformation

### map

Maps the value of a `Loaded` state to a new value. Other states are passed through unchanged.

```kotlin
val state = LoadState.Loaded("value")
val mapped = state.map { it.length }  // LoadState.Loaded(5)
```

```kotlin
val state = LoadState.Idle
val mapped = state.map { it.length }  // LoadState.Idle
```

### fold

Folds the state into a single value by providing handlers for each state.

```kotlin
val state: LoadState<String> = LoadState.Loaded("value")
val result = state.fold(
    onIdle = { "Idle" },
    onLoading = { "Loading..." },
    onLoaded = { value -> "Got: $value" },
    onFailure = { error -> "Error: ${error.message}" }
)
// result = "Got: value"
```
