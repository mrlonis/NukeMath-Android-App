package com.example.nukemath.logic

/** The wattages the app offers and the limits of the wattage stepper. */
object Wattage {
    /** The "Box says" chips. Any other box wattage goes through Other. */
    val boxPresets: List<Int> = listOf(700, 800, 900, 1000, 1100, 1200)

    /** The box wattage before the user picks one. */
    const val DEFAULT_BOX_WATTS = 1100

    /** Where the microwave stepper starts before the user has saved a wattage. Not saved until they tap Save. */
    const val DEFAULT_MICROWAVE_WATTS = 1000

    /** The stepper goes from 500 W to 1500 W in 50 W steps, as in the iOS app. */
    const val MIN_WATTS = 500
    const val MAX_WATTS = 1500
    const val STEP_WATTS = 50

    /** One step up, no higher than [MAX_WATTS]. */
    fun increment(watts: Int): Int = minOf(watts + STEP_WATTS, MAX_WATTS)

    /** One step down, no lower than [MIN_WATTS]. */
    fun decrement(watts: Int): Int = maxOf(watts - STEP_WATTS, MIN_WATTS)

    fun canIncrement(watts: Int): Boolean = watts < MAX_WATTS

    fun canDecrement(watts: Int): Boolean = watts > MIN_WATTS
}
