package com.felipearpa.ui.state

import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.contract

/**
 * Represents the different states of a view that mutates data.
 *
 * @param Value The type of data that the view mutates.
 */
sealed class MutationState<out Value : Any> {
    /**
     * Represents the idle state of the view, before any data has been mutated.
     *
     * @param Value The type of data that the view mutates.
     * @property value The initial data value.
     */
    data class Idle<Value : Any>(val value: Value) : MutationState<Value>()

    /**
     * Represents the mutating state of the view, indicating that a mutation is currently in progress.
     *
     * @param Value The type of data that the view mutates.
     * @property original The original data value before mutation.
     * @property updated The updated data value being applied.
     */
    data class Mutating<Value : Any>(val original: Value, val updated: Value) :
        MutationState<Value>() {

        constructor(value: Value) : this(value, value)
    }

    /**
     * Represents the mutated state of data, indicating the mutation completed successfully.
     *
     * @param Value The type of data that the view mutates.
     * @property original The original data value before mutation.
     * @property updated The updated data value that was successfully applied.
     */
    data class Mutated<Value : Any>(val original: Value, val updated: Value) :
        MutationState<Value>() {

        constructor(value: Value) : this(value, value)
    }

    /**
     * Represents the failure state of the view, containing an exception.
     *
     * @param Value The type of data that the view mutates.
     * @property original The original data value before mutation.
     * @property updated The updated data value that failed to apply.
     * @property exception The throwable that caused the failure.
     */
    data class Failure<Value : Any>(
        val original: Value,
        val updated: Value,
        val exception: Throwable,
    ) : MutationState<Value>() {

        constructor(value: Value, exception: Throwable) : this(value, value, exception)
    }
}

/**
 * Checks if the current state is [MutationState.Idle].
 *
 * @param Value The type of data that the view mutates.
 * @return `true` if the state is [MutationState.Idle], `false` otherwise.
 */
@OptIn(ExperimentalContracts::class)
fun <Value : Any> MutationState<Value>.isIdle(): Boolean {
    contract {
        returns(true) implies (this@isIdle is MutationState.Idle)
    }

    return this is MutationState.Idle
}

/**
 * Checks if the current state is [MutationState.Mutating].
 *
 * @param Value The type of data that the view mutates.
 * @return `true` if the state is [MutationState.Mutating], `false` otherwise.
 */
@OptIn(ExperimentalContracts::class)
fun <Value : Any> MutationState<Value>.isMutating(): Boolean {
    contract {
        returns(true) implies (this@isMutating is MutationState.Mutating)
    }

    return this is MutationState.Mutating
}

/**
 * Checks if the current state is [MutationState.Mutated].
 *
 * @param Value The type of data that the view mutates.
 * @return `true` if the state is [MutationState.Mutated], `false` otherwise.
 */
@OptIn(ExperimentalContracts::class)
fun <Value : Any> MutationState<Value>.isMutated(): Boolean {
    contract {
        returns(true) implies (this@isMutated is MutationState.Mutated)
    }

    return this is MutationState.Mutated
}

/**
 * Checks if the current state is [MutationState.Failure].
 *
 * @param Value The type of data that the view mutates.
 * @return `true` if the state is [MutationState.Failure], `false` otherwise.
 */
@OptIn(ExperimentalContracts::class)
fun <Value : Any> MutationState<Value>.isFailure(): Boolean {
    contract {
        returns(true) implies (this@isFailure is MutationState.Failure)
    }

    return this is MutationState.Failure
}

/**
 * Executes the given [block] if the current state is [MutationState.Idle].
 *
 * @param Value The type of data that the view mutates.
 * @param block The block of code to execute.
 * @return The original [MutationState] instance.
 */
fun <Value : Any> MutationState<Value>.onIdle(block: (value: Value) -> Unit): MutationState<Value> {
    if (this.isIdle()) {
        block(this.value)
    }
    return this
}

/**
 * Executes the given [block] if the current state is [MutationState.Mutating].
 *
 * @param Value The type of data that the view mutates.
 * @param block The block of code to execute.
 * @return The original [MutationState] instance.
 */
fun <Value : Any> MutationState<Value>.onMutating(block: (original: Value, updated: Value) -> Unit): MutationState<Value> {
    if (this.isMutating()) {
        block(this.original, this.updated)
    }
    return this
}

/**
 * Executes the given [block] if the current state is [MutationState.Mutated].
 *
 * @param Value The type of data that the view mutates.
 * @param block The block of code to execute.
 * @return The original [MutationState] instance.
 */
fun <Value : Any> MutationState<Value>.onMutated(block: (original: Value, updated: Value) -> Unit): MutationState<Value> {
    if (this.isMutated()) {
        block(this.original, this.updated)
    }
    return this
}

/**
 * Executes the given [block] if the current state is [MutationState.Failure].
 *
 * @param Value The type of data that the view mutates.
 * @param block The block of code to execute.
 * @return The original [MutationState] instance.
 */
fun <Value : Any> MutationState<Value>.onFailure(block: (original: Value, updated: Value, exception: Throwable) -> Unit): MutationState<Value> {
    if (this.isFailure()) {
        block(this.original, this.updated, this.exception)
    }
    return this
}

/**
 * Returns the exception if the current state is [MutationState.Failure], or `null` otherwise.
 *
 * @param Value The type of data that the view mutates.
 * @return The exception if the state is [MutationState.Failure], `null` otherwise.
 */
fun <Value : Any> MutationState<Value>.exceptionOrNull(): Throwable? {
    return when (this) {
        is MutationState.Failure -> this.exception
        else -> null
    }
}

/**
 * Returns the active value based on the current state.
 *
 * The active value represents the "current truth":
 * - [MutationState.Idle]: the initial value
 * - [MutationState.Mutating]: the original value (mutation not yet confirmed)
 * - [MutationState.Mutated]: the updated value (mutation confirmed)
 * - [MutationState.Failure]: the original value (mutation rejected)
 */
fun <Value : Any> MutationState<Value>.activeValue() =
    when (this) {
        is MutationState.Idle -> this.value
        is MutationState.Mutating -> this.original
        is MutationState.Mutated -> this.updated
        is MutationState.Failure -> this.original
    }

/**
 * Returns the attempted value based on the current state.
 *
 * The attempted value represents what was or is being changed to:
 * - [MutationState.Idle]: the initial value
 * - [MutationState.Mutating]: the updated value being applied
 * - [MutationState.Mutated]: the updated value that succeeded
 * - [MutationState.Failure]: the updated value that failed
 */
fun <Value : Any> MutationState<Value>.attemptedValue() =
    when (this) {
        is MutationState.Idle -> this.value
        is MutationState.Mutating -> this.updated
        is MutationState.Mutated -> this.updated
        is MutationState.Failure -> this.updated
    }
