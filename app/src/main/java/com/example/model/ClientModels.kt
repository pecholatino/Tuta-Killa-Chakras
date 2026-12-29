package com.example.model

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ClientRecord(
  val id: String,
  val fullName: String,
  val idNumber: String = "",
  val phone: String = "",
  val email: String = "",
  val consultationReason: String = "",
  val recommendedPlan: String = "",
  val notes: String = "",
  val registeredAtMillis: Long = System.currentTimeMillis(),
  val updatedAtMillis: Long = System.currentTimeMillis(),
) {
  fun formattedDate(): String =
    runCatching {
      SimpleDateFormat("dd/MM/yyyy", Locale("es", "ES")).format(Date(registeredAtMillis))
    }.getOrDefault("")

  fun normalizedWhatsAppPhone(): String =
    phone.filter { it.isDigit() }

  fun displaySummaryForQr(downloadUrl: String, activePlanHint: String = ""): String =
    buildString {
      appendLine("TUTA KILLA CHAKRAS · FICHA DE CONSULTANTE")
      appendLine("Nombre: $fullName")
      if (idNumber.isNotBlank()) appendLine("Cédula/ID: $idNumber")
      if (phone.isNotBlank()) appendLine("Teléfono: $phone")
      if (email.isNotBlank()) appendLine("Correo: $email")
      val effectivePlan = recommendedPlan.ifBlank { activePlanHint }
      if (effectivePlan.isNotBlank()) appendLine("Plan recomendado: $effectivePlan")
      if (consultationReason.isNotBlank()) appendLine("Objetivo: $consultationReason")
      if (notes.isNotBlank()) appendLine("Observaciones: $notes")
      if (downloadUrl.isNotBlank()) {
        appendLine()
        append("Descargar app: $downloadUrl")
      }
    }.trim()

  fun shareableMessage(downloadUrl: String, activePlanHint: String = ""): String =
    buildString {
      appendLine("🌙 Hola $fullName, te comparto tu acceso y plan de bienestar en TUTA KILLA CHAKRAS:")
      if (idNumber.isNotBlank()) appendLine("• Cédula/ID: $idNumber")
      val effectivePlan = recommendedPlan.ifBlank { activePlanHint }
      if (effectivePlan.isNotBlank()) appendLine("• Plan recomendado: $effectivePlan")
      if (consultationReason.isNotBlank()) appendLine("• Objetivo: $consultationReason")
      if (notes.isNotBlank()) appendLine("• Notas: $notes")
      if (downloadUrl.isNotBlank()) {
        appendLine()
        appendLine("📲 Descarga la app aquí (7 días gratis):")
        append(downloadUrl)
      }
    }.trim()
}

object ClientPlanSuggestions {
  val options =
    listOf(
      "Sueño Profundo (30 min)",
      "Antiestrés y Calma",
      "Armonización Vital · 7 Chakras",
      "528 Hz · Amor y Reparación",
      "432 Hz · Paz Natural",
      "Bienestar y Enfoque",
      "Mantras y Voz Guiada",
    )
}
