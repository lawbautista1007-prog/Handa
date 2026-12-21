package com.teamname.handa.domain.model

/** One item of the offline emergency go-bag checklist. */
data class ChecklistItem(
    val id: Int,
    val label: String,
    val category: String,
    val isChecked: Boolean = false
)
