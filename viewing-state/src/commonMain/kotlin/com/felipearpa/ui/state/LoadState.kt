package com.felipearpa.ui.state

import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.contract

/**
 * Represents the different states of a view that loads data.
 *
 * @param Value The type of data that the view loads.
 */
sealed class LoadState<out Value : Any> {
    /**
     * Represents the idle state of the view, before any data has been loaded.
     */
    data object Idle : LoadState<Nothing>()

    /**
     * Represents the loading state of the view, indicating that data is currently being fetched or processed.
     */
    data object Loading : LoadState<Nothing>()

    /**
     * Represents the loaded state of data.
     *
     * @param Value The type of data that was successfully loaded.
     * @property value The successfully loaded data.
     */
    data class Loaded<Value : Any>(val value: Value) : LoadState<Value>() {
        operator fun invoke(): Value = value
    }

    /**
     * Represents the failure state of the view, containing an exception.
     *
     * @property exception The throwable that caused the failure.
     */
    data class Failure(val exception: Throwable) : LoadState<Nothing>() {
        operator fun invoke(): Throwable = exception
    }
}

/**
 * Checks if the current state is [LoadState.Idle].
 *
 * @param Value The type of data that the view loads.
 * @return `true` if the state is [LoadState.Idle], `false` otherwise.
 */
@OptIn(ExperimentalContracts::class)
fun <Value : Any> LoadState<Value>.isIdle(): Boolean {
    contract {
        returns(true) implies (this@isIdle is LoadState.Idle)
    }

    return this is LoadState.Idle
}

/**
 * Checks if the current state is [LoadState.Loading].
 *
 * @param Value The type of data that the view loads.
 * @return `true` if the state is [LoadState.Loading], `false` otherwise.
 */
@OptIn(ExperimentalContracts::class)
fun <Value : Any> LoadState<Value>.isLoading(): Boolean {
    contract {
        returns(true) implies (this@isLoading is LoadState.Loading)
    }

    return this is LoadState.Loading
}

/**
 * Checks if the current state is [LoadState.Loaded].
 *
 * @param Value The type of data that the view loads.
 * @return `true` if the state is [LoadState.Loaded], `false` otherwise.
 */
@OptIn(ExperimentalContracts::class)
fun <Value : Any> LoadState<Value>.isLoaded(): Boolean {
    contract {
        returns(true) implies (this@isLoaded is LoadState.Loaded)
    }

    return this is LoadState.Loaded
}

/**
 * Checks if the current state is [LoadState.Failure].
 *
 * @param Value The type of data that the view loads.
 * @return `true` if the state is [LoadState.Failure], `false` otherwise.
 */
@OptIn(ExperimentalContracts::class)
fun <Value : Any> LoadState<Value>.isFailure(): Boolean {
    contract {
        returns(true) implies (this@isFailure is LoadState.Failure)
    }

    return this is LoadState.Failure
}

/**
 * Executes the given [block] if the current state is [LoadState.Idle].
 *
 * @param Value The type of data that the view loads.
 * @param block The block of code to execute.
 * @return The original [LoadState] instance.
 */
inline fun <Value : Any> LoadState<Value>.onIdle(block: () -> Unit): LoadState<Value> {
    if (isIdle()) {
        block()
    }
    return this
}

/**
 * Executes the given [block] if the current state is [LoadState.Loading].
 *
 * @param Value The type of data that the view loads.
 * @param block The block of code to execute.
 * @return The original [LoadState] instance.
 */
inline fun <Value : Any> LoadState<Value>.onLoading(block: () -> Unit): LoadState<Value> {
    if (isLoading()) {
        block()
    }
    return this
}

/**
 * Executes the given [block] if the current state is [LoadState.Loaded].
 *
 * @param Value The type of data that the view loads.
 * @param block The block of code to execute.
 * @return The original [LoadState] instance.
 */
