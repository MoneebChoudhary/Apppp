package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.example.data.model.ComplaintCategory
import com.example.data.model.ComplaintStatusStage
import com.example.data.model.SightingVerificationStatus
import com.example.data.model.TheftCategory
import com.example.data.model.TheftStatusStage
import com.example.data.model.UserRole

class BwpTypeConverters {
    @TypeConverter fun fromRole(v: UserRole): String = v.name
    @TypeConverter fun toRole(v: String): UserRole = UserRole.valueOf(v)

    @TypeConverter fun fromComplaintCategory(v: ComplaintCategory): String = v.name
    @TypeConverter fun toComplaintCategory(v: String): ComplaintCategory = ComplaintCategory.valueOf(v)

    @TypeConverter fun fromComplaintStatus(v: ComplaintStatusStage): String = v.name
    @TypeConverter fun toComplaintStatus(v: String): ComplaintStatusStage = ComplaintStatusStage.valueOf(v)

    @TypeConverter fun fromTheftCategory(v: TheftCategory): String = v.name
    @TypeConverter fun toTheftCategory(v: String): TheftCategory = TheftCategory.valueOf(v)

    @TypeConverter fun fromTheftStatus(v: TheftStatusStage): String = v.name
    @TypeConverter fun toTheftStatus(v: String): TheftStatusStage = TheftStatusStage.valueOf(v)

    @TypeConverter fun fromSightingStatus(v: SightingVerificationStatus): String = v.name
    @TypeConverter fun toSightingStatus(v: String): SightingVerificationStatus = SightingVerificationStatus.valueOf(v)
}

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val fullName: String,
    val maskedCnic: String, // Always masked in demo storage, never stores real CNICs
    val phoneNumber: String,
    val passwordHash: String, // Demo simulation credential
    val role: UserRole,
    val departmentOrStation: String,
    val publicDisplayName: String,
    val isDemoAccount: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "complaints")
data class ComplaintEntity(
    @PrimaryKey val trackingId: String,
    val reporterUserId: String,
    val title: String,
    val category: ComplaintCategory,
    val description: String,
    val areaName: String,
    val latitude: Double,
    val longitude: Double,
    val status: ComplaintStatusStage,
    val assignedDepartment: String,
    val supervisorDisplayName: String,
    val workStartDate: String?,
    val estimatedCompletionDate: String?,
    val confirmedCompletionDate: String?,
    val progressPercent: Int,
    val latestUpdate: String,
    val beforePhotoUri: String?,
    val afterPhotoUri: String?,
    val createdAt: Long,
    val updatedAt: Long,
    val isDemoRecord: Boolean = true
)

@Entity(tableName = "complaint_timeline")
data class ComplaintTimelineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val trackingId: String,
    val stage: ComplaintStatusStage,
    val note: String,
    val actorDisplay: String,
    val timestamp: Long
)

@Entity(tableName = "theft_reports")
data class TheftReportEntity(
    @PrimaryKey val caseId: String,
    val victimUserId: String,
    val victimFullNamePrivate: String,
    val victimPhonePrivate: String,
    val altContactPrivate: String,
    val cnicVerifiedDemo: Boolean,
    val submittedFromBorrowedDevice: Boolean,
    val category: TheftCategory,
    val itemTitle: String,
    val theftDateTimeDisplay: String,
    val lastKnownArea: String,
    val lastKnownLandmarkPrivate: String,
    val latitude: Double,
    val longitude: Double,
    val incidentDescription: String,
    val photoUri: String?,
    val evidenceNotes: String,
    val witnessInfoPrivate: String,
    val policeStation: String,
    val existingFirNumber: String,
    // Mobile-specific fields
    val mobileBrand: String = "",
    val mobileModel: String = "",
    val itemColor: String = "",
    val imei1: String = "",
    val imei2: String = "",
    val simNumberPrivate: String = "",
    val serialNumber: String = "",
    val identifyingMarks: String = "",
    // Vehicle-specific fields
    val vehicleType: String = "",
    val vehicleMakeModel: String = "",
    val registrationNumber: String = "",
    val modelYear: String = "",
    val chassisNumber: String = "",
    val engineNumber: String = "",
    // Police tracking & status
    val status: TheftStatusStage,
    val isOfficiallyVerified: Boolean,
    val isFlagged: Boolean = false,
    val assignedOfficerId: String?,
    val assignedOfficerName: String?,
    val privateInvestigationNotes: String = "",
    val recoveredPhotoUri: String? = null,
    val latestPublicUpdate: String,
    val createdAt: Long,
    val updatedAt: Long,
    val isDemoRecord: Boolean = true
)

@Entity(tableName = "theft_timeline")
data class TheftTimelineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val caseId: String,
    val stage: TheftStatusStage,
    val note: String,
    val actorDisplay: String,
    val isOfficialAction: Boolean,
    val timestamp: Long
)

@Entity(tableName = "sightings")
data class SightingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val theftCaseId: String,
    val reporterUserId: String,
    val observedArea: String,
    val latitude: Double,
    val longitude: Double,
    val observedDateTime: String,
    val description: String,
    val photoUri: String?,
    val verificationStatus: SightingVerificationStatus,
    val officerNote: String = "",
    val createdAt: Long
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val targetUserId: String?, // null = broadcast alert to all citizens
    val title: String,
    val message: String,
    val categoryTag: String, // "CIVIC", "THEFT", "ALERT"
    val referenceId: String?,
    val isRead: Boolean = false,
    val createdAt: Long
)

@Entity(tableName = "audit_logs")
data class AuditLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val actorUserId: String,
    val actorName: String,
    val actorRole: UserRole,
    val action: String,
    val targetId: String,
    val details: String,
    val timestamp: Long
)
