package com.felipearpa.ui.state

import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.contract

/**
 * Represents the different states of a remote resource that can be loaded and mutated.
 *
 * @param Value The type of data that the resource holds.
 */
sealed class ResourceState<out Value : Any> {
    /**
     * Represents the idle state, before any operation has been initiated.
     */
    data object Idle : ResourceState<Nothing>()

    /**
     * Represents the loading state, indicating that data is currently being fetched.
     */
    data object Loading : ResourceState<Nothing>()

    /**
     * Represents the successful state of loading data.
     *
     * @param Value The type of data that was successfully loaded.
     * @property value The successfully loaded data.
     */
    data class Loaded<Value : Any>(val value: Value) : ResourceState<Value>()

    /**
     * Represents the failure state of loading data.
     *
     * @property exception The throwable that caused the load failure.
     */
    data class LoadFailure(val exception: Throwable) : ResourceState<Nothing>()

    /**
     * Represents the saving state, indicating that a mutation is currently being persisted.
     *
     * @param Value The type of data being saved.
     * @property original The original data value before mutation.
     * @property updated The updated data value being saved.
     */
    data class Saving<out Value : Any>(val original: Value, val updated: Value) :
        ResourceState<Value>() {

        constructor(value: Value) : this(value, value)
    }

    /**
     * Represents the successful state of saving data.
     *
     * @param Value The type of data that was successfully saved.
     * @property original The original data value before mutation.
     * @property updated The updated data value that was successfully saved.
     */
    data class Saved<out Value : Any>(val original: Value, val updated: Value) :
        ResourceState<Value>() {

        constructor(value: Value) : this(value, value)
    }

    /**
     * Represents the failure state of saving data.
     *
     * @param Value The type of data that failed to save.
     * @property original The original data value before mutation.
     * @property updated The updated data value that failed to save.
     * @property exception The throwable that caused the save failure.
     */
    data class SaveFailure<out Value : Any>(
        val original: Value,
        val updated: Value,
        val exception: Throwable,
    ) : ResourceState<Value>() {
        constructor(value: Value, exception: Throwable) : this(value, value, exception)
    }
}

/**
 * Checks if the current state is [ResourceState.Idle].
 *
 * @param Value The type of data that the resource holds.
 * @return `true` if the state is [ResourceState.Idle], `false` otherwise.
 */
@OptIn(ExperimentalContracts::class)
fun <Value : Any> ResourceState<Value>.isIdle(): Boolean {
    contract {
        returns(true) implies (this@isIdle is ResourceState.Idle)
    }

    return this is ResourceState.Idle
}

/**
 * Checks if the current state is [ResourceState.Loading].
 *
 * @param Value The type of data that the resource holds.
 * @return `true` if the state is [ResourceState.Loading], `false` otherwise.
 */
@OptIn(ExperimentalContracts::class)
fun <Value : Any> ResourceState<Value>.isLoading(): Boolean {
    contract {
        returns(true) implies (this@isLoading is ResourceState.Loading)
    }

    return this is ResourceState.Loading
}

/**
 * Checks if the current state is [ResourceState.Loaded].
 *
 * @param Value The type of data that the resource holds.
 * @return `true` if the state is [ResourceState.Loaded], `false` otherwise.
 */
@OptIn(ExperimentalContracts::class)
fun <Value : Any> ResourceState<Value>.isLoaded(): Boolean {
    contract {
        returns(true) implies (this@isLoaded is ResourceState.Loaded)
    }

    return this is ResourceState.Loaded
}

/**
 * Checks if the current state is [ResourceState.LoadFailure].
 *
 * @param Value The type of data that the resource holds.
 * @return `true` if the state is [ResourceState.LoadFailure], `false` otherwise.
 */
@OptIn(ExperimentalContracts::class)
fun <Value : Any> ResourceState<Value>.isLoadFailure(): Boolean {
    contract {
        returns(true) implies (this@isLoadFailure is ResourceState.LoadFailure)
    }

    return this is ResourceState.LoadFailure
}

/**
 * Checks if the current state is [ResourceState.Saving].
 *
 * @param Value The type of data that the resource holds.
 * @return `true` if the state is [ResourceState.Saving], `false` otherwise.
 */