inline fun <Value : Any> LoadState<Value>.onLoaded(block: (value: Value) -> Unit): LoadState<Value> {
    if (isLoaded()) {
        block(this.invoke())
    }
    return this
}

/**
 * Executes the given [block] if the current state is [LoadState.Failure].
 *
 * @param Value The type of data that the view loads.
 * @param block The block of code to execute.
 * @return The original [LoadState] instance.
 */
inline fun <Value : Any> LoadState<Value>.onFailure(block: (throwable: Throwable) -> Unit): LoadState<Value> {
    if (isFailure()) {
        block(this.invoke())
    }
    return this
}

/**
 * Returns the value if the current state is [LoadState.Loaded], or `null` otherwise.
 *
 * @param Value The type of data that the view loads.
 * @return The value if the state is [LoadState.Loaded], `null` otherwise.
 */
fun <Value : Any> LoadState<Value>.valueOrNull(): Value? {
    if (isLoaded())
        return this.invoke()
    return null
}

/**
 * Returns the value if the current state is [LoadState.Loaded], or throws an [IllegalStateException] otherwise.
 *
 * @param Value The type of data that the view loads.
 * @return The value if the state is [LoadState.Loaded], or throws an [IllegalStateException] otherwise.
 */
fun <Value : Any> LoadState<Value>.valueOrThrow(): Value {
    if (isLoaded())
        return this.invoke()
    throw IllegalStateException("Expected value in Loaded state but not found")
}

/**
 * Returns the exception if the current state is [LoadState.Failure], or `null` otherwise.
 *
 * @param Value The type of data that the view loads.
 * @return The exception if the state is [LoadState.Failure], `null` otherwise.
 */
fun <Value : Any> LoadState<Value>.exceptionOrNull(): Throwable? {
    if (isFailure())
        return this.invoke()
    return null
}

/**
 * Returns the exception if the current state is [LoadState.Failure], or throws an [IllegalStateException] otherwise.
 *
 * @param Value The type of data that the view loads.
 * @return The exception if the state is [LoadState.Failure], or throws an [IllegalStateException] otherwise.
 */
fun <Value : Any> LoadState<Value>.exceptionOrThrow(): Throwable {
    if (isFailure())
        return this.invoke()
    throw IllegalStateException("Expected exception in Failure state but not found")
}

/**
 * Maps the value of the [LoadState] to a new value of type [NewValue].
 *
 * @param Value The type of data that the view loads.
 * @param NewValue The new type of data.
 * @param block The function to apply to the value.
 * @return A new [LoadState] with the mapped value.
 */
inline fun <Value : Any, NewValue : Any> LoadState<Value>.map(block: (value: Value) -> NewValue): LoadState<NewValue> {
    return when (this) {
        LoadState.Idle -> LoadState.Idle
        LoadState.Loading -> LoadState.Loading
        is LoadState.Loaded -> LoadState.Loaded(block(value))
        is LoadState.Failure -> LoadState.Failure(exception)
    }
}

/**
 * Folds the [LoadState] into a new value of type [NewValue].
 *
 * @param Value The type of data that the view loads.
 * @param NewValue The new type of data.
 * @param onIdle The function to apply to the idle state.
 * @param onLoading The function to apply to the loading state.
 * @param onLoaded The function to apply to the success state.
 * @param onFailure The function to apply to the failure state.
 * @return A new value of type [NewValue].
 */
inline fun <Value : Any, NewValue> LoadState<Value>.fold(
    onIdle: () -> NewValue,
    onLoading: () -> NewValue,
    onLoaded: (value: Value) -> NewValue,
    onFailure: (throwable: Throwable) -> NewValue,
): NewValue {
    return when (this) {
        LoadState.Idle -> onIdle()
        LoadState.Loading -> onLoading()
        is LoadState.Loaded -> onLoaded(value)
        is LoadState.Failure -> onFailure(exception)
    }
}
