package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        UserEntity::class,
        ComplaintEntity::class,
        ComplaintTimelineEntity::class,
        TheftReportEntity::class,
        TheftTimelineEntity::class,
        SightingEntity::class,
        NotificationEntity::class,
        AuditLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(BwpTypeConverters::class)
abstract class BwpDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun complaintDao(): ComplaintDao
    abstract fun theftDao(): TheftDao
    abstract fun notificationDao(): NotificationDao
    abstract fun auditLogDao(): AuditLogDao

    companion object {
        @Volatile
        private var INSTANCE: BwpDatabase? = null

        fun getInstance(context: Context): BwpDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    BwpDatabase::class.java,
                    "bwp_saaf_shehar_demo.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
