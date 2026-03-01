package com.felipearpa.ui.state

import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlin.test.Test

class MutationStateTest {
    @Test
    fun `given an idle state when checked if idle then idle is confirmed`() {
        val state = MutationState.Idle(Unit)
        val isIdle = state.isIdle()
        isIdle.shouldBeTrue()
    }

    @Test
    fun `given a not idle state when checked if idle then idle is not confirmed`() {
        listOf(
            MutationState.Mutating(original = Unit, updated = Unit),
            MutationState.Failure(
                original = Unit,
                updated = Unit,
                exception = RuntimeException(),
            ),
            MutationState.Mutated(original = Unit, updated = Unit),
        ).forEach { state ->
            val isIdle = state.isIdle()
            isIdle.shouldBeFalse()
        }
    }

    @Test
    fun `given a mutating state when checked if mutating then mutating is confirmed`() {
        val state = MutationState.Mutating(original = Unit, updated = Unit)
        val isMutating = state.isMutating()
        isMutating.shouldBeTrue()
    }

    @Test
    fun `given a not mutating state when checked if mutating then mutating is not confirmed`() {
        listOf(
            MutationState.Idle(Unit),
            MutationState.Failure(
                original = Unit,
                updated = Unit,
                exception = RuntimeException(),
            ),
            MutationState.Mutated(original = Unit, updated = Unit),
        ).forEach { state ->
            val isMutating = state.isMutating()
            isMutating.shouldBeFalse()
        }
    }

    @Test
    fun `given a mutated state when checked if mutated then mutated is confirmed`() {
        val state = MutationState.Mutated(original = Unit, updated = Unit)
        val isMutated = state.isMutated()
        isMutated.shouldBeTrue()
    }

    @Test
    fun `given a not mutated state when checked if mutated then mutated is not confirmed`() {
        listOf(
            MutationState.Idle(Unit),
            MutationState.Mutating(original = Unit, updated = Unit),
            MutationState.Failure(
                original = Unit,
                updated = Unit,
                exception = RuntimeException(),
            ),
        ).forEach { state ->
            val isMutated = state.isMutated()
            isMutated.shouldBeFalse()
        }
    }

    @Test
    fun `given a failure state when checked if failure then failure is confirmed`() {
        val state = MutationState.Failure(
            original = Unit,
            updated = Unit,
            exception = RuntimeException(),
        )
        val isFailure = state.isFailure()
        isFailure.shouldBeTrue()
    }

    @Test
    fun `given a not failure state when checked if failure then failure is not confirmed`() {
        listOf(
            MutationState.Idle(Unit),
            MutationState.Mutating(original = Unit, updated = Unit),
            MutationState.Mutated(original = Unit, updated = Unit),
        ).forEach { state ->
            val isFailure = state.isFailure()
            isFailure.shouldBeFalse()
        }
    }

    @Test
    fun `given an idle state when checked with isIdle then state is smart cast to Idle`() {
        val state: MutationState<Unit> = MutationState.Idle(Unit)
        if (state.isIdle()) {
            val castedState: MutationState.Idle<Unit> = state
            castedState.shouldBeInstanceOf<MutationState.Idle<Unit>>()
        }
    }

    @Test
    fun `given a mutating state when checked with isMutating then state is smart cast to Mutating`() {
        val state: MutationState<Unit> =
            MutationState.Mutating(original = Unit, updated = Unit)
        if (state.isMutating()) {
            val castedState: MutationState.Mutating<Unit> = state
            castedState.shouldBeInstanceOf<MutationState.Mutating<Unit>>()
        }
    }

    @Test
    fun `given a mutated state when checked with isMutated then state is smart cast to Mutated`() {
        val state: MutationState<Unit> = MutationState.Mutated(original = Unit, updated = Unit)
        if (state.isMutated()) {
            val castedState: MutationState.Mutated<Unit> = state
            castedState.shouldBeInstanceOf<MutationState.Mutated<Unit>>()
        }
    }

    @Test
    fun `given a failure state when checked with isFailure then state is smart cast to Failure`() {
        val state: MutationState<Unit> = MutationState.Failure(
            original = Unit,
            updated = Unit,
            exception = RuntimeException(),
        )
        if (state.isFailure()) {
            val castedState: MutationState.Failure<Unit> = state
            castedState.shouldBeInstanceOf<MutationState.Failure<Unit>>()
        }
    }

    @Test
    fun `given a failure when checked for exception then the exception is found`() {
        val state = MutationState.Failure(
            original = Unit,
            updated = Unit,
            exception = RuntimeException(),
        )
        val exception = state.exceptionOrNull()
        exception.shouldBeInstanceOf<RuntimeException>()
    }

