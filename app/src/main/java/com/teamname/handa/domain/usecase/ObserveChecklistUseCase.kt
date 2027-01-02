package com.teamname.handa.domain.usecase

import com.teamname.handa.domain.model.ChecklistItem
import com.teamname.handa.domain.repository.ChecklistRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveChecklistUseCase @Inject constructor(
    private val repository: ChecklistRepository
) {
    operator fun invoke(): Flow<List<ChecklistItem>> = repository.observeChecklist()
}

class ToggleChecklistItemUseCase @Inject constructor(
    private val repository: ChecklistRepository
) {
    suspend operator fun invoke(id: Int, isChecked: Boolean) = repository.toggleItem(id, isChecked)
}
