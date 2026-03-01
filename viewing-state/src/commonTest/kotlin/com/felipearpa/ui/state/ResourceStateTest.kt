package com.felipearpa.ui.state

import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlin.test.Test

class ResourceStateTest {
    @Test
    fun `given an idle state when checked if idle then idle is confirmed`() {
        val state: ResourceState<String> = ResourceState.Idle
        val isIdle = state.isIdle()
        isIdle.shouldBeTrue()
    }

    @Test
    fun `given a not idle state when checked if idle then idle is not confirmed`() {
        allStatesExcept<ResourceState.Idle>().forEach { state ->
            val isIdle = state.isIdle()
            isIdle.shouldBeFalse()
        }
    }

    @Test
    fun `given a loading state when checked if loading then loading is confirmed`() {
        val state: ResourceState<String> = ResourceState.Loading
        val isLoading = state.isLoading()
        isLoading.shouldBeTrue()
    }

    @Test
    fun `given a not loading state when checked if loading then loading is not confirmed`() {
        allStatesExcept<ResourceState.Loading>().forEach { state ->
            val isLoading = state.isLoading()
            isLoading.shouldBeFalse()
        }
    }

    @Test
    fun `given a loaded state when checked if loaded then loaded is confirmed`() {
        val state: ResourceState<String> = ResourceState.Loaded(loadedValue)
        val isLoaded = state.isLoaded()
        isLoaded.shouldBeTrue()
    }

    @Test
    fun `given a not loaded state when checked if loaded then loaded is not confirmed`() {
        allStatesExcept<ResourceState.Loaded<*>>().forEach { state ->
            val isLoaded = state.isLoaded()
            isLoaded.shouldBeFalse()
        }
    }

    @Test
    fun `given a load failure state when checked if load failure then load failure is confirmed`() {
        val state: ResourceState<String> = ResourceState.LoadFailure(failureException)
        val isLoadFailure = state.isLoadFailure()
        isLoadFailure.shouldBeTrue()
    }

    @Test
    fun `given a not load failure state when checked if load failure then load failure is not confirmed`() {
        allStatesExcept<ResourceState.LoadFailure>().forEach { state ->
            val isLoadFailure = state.isLoadFailure()
            isLoadFailure.shouldBeFalse()
        }
    }

    @Test
    fun `given a saving state when checked if saving then saving is confirmed`() {
        val state: ResourceState<String> =
            ResourceState.Saving(original = originalValue, updated = updatedValue)
        val isSaving = state.isSaving()
        isSaving.shouldBeTrue()
    }

    @Test
    fun `given a not saving state when checked if saving then saving is not confirmed`() {
        allStatesExcept<ResourceState.Saving<*>>().forEach { state ->
            val isSaving = state.isSaving()
            isSaving.shouldBeFalse()
        }
    }

    @Test
    fun `given a saved state when checked if saved then saved is confirmed`() {
        val state: ResourceState<String> =
            ResourceState.Saved(original = originalValue, updated = updatedValue)
        val isSaved = state.isSaved()
        isSaved.shouldBeTrue()
    }

    @Test
    fun `given a not saved state when checked if saved then saved is not confirmed`() {
        allStatesExcept<ResourceState.Saved<*>>().forEach { state ->
            val isSaved = state.isSaved()
            isSaved.shouldBeFalse()
        }
    }

    @Test
    fun `given a save failure state when checked if save failure then save failure is confirmed`() {
        val state: ResourceState<String> = ResourceState.SaveFailure(
            original = originalValue,
            updated = updatedValue,
            exception = failureException,
        )
        val isSaveFailure = state.isSaveFailure()
        isSaveFailure.shouldBeTrue()
    }

    @Test
    fun `given a not save failure state when checked if save failure then save failure is not confirmed`() {
        allStatesExcept<ResourceState.SaveFailure<*>>().forEach { state ->
            val isSaveFailure = state.isSaveFailure()
            isSaveFailure.shouldBeFalse()
        }
    }

    @Test
    fun `given an idle state when checked with isIdle then state is smart cast to Idle`() {
        val state: ResourceState<String> = ResourceState.Idle
        if (state.isIdle()) {
            val castedState: ResourceState.Idle = state
            castedState.shouldBeInstanceOf<ResourceState.Idle>()
        }
    }

