package com.example.nukemath.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.nukemath.data.SettingsRepository
import com.example.nukemath.data.settingsDataStore
import com.example.nukemath.logic.BoxTimeEntry
import com.example.nukemath.logic.Wattage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.coroutines.launch

class NukeMathViewModel(
    private val repository: SettingsRepository,
    private val savedState: SavedStateHandle,
) : ViewModel(), NukeMathActions {

    /**
     * State that isn't saved to disk: the box time, as in the iOS app, and which sheet is open.
     * It's kept in [savedState] too, so it comes back after rotation or after Android stops the
     * app in the background, but a fresh launch starts over at 4:00.
     */
    private data class Session(val boxTime: BoxTimeEntry, val openSheet: Sheet?, val draftWatts: Int)

    private val session = MutableStateFlow(
        Session(
            boxTime = BoxTimeEntry(
                digits = savedState[KEY_BOX_DIGITS] ?: BoxTimeEntry.Default.digits,
                replacesOnNextDigit = savedState[KEY_BOX_REPLACES] ?: BoxTimeEntry.Default.replacesOnNextDigit,
            ),
            openSheet = savedState.get<String>(KEY_OPEN_SHEET)?.let(Sheet::valueOf),
            draftWatts = savedState[KEY_DRAFT_WATTS] ?: Wattage.DEFAULT_MICROWAVE_WATTS,
        ),
    )

    private val hasLoaded = MutableStateFlow(false)

    val uiState: StateFlow<NukeMathUiState> =
        combine(repository.settings, session, hasLoaded) { settings, session, hasLoaded ->
            NukeMathUiState(
                isLoading = !hasLoaded,
                microwaveWatts = settings.microwaveWatts,
                boxWatts = settings.boxWatts,
                boxTime = session.boxTime,
                openSheet = session.openSheet,
                draftWatts = session.draftWatts,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), NukeMathUiState())

    init {
        viewModelScope.launch {
            // As in the iOS app, open Settings at launch until a wattage is saved. This runs before
            // loading finishes, so the first frame after the splash screen already has the sheet.
            if (repository.settings.first().microwaveWatts == null && session.value.openSheet == null) {
                updateSession { it.copy(openSheet = Sheet.MicrowaveSettings, draftWatts = Wattage.DEFAULT_MICROWAVE_WATTS) }
            }
            hasLoaded.value = true
        }
    }

    override fun onBoxWattsSelected(watts: Int) {
        viewModelScope.launch { repository.setBoxWatts(watts) }
    }

    /** Other starts from the current box wattage. */
    override fun onOtherBoxWattsClick() {
        updateSession { it.copy(openSheet = Sheet.OtherWattage, draftWatts = uiState.value.boxWatts) }
    }

    override fun onDigit(digit: Int) = updateSession { it.copy(boxTime = it.boxTime.type(digit)) }

    override fun onBackspace() = updateSession { it.copy(boxTime = it.boxTime.backspace()) }

    override fun onClear() = updateSession { it.copy(boxTime = it.boxTime.clear()) }

    /** Settings starts from the saved wattage, or 1000 W before one is saved. Unsaved changes from last time are dropped. */
    override fun onMicrowaveWattsClick() {
        val watts = uiState.value.microwaveWatts ?: Wattage.DEFAULT_MICROWAVE_WATTS
        updateSession { it.copy(openSheet = Sheet.MicrowaveSettings, draftWatts = watts) }
    }

    override fun onWhyConvertClick() = updateSession { it.copy(openSheet = Sheet.WhyConvert) }

    override fun onDraftIncrement() = updateSession { it.copy(draftWatts = Wattage.increment(it.draftWatts)) }

    override fun onDraftDecrement() = updateSession { it.copy(draftWatts = Wattage.decrement(it.draftWatts)) }

    override fun onSaveMicrowaveWatts() {
        val watts = session.value.draftWatts
        updateSession { it.copy(openSheet = null) }
        viewModelScope.launch { repository.setMicrowaveWatts(watts) }
    }

    override fun onSaveOtherBoxWatts() {
        val watts = session.value.draftWatts
        updateSession { it.copy(openSheet = null) }
        viewModelScope.launch { repository.setBoxWatts(watts) }
    }

    /** Closes the open sheet without saving, except the first-launch Settings sheet, which needs a Save. */
    override fun onSheetDismissed() {
        if (session.value.openSheet == Sheet.MicrowaveSettings && uiState.value.isMicrowaveWattsRequired) return
        updateSession { it.copy(openSheet = null) }
    }

    private fun updateSession(transform: (Session) -> Session) {
        val updated = session.updateAndGet(transform)
        savedState[KEY_BOX_DIGITS] = updated.boxTime.digits
        savedState[KEY_BOX_REPLACES] = updated.boxTime.replacesOnNextDigit
        savedState[KEY_OPEN_SHEET] = updated.openSheet?.name
        savedState[KEY_DRAFT_WATTS] = updated.draftWatts
    }

    companion object {
        private const val KEY_BOX_DIGITS = "boxDigits"
        private const val KEY_BOX_REPLACES = "boxReplacesOnNextDigit"
        private const val KEY_OPEN_SHEET = "openSheet"
        private const val KEY_DRAFT_WATTS = "draftWatts"

        /** Builds the ViewModel with the app's DataStore. There's no DI framework. */
        val Factory = viewModelFactory {
            initializer {
                val application = checkNotNull(this[APPLICATION_KEY])
                NukeMathViewModel(SettingsRepository(application.settingsDataStore), createSavedStateHandle())
            }
        }
    }
}
