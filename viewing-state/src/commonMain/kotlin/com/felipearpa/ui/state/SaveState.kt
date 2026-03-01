package com.felipearpa.ui.state

import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.contract

/**
 * Represents the different states of a view that saves data.
 *
 * @param Value The type of data that the view saves.
 */
sealed class SaveState<out Value : Any> {
    /**
     * Represents the idle state of the view, before any save operation has been initiated.
     */
    data object Idle : SaveState<Nothing>()

    /**
     * Represents the saving state of the view, indicating that data is currently being stored or processed.
     *
     * @param Value The type of data that is being saved.
     * @property value The data that is being saved.
     */
    data class Saving<Value : Any>(val value: Value) : SaveState<Value>() {
        operator fun invoke(): Value = value
    }

    /**
     * Represents the saved state of data.
     *
     * @param Value The type of data that is being saved.
     * @property value The data that was successfully saved.
     */
    data class Saved<Value : Any>(val value: Value) : SaveState<Value>() {
        operator fun invoke(): Value = value
    }

    /**
     * Represents the failure state of the view, containing an exception.
     *
     * @param Value The type of data that is being saved.
     * @property value The data that failed to save.
     * @property exception The throwable that caused the failure.
     */
    data class Failure<Value : Any>(val value: Value, val exception: Throwable) :
        SaveState<Value>()
}

/**
 * Checks if the current state is [SaveState.Idle].
 *
 * @param Value The type of data that the view saves.
 * @return `true` if the state is [SaveState.Idle], `false` otherwise.
 */
@OptIn(ExperimentalContracts::class)
fun <Value : Any> SaveState<Value>.isIdle(): Boolean {
    contract {
        returns(true) implies (this@isIdle is SaveState.Idle)
    }

    return this is SaveState.Idle
}

/**
 * Checks if the current state is [SaveState.Saving].
 *
 * @param Value The type of data that the view saves.
 * @return `true` if the state is [SaveState.Saving], `false` otherwise.
 */
@OptIn(ExperimentalContracts::class)
fun <Value : Any> SaveState<Value>.isSaving(): Boolean {
    contract {
        returns(true) implies (this@isSaving is SaveState.Saving)
    }

    return this is SaveState.Saving
}

/**
 * Checks if the current state is [SaveState.Saved].
 *
 * @param Value The type of data that the view saves.
 * @return `true` if the state is [SaveState.Saved], `false` otherwise.
 */
@OptIn(ExperimentalContracts::class)
fun <Value : Any> SaveState<Value>.isSaved(): Boolean {
    contract {
        returns(true) implies (this@isSaved is SaveState.Saved)
    }

    return this is SaveState.Saved
}

/**
 * Checks if the current state is [SaveState.Failure].
 *
 * @param Value The type of data that the view saves.
 * @return `true` if the state is [SaveState.Failure], `false` otherwise.
 */
@OptIn(ExperimentalContracts::class)
fun <Value : Any> SaveState<Value>.isFailure(): Boolean {
    contract {
        returns(true) implies (this@isFailure is SaveState.Failure)
    }

    return this is SaveState.Failure
}

/**
 * Executes the given [block] if the current state is [SaveState.Idle].
 *
 * @param Value The type of data that the view saves.
 * @param block The block of code to execute.
 * @return The original [SaveState] instance.
 */
inline fun <Value : Any> SaveState<Value>.onIdle(block: () -> Unit): SaveState<Value> {
    if (isIdle()) {
        block()
    }
    return this
}

/**
 * Executes the given [block] if the current state is [SaveState.Saving].
 *
 * @param Value The type of data that the view saves.
 * @param block The block of code to execute.
 * @return The original [SaveState] instance.
 */
inline fun <Value : Any> SaveState<Value>.onSaving(block: (Value) -> Unit): SaveState<Value> {
    if (isSaving()) {
        block(this())
    }
    return this
}

/**
 * Executes the given [block] if the current state is [SaveState.Saved].
 *
 * @param Value The type of data that the view saves.
 * @param block The block of code to execute.
 * @return The original [SaveState] instance.
 */
inline fun <Value : Any> SaveState<Value>.onSaved(block: (Value) -> Unit): SaveState<Value> {
    if (isSaved()) {
        block(this())
    }
    return this
}

/**
 * Executes the given [block] if the current state is [SaveState.Failure].
 *
 * @param Value The type of data that the view saves.
 * @param block The block of code to execute.
 * @return The original [SaveState] instance.
 */
inline fun <Value : Any> SaveState<Value>.onFailure(block: (Value, Throwable) -> Unit): SaveState<Value> {
    if (isFailure()) {
        block(value, exception)
    }
    return this
}

/**
 * Returns the exception if the current state is [SaveState.Failure], or `null` otherwise.
 *
 * @param Value The type of data that the view saves.
 * @return The exception if the state is [SaveState.Failure], `null` otherwise.
 */
fun <Value : Any> SaveState<Value>.exceptionOrNull(): Throwable? {
    if (isFailure())
        return exception
    return null
}

/**
 * Returns the exception if the current state is [SaveState.Failure], or throws an [IllegalStateException] otherwise.
 *
 * @param Value The type of data that the view saves.
 * @return The exception if the state is [SaveState.Failure], or throws an [IllegalStateException] otherwise.
 */
fun <Value : Any> SaveState<Value>.exceptionOrThrow(): Throwable {
    if (isFailure())
        return exception
    throw IllegalStateException("Expected exception in Failure state but not found")
}

/**
 * Maps the value of the [SaveState] to a new value of type [NewValue].
 *
 * @param Value The type of data that the view saves.
 * @param NewValue The new type of data.
 * @param block The function to apply to the value.
 * @return A new [SaveState] with the mapped value.
 */
inline fun <Value : Any, NewValue : Any> SaveState<Value>.map(block: (value: Value) -> NewValue): SaveState<NewValue> {
    return when (this) {
        SaveState.Idle -> SaveState.Idle
        is SaveState.Saving -> SaveState.Saving(block(value))
        is SaveState.Saved -> SaveState.Saved(block(value))
        is SaveState.Failure -> SaveState.Failure(block(value), exception)
    }
}

/**
 * Folds the [SaveState] into a new value of type [NewValue].
 *
 * @param Value The type of data that the view saves.
 * @param NewValue The new type of data.
 * @param onIdle The function to apply to the idle state.
 * @param onSaving The function to apply to the saving state.
 * @param onSaved The function to apply to the success state.
 * @param onFailure The function to apply to the failure state.
 * @return A new value of type [NewValue].
 */
inline fun <Value : Any, NewValue> SaveState<Value>.fold(
    onIdle: () -> NewValue,
    onSaving: (Value) -> NewValue,
    onSaved: (Value) -> NewValue,
    onFailure: (Value, Throwable) -> NewValue,
): NewValue {
    return when (this) {
        SaveState.Idle -> onIdle()
        is SaveState.Saving -> onSaving(value)
        is SaveState.Saved -> onSaved(value)
        is SaveState.Failure -> onFailure(value, exception)
    }
}