@OptIn(ExperimentalContracts::class)
fun <Value : Any> ResourceState<Value>.isSaving(): Boolean {
    contract {
        returns(true) implies (this@isSaving is ResourceState.Saving)
    }

    return this is ResourceState.Saving
}

/**
 * Checks if the current state is [ResourceState.Saved].
 *
 * @param Value The type of data that the resource holds.
 * @return `true` if the state is [ResourceState.Saved], `false` otherwise.
 */
@OptIn(ExperimentalContracts::class)
fun <Value : Any> ResourceState<Value>.isSaved(): Boolean {
    contract {
        returns(true) implies (this@isSaved is ResourceState.Saved)
    }

    return this is ResourceState.Saved
}

/**
 * Checks if the current state is [ResourceState.SaveFailure].
 *
 * @param Value The type of data that the resource holds.
 * @return `true` if the state is [ResourceState.SaveFailure], `false` otherwise.
 */
@OptIn(ExperimentalContracts::class)
fun <Value : Any> ResourceState<Value>.isSaveFailure(): Boolean {
    contract {
        returns(true) implies (this@isSaveFailure is ResourceState.SaveFailure)
    }

    return this is ResourceState.SaveFailure
}

/**
 * Executes the given [block] if the current state is [ResourceState.Idle].
 *
 * @param Value The type of data that the resource holds.
 * @param block The block of code to execute.
 * @return The original [ResourceState] instance.
 */
inline fun <Value : Any> ResourceState<Value>.onIdle(block: () -> Unit): ResourceState<Value> {
    if (isIdle()) {
        block()
    }
    return this
}

/**
 * Executes the given [block] if the current state is [ResourceState.Loading].
 *
 * @param Value The type of data that the resource holds.
 * @param block The block of code to execute.
 * @return The original [ResourceState] instance.
 */
inline fun <Value : Any> ResourceState<Value>.onLoading(block: () -> Unit): ResourceState<Value> {
    if (isLoading()) {
        block()
    }
    return this
}

/**
 * Executes the given [block] if the current state is [ResourceState.Loaded].
 *
 * @param Value The type of data that the resource holds.
 * @param block The block of code to execute.
 * @return The original [ResourceState] instance.
 */
inline fun <Value : Any> ResourceState<Value>.onLoaded(block: (value: Value) -> Unit): ResourceState<Value> {
    if (isLoaded()) {
        block(this.value)
    }
    return this
}

/**
 * Executes the given [block] if the current state is [ResourceState.LoadFailure].
 *
 * @param Value The type of data that the resource holds.
 * @param block The block of code to execute.
 * @return The original [ResourceState] instance.
 */
inline fun <Value : Any> ResourceState<Value>.onLoadFailure(block: (exception: Throwable) -> Unit): ResourceState<Value> {
    if (isLoadFailure()) {
        block(this.exception)
    }
    return this
}

/**
 * Executes the given [block] if the current state is [ResourceState.Saving].
 *
 * @param Value The type of data that the resource holds.
 * @param block The block of code to execute.
 * @return The original [ResourceState] instance.
 */
inline fun <Value : Any> ResourceState<Value>.onSaving(block: (original: Value, updated: Value) -> Unit): ResourceState<Value> {
    if (isSaving()) {
        block(this.original, this.updated)
    }
    return this
}

/**
 * Executes the given [block] if the current state is [ResourceState.Saved].
 *
 * @param Value The type of data that the resource holds.
 * @param block The block of code to execute.
 * @return The original [ResourceState] instance.
 */
inline fun <Value : Any> ResourceState<Value>.onSaved(block: (original: Value, updated: Value) -> Unit): ResourceState<Value> {
    if (isSaved()) {
        block(this.original, this.updated)
    }
    return this
}

/**
 * Executes the given [block] if the current state is [ResourceState.SaveFailure].
 *
 * @param Value The type of data that the resource holds.
 * @param block The block of code to execute.
 * @return The original [ResourceState] instance.
 */
