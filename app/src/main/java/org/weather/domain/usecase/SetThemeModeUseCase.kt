package org.weather.domain.usecase

import javax.inject.Inject
import org.weather.domain.model.ThemeMode
import org.weather.domain.repository.SettingsRepository

class SetThemeModeUseCase @Inject constructor(
    private val repository: SettingsRepository,
) {
    suspend operator fun invoke(mode: ThemeMode) {
        repository.setThemeMode(mode)
    }
}
