package com.example.nukemath.ui

import com.example.nukemath.logic.BoxTimeEntry
import com.example.nukemath.logic.Wattage
import com.example.nukemath.logic.WattageConverter

/** The bottom sheets the main screen can show, one at a time. */
enum class Sheet { MicrowaveSettings, OtherWattage, WhyConvert }

/** Everything the main screen shows. */
data class NukeMathUiState(
    /** True until the saved settings have loaded. The splash screen stays up until then. */
    val isLoading: Boolean = true,
    /** The user's microwave wattage, or null until they save one. */
    val microwaveWatts: Int? = null,
    /** The wattage printed on the box: a chip, or any 500–1500 W value from Other. */
    val boxWatts: Int = Wattage.DEFAULT_BOX_WATTS,
    /** The time printed on the box, as typed on the keypad. */
    val boxTime: BoxTimeEntry = BoxTimeEntry.Default,
    val openSheet: Sheet? = null,
    /** The unsaved stepper value in the Settings or Other Wattage sheet. */
    val draftWatts: Int = Wattage.DEFAULT_MICROWAVE_WATTS,
) {
    val boxSeconds: Int get() = boxTime.totalSeconds

    /** The converted time, or null until the user has saved their microwave's wattage. */
    val cookSeconds: Int? get() = microwaveWatts?.let { WattageConverter.convert(boxSeconds, boxWatts, it) }

    /** True when the box wattage came from Other rather than one of the chips. */
    val isOtherBoxWattsSelected: Boolean get() = boxWatts !in Wattage.boxPresets

    /** On first launch there's no wattage to fall back to, so the Settings sheet can't be dismissed without saving. */
    val isMicrowaveWattsRequired: Boolean get() = microwaveWatts == null
}

/** What the user can do on the main screen. [NukeMathViewModel] handles all of it. */
interface NukeMathActions {
    fun onBoxWattsSelected(watts: Int)
    fun onOtherBoxWattsClick()
    fun onDigit(digit: Int)
    fun onBackspace()
    fun onClear()
    fun onMicrowaveWattsClick()
    fun onWhyConvertClick()
    fun onDraftIncrement()
    fun onDraftDecrement()
    fun onSaveMicrowaveWatts()
    fun onSaveOtherBoxWatts()
    fun onSheetDismissed()
}
