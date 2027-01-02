package com.teamname.handa.domain.usecase

import com.teamname.handa.domain.model.Alert
import com.teamname.handa.domain.repository.AlertRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/** Past alerts, newest first. Served from Room, so they open without a connection. */
class ObserveAlertsUseCase @Inject constructor(
    private val repository: AlertRepository
) {
    operator fun invoke(): Flow<List<Alert>> =
        repository.observeAlerts().map { list -> list.sortedByDescending { it.receivedAt } }
}
