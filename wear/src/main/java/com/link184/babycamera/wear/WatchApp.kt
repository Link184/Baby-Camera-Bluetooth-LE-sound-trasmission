package com.link184.babycamera.wear

import android.app.Application
import kotlinx.coroutines.MainScope

/**
 * Holds the [PhoneLink] for the whole process, so it outlives the screen: with the sound on,
 * [SoundService] keeps it playing after the watch goes back to its watch face or turns its screen off.
 */
class WatchApp : Application() {
    val phone: PhoneLink by lazy { PhoneLink(this, MainScope()) }
}
