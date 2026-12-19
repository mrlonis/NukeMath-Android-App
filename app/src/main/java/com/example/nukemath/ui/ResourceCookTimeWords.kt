package com.example.nukemath.ui

import android.content.res.Resources
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalResources
import com.example.nukemath.R
import com.example.nukemath.logic.CookTimeWords

/** [CookTimeWords] from strings.xml. */
class ResourceCookTimeWords(private val resources: Resources) : CookTimeWords {
    override fun minutes(count: Int): String = resources.getQuantityString(R.plurals.minutes, count, count)

    override fun seconds(count: Int): String = resources.getQuantityString(R.plurals.seconds, count, count)

    override fun minutesAndSeconds(minutes: String, seconds: String): String =
        resources.getString(R.string.minutes_and_seconds, minutes, seconds)

    override fun longerThanBox(time: String): String = resources.getString(R.string.longer_than_box, time)

    override fun shorterThanBox(time: String): String = resources.getString(R.string.shorter_than_box, time)

    override fun sameAsBox(): String = resources.getString(R.string.same_as_box)
}

@Composable
fun rememberCookTimeWords(): CookTimeWords {
    val resources = LocalResources.current
    return remember(resources) { ResourceCookTimeWords(resources) }
}
