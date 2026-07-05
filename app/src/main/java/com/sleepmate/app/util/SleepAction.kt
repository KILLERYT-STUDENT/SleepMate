package com.sleepmate.app.util

/**
 * Defines the action to perform when the sleep timer finishes.
 */
enum class SleepAction(val displayName: String, val description: String) {
    ONLY_MUSIC(
        displayName = "Only Off Music",
        description = "Stops music playback when timer ends"
    ),
    ONLY_PHONE(
        displayName = "Only Off Phone",
        description = "Locks phone screen when timer ends"
    ),
    OFF_BOTH(
        displayName = "Off Both",
        description = "Stops music and locks phone when timer ends"
    )
}
