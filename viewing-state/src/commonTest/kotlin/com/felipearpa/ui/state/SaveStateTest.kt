package com.felipearpa.ui.state

import io.kotest.assertions.throwables.shouldThrowExactly
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlin.test.Test

class SaveStateTest {
    @Test
    fun `given an idle state when checked if idle then idle is confirmed`() {
        val state: SaveState<String> = SaveState.Idle
        val isIdle = state.isIdle()
        isIdle.shouldBeTrue()
    }

    @Test
    fun `given a not idle state when checked if idle then idle is not confirmed`() {
        listOf(
            SaveState.Saving(savingValue),
            SaveState.Failure("failure", failureException),
            SaveState.Saved("saved"),
        ).forEach { state ->
            val isIdle = state.isIdle()
            isIdle.shouldBeFalse()
        }
    }

    @Test
    fun `given a saving state when checked if saving then saving is confirmed`() {
        val state: SaveState<String> = SaveState.Saving(savingValue)
        val isSaving = state.isSaving()
        isSaving.shouldBeTrue()
    }

    @Test
    fun `given a not saving state when checked if saving then saving is not confirmed`() {
        listOf(
            SaveState.Idle,
            SaveState.Failure("failure", failureException),
            SaveState.Saved("saved"),
        ).forEach { state ->
            val isSaving = state.isSaving()
            isSaving.shouldBeFalse()
        }
    }

    @Test
    fun `given a failure state when checked if failure then failure is confirmed`() {
        val state: SaveState<String> =
            SaveState.Failure("failure", failureException)
        val isFailure = state.isFailure()
        isFailure.shouldBeTrue()
    }

    @Test
    fun `given a not failure state when checked if failure then failure is not confirmed`() {
        listOf(
            SaveState.Idle,
            SaveState.Saving(savingValue),
            SaveState.Saved("saved"),
        ).forEach { state ->
            val isFailure = state.isFailure()
            isFailure.shouldBeFalse()
        }
    }

    @Test
    fun `given a saved state when checked if saved then saved is confirmed`() {
        val state: SaveState<String> = SaveState.Saved("saved")
        val isSaved = state.isSaved()
        isSaved.shouldBeTrue()
    }

    @Test
    fun `given a not saved state when checked if saved then saved is not confirmed`() {
        listOf(
            SaveState.Idle,
            SaveState.Saving(savingValue),
            SaveState.Failure("failure", failureException),
        ).forEach { state ->
            val isSaved = state.isSaved()
            isSaved.shouldBeFalse()
        }
    }

    @Test
    fun `given an idle state when checked with isIdle then state is smart cast to Idle`() {
        val state: SaveState<String> = SaveState.Idle

        if (state.isIdle()) {
            val castedState: SaveState.Idle = state
            castedState.shouldBeInstanceOf<SaveState.Idle>()
        }
    }

    @Test
    fun `given a saving state when checked with isSaving then state is smart cast to Saving`() {
        val state: SaveState<String> = SaveState.Saving(savingValue)

        if (state.isSaving()) {
            val castedState: SaveState.Saving<String> = state
            castedState.shouldBeInstanceOf<SaveState.Saving<String>>()
        }
    }

    @Test
    fun `given a saved state when checked with isSaved then state is smart cast to Saved`() {
        val state: SaveState<String> = SaveState.Saved("saved")

        if (state.isSaved()) {
            val castedState: SaveState.Saved<String> = state
            castedState.shouldBeInstanceOf<SaveState.Saved<String>>()
        }
    }

    @Test
    fun `given a failure state when checked with isFailure then state is smart cast to Failure`() {
        val state: SaveState<String> = SaveState.Failure("failure", failureException)

        if (state.isFailure()) {
            val castedState: SaveState.Failure<String> = state
            castedState.shouldBeInstanceOf<SaveState.Failure<String>>()
        }
    }

    @Test
    fun `given a failure when checked for exception then the exception is found`() {
        val state: SaveState<String> =
            SaveState.Failure("failure", failureException)
        val exception = state.exceptionOrNull()
        exception.shouldBeInstanceOf<RuntimeException>()
    }

    @Test
    fun `given a no failure when checked for exception then the exception is not found`() {
        listOf(
            SaveState.Idle,
            SaveState.Saving(savingValue),
            SaveState.Saved("saved"),
        ).forEach { state ->
            val exception = state.exceptionOrNull()
            exception.shouldBeNull()
        }
    }

    @Test
    fun `given a failure when checked for exception then the exception is not thrown`() {
        val state: SaveState<String> =
            SaveState.Failure("failure", failureException)
        val exception = state.exceptionOrThrow()
        exception.shouldBeInstanceOf<RuntimeException>()
        exception shouldBe failureException
    }

    @Test
    fun `given a no failure when checked for exception then an exception is thrown`() {
        listOf(
            SaveState.Idle,
            SaveState.Saving(savingValue),
            SaveState.Saved("saved"),
        ).forEach { state ->
            shouldThrowExactly<IllegalStateException> {
                state.exceptionOrThrow()
            }
        }
    }

    @Test
    fun `given an idle state when reacting to it then the expected action runs`() {
        var called = false
        val state: SaveState<String> = SaveState.Idle
        state.onIdle { called = true }
        called.shouldBeTrue()
    }

