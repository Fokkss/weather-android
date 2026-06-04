package org.weather.domain.usecase

import javax.inject.Inject
import org.weather.domain.model.TemperatureUnit
import org.weather.domain.repository.SettingsRepository

class SetTemperatureUnitUseCase @Inject constructor(
    private val repository: SettingsRepository,
) {
    suspend operator fun invoke(unit: TemperatureUnit) {
        repository.setTemperatureUnit(unit)
    }
}
