package com.tookmymeds.app

object Config {
    /** The hour (0-23, phone time) at which the circle turns red again. */
    const val RESET_HOUR = 4

    const val RED = 0xFFE5484D.toInt()
    const val GREEN = 0xFF30A46C.toInt()

    /** Where new builds of the app are published. */
    const val RELEASES = "https://github.com/JustynaDorsz/TookMyMeds/releases/latest/download/"
}
