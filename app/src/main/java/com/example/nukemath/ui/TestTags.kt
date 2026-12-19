package com.example.nukemath.ui

/** Test tags for UI tests. They match the iOS app's accessibility identifiers where there is one. */
object TestTags {
    const val RESULT = "result"
    const val WHY_CONVERT_BUTTON = "whyConvertButton"
    const val WATTAGE_BUTTON = "wattageButton"
    const val WHY_CONVERT_FOOTNOTE = "whyConvertFootnote"
    const val WHY_CONVERT_DONE_BUTTON = "whyConvertDoneButton"
    const val BOX_WATTS_OTHER = "boxWatts-other"
    const val BOX_TIME = "boxTime"
    const val KEYPAD_CLEAR = "keypad-clear"
    const val KEYPAD_DELETE = "keypad-delete"
    const val WATTAGE_STEPPER = "wattageStepper"
    const val SAVE_BUTTON = "saveButton"
    const val OTHER_WATTAGE_STEPPER = "otherWattageStepper"
    const val OTHER_WATTAGE_SAVE_BUTTON = "otherWattageSaveButton"

    fun boxWatts(watts: Int) = "boxWatts-$watts"

    fun keypadDigit(digit: Int) = "keypad-$digit"

    fun stepperDecrement(stepper: String) = "$stepper-decrement"

    fun stepperIncrement(stepper: String) = "$stepper-increment"
}
