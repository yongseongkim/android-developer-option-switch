package dev.local.devoptionstile

import org.junit.Assert.assertEquals
import org.junit.Test

class OptionTest {

    @Test
    fun turnOn_noSelection() {
        val result = settingsToWrite(on = true, selected = emptySet())

        assertEquals("development_settings_enabled", result.keys.first())
        assertEquals(
            mapOf("development_settings_enabled" to "1"),
            result,
        )
    }

    @Test
    fun turnOff_noSelection() {
        val result = settingsToWrite(on = false, selected = emptySet())

        assertEquals("development_settings_enabled", result.keys.first())
        assertEquals(
            mapOf("development_settings_enabled" to "0"),
            result,
        )
    }

    @Test
    fun turnOn_usbDebuggingOnly() {
        val result = settingsToWrite(on = true, selected = setOf(Option.USB_DEBUGGING))

        assertEquals("development_settings_enabled", result.keys.first())
        assertEquals(
            mapOf(
                "development_settings_enabled" to "1",
                "adb_enabled" to "1",
            ),
            result,
        )
    }

    @Test
    fun turnOff_usbDebuggingOnly() {
        val result = settingsToWrite(on = false, selected = setOf(Option.USB_DEBUGGING))

        assertEquals("development_settings_enabled", result.keys.first())
        assertEquals(
            mapOf(
                "development_settings_enabled" to "0",
                "adb_enabled" to "0",
            ),
            result,
        )
    }

    @Test
    fun turnOn_allOptions() {
        val result = settingsToWrite(on = true, selected = Option.entries.toSet())

        assertEquals("development_settings_enabled", result.keys.first())
        assertEquals(
            mapOf(
                "development_settings_enabled" to "1",
                "adb_enabled" to "1",
                "adb_wifi_enabled" to "1",
                "stay_on_while_plugged_in" to "15",
                "window_animation_scale" to "0",
                "transition_animation_scale" to "0",
                "animator_duration_scale" to "0",
            ),
            result,
        )
    }

    @Test
    fun turnOff_allOptions() {
        val result = settingsToWrite(on = false, selected = Option.entries.toSet())

        assertEquals("development_settings_enabled", result.keys.first())
        assertEquals(
            mapOf(
                "development_settings_enabled" to "0",
                "adb_enabled" to "0",
                "adb_wifi_enabled" to "0",
                "stay_on_while_plugged_in" to "0",
                "window_animation_scale" to "1",
                "transition_animation_scale" to "1",
                "animator_duration_scale" to "1",
            ),
            result,
        )
    }

    @Test
    fun defaultSelected_onlyUsbDebugging() {
        assertEquals(
            setOf(Option.USB_DEBUGGING),
            Option.entries.filter { it.defaultSelected }.toSet(),
        )
    }
}