    @Test
    fun `given a loading state when checked with isLoading then state is smart cast to Loading`() {
        val state: ResourceState<String> = ResourceState.Loading
        if (state.isLoading()) {
            val castedState: ResourceState.Loading = state
            castedState.shouldBeInstanceOf<ResourceState.Loading>()
        }
    }

    @Test
    fun `given a loaded state when checked with isLoaded then state is smart cast to Loaded`() {
        val state: ResourceState<String> = ResourceState.Loaded(loadedValue)
        if (state.isLoaded()) {
            val castedState: ResourceState.Loaded<String> = state
            castedState.shouldBeInstanceOf<ResourceState.Loaded<String>>()
        }
    }

    @Test
    fun `given a load failure state when checked with isLoadFailure then state is smart cast to LoadFailure`() {
        val state: ResourceState<String> = ResourceState.LoadFailure(failureException)
        if (state.isLoadFailure()) {
            val castedState: ResourceState.LoadFailure = state
            castedState.shouldBeInstanceOf<ResourceState.LoadFailure>()
        }
    }

    @Test
    fun `given a saving state when checked with isSaving then state is smart cast to Saving`() {
        val state: ResourceState<String> =
            ResourceState.Saving(original = originalValue, updated = updatedValue)
        if (state.isSaving()) {
            val castedState: ResourceState.Saving<String> = state
            castedState.shouldBeInstanceOf<ResourceState.Saving<String>>()
        }
    }

    @Test
    fun `given a saved state when checked with isSaved then state is smart cast to Saved`() {
        val state: ResourceState<String> =
            ResourceState.Saved(original = originalValue, updated = updatedValue)
        if (state.isSaved()) {
            val castedState: ResourceState.Saved<String> = state
            castedState.shouldBeInstanceOf<ResourceState.Saved<String>>()
        }
    }

    @Test
    fun `given a save failure state when checked with isSaveFailure then state is smart cast to SaveFailure`() {
        val state: ResourceState<String> = ResourceState.SaveFailure(
            original = originalValue,
            updated = updatedValue,
            exception = failureException,
        )
        if (state.isSaveFailure()) {
            val castedState: ResourceState.SaveFailure<String> = state
            castedState.shouldBeInstanceOf<ResourceState.SaveFailure<String>>()
        }
    }

    @Test
    fun `given a load failure when checked for exception then the exception is found`() {
        val state: ResourceState<String> = ResourceState.LoadFailure(failureException)
        val exception = state.exceptionOrNull()
        exception.shouldBeInstanceOf<RuntimeException>()
        exception shouldBe failureException
    }

    @Test
    fun `given a save failure when checked for exception then the exception is found`() {
        val state: ResourceState<String> = ResourceState.SaveFailure(
            original = originalValue,
            updated = updatedValue,
            exception = failureException,
        )
        val exception = state.exceptionOrNull()
        exception.shouldBeInstanceOf<RuntimeException>()
        exception shouldBe failureException
    }

    @Test
    fun `given a non-failure state when checked for exception then the exception is not found`() {
        listOf<ResourceState<String>>(
            ResourceState.Idle,
            ResourceState.Loading,
            ResourceState.Loaded(loadedValue),
            ResourceState.Saving(original = originalValue, updated = updatedValue),
            ResourceState.Saved(original = originalValue, updated = updatedValue),
        ).forEach { state ->
            val exception = state.exceptionOrNull()
            exception.shouldBeNull()
        }
    }

    @Test
    fun `given an idle state when checked for active value then null is returned`() {
        val state: ResourceState<String> = ResourceState.Idle
        val value = state.activeValue()
        value.shouldBeNull()
    }

    @Test
    fun `given a loading state when checked for active value then null is returned`() {
        val state: ResourceState<String> = ResourceState.Loading
        val value = state.activeValue()
        value.shouldBeNull()
    }

    @Test
    fun `given a loaded state when checked for active value then the loaded value is returned`() {
        val state: ResourceState<String> = ResourceState.Loaded(loadedValue)
        val value = state.activeValue()
        value shouldBe loadedValue
    }

    @Test
    fun `given a load failure state when checked for active value then null is returned`() {
        val state: ResourceState<String> = ResourceState.LoadFailure(failureException)
        val value = state.activeValue()
        value.shouldBeNull()
    }

    @Test
    fun `given a saving state when checked for active value then the original value is returned`() {
        val state: ResourceState<String> =
            ResourceState.Saving(original = originalValue, updated = updatedValue)
        val value = state.activeValue()
        value shouldBe originalValue
    }

