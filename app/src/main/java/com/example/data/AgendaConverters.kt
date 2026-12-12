package com.example.data

import androidx.room.TypeConverter

class AgendaConverters {
  @TypeConverter
  fun fromAgendaItemType(value: AgendaItemType): String = value.name

  @TypeConverter
  fun toAgendaItemType(value: String): AgendaItemType =
    runCatching { AgendaItemType.valueOf(value) }.getOrDefault(AgendaItemType.TAREFA)

  @TypeConverter
  fun fromPriorityLevel(value: PriorityLevel): String = value.name

  @TypeConverter
  fun toPriorityLevel(value: String): PriorityLevel =
    runCatching { PriorityLevel.valueOf(value) }.getOrDefault(PriorityLevel.NORMAL)
}
