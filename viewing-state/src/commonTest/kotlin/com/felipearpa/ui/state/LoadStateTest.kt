package com.felipearpa.ui.state

import io.kotest.assertions.throwables.shouldThrowExactly
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlin.test.Test

class LoadStateTest {
    @Test
    fun `given an idle state when checked if idle then idle is confirmed`() {
        val state: LoadState<String> = LoadState.Idle
        val isIdle = state.isIdle()
        isIdle.shouldBeTrue()
    }

    @Test
    fun `given a not idle state when checked if idle then idle is not confirmed`() {
        listOf(
            LoadState.Loading,
            LoadState.Failure(failureException),
            LoadState.Loaded(loadedValue),
        ).forEach { state ->
            val isIdle = state.isIdle()
            isIdle.shouldBeFalse()
        }
    }

    @Test
    fun `given a loading state when checked if loading then loading is confirmed`() {
        val state: LoadState<String> = LoadState.Loading
        val isLoading = state.isLoading()
        isLoading.shouldBeTrue()
    }

    @Test
    fun `given a not loading state when checked if loading then loading is not confirmed`() {
        listOf(
            LoadState.Idle,
            LoadState.Failure(failureException),
            LoadState.Loaded(loadedValue),
        ).forEach { state ->
            val isLoading = state.isLoading()
            isLoading.shouldBeFalse()
        }
    }

    @Test
    fun `given a failure state when checked if failure then failure is confirmed`() {
        val state: LoadState<String> = LoadState.Failure(failureException)
        val isFailure = state.isFailure()
        isFailure.shouldBeTrue()
    }

    @Test
    fun `given a not failure state when checked if failure then failure is not confirmed`() {
        listOf(
            LoadState.Idle,
            LoadState.Loading,
            LoadState.Loaded(loadedValue),
        ).forEach { state ->
            val isFailure = state.isFailure()
            isFailure.shouldBeFalse()
        }
    }

    @Test
    fun `given a loaded state when checked if loaded then loaded is confirmed`() {
        val state: LoadState<String> = LoadState.Loaded(loadedValue)
        val isLoaded = state.isLoaded()
        isLoaded.shouldBeTrue()
    }

    @Test
    fun `given a not loaded state when checked if loaded then loaded is not confirmed`() {
        listOf<LoadState<String>>(
            LoadState.Idle,
            LoadState.Loading,
            LoadState.Failure(failureException),
        ).forEach { state ->
            val isLoaded = state.isLoaded()
            isLoaded.shouldBeFalse()
        }
    }

    @Test
    fun `given an idle state when checked with isIdle then state is smart cast to Idle`() {
        val state: LoadState<String> = LoadState.Idle

        if (state.isIdle()) {
            val castedState: LoadState.Idle = state
            castedState.shouldBeInstanceOf<LoadState.Idle>()
        }
    }

    @Test
    fun `given a loading state when checked with isLoading then state is smart cast to Loading`() {
        val state: LoadState<String> = LoadState.Loading

        if (state.isLoading()) {
            val castedState: LoadState.Loading = state
            castedState.shouldBeInstanceOf<LoadState.Loading>()
        }
    }

    @Test
    fun `given a loaded state when checked with isLoaded then state is smart cast to Loaded`() {
        val state: LoadState<String> = LoadState.Loaded(loadedValue)

        if (state.isLoaded()) {
            val castedState: LoadState.Loaded<String> = state
            castedState.shouldBeInstanceOf<LoadState.Loaded<String>>()
        }
    }

    @Test
    fun `given a failure state when checked with isFailure then state is smart cast to Failure`() {
        val state: LoadState<String> = LoadState.Failure(failureException)

        if (state.isFailure()) {
            val castedState: LoadState.Failure = state
            castedState.shouldBeInstanceOf<LoadState.Failure>()
        }
    }

    @Test
    fun `given a failure when checked for exception then the exception is found`() {
        val state: LoadState<String> = LoadState.Failure(failureException)
        val exception = state.exceptionOrNull()
        exception.shouldBeInstanceOf<RuntimeException>()
    }

    @Test
    fun `given a no failure when checked for exception then the exception is not found`() {
        listOf(
            LoadState.Idle,
            LoadState.Loading,
            LoadState.Loaded(loadedValue),
        ).forEach { state ->
            val exception = state.exceptionOrNull()
            exception.shouldBeNull()
        }
    }

    @Test
    fun `given a failure when checked for exception then the exception is not thrown`() {
        val state: LoadState<String> = LoadState.Failure(failureException)
        val exception = state.exceptionOrThrow()
        exception.shouldBeInstanceOf<RuntimeException>()
        exception shouldBe failureException
    }

    @Test
    fun `given a no failure when checked for exception then an exception is thrown`() {
        listOf(
            LoadState.Idle,
            LoadState.Loading,
            LoadState.Loaded(loadedValue),
        ).forEach { state ->
            shouldThrowExactly<IllegalStateException> {
                state.exceptionOrThrow()
            }
        }
    }

    @Test
    fun `given a loaded state when checked for value then the value is found`() {
        val state: LoadState<String> = LoadState.Loaded(loadedValue)
        val value = state.valueOrNull()
        value shouldBe loadedValue
    }

    @Test
    fun `given a not loaded state when checked for value then the value is not found`() {
        listOf<LoadState<String>>(
            LoadState.Idle,
            LoadState.Loading,
            LoadState.Failure(failureException),
        ).forEach { state ->
            val value = state.valueOrNull()
            value.shouldBeNull()
        }
    }

