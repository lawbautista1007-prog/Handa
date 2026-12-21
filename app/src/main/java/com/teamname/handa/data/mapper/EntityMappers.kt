package com.teamname.handa.data.mapper

import com.teamname.handa.data.local.entity.AlertEntity
import com.teamname.handa.data.local.entity.ChecklistItemEntity
import com.teamname.handa.data.local.entity.EvacuationCenterEntity
import com.teamname.handa.data.local.entity.HotlineEntity
import com.teamname.handa.data.local.entity.IncidentReportEntity
import com.teamname.handa.domain.model.Alert
import com.teamname.handa.domain.model.AlertSeverity
import com.teamname.handa.domain.model.AlertType
import com.teamname.handa.domain.model.ChecklistItem
import com.teamname.handa.domain.model.EvacuationCenter
import com.teamname.handa.domain.model.Hotline
import com.teamname.handa.domain.model.IncidentReport
import com.teamname.handa.domain.model.ReportCategory
import com.teamname.handa.domain.model.ReportStatus
import com.teamname.handa.domain.model.SyncStatus

// Entity -> domain

fun EvacuationCenterEntity.toDomain() = EvacuationCenter(
    id = id,
    name = name,
    address = address,
    capacity = capacity,
    currentOccupancy = currentOccupancy,
    contactNumber = contactNumber,
    barangayId = barangayId,
    latitude = latitude,
    longitude = longitude,
    updatedAt = updatedAt
)

fun HotlineEntity.toDomain() = Hotline(
    id = id,
    barangayId = barangayId,
    label = label,
    number = number,
    category = category,
    updatedAt = updatedAt
)

fun AlertEntity.toDomain() = Alert(
    id = id,
    barangayId = barangayId,
    type = AlertType.fromRaw(type),
    title = title,
    message = message,
    severity = AlertSeverity.fromRaw(severity),
    receivedAt = receivedAt,
    isRead = isRead
)

fun IncidentReportEntity.toDomain() = IncidentReport(
    id = id,
    ownerId = ownerId,
    barangayId = barangayId,
    category = ReportCategory.fromRaw(category),
    description = description,
    latitude = latitude,
    longitude = longitude,
    photoLocalPath = photoLocalPath,
    photoRemoteUrl = photoRemoteUrl,
    status = ReportStatus.fromRaw(status),
    createdAt = createdAt,
    updatedAt = updatedAt,
    syncStatus = runCatching { SyncStatus.valueOf(syncStatus) }.getOrDefault(SyncStatus.PENDING_UPLOAD)
)

fun ChecklistItemEntity.toDomain() = ChecklistItem(
    id = id,
    label = label,
    category = category,
    isChecked = isChecked
)

// Domain -> entity

fun EvacuationCenter.toEntity() = EvacuationCenterEntity(
    id = id,
    barangayId = barangayId,
    name = name,
    address = address,
    latitude = latitude,
    longitude = longitude,
    capacity = capacity,
    currentOccupancy = currentOccupancy,
    contactNumber = contactNumber,
    updatedAt = updatedAt
)

fun Hotline.toEntity() = HotlineEntity(
    id = id,
    barangayId = barangayId,
    label = label,
    number = number,
    category = category,
    updatedAt = updatedAt
)

fun Alert.toEntity() = AlertEntity(
    id = id,
    barangayId = barangayId,
    type = type.raw,
    title = title,
    message = message,
    severity = severity.raw,
    receivedAt = receivedAt,
    isRead = isRead
)

fun IncidentReport.toEntity() = IncidentReportEntity(
    id = id,
    ownerId = ownerId,
    barangayId = barangayId,
    category = category.name,
    description = description,
    latitude = latitude,
    longitude = longitude,
    photoLocalPath = photoLocalPath,
    photoRemoteUrl = photoRemoteUrl,
    status = status.name,
    createdAt = createdAt,
    updatedAt = updatedAt,
    syncStatus = syncStatus.name
)
