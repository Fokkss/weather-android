package org.weather.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import org.weather.domain.model.TemperatureUnit
import org.weather.ui.format.temperatureText

class TemperatureFormatTest {
    @Test
    fun `formats celsius fahrenheit and kelvin`() {
        assertEquals("0°C", 0.0.temperatureText(TemperatureUnit.Celsius))
        assertEquals("32°F", 0.0.temperatureText(TemperatureUnit.Fahrenheit))
        assertEquals("273K", 0.0.temperatureText(TemperatureUnit.Kelvin))
    }
}
