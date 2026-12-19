package com.example.nukemath.logic

/**
 * The words that spoken times and box comparisons are built from.
 *
 * The app reads them from strings.xml (see `ResourceCookTimeWords`), so this file stays free of
 * Android and of user-facing text.
 */
interface CookTimeWords {
    /** A count of minutes, e.g. "1 minute" or "4 minutes". */
    fun minutes(count: Int): String

    /** A count of seconds, e.g. "1 second" or "38 seconds". */
    fun seconds(count: Int): String

    /** Both parts together, e.g. "4 minutes 38 seconds". */
    fun minutesAndSeconds(minutes: String, seconds: String): String

    /** e.g. "0:38 longer than the box". */
    fun longerThanBox(time: String): String

    /** e.g. "0:20 shorter than the box". */
    fun shorterThanBox(time: String): String

    /** "Same as the box". */
    fun sameAsBox(): String
}

/** Turns cook times in seconds into the text the app shows and TalkBack speaks. */
object CookTimeFormatter {
    /** Minutes and seconds as "M:SS", e.g. 278 → "4:38" and 695 → "11:35". Negative times show as "0:00". */
    fun format(seconds: Int): String {
        val clamped = maxOf(seconds, 0)
        val remainder = clamped % 60
        return "${clamped / 60}:" + (if (remainder < 10) "0" else "") + remainder
    }

    /** The time in words for TalkBack, e.g. 278 → "4 minutes 38 seconds". Negative times read as "0 seconds". */
    fun spoken(seconds: Int, words: CookTimeWords): String {
        val clamped = maxOf(seconds, 0)
        val minutes = clamped / 60
        val remainder = clamped % 60
        return when {
            minutes == 0 -> words.seconds(remainder)
            remainder == 0 -> words.minutes(minutes)
            else -> words.minutesAndSeconds(words.minutes(minutes), words.seconds(remainder))
        }
    }

    /**
     * How the cook time compares to the box: "0:38 longer than the box",
     * "0:20 shorter than the box" or "Same as the box".
     */
    fun comparison(cookSeconds: Int, boxSeconds: Int, words: CookTimeWords): String =
        compare(cookSeconds, boxSeconds, words, ::format)

    /** The comparison in words for TalkBack, e.g. "38 seconds longer than the box". */
    fun spokenComparison(cookSeconds: Int, boxSeconds: Int, words: CookTimeWords): String =
        compare(cookSeconds, boxSeconds, words) { spoken(it, words) }

    private fun compare(
        cookSeconds: Int,
        boxSeconds: Int,
        words: CookTimeWords,
        text: (Int) -> String,
    ): String {
        val difference = cookSeconds - boxSeconds
        return when {
            difference > 0 -> words.longerThanBox(text(difference))
            difference < 0 -> words.shorterThanBox(text(-difference))
            else -> words.sameAsBox()
        }
    }
}