    @Test
    fun `given a saved state when checked for active value then the updated value is returned`() {
        val state: ResourceState<String> =
            ResourceState.Saved(original = originalValue, updated = updatedValue)
        val value = state.activeValue()
        value shouldBe updatedValue
    }

    @Test
    fun `given a save failure state when checked for active value then the original value is returned`() {
        val state: ResourceState<String> = ResourceState.SaveFailure(
            original = originalValue,
            updated = updatedValue,
            exception = failureException,
        )
        val value = state.activeValue()
        value shouldBe originalValue
    }

    @Test
    fun `given an idle state when checked for attempted value then null is returned`() {
        val state: ResourceState<String> = ResourceState.Idle
        val value = state.attemptedValue()
        value.shouldBeNull()
    }

    @Test
    fun `given a loading state when checked for attempted value then null is returned`() {
        val state: ResourceState<String> = ResourceState.Loading
        val value = state.attemptedValue()
        value.shouldBeNull()
    }

    @Test
    fun `given a loaded state when checked for attempted value then the loaded value is returned`() {
        val state: ResourceState<String> = ResourceState.Loaded(loadedValue)
        val value = state.attemptedValue()
        value shouldBe loadedValue
    }

    @Test
    fun `given a load failure state when checked for attempted value then null is returned`() {
        val state: ResourceState<String> = ResourceState.LoadFailure(failureException)
        val value = state.attemptedValue()
        value.shouldBeNull()
    }

    @Test
    fun `given a saving state when checked for attempted value then the updated value is returned`() {
        val state: ResourceState<String> =
            ResourceState.Saving(original = originalValue, updated = updatedValue)
        val value = state.attemptedValue()
        value shouldBe updatedValue
    }

    @Test
    fun `given a saved state when checked for attempted value then the updated value is returned`() {
        val state: ResourceState<String> =
            ResourceState.Saved(original = originalValue, updated = updatedValue)
        val value = state.attemptedValue()
        value shouldBe updatedValue
    }

    @Test
    fun `given a save failure state when checked for attempted value then the updated value is returned`() {
        val state: ResourceState<String> = ResourceState.SaveFailure(
            original = originalValue,
            updated = updatedValue,
            exception = failureException,
        )
        val value = state.attemptedValue()
        value shouldBe updatedValue
    }

    @Test
    fun `given an idle state when reacting to it then the expected action runs`() {
        var called = false
        val state: ResourceState<String> = ResourceState.Idle
        state.onIdle { called = true }
        called.shouldBeTrue()
    }

    @Test
    fun `given a not idle state when reaction to idle then the action does not run`() {
        allStatesExcept<ResourceState.Idle>().forEach { state ->
            var called = false
            state.onIdle { called = true }
            called.shouldBeFalse()
        }
    }

    @Test
    fun `given a loading state when reacting to it then the expected action runs`() {
        var called = false
        val state: ResourceState<String> = ResourceState.Loading
        state.onLoading { called = true }
        called.shouldBeTrue()
    }

    @Test
    fun `given a not loading state when reaction to loading then the action does not run`() {
        allStatesExcept<ResourceState.Loading>().forEach { state ->
            var called = false
            state.onLoading { called = true }
            called.shouldBeFalse()
        }
    }

    @Test
    fun `given a loaded state when reacting to it then the expected action runs`() {
        var receivedValue: String? = null
        val state: ResourceState<String> = ResourceState.Loaded(loadedValue)
        state.onLoaded { receivedValue = it }
        receivedValue shouldBe loadedValue
    }

    @Test
    fun `given a not loaded state when reaction to loaded then the action does not run`() {
        allStatesExcept<ResourceState.Loaded<*>>().forEach { state ->
            var called = false
            state.onLoaded { called = true }
            called.shouldBeFalse()
        }
    }

    @Test
    fun `given a load failure state when reacting to it then the expected action runs`() {
        var receivedException: Throwable? = null
        val state: ResourceState<String> = ResourceState.LoadFailure(failureException)
        state.onLoadFailure { receivedException = it }
        receivedException shouldBe failureException
    }

    @Test
    fun `given a not load failure state when reaction to load failure then the action does not run`() {
        allStatesExcept<ResourceState.LoadFailure>().forEach { state ->
            var called = false
            state.onLoadFailure { called = true }
            called.shouldBeFalse()
        }
    }

