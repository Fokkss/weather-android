package org.weather.domain.usecase

import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import org.weather.domain.model.AppSettings
import org.weather.domain.repository.SettingsRepository

class ObserveSettingsUseCase @Inject constructor(
    private val repository: SettingsRepository,
) {
    operator fun invoke(): Flow<AppSettings> = repository.observeSettings()
}
