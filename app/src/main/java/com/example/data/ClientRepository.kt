package com.example.data

import android.content.Context
import com.example.model.ClientRecord
import org.json.JSONArray
import org.json.JSONObject

class ClientRepository(context: Context) {
  private val prefs =
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  companion object {
    private const val PREFS_NAME = "tuta_killa_clients_prefs"
    private const val KEY_CLIENTS = "registered_clients_json"
    private const val KEY_SELECTED_CLIENT_ID = "selected_client_id"
    private const val MAX_CLIENTS = 200
  }

  fun loadClients(): List<ClientRecord> {
    val raw = prefs.getString(KEY_CLIENTS, null).orEmpty()
    if (raw.isBlank()) return emptyList()
    return runCatching {
      val array = JSONArray(raw)
      buildList {
        for (i in 0 until array.length()) {
          val obj = array.optJSONObject(i) ?: continue
          val id = obj.optString("id", "").ifBlank { continue }
          val fullName = obj.optString("fullName", "").ifBlank { continue }
          val registeredAt = obj.optLong("registeredAtMillis", System.currentTimeMillis())
          add(
            ClientRecord(
              id = id,
              fullName = fullName,
              idNumber = obj.optString("idNumber", ""),
              phone = obj.optString("phone", ""),
              email = obj.optString("email", ""),
              consultationReason = obj.optString("consultationReason", ""),
              recommendedPlan = obj.optString("recommendedPlan", ""),
              notes = obj.optString("notes", ""),
              registeredAtMillis = registeredAt,
              updatedAtMillis = obj.optLong("updatedAtMillis", registeredAt),
            )
          )
        }
      }
    }.getOrDefault(emptyList())
  }

  fun saveClient(client: ClientRecord): List<ClientRecord> {
    val current = loadClients().toMutableList()
    val existingIndex = current.indexOfFirst { it.id == client.id }
    if (existingIndex >= 0) {
      val prev = current[existingIndex]
      current[existingIndex] =
        client.copy(
          registeredAtMillis = prev.registeredAtMillis,
          updatedAtMillis = System.currentTimeMillis(),
        )
    } else {
      current.add(0, client)
    }
    val trimmed = current.take(MAX_CLIENTS)
    persist(trimmed)
    return trimmed
  }

  fun deleteClient(clientId: String): List<ClientRecord> {
    val updated = loadClients().filterNot { it.id == clientId }
    persist(updated)
    if (loadSelectedClientId() == clientId) {
      saveSelectedClientId(updated.firstOrNull()?.id)
    }
    return updated
  }

  fun loadSelectedClientId(): String? =
    prefs.getString(KEY_SELECTED_CLIENT_ID, null)?.takeIf { it.isNotBlank() }

  fun saveSelectedClientId(clientId: String?) {
    prefs.edit().apply {
      if (clientId.isNullOrBlank()) remove(KEY_SELECTED_CLIENT_ID)
      else putString(KEY_SELECTED_CLIENT_ID, clientId)
    }.apply()
  }

  private fun persist(list: List<ClientRecord>) {
    val arr = JSONArray()
    for (c in list) {
      val obj =
        JSONObject()
          .put("id", c.id)
          .put("fullName", c.fullName)
          .put("idNumber", c.idNumber)
          .put("phone", c.phone)
          .put("email", c.email)
          .put("consultationReason", c.consultationReason)
          .put("recommendedPlan", c.recommendedPlan)
          .put("notes", c.notes)
          .put("registeredAtMillis", c.registeredAtMillis)
          .put("updatedAtMillis", c.updatedAtMillis)
      arr.put(obj)
    }
    prefs.edit().putString(KEY_CLIENTS, arr.toString()).apply()
  }
}