    @Test
    fun `given a saving state when reacting to it then the expected action runs`() {
        var receivedOriginal: String? = null
        var receivedUpdated: String? = null
        val state: ResourceState<String> =
            ResourceState.Saving(original = originalValue, updated = updatedValue)
        state.onSaving { original, updated ->
            receivedOriginal = original
            receivedUpdated = updated
        }
        receivedOriginal shouldBe originalValue
        receivedUpdated shouldBe updatedValue
    }

    @Test
    fun `given a not saving state when reaction to saving then the action does not run`() {
        allStatesExcept<ResourceState.Saving<*>>().forEach { state ->
            var called = false
            state.onSaving { _, _ -> called = true }
            called.shouldBeFalse()
        }
    }

    @Test
    fun `given a saved state when reacting to it then the expected action runs`() {
        var receivedOriginal: String? = null
        var receivedUpdated: String? = null
        val state: ResourceState<String> =
            ResourceState.Saved(original = originalValue, updated = updatedValue)
        state.onSaved { original, updated ->
            receivedOriginal = original
            receivedUpdated = updated
        }
        receivedOriginal shouldBe originalValue
        receivedUpdated shouldBe updatedValue
    }

    @Test
    fun `given a not saved state when reaction to saved then the action does not run`() {
        allStatesExcept<ResourceState.Saved<*>>().forEach { state ->
            var called = false
            state.onSaved { _, _ -> called = true }
            called.shouldBeFalse()
        }
    }

    @Test
    fun `given a save failure state when reacting to it then the expected action runs`() {
        var receivedOriginal: String? = null
        var receivedUpdated: String? = null
        var receivedException: Throwable? = null
        val state: ResourceState<String> = ResourceState.SaveFailure(
            original = originalValue,
            updated = updatedValue,
            exception = failureException,
        )
        state.onSaveFailure { original, updated, exception ->
            receivedOriginal = original
            receivedUpdated = updated
            receivedException = exception
        }
        receivedOriginal shouldBe originalValue
        receivedUpdated shouldBe updatedValue
        receivedException shouldBe failureException
    }

    @Test
    fun `given a not save failure state when reaction to save failure then the action does not run`() {
        allStatesExcept<ResourceState.SaveFailure<*>>().forEach { state ->
            var called = false
            state.onSaveFailure { _, _, _ -> called = true }
            called.shouldBeFalse()
        }
    }

    @Test
    fun `given an idle state when folding then the expected value is returned`() {
        val state: ResourceState<String> = ResourceState.Idle
        val value = state.fold(
            onIdle = { transformedIdleValue },
            onLoading = { transformedLoadingValue },
            onLoaded = { transformedLoadedValue },
            onLoadFailure = { transformedLoadFailureValue },
            onSaving = { _, _ -> transformedSavingValue },
            onSaved = { _, _ -> transformedSavedValue },
            onSaveFailure = { _, _, _ -> transformedSaveFailureValue },
        )
        value shouldBe transformedIdleValue
    }

    @Test
    fun `given a loading state when folding then the expected value is returned`() {
        val state: ResourceState<String> = ResourceState.Loading
        val value = state.fold(
            onIdle = { transformedIdleValue },
            onLoading = { transformedLoadingValue },
            onLoaded = { transformedLoadedValue },
            onLoadFailure = { transformedLoadFailureValue },
            onSaving = { _, _ -> transformedSavingValue },
            onSaved = { _, _ -> transformedSavedValue },
            onSaveFailure = { _, _, _ -> transformedSaveFailureValue },
        )
        value shouldBe transformedLoadingValue
    }

    @Test
    fun `given a loaded state when folding then the expected value is returned`() {
        val state: ResourceState<String> = ResourceState.Loaded(loadedValue)
        val value = state.fold(
            onIdle = { transformedIdleValue },
            onLoading = { transformedLoadingValue },
            onLoaded = { transformedLoadedValue },
            onLoadFailure = { transformedLoadFailureValue },
            onSaving = { _, _ -> transformedSavingValue },
            onSaved = { _, _ -> transformedSavedValue },
            onSaveFailure = { _, _, _ -> transformedSaveFailureValue },
        )
        value shouldBe transformedLoadedValue
    }

