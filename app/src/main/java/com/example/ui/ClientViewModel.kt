package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.data.ClientRepository
import com.example.model.ClientRecord
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ClientViewModel(application: Application) : AndroidViewModel(application) {
  private val repository = ClientRepository(application)

  private val _clients = MutableStateFlow(repository.loadClients())
  val clients: StateFlow<List<ClientRecord>> = _clients.asStateFlow()

  private val _selectedClientId = MutableStateFlow(resolveValidSelectedId())
  val selectedClientId: StateFlow<String?> = _selectedClientId.asStateFlow()

  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  private val _recommendedPlanHint = MutableStateFlow("")
  val recommendedPlanHint: StateFlow<String> = _recommendedPlanHint.asStateFlow()

  private val _feedbackBanner = MutableStateFlow<String?>(null)
  val feedbackBanner: StateFlow<String?> = _feedbackBanner.asStateFlow()

  private fun resolveValidSelectedId(): String? {
    val saved = repository.loadSelectedClientId() ?: return null
    return saved.takeIf { id -> _clients.value.any { it.id == id } }
  }

  fun selectedClient(): ClientRecord? {
    val id = _selectedClientId.value ?: return null
    return _clients.value.firstOrNull { it.id == id }
  }

  fun setSearchQuery(query: String) {
    _searchQuery.value = query
  }

  fun setRecommendedPlanHint(hint: String) {
    _recommendedPlanHint.value = hint
  }

  fun selectClient(clientId: String?) {
    val validId = clientId?.takeIf { id -> _clients.value.any { it.id == id } }
    _selectedClientId.value = validId
    repository.saveSelectedClientId(validId)
  }

  fun saveClient(
    editingId: String?,
    fullName: String,
    idNumber: String,
    phone: String,
    email: String,
    consultationReason: String,
    recommendedPlan: String,
    notes: String,
  ): ClientRecord? {
    val cleanName = fullName.trim()
    if (cleanName.isBlank()) return null

    val now = System.currentTimeMillis()
    val record =
      ClientRecord(
        id = editingId?.takeIf { it.isNotBlank() } ?: "cli_${UUID.randomUUID().toString().take(12)}",
        fullName = cleanName,
        idNumber = idNumber.trim(),
        phone = phone.trim(),
        email = email.trim(),
        consultationReason = consultationReason.trim(),
        recommendedPlan = recommendedPlan.trim(),
        notes = notes.trim(),
        registeredAtMillis = now,
        updatedAtMillis = now,
      )

    val updatedList = repository.saveClient(record)
    _clients.value = updatedList
    selectClient(record.id)
    _feedbackBanner.value =
      if (editingId == null) "✅ Consultante \"$cleanName\" registrado y enlazado a QR."
      else "✅ Datos de \"$cleanName\" actualizados."
    return record
  }

  fun deleteClient(clientId: String) {
    val target = _clients.value.firstOrNull { it.id == clientId }
    val updated = repository.deleteClient(clientId)
    _clients.value = updated
    if (_selectedClientId.value == clientId) {
      val fallback = updated.firstOrNull()?.id
      _selectedClientId.value = fallback
      repository.saveSelectedClientId(fallback)
    }
    _feedbackBanner.value =
      if (target != null) "Registro de \"${target.fullName}\" eliminado."
      else "Consultante eliminado."
  }

  fun clearBanner() {
    _feedbackBanner.value = null
  }
}
