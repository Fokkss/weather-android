package org.weather.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.weather.domain.model.WeatherCodeMapper

class WeatherCodeMapperTest {
    @Test
    fun `clear sky code maps to dry clear condition`() {
        val condition = WeatherCodeMapper.fromCode(0)

        assertEquals("Ясно", condition.title)
        assertFalse(condition.hasPrecipitation)
    }

    @Test
    fun `rain code maps to precipitation condition`() {
        val condition = WeatherCodeMapper.fromCode(63)

        assertEquals("Дождь", condition.title)
        assertTrue(condition.hasPrecipitation)
    }
}
