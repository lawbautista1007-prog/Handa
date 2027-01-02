package com.teamname.handa.domain.usecase

import com.teamname.handa.domain.model.Alert
import com.teamname.handa.domain.repository.AlertRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetAlertUseCase @Inject constructor(
    private val repository: AlertRepository
) {
    operator fun invoke(id: String): Flow<Alert?> = repository.observeAlert(id)
}

class MarkAlertReadUseCase @Inject constructor(
    private val repository: AlertRepository
) {
    suspend operator fun invoke(id: String) = repository.markRead(id)
}
