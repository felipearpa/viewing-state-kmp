---
title: MutationState
layout: default
parent: API Reference
nav_order: 3
---

# MutationState&lt;Value&gt;
{: .no_toc }

Represents the different states involved in mutating data of type `Value`. Each state tracks both the original and updated values, providing granular control over the mutation lifecycle.
{: .fs-6 .fw-300 }

## Table of contents
{: .no_toc .text-delta }

1. TOC
{:toc}

---

## States

### Idle&lt;Value&gt;

Represents the idle state, before any mutation has been initiated.

```kotlin
val idleState = MutationState.Idle(UserProfile("Alice"))
```

### Mutating&lt;Value&gt;

Represents the mutating state, indicating that a mutation is in progress. Tracks both the original and updated values.

```kotlin
val mutatingState = MutationState.Mutating(
    original = UserProfile("Alice"),
    updated = UserProfile("Bob")
)

// Convenience constructor when original == updated
val mutatingState = MutationState.Mutating(UserProfile("Alice"))
```

### Mutated&lt;Value&gt;

Represents the mutated state, indicating the mutation completed successfully.

```kotlin
val mutatedState = MutationState.Mutated(
    original = UserProfile("Alice"),
    updated = UserProfile("Bob")
)

// Convenience constructor when original == updated
val mutatedState = MutationState.Mutated(UserProfile("Bob"))
```

### Failure&lt;Value&gt;

Represents the failure state, containing the original value, the attempted update, and the exception.

```kotlin
val failureState = MutationState.Failure(
    original = UserProfile("Alice"),
    updated = UserProfile("Bob"),
    exception = RuntimeException("Network error")
)

// Convenience constructor when original == updated
val failureState = MutationState.Failure(
    value = UserProfile("Alice"),
    exception = RuntimeException("Network error")
)
```

---

## State Checks

All state check functions use Kotlin contracts for smart casting.

### isIdle()

```kotlin
MutationState.Idle(Unit).isIdle() // true
```

### isMutating()

```kotlin
MutationState.Mutating(original = Unit, updated = Unit).isMutating() // true
```

### isMutated()

```kotlin
MutationState.Mutated(original = Unit, updated = Unit).isMutated() // true
```

### isFailure()

```kotlin
MutationState.Failure(original = Unit, updated = Unit, exception = RuntimeException()).isFailure() // true
```

---

## Reactive Callbacks

### onIdle

```kotlin
MutationState.Idle("value").onIdle { value ->
    println("Idle with: $value")
}
// Output: Idle with: value
```

### onMutating

```kotlin
MutationState.Mutating(original = "old", updated = "new").onMutating { original, updated ->
    println("Mutating from $original to $updated")
}
// Output: Mutating from old to new
```

### onMutated

```kotlin
MutationState.Mutated(original = "old", updated = "new").onMutated { original, updated ->
    println("Mutated from $original to $updated")
}
// Output: Mutated from old to new
```

### onFailure

```kotlin
MutationState.Failure(
    original = "old", updated = "new", exception = RuntimeException("error")
).onFailure { original, updated, exception ->
    println("Failed to mutate from $original to $updated: ${exception.message}")
}
// Output: Failed to mutate from old to new: error
```

---

## Value Access

### activeValue()

Returns the **current truth** based on the state:

| State | Returns |
|:------|:--------|
| `Idle` | `value` |
| `Mutating` | `original` (mutation not confirmed yet) |
| `Mutated` | `updated` (mutation succeeded) |
| `Failure` | `original` (mutation failed, reverted) |

```kotlin
MutationState.Idle("initial").activeValue()  // "initial"
MutationState.Mutating(original = "current", updated = "target").activeValue()  // "current"
MutationState.Mutated(original = "old", updated = "new").activeValue()  // "new"
MutationState.Failure(original = "current", updated = "failed", exception = RuntimeException()).activeValue()  // "current"
```

### attemptedValue()

Returns what was or is being changed to:

| State | Returns |
|:------|:--------|
| `Idle` | `value` |
| `Mutating` | `updated` |
| `Mutated` | `updated` |
| `Failure` | `updated` |

```kotlin
MutationState.Idle("initial").attemptedValue()  // "initial"
MutationState.Mutating(original = "current", updated = "target").attemptedValue()  // "target"
MutationState.Mutated(original = "old", updated = "new").attemptedValue()  // "new"
MutationState.Failure(original = "current", updated = "failed", exception = RuntimeException()).attemptedValue()  // "failed"
```

---

## Exception Access

### exceptionOrNull()

Returns the exception if `Failure`, or `null` otherwise.

```kotlin
MutationState.Failure(original = Unit, updated = Unit, exception = RuntimeException()).exceptionOrNull()  // RuntimeException
MutationState.Mutated(original = Unit, updated = Unit).exceptionOrNull()  // null
```
