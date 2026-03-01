---
title: ResourceState
layout: default
parent: API Reference
nav_order: 4
---

# ResourceState&lt;Value&gt;
{: .no_toc }

A comprehensive state machine that combines loading and saving operations into a single unified type. Ideal for screens that need to fetch data and then allow edits.
{: .fs-6 .fw-300 }

## Table of contents
{: .no_toc .text-delta }

1. TOC
{:toc}

---

## State Diagram

```
Idle -> Loading -> Loaded -> Saving -> Saved
                     |          |         |
                     v          v         v
               LoadFailure  SaveFailure  Saving (again)
```

---

## States

### Idle

Represents the idle state, before any operation has been initiated.

```kotlin
val idleState = ResourceState.Idle
```

### Loading

Represents the loading state, indicating that data is currently being fetched.

```kotlin
val loadingState = ResourceState.Loading
```

### Loaded&lt;Value&gt;

Represents the successful state of loading data.

```kotlin
val loadedState = ResourceState.Loaded("value")
```

### LoadFailure

Represents the failure state of loading data, containing an exception.

```kotlin
val loadFailureState = ResourceState.LoadFailure(RuntimeException())
```

### Saving&lt;Value&gt;

Represents the saving state, indicating that a mutation is currently being persisted. Tracks both original and updated values.

```kotlin
val savingState = ResourceState.Saving(original = "old", updated = "new")

// Convenience constructor when original == updated
val savingState = ResourceState.Saving("value")
```

### Saved&lt;Value&gt;

Represents the successful state of saving data.

```kotlin
val savedState = ResourceState.Saved(original = "old", updated = "new")

// Convenience constructor when original == updated
val savedState = ResourceState.Saved("value")
```

### SaveFailure&lt;Value&gt;

Represents the failure state of saving data, containing an exception.

```kotlin
val saveFailureState = ResourceState.SaveFailure(
    original = "old",
    updated = "new",
    exception = RuntimeException()
)

// Convenience constructor when original == updated
val saveFailureState = ResourceState.SaveFailure(
    value = "value",
    exception = RuntimeException()
)
```

---

## State Checks

All state check functions use Kotlin contracts for smart casting.

### isIdle()

```kotlin
ResourceState.Idle.isIdle() // true
```

### isLoading()

```kotlin
ResourceState.Loading.isLoading() // true
```

### isLoaded()

```kotlin
ResourceState.Loaded("value").isLoaded() // true
```

### isLoadFailure()

```kotlin
ResourceState.LoadFailure(RuntimeException()).isLoadFailure() // true
```

### isSaving()

```kotlin
ResourceState.Saving(original = "old", updated = "new").isSaving() // true
```

### isSaved()

```kotlin
ResourceState.Saved(original = "old", updated = "new").isSaved() // true
```

### isSaveFailure()

```kotlin
ResourceState.SaveFailure(
    original = "old", updated = "new", exception = RuntimeException()
).isSaveFailure() // true
```

---

## Reactive Callbacks

### onIdle

```kotlin
ResourceState.Idle.onIdle { println("Idle") }
```

### onLoading

```kotlin
ResourceState.Loading.onLoading { println("Loading...") }
```

### onLoaded

```kotlin
ResourceState.Loaded("value").onLoaded { value ->
    println("Loaded: $value")
}
```

### onLoadFailure

```kotlin
ResourceState.LoadFailure(RuntimeException("error")).onLoadFailure { exception ->
    println("Load failed: ${exception.message}")
}
```

### onSaving

```kotlin
ResourceState.Saving(original = "old", updated = "new").onSaving { original, updated ->
    println("Saving: $original -> $updated")
}
```

### onSaved

```kotlin
ResourceState.Saved(original = "old", updated = "new").onSaved { original, updated ->
    println("Saved: $original -> $updated")
}
```

### onSaveFailure

```kotlin
ResourceState.SaveFailure(
    original = "old", updated = "new", exception = RuntimeException("error")
).onSaveFailure { original, updated, exception ->
    println("Save failed: ${exception.message}")
}
```

---

## Value Access

### activeValue()

Returns the **current truth** based on the state. Returns `null` for states without data.

| State | Returns |
|:------|:--------|
| `Idle` | `null` |
| `Loading` | `null` |
| `Loaded` | `value` |
| `LoadFailure` | `null` |
| `Saving` | `original` |
| `Saved` | `updated` |
| `SaveFailure` | `original` |

```kotlin
ResourceState.Idle.activeValue()  // null
ResourceState.Loaded("value").activeValue()  // "value"
ResourceState.Saving(original = "old", updated = "new").activeValue()  // "old"
ResourceState.Saved(original = "old", updated = "new").activeValue()  // "new"
ResourceState.SaveFailure(original = "old", updated = "new", exception = RuntimeException()).activeValue()  // "old"
```

### attemptedValue()

Returns what was or is being changed to. Returns `null` for states without data.

| State | Returns |
|:------|:--------|
| `Idle` | `null` |
| `Loading` | `null` |
| `Loaded` | `value` |
| `LoadFailure` | `null` |
| `Saving` | `updated` |
| `Saved` | `updated` |
| `SaveFailure` | `updated` |

```kotlin
ResourceState.Idle.attemptedValue()  // null
ResourceState.Loaded("value").attemptedValue()  // "value"
ResourceState.Saving(original = "old", updated = "new").attemptedValue()  // "new"
ResourceState.Saved(original = "old", updated = "new").attemptedValue()  // "new"
ResourceState.SaveFailure(original = "old", updated = "new", exception = RuntimeException()).attemptedValue()  // "new"
```

---

## Exception Access

### exceptionOrNull()

Returns the exception from any failure state (`LoadFailure` or `SaveFailure`), or `null` otherwise.

```kotlin
ResourceState.LoadFailure(RuntimeException()).exceptionOrNull()  // RuntimeException
ResourceState.SaveFailure(original = "old", updated = "new", exception = RuntimeException()).exceptionOrNull()  // RuntimeException
ResourceState.Loaded("value").exceptionOrNull()  // null
```

---

## Transformation

### fold

Folds the state into a single value by providing handlers for each state.

```kotlin
val state: ResourceState<String> = ResourceState.Loaded("value")
val result = state.fold(
    onIdle = { "Idle" },
    onLoading = { "Loading..." },
    onLoaded = { value -> "Loaded: $value" },
    onLoadFailure = { exception -> "Load failed: ${exception.message}" },
    onSaving = { original, updated -> "Saving: $original -> $updated" },
    onSaved = { original, updated -> "Saved: $original -> $updated" },
    onSaveFailure = { original, updated, exception -> "Save failed: ${exception.message}" }
)
// result = "Loaded: value"
```