    @Test
    fun `given a load failure state when folding then the expected value is returned`() {
        val state: ResourceState<String> = ResourceState.LoadFailure(failureException)
        val value = state.fold(
            onIdle = { transformedIdleValue },
            onLoading = { transformedLoadingValue },
            onLoaded = { transformedLoadedValue },
            onLoadFailure = { transformedLoadFailureValue },
            onSaving = { _, _ -> transformedSavingValue },
            onSaved = { _, _ -> transformedSavedValue },
            onSaveFailure = { _, _, _ -> transformedSaveFailureValue },
        )
        value shouldBe transformedLoadFailureValue
    }

    @Test
    fun `given a saving state when folding then the expected value is returned`() {
        val state: ResourceState<String> =
            ResourceState.Saving(original = originalValue, updated = updatedValue)
        val value = state.fold(
            onIdle = { transformedIdleValue },
            onLoading = { transformedLoadingValue },
            onLoaded = { transformedLoadedValue },
            onLoadFailure = { transformedLoadFailureValue },
            onSaving = { _, _ -> transformedSavingValue },
            onSaved = { _, _ -> transformedSavedValue },
            onSaveFailure = { _, _, _ -> transformedSaveFailureValue },
        )
        value shouldBe transformedSavingValue
    }

    @Test
    fun `given a saved state when folding then the expected value is returned`() {
        val state: ResourceState<String> =
            ResourceState.Saved(original = originalValue, updated = updatedValue)
        val value = state.fold(
            onIdle = { transformedIdleValue },
            onLoading = { transformedLoadingValue },
            onLoaded = { transformedLoadedValue },
            onLoadFailure = { transformedLoadFailureValue },
            onSaving = { _, _ -> transformedSavingValue },
            onSaved = { _, _ -> transformedSavedValue },
            onSaveFailure = { _, _, _ -> transformedSaveFailureValue },
        )
        value shouldBe transformedSavedValue
    }

    @Test
    fun `given a save failure state when folding then the expected value is returned`() {
        val state: ResourceState<String> = ResourceState.SaveFailure(
            original = originalValue,
            updated = updatedValue,
            exception = failureException,
        )
        val value = state.fold(
            onIdle = { transformedIdleValue },
            onLoading = { transformedLoadingValue },
            onLoaded = { transformedLoadedValue },
            onLoadFailure = { transformedLoadFailureValue },
            onSaving = { _, _ -> transformedSavingValue },
            onSaved = { _, _ -> transformedSavedValue },
            onSaveFailure = { _, _, _ -> transformedSaveFailureValue },
        )
        value shouldBe transformedSaveFailureValue
    }

    @Test
    fun `given a saving state with single value constructor then original and updated are the same`() {
        val state = ResourceState.Saving("value")
        state.original shouldBe "value"
        state.updated shouldBe "value"
    }

    @Test
    fun `given a saved state with single value constructor then original and updated are the same`() {
        val state = ResourceState.Saved("value")
        state.original shouldBe "value"
        state.updated shouldBe "value"
    }

    @Test
    fun `given a save failure state with single value constructor then original and updated are the same`() {
        val state = ResourceState.SaveFailure("value", failureException)
        state.original shouldBe "value"
        state.updated shouldBe "value"
        state.exception shouldBe failureException
    }
}

private inline fun <reified Excluded> allStatesExcept(): List<ResourceState<String>> =
    allStates().filter { it !is Excluded }

private fun allStates(): List<ResourceState<String>> = listOf(
    ResourceState.Idle,
    ResourceState.Loading,
    ResourceState.Loaded(loadedValue),
    ResourceState.LoadFailure(failureException),
    ResourceState.Saving(original = originalValue, updated = updatedValue),
    ResourceState.Saved(original = originalValue, updated = updatedValue),
    ResourceState.SaveFailure(
        original = originalValue,
        updated = updatedValue,
        exception = failureException,
    ),
)

private const val loadedValue = "loaded value"
private const val originalValue = "original value"
private const val updatedValue = "updated value"
private const val transformedIdleValue = "transformed idle value"
private const val transformedLoadingValue = "transformed loading value"
private const val transformedLoadedValue = "transformed loaded value"
private const val transformedLoadFailureValue = "transformed load failure value"
private const val transformedSavingValue = "transformed saving value"
private const val transformedSavedValue = "transformed saved value"
private const val transformedSaveFailureValue = "transformed save failure value"
private val failureException = RuntimeException()