    @Test
    fun `given a loaded state when checked for value then the value is not thrown`() {
        val state: LoadState<String> = LoadState.Loaded(loadedValue)
        val value = state.valueOrThrow()
        value shouldBe loadedValue
    }

    @Test
    fun `given a not loaded state when checked for value then an exception is thrown`() {
        listOf<LoadState<String>>(
            LoadState.Idle,
            LoadState.Loading,
            LoadState.Failure(failureException),
        ).forEach { state ->
            shouldThrowExactly<IllegalStateException> {
                state.valueOrThrow()
            }
        }
    }

    @Test
    fun `given an idle state when reacting to it then the expected action runs`() {
        var called = false
        val state: LoadState<String> = LoadState.Idle
        state.onIdle { called = true }
        called.shouldBeTrue()
    }

    @Test
    fun `given a not idle state when reaction to idle then the action does not run`() {
        listOf(
            LoadState.Loading,
            LoadState.Failure(failureException),
            LoadState.Loaded(loadedValue),
        ).forEach { state ->
            var called = false
            state.onIdle { called = true }
            called.shouldBeFalse()
        }
    }

    @Test
    fun `given a loading state when reacting to it then the expected action runs`() {
        var called = false
        val state: LoadState<String> = LoadState.Loading
        state.onLoading { called = true }
        called.shouldBeTrue()
    }

    @Test
    fun `given a not loading state when reaction to loading then the action does not run`() {
        listOf(
            LoadState.Idle,
            LoadState.Failure(failureException),
            LoadState.Loaded(loadedValue),
        ).forEach { state ->
            var called = false
            state.onLoading { called = true }
            called.shouldBeFalse()
        }
    }

    @Test
    fun `given a loaded state when reacting to it then the expected action runs`() {
        var receivedValue: String? = null
        val state: LoadState<String> = LoadState.Loaded(loadedValue)
        state.onLoaded { receivedValue = it }
        receivedValue shouldBe loadedValue
    }

    @Test
    fun `given a not loaded state when reaction to loaded then the action does not run`() {
        listOf<LoadState<String>>(
            LoadState.Idle,
            LoadState.Loading,
            LoadState.Failure(failureException),
        ).forEach { state ->
            var called = false
            state.onLoaded { called = true }
            called.shouldBeFalse()
        }
    }

    @Test
    fun `given a failure state when reacting to it then the expected action runs`() {
        var receivedException: Throwable? = null
        val state: LoadState<String> = LoadState.Failure(failureException)
        state.onFailure { receivedException = it }
        receivedException shouldBe failureException
    }

    @Test
    fun `given a not failure state when reaction to failure then the action does not run`() {
        listOf(
            LoadState.Idle,
            LoadState.Loading,
            LoadState.Loaded(loadedValue),
        ).forEach { state ->
            var called = false
            state.onFailure { called = true }
            called.shouldBeFalse()
        }
    }

    @Test
    fun `given a loaded state when mapping then the state is transformed`() {
        val state: LoadState<String> = LoadState.Loaded(loadedValue)
        val newState = state.map { it.uppercase() }
        newState.shouldBeInstanceOf<LoadState.Loaded<String>>()
        newState.value shouldBe loadedValue.uppercase()
    }

    @Test
    fun `given a not loaded state when mapping then the state is not transformed`() {
        listOf<LoadState<String>>(
            LoadState.Idle,
            LoadState.Loading,
            LoadState.Failure(failureException),
        ).forEach { state ->
            var called = false
            state.map {
                called = true
                it.uppercase()
            }
            called.shouldBeFalse()
        }
    }

    @Test
    fun `given an idle state when folding then the expected value is returned`() {
        val state: LoadState<String> = LoadState.Idle
        val value = state.fold(
            onIdle = { transformedIdleValue },
            onLoading = { transformedLoadingValue },
            onLoaded = { _ -> transformedLoadedValue },
            onFailure = { transformedFailureValue },
        )
        value shouldBe transformedIdleValue
    }

    @Test
    fun `given a loading state when folding then the expected value is returned`() {
        val state: LoadState<String> = LoadState.Loading
        val value = state.fold(
            onIdle = { transformedIdleValue },
            onLoading = { transformedLoadingValue },
            onLoaded = { _ -> transformedLoadedValue },
            onFailure = { transformedFailureValue },
        )
        value shouldBe transformedLoadingValue
    }

    @Test
    fun `given a loaded state when folding then the expected value is returned`() {
        val state: LoadState<String> = LoadState.Loaded(loadedValue)
        val value = state.fold(
            onIdle = { transformedIdleValue },
            onLoading = { transformedLoadingValue },
            onLoaded = { _ -> transformedLoadedValue },
            onFailure = { transformedFailureValue },
        )
        value shouldBe transformedLoadedValue
    }

    @Test
    fun `given a failure state when folding then the expected value is returned`() {
        val state: LoadState<String> = LoadState.Failure(failureException)
        val value = state.fold(
            onIdle = { transformedIdleValue },
            onLoading = { transformedLoadingValue },
            onLoaded = { _ -> transformedLoadedValue },
            onFailure = { transformedFailureValue },
        )
        value shouldBe transformedFailureValue
    }
}

private const val loadedValue = "loaded value"
private const val transformedIdleValue = "transformed idle value"
private const val transformedLoadingValue = "transformed loading value"
private const val transformedLoadedValue = "transformed loaded value"
private const val transformedFailureValue = "transformed failure value"
private val failureException = RuntimeException()
