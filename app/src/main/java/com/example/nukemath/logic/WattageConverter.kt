package com.example.nukemath.logic

import kotlin.math.roundToInt

/** Converts a cook time printed for one microwave wattage into the time for another. */
object WattageConverter {
    /**
     * The cook time, in seconds, for a [myWatts] microwave, given the box's time at [boxWatts].
     *
     * `newSeconds = boxSeconds × (boxWatts ÷ myWatts)`, rounded to the nearest second.
     * A zero or negative box time gives 0. A zero or negative wattage on either side
     * can't be converted, so the box time comes back unchanged.
     *
     * Matches `WattageConverter.convert` in the iOS app for every input.
     */
    fun convert(boxSeconds: Int, boxWatts: Int, myWatts: Int): Int {
        if (boxSeconds <= 0) return 0
        if (boxWatts <= 0 || myWatts <= 0) return boxSeconds
        // Multiplying before dividing keeps the product exact, so a result that is exactly
        // half a second (3.5 s) rounds up instead of drifting to 3.4999… and rounding down.
        // Same operations in the same order as the iOS app, so the Double is identical.
        val seconds = boxSeconds.toDouble() * boxWatts.toDouble() / myWatts.toDouble()
        // roundToInt() rounds halves toward positive infinity. The value is always positive here,
        // so that matches Swift's rounded() (halves away from zero). Don't use kotlin.math.round():
        // it rounds halves to even and turns 12.5 into 12.
        return seconds.roundToInt()
    }
}
