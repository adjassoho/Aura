package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "scanned_contacts")
data class ScannedContact(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val title: String,
    val mtnNumber: String,
    val moovNumber: String,
    val celtiisNumber: String,
    val whatsapp: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Dao
interface ScannedContactDao {
    @Query("SELECT * FROM scanned_contacts ORDER BY timestamp DESC")
    fun getAllContacts(): Flow<List<ScannedContact>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContact(contact: ScannedContact)

    @Delete
    suspend fun deleteContact(contact: ScannedContact)
    
    @Query("SELECT * FROM scanned_contacts WHERE id = :id")
    suspend fun getContactById(id: Int): ScannedContact?
}

@Database(entities = [ScannedContact::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun scannedContactDao(): ScannedContactDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "aura_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
