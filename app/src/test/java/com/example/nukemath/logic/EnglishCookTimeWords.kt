package com.example.nukemath.logic

/**
 * The English words from app/src/main/res/values/strings.xml, for JVM tests that can't read
 * Android resources. `CookTimeStringsTest` (androidTest) runs the same tables against the real
 * resources, so a difference between this file and strings.xml fails there.
 */
object EnglishCookTimeWords : CookTimeWords {
    override fun minutes(count: Int) = if (count == 1) "$count minute" else "$count minutes"

    override fun seconds(count: Int) = if (count == 1) "$count second" else "$count seconds"

    override fun minutesAndSeconds(minutes: String, seconds: String) = "$minutes $seconds"

    override fun longerThanBox(time: String) = "$time longer than the box"

    override fun shorterThanBox(time: String) = "$time shorter than the box"

    override fun sameAsBox() = "Same as the box"
}
