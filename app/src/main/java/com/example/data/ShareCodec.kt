package com.example.data

import android.util.Base64
import com.squareup.moshi.Moshi
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream

object ShareCodec {
  private const val PREFIX = "AGENDA1:"
  private val moshi: Moshi = Moshi.Builder().build()
  private val adapter = moshi.adapter(AgendaShareBundle::class.java)

  fun encode(bundle: AgendaShareBundle): String {
    val json = adapter.toJson(bundle)
    val bos = ByteArrayOutputStream()
    GZIPOutputStream(bos).use { gzip ->
      gzip.write(json.toByteArray(Charsets.UTF_8))
    }
    val compressed = bos.toByteArray()
    val encoded = Base64.encodeToString(compressed, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
    return "$PREFIX$encoded"
  }

  fun decode(rawInput: String): Result<AgendaShareBundle> {
    val trimmed = rawInput.trim().replace("\\s+".toRegex(), "")
    if (trimmed.isEmpty()) {
      return Result.failure(IllegalArgumentException("Cole um código de agenda primeiro."))
    }

    // Extract code even if user pasted extra WhatsApp message text around it
    val idx = trimmed.indexOf(PREFIX)
    if (idx == -1) {
      return Result.failure(
        IllegalArgumentException("Código inválido. O código deve começar com \"$PREFIX\".")
      )
    }

    val payload = trimmed.substring(idx + PREFIX.length)
    return runCatching {
      val compressed = Base64.decode(payload, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
      val jsonBytes =
        GZIPInputStream(ByteArrayInputStream(compressed)).use { gzip ->
          gzip.readBytes()
        }
      val json = String(jsonBytes, Charsets.UTF_8)
      val bundle =
        adapter.fromJson(json)
          ?: throw IllegalArgumentException("Não foi possível ler os dados do código.")
      if (
        bundle.agendaItems.isEmpty() &&
          bundle.subjects.isEmpty() &&
          bundle.notes.isEmpty()
      ) {
        throw IllegalArgumentException("Este código não contém provas, matérias ou anotações.")
      }
      bundle
    }.recoverCatching { err ->
      throw IllegalArgumentException(
        err.message?.takeIf { it.contains("código", ignoreCase = true) || it.contains("dados", ignoreCase = true) }
          ?: "Código corrompido ou incompleto. Copie o código inteiro novamente."
      )
    }
  }
}
