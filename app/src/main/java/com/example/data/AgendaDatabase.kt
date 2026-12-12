package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
  entities =
    [
      SubjectEntity::class,
      ClassSlotEntity::class,
      AgendaItemEntity::class,
      StudyNoteEntity::class,
    ],
  version = 1,
  exportSchema = false,
)
@TypeConverters(AgendaConverters::class)
abstract class AgendaDatabase : RoomDatabase() {
  abstract fun agendaDao(): AgendaDao

  companion object {
    @Volatile private var INSTANCE: AgendaDatabase? = null

    fun getInstance(context: Context): AgendaDatabase {
      return INSTANCE
        ?: synchronized(this) {
          val instance =
            Room.databaseBuilder(
                context.applicationContext,
                AgendaDatabase::class.java,
                "agenda_escolar.db",
              )
              .build()
          INSTANCE = instance
          instance
        }
    }
  }
}