    @Test
    fun `given a not idle state when reaction to idle then the action does not run`() {
        listOf(
            SaveState.Saving(savingValue),
            SaveState.Failure("failure", failureException),
            SaveState.Saved("saved"),
        ).forEach { state ->
            var called = false
            state.onIdle { called = true }
            called.shouldBeFalse()
        }
    }

    @Test
    fun `given a saving state when reacting to it then the expected action runs`() {
        var receivedValue: String? = null
        val state: SaveState<String> = SaveState.Saving(savingValue)
        state.onSaving { receivedValue = it }
        receivedValue shouldBe savingValue
    }

    @Test
    fun `given a not saving state when reaction to saving then the action does not run`() {
        listOf(
            SaveState.Idle,
            SaveState.Failure("failure", failureException),
            SaveState.Saved("saved"),
        ).forEach { state ->
            var called = false
            state.onSaving { called = true }
            called.shouldBeFalse()
        }
    }

    @Test
    fun `given a saved state when reacting to it then the expected action runs`() {
        var called = false
        val state: SaveState<String> = SaveState.Saved("saved")
        state.onSaved { called = true }
        called.shouldBeTrue()
    }

    @Test
    fun `given a not saved state when reaction to saved then the action does not run`() {
        listOf(
            SaveState.Idle,
            SaveState.Saving(savingValue),
            SaveState.Failure("failure", failureException),
        ).forEach { state ->
            var called = false
            state.onSaved { called = true }
            called.shouldBeFalse()
        }
    }

    @Test
    fun `given a failure state when reacting to it then the expected action runs`() {
        var receivedException: Throwable? = null
        val state: SaveState<String> =
            SaveState.Failure("failure", failureException)
        state.onFailure { _, exception -> receivedException = exception }
        receivedException shouldBe failureException
    }

    @Test
    fun `given a not failure state when reaction to failure then the action does not run`() {
        listOf(
            SaveState.Idle,
            SaveState.Saving(savingValue),
            SaveState.Saved("saved"),
        ).forEach { state ->
            var called = false
            state.onFailure { _, _ -> called = true }
            called.shouldBeFalse()
        }
    }

    @Test
    fun `given a saving state when mapping then the state is transformed`() {
        val state: SaveState<String> = SaveState.Saving(savingValue)
        val newState = state.map { it.uppercase() }
        newState.shouldBeInstanceOf<SaveState.Saving<String>>()
        newState.value shouldBe savingValue.uppercase()
    }

    @Test
    fun `given an idle state when mapping then the state remains idle`() {
        val state: SaveState<String> = SaveState.Idle
        val newState = state.map { it.uppercase() }
        newState.shouldBeInstanceOf<SaveState.Idle>()
    }

    @Test
    fun `given a saved state when mapping then the state is transformed`() {
        val state: SaveState<String> = SaveState.Saved("saved")
        val newState = state.map { it.uppercase() }
        newState.shouldBeInstanceOf<SaveState.Saved<String>>()
        newState.value shouldBe "SAVED"
    }

    @Test
    fun `given a failure state when mapping then the state is transformed`() {
        val state: SaveState<String> = SaveState.Failure("failure", failureException)
        val newState = state.map { it.uppercase() }
        newState.shouldBeInstanceOf<SaveState.Failure<String>>()
        newState.value shouldBe "FAILURE"
    }

    @Test
    fun `given an idle state when folding then the expected value is returned`() {
        val state: SaveState<String> = SaveState.Idle
        val value = state.fold(
            onIdle = { transformedIdleValue },
            onSaving = { transformedSavingValue },
            onSaved = { transformedSavedValue },
            onFailure = { _, _ -> transformedFailureValue },
        )
        value shouldBe transformedIdleValue
    }

    @Test
    fun `given a saving state when folding then the expected value is returned`() {
        val state: SaveState<String> = SaveState.Saving(savingValue)
        val value = state.fold(
            onIdle = { transformedIdleValue },
            onSaving = { transformedSavingValue },
            onSaved = { transformedSavedValue },
            onFailure = { _, _ -> transformedFailureValue },
        )
        value shouldBe transformedSavingValue
    }

    @Test
    fun `given a saved state when folding then the expected value is returned`() {
        val state: SaveState<String> = SaveState.Saved("saved")
        val value = state.fold(
            onIdle = { transformedIdleValue },
            onSaving = { transformedSavingValue },
            onSaved = { transformedSavedValue },
            onFailure = { _, _ -> transformedFailureValue },
        )
        value shouldBe transformedSavedValue
    }

    @Test
    fun `given a failure state when folding then the expected value is returned`() {
        val state: SaveState<String> = SaveState.Failure("failure", failureException)
        val value = state.fold(
            onIdle = { transformedIdleValue },
            onSaving = { transformedSavingValue },
            onSaved = { transformedSavedValue },
            onFailure = { _, _ -> transformedFailureValue },
        )
        value shouldBe transformedFailureValue
    }
}

private const val savingValue = "saving value"
private const val transformedIdleValue = "transformed idle value"
private const val transformedSavingValue = "transformed saving value"
private const val transformedSavedValue = "transformed saved value"
private const val transformedFailureValue = "transformed failure value"
private val failureException = RuntimeException()
