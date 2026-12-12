package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

object DateUtils {
  private val ptBrLocale = Locale("pt", "BR")

  fun todayEpochDay(): Long {
    val cal = Calendar.getInstance()
    cal.set(Calendar.HOUR_OF_DAY, 12)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    return millisToEpochDay(cal.timeInMillis)
  }

  fun millisToEpochDay(utcOrLocalMillis: Long): Long {
    val cal = Calendar.getInstance()
    cal.timeInMillis = utcOrLocalMillis
    val year = cal.get(Calendar.YEAR)
    val month = cal.get(Calendar.MONTH)
    val day = cal.get(Calendar.DAY_OF_MONTH)
    return ymdToEpochDay(year, month, day)
  }

  /**
   * Converts DatePicker UTC midnight millis (Material3 DatePicker returns UTC midnight)
   * into an unambiguous local calendar epochDay.
   */
  fun utcPickerMillisToEpochDay(utcMillis: Long): Long {
    val utcCal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
    utcCal.timeInMillis = utcMillis
    return ymdToEpochDay(
      utcCal.get(Calendar.YEAR),
      utcCal.get(Calendar.MONTH),
      utcCal.get(Calendar.DAY_OF_MONTH),
    )
  }

  fun epochDayToUtcPickerMillis(epochDay: Long): Long {
    val (y, m, d) = epochDayToYmd(epochDay)
    val utcCal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
    utcCal.clear()
    utcCal.set(y, m, d, 0, 0, 0)
    return utcCal.timeInMillis
  }

  fun ymdToEpochDay(year: Int, monthZeroBased: Int, dayOfMonth: Int): Long {
    val utcCal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
    utcCal.clear()
    utcCal.set(year, monthZeroBased, dayOfMonth, 12, 0, 0)
    return TimeUnit.MILLISECONDS.toDays(utcCal.timeInMillis)
  }

  fun epochDayToYmd(epochDay: Long): Triple<Int, Int, Int> {
    val utcCal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
    utcCal.timeInMillis = TimeUnit.DAYS.toMillis(epochDay) + TimeUnit.HOURS.toMillis(12)
    return Triple(
      utcCal.get(Calendar.YEAR),
      utcCal.get(Calendar.MONTH),
      utcCal.get(Calendar.DAY_OF_MONTH),
    )
  }

  fun formatShortDate(epochDay: Long): String {
    val (y, m, d) = epochDayToYmd(epochDay)
    val cal = Calendar.getInstance()
    cal.set(y, m, d, 12, 0, 0)
    return SimpleDateFormat("dd/MM", ptBrLocale).format(cal.time)
  }

  fun formatFullDate(epochDay: Long): String {
    val (y, m, d) = epochDayToYmd(epochDay)
    val cal = Calendar.getInstance()
    cal.set(y, m, d, 12, 0, 0)
    return SimpleDateFormat("EEE, dd 'de' MMM", ptBrLocale)
      .format(cal.time)
      .replaceFirstChar { if (it.isLowerCase()) it.titlecase(ptBrLocale) else it.toString() }
  }

  fun formatRelativeBadge(epochDay: Long, isDone: Boolean): String {
    if (isDone) return "Concluído"
    val diff = epochDay - todayEpochDay()
    return when {
      diff < -1 -> "Atrasado (${-diff}d)"
      diff == -1L -> "Ontem"
      diff == 0L -> "Hoje"
      diff == 1L -> "Amanhã"
      diff in 2..7 -> "Em ${diff} dias"
      else -> formatShortDate(epochDay)
    }
  }

  fun formatTodayHeader(): String {
    val cal = Calendar.getInstance()
    val raw = SimpleDateFormat("EEEE, dd 'de' MMMM", ptBrLocale).format(cal.time)
    return raw.replaceFirstChar { if (it.isLowerCase()) it.titlecase(ptBrLocale) else it.toString() }
  }

  fun currentSchoolDayOfWeek(): Int {
    val cal = Calendar.getInstance()
    return when (cal.get(Calendar.DAY_OF_WEEK)) {
      Calendar.MONDAY -> 1
      Calendar.TUESDAY -> 2
      Calendar.WEDNESDAY -> 3
      Calendar.THURSDAY -> 4
      Calendar.FRIDAY -> 5
      Calendar.SATURDAY -> 6
      else -> 1
    }
  }

  fun dayOfWeekShort(day: Int): String =
    when (day) {
      1 -> "Seg"
      2 -> "Ter"
      3 -> "Qua"
      4 -> "Qui"
      5 -> "Sex"
      6 -> "Sáb"
      else -> "Seg"
    }

  fun dayOfWeekFull(day: Int): String =
    when (day) {
      1 -> "Segunda-feira"
      2 -> "Terça-feira"
      3 -> "Quarta-feira"
      4 -> "Quinta-feira"
      5 -> "Sexta-feira"
      6 -> "Sábado"
      else -> "Segunda-feira"
    }

  fun formatTimestamp(millis: Long): String {
    val cal = Calendar.getInstance()
    cal.timeInMillis = millis
    return SimpleDateFormat("dd/MM/yyyy 'às' HH:mm", ptBrLocale).format(cal.time)
  }
}