    @Test
    fun `given a no failure when checked for exception then the exception is not found`() {
        listOf(
            MutationState.Idle(Unit),
            MutationState.Mutating(original = Unit, updated = Unit),
            MutationState.Mutated(original = Unit, updated = Unit),
        ).forEach { state ->
            val exception = state.exceptionOrNull()
            exception.shouldBeNull()
        }
    }

    @Test
    fun `given an idle state when checked for active value then the value is found`() {
        val state = MutationState.Idle("value")
        val value = state.activeValue()
        value.shouldBe("value")
    }

    @Test
    fun `given a mutating state when checked for active value then the original value is found`() {
        val state = MutationState.Mutating(original = "original", updated = "updated")
        val value = state.activeValue()
        value.shouldBe("original")
    }

    @Test
    fun `given a mutated state when checked for active value then the updated value is found`() {
        val state = MutationState.Mutated(original = "original", updated = "updated")
        val value = state.activeValue()
        value.shouldBe("updated")
    }

    @Test
    fun `given a failure state when checked for active value then the original value is found`() {
        val state = MutationState.Failure(
            original = "original",
            updated = "updated",
            exception = RuntimeException(),
        )
        val value = state.activeValue()
        value.shouldBe("original")
    }

    @Test
    fun `given an idle state when checked for attempted value then the initial value is found`() {
        val state = MutationState.Idle("value")
        val value = state.attemptedValue()
        value.shouldBe("value")
    }

    @Test
    fun `given a mutating state when checked for attempted value then the updated value is found`() {
        val state = MutationState.Mutating(original = "original", updated = "updated")
        val value = state.attemptedValue()
        value.shouldBe("updated")
    }

    @Test
    fun `given a mutated state when checked for attempted value then the updated value is found`() {
        val state = MutationState.Mutated(original = "original", updated = "updated")
        val value = state.attemptedValue()
        value.shouldBe("updated")
    }

    @Test
    fun `given a failure state when checked for attempted value then the updated value is found`() {
        val state = MutationState.Failure(
            original = "original",
            updated = "updated",
            exception = RuntimeException(),
        )
        val value = state.attemptedValue()
        value.shouldBe("updated")
    }

    @Test
    fun `given an idle state when reacting to it then the expected action runs`() {
        var called = false
        val state = MutationState.Idle(Unit)
        state.onIdle { called = true }
        called.shouldBeTrue()
    }

    @Test
    fun `given a not idle state when reaction to idle then the action does not run`() {
        listOf(
            MutationState.Mutating(original = Unit, updated = Unit),
            MutationState.Failure(
                original = Unit,
                updated = Unit,
                exception = RuntimeException(),
            ),
            MutationState.Mutated(original = Unit, updated = Unit),
        ).forEach { state ->
            var called = false
            state.onIdle { called = true }
            called.shouldBeFalse()
        }
    }

    @Test
    fun `given a mutating state when reacting to it then the expected action runs`() {
        var called = false
        val state = MutationState.Mutating(original = Unit, updated = Unit)
        state.onMutating { _, _ -> called = true }
        called.shouldBeTrue()
    }

    @Test
    fun `given a not mutating state when reaction to mutating then the action does not run`() {
        listOf(
            MutationState.Idle(Unit),
            MutationState.Failure(
                original = Unit,
                updated = Unit,
                exception = RuntimeException(),
            ),
            MutationState.Mutated(original = Unit, updated = Unit),
        ).forEach { state ->
            var called = false
            state.onMutating { _, _ -> called = true }
            called.shouldBeFalse()
        }
    }

    @Test
    fun `given a mutated state when reacting to it then the expected action runs`() {
        var called = false
        val state = MutationState.Mutated(original = Unit, updated = Unit)
        state.onMutated { _, _ -> called = true }
        called.shouldBeTrue()
    }

    @Test
    fun `given a not mutated state when reaction to mutated then the action does not run`() {
        listOf(
            MutationState.Idle(Unit),
            MutationState.Mutating(original = Unit, updated = Unit),
            MutationState.Failure(
                original = Unit,
                updated = Unit,
                exception = RuntimeException(),
            ),
        ).forEach { state ->
            var called = false
            state.onMutated { _, _ -> called = true }
            called.shouldBeFalse()
        }
    }

    @Test
    fun `given a failure state when reacting to it then the expected action runs`() {
        var called = false
        val exception = RuntimeException()
        val state = MutationState.Failure(
            original = Unit,
            updated = Unit,
            exception = exception,
        )
        state.onFailure { _, _, _ -> called = true }
        called.shouldBeTrue()
    }

    @Test
    fun `given a not failure state when reaction to failure then the action does not run`() {
        listOf(
            MutationState.Idle(Unit),
            MutationState.Mutating(original = Unit, updated = Unit),
            MutationState.Mutated(original = Unit, updated = Unit),
        ).forEach { state ->
            var called = false
            state.onFailure { _, _, _ -> called = true }
            called.shouldBeFalse()
        }
    }
}