inline fun <Value : Any> ResourceState<Value>.onSaveFailure(block: (original: Value, updated: Value, exception: Throwable) -> Unit): ResourceState<Value> {
    if (isSaveFailure()) {
        block(this.original, this.updated, this.exception)
    }
    return this
}

/**
 * Returns the active value based on the current state.
 *
 * The active value represents the "current truth":
 * - [ResourceState.Idle]: `null` (no data yet)
 * - [ResourceState.Loading]: `null` (no data yet)
 * - [ResourceState.Loaded]: the loaded value
 * - [ResourceState.LoadFailure]: `null` (load failed)
 * - [ResourceState.Saving]: the original value (mutation not yet confirmed)
 * - [ResourceState.Saved]: the updated value (mutation confirmed)
 * - [ResourceState.SaveFailure]: the original value (mutation rejected)
 */
fun <Value : Any> ResourceState<Value>.activeValue(): Value? =
    when (this) {
        is ResourceState.Idle -> null
        is ResourceState.Loading -> null
        is ResourceState.Loaded -> this.value
        is ResourceState.LoadFailure -> null
        is ResourceState.Saving -> this.original
        is ResourceState.Saved -> this.updated
        is ResourceState.SaveFailure -> this.original
    }

/**
 * Returns the attempted value based on the current state.
 *
 * The attempted value represents what was or is being changed to:
 * - [ResourceState.Idle]: `null` (no data yet)
 * - [ResourceState.Loading]: `null` (no data yet)
 * - [ResourceState.Loaded]: the loaded value
 * - [ResourceState.LoadFailure]: `null` (load failed)
 * - [ResourceState.Saving]: the updated value being saved
 * - [ResourceState.Saved]: the updated value that succeeded
 * - [ResourceState.SaveFailure]: the updated value that failed
 */
fun <Value : Any> ResourceState<Value>.attemptedValue(): Value? =
    when (this) {
        is ResourceState.Idle -> null
        is ResourceState.Loading -> null
        is ResourceState.Loaded -> this.value
        is ResourceState.LoadFailure -> null
        is ResourceState.Saving -> this.updated
        is ResourceState.Saved -> this.updated
        is ResourceState.SaveFailure -> this.updated
    }

/**
 * Returns the exception from any failure state, or `null` otherwise.
 *
 * @param Value The type of data that the resource holds.
 * @return The exception if the state is [ResourceState.LoadFailure] or [ResourceState.SaveFailure], `null` otherwise.
 */
fun <Value : Any> ResourceState<Value>.exceptionOrNull(): Throwable? =
    when (this) {
        is ResourceState.LoadFailure -> this.exception
        is ResourceState.SaveFailure -> this.exception
        else -> null
    }

/**
 * Folds the [ResourceState] into a new value of type [NewValue].
 *
 * @param Value The type of data that the resource holds.
 * @param NewValue The new type of data.
 * @param onIdle The function to apply to the idle state.
 * @param onLoading The function to apply to the loading state.
 * @param onLoaded The function to apply to the loaded state.
 * @param onLoadFailure The function to apply to the load failure state.
 * @param onSaving The function to apply to the saving state.
 * @param onSaved The function to apply to the saved state.
 * @param onSaveFailure The function to apply to the save failure state.
 * @return A new value of type [NewValue].
 */
inline fun <Value : Any, NewValue> ResourceState<Value>.fold(
    onIdle: () -> NewValue,
    onLoading: () -> NewValue,
    onLoaded: (value: Value) -> NewValue,
    onLoadFailure: (exception: Throwable) -> NewValue,
    onSaving: (original: Value, updated: Value) -> NewValue,
    onSaved: (original: Value, updated: Value) -> NewValue,
    onSaveFailure: (original: Value, updated: Value, exception: Throwable) -> NewValue,
): NewValue {
    return when (this) {
        ResourceState.Idle -> onIdle()
        ResourceState.Loading -> onLoading()
        is ResourceState.Loaded -> onLoaded(value)
        is ResourceState.LoadFailure -> onLoadFailure(exception)
        is ResourceState.Saving -> onSaving(original, updated)
        is ResourceState.Saved -> onSaved(original, updated)
        is ResourceState.SaveFailure -> onSaveFailure(original, updated, exception)
    }
}
