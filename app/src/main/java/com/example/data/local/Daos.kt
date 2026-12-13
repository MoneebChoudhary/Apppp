package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users ORDER BY role ASC")
    fun observeAllUsers(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users")
    suspend fun getAllUsersOnce(): List<UserEntity>

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: String): UserEntity?

    @Query("SELECT * FROM users WHERE phoneNumber = :phone AND passwordHash = :password LIMIT 1")
    suspend fun authenticate(phone: String, password: String): UserEntity?

    @Query("SELECT * FROM users WHERE phoneNumber = :phone LIMIT 1")
    suspend fun getByPhone(phone: String): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(users: List<UserEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(user: UserEntity)
}

@Dao
interface ComplaintDao {
    @Query("SELECT * FROM complaints ORDER BY updatedAt DESC")
    fun observeAllComplaints(): Flow<List<ComplaintEntity>>

    @Query("SELECT * FROM complaints WHERE trackingId = :trackingId LIMIT 1")
    fun observeByTrackingId(trackingId: String): Flow<ComplaintEntity?>

    @Query("SELECT * FROM complaints WHERE trackingId = :trackingId LIMIT 1")
    suspend fun getByTrackingId(trackingId: String): ComplaintEntity?

    @Query("SELECT COUNT(*) FROM complaints")
    suspend fun countComplaints(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(complaints: List<ComplaintEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(complaint: ComplaintEntity)

    @Update
    suspend fun update(complaint: ComplaintEntity)

    @Query("SELECT * FROM complaint_timeline WHERE trackingId = :trackingId ORDER BY timestamp ASC")
    fun observeTimeline(trackingId: String): Flow<List<ComplaintTimelineEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTimeline(entry: ComplaintTimelineEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTimelineAll(entries: List<ComplaintTimelineEntity>)
}

@Dao
interface TheftDao {
    @Query("SELECT * FROM theft_reports ORDER BY updatedAt DESC")
    fun observeAllTheftReports(): Flow<List<TheftReportEntity>>

    @Query("SELECT * FROM theft_reports WHERE caseId = :caseId LIMIT 1")
    fun observeByCaseId(caseId: String): Flow<TheftReportEntity?>

    @Query("SELECT * FROM theft_reports WHERE caseId = :caseId LIMIT 1")
    suspend fun getByCaseId(caseId: String): TheftReportEntity?

    @Query("SELECT COUNT(*) FROM theft_reports")
    suspend fun countTheftReports(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(reports: List<TheftReportEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(report: TheftReportEntity)

    @Update
    suspend fun update(report: TheftReportEntity)

    @Query("SELECT * FROM theft_timeline WHERE caseId = :caseId ORDER BY timestamp ASC")
    fun observeTimeline(caseId: String): Flow<List<TheftTimelineEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTimeline(entry: TheftTimelineEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTimelineAll(entries: List<TheftTimelineEntity>)

    @Query("SELECT * FROM sightings ORDER BY createdAt DESC")
    fun observeAllSightings(): Flow<List<SightingEntity>>

    @Query("SELECT * FROM sightings WHERE theftCaseId = :caseId ORDER BY createdAt DESC")
    fun observeSightingsForCase(caseId: String): Flow<List<SightingEntity>>

    @Query("SELECT * FROM sightings WHERE id = :id LIMIT 1")
    suspend fun getSightingById(id: Long): SightingEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSighting(sighting: SightingEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSightingsAll(sightings: List<SightingEntity>)

    @Update
    suspend fun updateSighting(sighting: SightingEntity)
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(notification: NotificationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(notifications: List<NotificationEntity>)

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markRead(id: Long)

    @Query("UPDATE notifications SET isRead = 1")
    suspend fun markAllRead()
}

@Dao
interface AuditLogDao {
    @Query("SELECT * FROM audit_logs ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<AuditLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: AuditLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(logs: List<AuditLogEntity>)
}
