package com.example.nukemath.logic

/**
 * The box time as typed on a timer-style keypad, like the timer in Google's Clock app.
 *
 * Up to four digits fill from the right and read as MMSS: typing 1, 3, 0 gives 1m 30s, and
 * typing 5 next gives 13m 05s.
 *
 * Seconds of 60 or more are allowed, because typing a time like 9:05 (9, 0, 5) passes through
 * "0m 90s" on the way. As in Google Clock, they count as extra minutes: 0m 90s is 1:30.
 * The total can't go past [MAX_TOTAL_SECONDS] (59:59). Any entry of three digits or fewer is at
 * most 9m 99s (10:39), so only a fourth digit can go past it, and that digit is refused.
 *
 * @property digits What was typed, with no leading zeros. Empty means 0m 00s.
 * @property replacesOnNextDigit True for the starting time: the next digit typed starts a new
 *   entry instead of being added to this one.
 */
data class BoxTimeEntry(
    val digits: String = "",
    val replacesOnNextDigit: Boolean = false,
) {
    init {
        require(digits.length <= MAX_DIGITS) { "At most $MAX_DIGITS digits: $digits" }
        require(digits.all { it in '0'..'9' }) { "Digits only: $digits" }
        require(!digits.startsWith('0')) { "No leading zeros: $digits" }
    }

    private val padded: String get() = digits.padStart(MAX_DIGITS, '0')

    /** The minutes as typed, 0–99. */
    val minutes: Int get() = padded.take(2).toInt()

    /** The seconds as typed, 0–99. */
    val seconds: Int get() = padded.takeLast(2).toInt()

    /** The box time in seconds, with typed seconds over 59 counted as extra minutes. */
    val totalSeconds: Int get() = minutes * 60 + seconds

    /** How many of the four digit places were typed. The rest show as placeholder zeros. */
    val typedDigitCount: Int get() = digits.length

    /** The minutes for display, with no leading zero: "1" in 1m 30s, "13" in 13m 05s. */
    val minutesText: String get() = minutes.toString()

    /** The seconds for display, always two digits: "30" in 1m 30s, "05" in 13m 05s. */
    val secondsText: String get() = padded.takeLast(2)

    /** The entry after typing [digit], or this same entry if the digit can't be added. */
    fun type(digit: Int): BoxTimeEntry {
        require(digit in 0..9) { "Not a digit: $digit" }
        val start = if (replacesOnNextDigit) "" else digits
        // A zero typed first is a leading zero, so it adds nothing.
        val typed = (start + digit).trimStart('0')
        if (typed.length > MAX_DIGITS) return this
        val next = BoxTimeEntry(typed)
        return if (next.totalSeconds <= MAX_TOTAL_SECONDS) next else this
    }

    /** False when typing [digit] would change nothing, so its key can be disabled. */
    fun canType(digit: Int): Boolean = type(digit) != this

    /** The entry without the last digit typed. */
    fun backspace(): BoxTimeEntry = BoxTimeEntry(digits.dropLast(1))

    /** False when there's nothing to delete. */
    val canBackspace: Boolean get() = digits.isNotEmpty()

    /** An empty entry, 0m 00s. */
    fun clear(): BoxTimeEntry = BoxTimeEntry()

    /** False when the entry is already empty. */
    val canClear: Boolean get() = this != BoxTimeEntry()

    companion object {
        /** MMSS. */
        const val MAX_DIGITS = 4

        /** 59:59, the longest box time. */
        const val MAX_TOTAL_SECONDS = 59 * 60 + 59

        /** The time the keypad starts at, 4:00, as in the iOS app. The first digit typed replaces it. */
        val Default = BoxTimeEntry(digits = "400", replacesOnNextDigit = true)
    }
}
