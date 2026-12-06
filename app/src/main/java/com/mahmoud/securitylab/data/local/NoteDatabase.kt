package com.mahmoud.securitylab.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "secret_notes")
data class SecretNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Dao
interface SecretNoteDao {
    @Query("SELECT * FROM secret_notes ORDER BY createdAt DESC")
    fun observeNotes(): Flow<List<SecretNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: SecretNoteEntity)

    @Query("DELETE FROM secret_notes")
    suspend fun clearAll()
}

/**
 * ⚠️ STAGE 0 VULNERABILITY (Session 4):
 * Plain unencrypted Room SQLite database (`notes_plain.db`).
 * Open Android Studio -> App Inspection -> Database Inspector (or Device Explorer)
 * to inspect every saved secret note in plain text!
 *
 * In Stage 4 we will encrypt this with SQLCipher + Android Keystore passphrase.
 */
@Database(entities = [SecretNoteEntity::class], version = 1, exportSchema = false)
abstract class NoteDatabase : RoomDatabase() {
    abstract fun noteDao(): SecretNoteDao

    companion object {
        @Volatile
        private var INSTANCE: NoteDatabase? = null

        fun getInstance(context: Context): NoteDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NoteDatabase::class.java,
                    "notes_plain.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
