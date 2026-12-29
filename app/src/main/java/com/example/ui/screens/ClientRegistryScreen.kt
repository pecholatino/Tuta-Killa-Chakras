package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ClientPlanSuggestions
import com.example.model.ClientRecord
import com.example.ui.components.ChakraTopBar
import com.example.ui.components.TutaOptionPill
import com.example.ui.components.TutaSectionCard
import com.example.ui.theme.CreamText
import com.example.ui.theme.DeepNightCard
import com.example.ui.theme.HealingGreenDarkEnd
import com.example.ui.theme.MoonAmber
import com.example.ui.theme.MoonGold
import com.example.ui.theme.MoonGoldWarm
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.NightIndigoBg
import com.example.ui.theme.RecordCoral
import com.example.ui.theme.SuccessEmerald

@Composable
fun ClientRegistryScreen(
  clients: List<ClientRecord>,
  selectedClientId: String?,
  searchQuery: String,
  recommendedPlanHint: String = "",
  onSearchChange: (String) -> Unit,
  onSaveClient: (
    editingId: String?,
    fullName: String,
    idNumber: String,
    phone: String,
    email: String,
    consultationReason: String,
    recommendedPlan: String,
    notes: String,
  ) -> Unit,
  onDeleteClient: (String) -> Unit,
  onSelectClientForQr: (ClientRecord) -> Unit,
  onBack: () -> Unit,
) {
  BackHandler { onBack() }

  var showFormDialog by remember { mutableStateOf(false) }
  var editingClient by remember { mutableStateOf<ClientRecord?>(null) }
  var deleteTarget by remember { mutableStateOf<ClientRecord?>(null) }

  val filteredClients =
    remember(clients, searchQuery) {
      val q = searchQuery.trim().lowercase()
      if (q.isEmpty()) clients
      else {
        clients.filter { c ->
          c.fullName.lowercase().contains(q) ||
            c.idNumber.lowercase().contains(q) ||
            c.phone.lowercase().contains(q) ||
            c.email.lowercase().contains(q) ||
            c.consultationReason.lowercase().contains(q) ||
            c.recommendedPlan.lowercase().contains(q)
        }
      }
    }

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(NightIndigoBg),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier
          .widthIn(max = 520.dp)
          .fillMaxSize()
          .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
      ChakraTopBar(
        backLabel = "Atrás",
        backTestTag = "btn_clientes_volver",
        onBack = onBack,
      )

      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        // Header matching CustomFrequencyScreen
        item {
          Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Text(
              text = "Registro de Consultantes",
              fontSize = 20.sp,
              fontWeight = FontWeight.Black,
              color = MoonGold,
              textAlign = TextAlign.Center,
            )
            Text(
              text = "Guarda nombre, cédula, teléfono y plan para enlazarlos directo al QR",
              fontSize = 12.sp,
              lineHeight = 16.sp,
              color = CreamText.copy(alpha = 0.85f),
              textAlign = TextAlign.Center,
            )
          }
        }

        // Control card matching CustomFrequencyScreen section card style
        item {
          TutaSectionCard(title = "1. Buscar y gestionar consultantes") {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Button(
                onClick = {
                  editingClient = null
                  showFormDialog = true
                },
                modifier =
                  Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .height(48.dp)
                    .testTag("btn_nuevo_consultante"),
                shape = RoundedCornerShape(14.dp),
                colors =
                  ButtonDefaults.buttonColors(
                    containerColor = HealingGreenDarkEnd,
                    contentColor = Color.White,
                  ),
              ) {
                Icon(
                  imageVector = Icons.Rounded.PersonAdd,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "Registrar consultante",
                  fontSize = 13.sp,
                  fontWeight = FontWeight.Bold,
                  maxLines = 1,
                )
              }

              Surface(
                shape = CircleShape,
                color = NightIndigoBg,
                border = BorderStroke(1.dp, MoonAmber.copy(alpha = 0.45f)),
              ) {
                Text(
                  text = "${clients.size} reg.",
                  color = MoonGold,
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                )
              }
            }

            OutlinedTextField(
              value = searchQuery,
              onValueChange = onSearchChange,
              modifier = Modifier.fillMaxWidth().testTag("input_buscar_consultante"),
              placeholder = {
                Text(
                  text = "Buscar por nombre, cédula o teléfono...",
                  color = MutedLavender.copy(alpha = 0.75f),
                  fontSize = 13.sp,
                )
              },
              singleLine = true,
              leadingIcon = {
                Icon(
                  imageVector = Icons.Rounded.Search,
                  contentDescription = "Buscar",
                  tint = MoonGoldWarm,
                  modifier = Modifier.size(19.dp),
                )
              },
              trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                  IconButton(onClick = { onSearchChange("") }) {
                    Icon(
                      imageVector = Icons.Rounded.Clear,
                      contentDescription = "Limpiar búsqueda",
                      tint = MutedLavender,
                      modifier = Modifier.size(18.dp),
                    )
                  }
                }
              },
              shape = RoundedCornerShape(12.dp),
              colors = clientFieldColors(),
            )
          }
        }

        if (filteredClients.isEmpty()) {
          item {
            Surface(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(18.dp),
              color = DeepNightCard,
              border = BorderStroke(1.dp, MoonAmber.copy(alpha = 0.28f)),
            ) {
              Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Surface(
                  modifier = Modifier.size(52.dp),
                  shape = RoundedCornerShape(14.dp),
                  color = NightIndigoBg,
                  border = BorderStroke(1.dp, MoonAmber.copy(alpha = 0.35f)),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Icon(
                      imageVector =
                        if (clients.isEmpty()) Icons.Rounded.GroupAdd
                        else Icons.Rounded.SearchOff,
                      contentDescription = null,
                      tint = MoonGold,
                      modifier = Modifier.size(26.dp),
                    )
                  }
                }
                Text(
                  text =
                    if (clients.isEmpty()) "Aún no hay consultantes registrados"
                    else "Sin resultados para \"$searchQuery\"",
                  fontSize = 15.sp,
                  fontWeight = FontWeight.Bold,
                  color = Color.White,
                  textAlign = TextAlign.Center,
                )
                Text(
                  text =
                    if (clients.isEmpty()) {
                      "Registra los datos de tu usuario (nombre, cédula, teléfono, objetivo y notas) para generar su QR personalizado y enviarlo por WhatsApp."
                    } else {
                      "Prueba con otro nombre, cédula o número telefónico."
                    },
                  fontSize = 12.sp,
                  lineHeight = 17.sp,
                  color = MutedLavender,
                  textAlign = TextAlign.Center,
                )
                if (clients.isEmpty()) {
                  OutlinedButton(
                    onClick = {
                      editingClient = null
                      showFormDialog = true
                    },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MoonAmber.copy(alpha = 0.65f)),
                    modifier = Modifier.minimumInteractiveComponentSize().height(48.dp),
                  ) {
                    Text(
                      text = "Agregar primer consultante",
                      color = MoonGold,
                      fontWeight = FontWeight.Bold,
                      fontSize = 13.sp,
                    )
                  }
                }
              }
            }
          }
        } else {
          items(filteredClients, key = { it.id }) { client ->
            ClientRecordCard(
              client = client,
              isLinked = client.id == selectedClientId,
              onEdit = {
                editingClient = client
                showFormDialog = true
              },
              onDelete = { deleteTarget = client },
              onSendQr = { onSelectClientForQr(client) },
            )
          }
        }
      }
    }
  }

  if (showFormDialog) {
    ClientFormDialog(
      initialClient = editingClient,
      defaultPlan = recommendedPlanHint,
      onDismiss = {
        showFormDialog = false
        editingClient = null
      },
      onSave = { fullName, idNumber, phone, email, reason, plan, notes ->
        onSaveClient(
          editingClient?.id,
          fullName,
          idNumber,
          phone,
          email,
          reason,
          plan,
          notes,
        )
        showFormDialog = false
        editingClient = null
      },
    )
  }

  deleteTarget?.let { target ->
    AlertDialog(
      onDismissRequest = { deleteTarget = null },
      containerColor = DeepNightCard,
      titleContentColor = Color.White,
      textContentColor = CreamText,
      title = { Text("¿Eliminar a \"${target.fullName}\"?", fontWeight = FontWeight.Bold) },
      text = { Text("Se quitará su ficha de este registro local.") },
      confirmButton = {
        Button(
          onClick = {
            onDeleteClient(target.id)
            deleteTarget = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = RecordCoral),
          modifier = Modifier.testTag("btn_confirmar_eliminar_consultante"),
        ) {
          Text("Eliminar", color = Color.White, fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { deleteTarget = null }) {
          Text("Cancelar", color = MoonGoldWarm)
        }
      },
    )
  }
}

@Composable
private fun ClientRecordCard(
  client: ClientRecord,
  isLinked: Boolean,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
  onSendQr: () -> Unit,
) {
  Surface(
    modifier =
      Modifier
        .fillMaxWidth()
        .testTag("card_consultante_${client.id}"),
    shape = RoundedCornerShape(18.dp),
    color = DeepNightCard,
    border =
      BorderStroke(
        width = if (isLinked) 1.5.dp else 1.dp,
        color = if (isLinked) MoonGold.copy(alpha = 0.78f) else MoonAmber.copy(alpha = 0.28f),
      ),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(9.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
      ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = client.fullName,
              fontSize = 15.5.sp,
              fontWeight = FontWeight.ExtraBold,
              color = if (isLinked) MoonGold else Color.White,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f, fill = false),
            )
            if (isLinked) {
              Surface(
                shape = CircleShape,
                color = NightIndigoBg,
                border = BorderStroke(1.dp, SuccessEmerald.copy(alpha = 0.7f)),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = Color(0xFF6EE7B7),
                    modifier = Modifier.size(12.dp),
                  )
                  Text(
                    text = "En QR",
                    color = Color(0xFFA7F3D0),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                  )
                }
              }
            }
          }

          if (client.formattedDate().isNotBlank()) {
            Text(
              text = "Registrado: ${client.formattedDate()}",
              fontSize = 10.5.sp,
              color = MutedLavender,
            )
          }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = onEdit,
            modifier = Modifier.testTag("btn_editar_consultante_${client.id}"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Edit,
              contentDescription = "Editar consultante",
              tint = MoonGoldWarm,
              modifier = Modifier.size(19.dp),
            )
          }
          IconButton(
            onClick = onDelete,
            modifier = Modifier.testTag("btn_eliminar_consultante_${client.id}"),
          ) {
            Icon(
              imageVector = Icons.Rounded.DeleteOutline,
              contentDescription = "Eliminar consultante",
              tint = RecordCoral.copy(alpha = 0.9f),
              modifier = Modifier.size(19.dp),
            )
          }
        }
      }

      // Refined contact pills
      if (client.idNumber.isNotBlank() || client.phone.isNotBlank() || client.email.isNotBlank()) {
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          if (client.idNumber.isNotBlank()) {
            Surface(
              shape = CircleShape,
              color = NightIndigoBg,
              border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Badge,
                  contentDescription = null,
                  tint = MoonGoldWarm,
                  modifier = Modifier.size(13.dp),
                )
                Text(
                  text = "C.I. ${client.idNumber}",
                  color = CreamText,
                  fontSize = 11.5.sp,
                  fontWeight = FontWeight.SemiBold,
                )
              }
            }
          }
          if (client.phone.isNotBlank()) {
            Surface(
              shape = CircleShape,
              color = NightIndigoBg,
              border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Phone,
                  contentDescription = null,
                  tint = Color(0xFF6EE7B7),
                  modifier = Modifier.size(13.dp),
                )
                Text(
                  text = client.phone,
                  color = CreamText,
                  fontSize = 11.5.sp,
                  fontWeight = FontWeight.SemiBold,
                )
              }
            }
          }
          if (client.email.isNotBlank()) {
            Surface(
              shape = CircleShape,
              color = NightIndigoBg,
              border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Email,
                  contentDescription = null,
                  tint = MutedLavender,
                  modifier = Modifier.size(13.dp),
                )
                Text(
                  text = client.email,
                  color = CreamText,
                  fontSize = 11.sp,
                )
              }
            }
          }
        }
      }

      if (client.recommendedPlan.isNotBlank() || client.consultationReason.isNotBlank()) {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp),
          color = NightIndigoBg,
          border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
        ) {
          Column(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            if (client.recommendedPlan.isNotBlank()) {
              Text(
                text = "Plan: ${client.recommendedPlan}",
                color = MoonGold,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
              )
            }
            if (client.consultationReason.isNotBlank()) {
              Text(
                text = "Objetivo: ${client.consultationReason}",
                color = CreamText.copy(alpha = 0.88f),
                fontSize = 11.5.sp,
              )
            }
          }
        }
      }

      if (client.notes.isNotBlank()) {
        Text(
          text = "Notas: ${client.notes}",
          fontSize = 11.5.sp,
          color = MutedLavender,
          lineHeight = 16.sp,
          maxLines = 3,
          overflow = TextOverflow.Ellipsis,
        )
      }

      // Sleek outlined QR button instead of repetitive solid green slab
      OutlinedButton(
        onClick = onSendQr,
        modifier =
          Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .height(48.dp)
            .testTag("btn_enviar_qr_consultante_${client.id}"),
        shape = RoundedCornerShape(14.dp),
        border =
          BorderStroke(
            width = 1.2.dp,
            color = if (isLinked) SuccessEmerald else MoonAmber.copy(alpha = 0.65f),
          ),
      ) {
        Icon(
          imageVector = Icons.Rounded.QrCode2,
          contentDescription = null,
          tint = if (isLinked) Color(0xFF6EE7B7) else MoonGold,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = if (isLinked) "Abrir QR de este consultante" else "Enlazar y enviar QR",
          color = if (isLinked) Color(0xFFA7F3D0) else MoonGold,
          fontSize = 12.5.sp,
          fontWeight = FontWeight.Bold,
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ClientFormDialog(
  initialClient: ClientRecord?,
  defaultPlan: String,
  onDismiss: () -> Unit,
  onSave: (
    fullName: String,
    idNumber: String,
    phone: String,
    email: String,
    reason: String,
    plan: String,
    notes: String,
  ) -> Unit,
) {
  var fullName by remember(initialClient) { mutableStateOf(initialClient?.fullName.orEmpty()) }
  var idNumber by remember(initialClient) { mutableStateOf(initialClient?.idNumber.orEmpty()) }
  var phone by remember(initialClient) { mutableStateOf(initialClient?.phone.orEmpty()) }
  var email by remember(initialClient) { mutableStateOf(initialClient?.email.orEmpty()) }
  var reason by remember(initialClient) { mutableStateOf(initialClient?.consultationReason.orEmpty()) }
  var plan by remember(initialClient) {
    mutableStateOf(initialClient?.recommendedPlan?.ifBlank { defaultPlan } ?: defaultPlan)
  }
  var notes by remember(initialClient) { mutableStateOf(initialClient?.notes.orEmpty()) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = DeepNightCard,
    titleContentColor = MoonGold,
    textContentColor = Color.White,
    title = {
      Text(
        text = if (initialClient == null) "Registrar consultante" else "Editar consultante",
        fontWeight = FontWeight.Black,
        fontSize = 18.sp,
      )
    },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedTextField(
          value = fullName,
          onValueChange = { fullName = it },
          label = { Text("Nombre completo *") },
          placeholder = { Text("Ej. María Pérez") },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          colors = clientFieldColors(),
          modifier = Modifier.fillMaxWidth().testTag("input_consultante_nombre"),
        )
        OutlinedTextField(
          value = idNumber,
          onValueChange = { idNumber = it },
          label = { Text("Cédula / Documento") },
          placeholder = { Text("Ej. 1712345678") },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
          colors = clientFieldColors(),
          modifier = Modifier.fillMaxWidth().testTag("input_consultante_cedula"),
        )
        OutlinedTextField(
          value = phone,
          onValueChange = { phone = it },
          label = { Text("Teléfono / WhatsApp") },
          placeholder = { Text("Ej. +593991234567") },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
          colors = clientFieldColors(),
          modifier = Modifier.fillMaxWidth().testTag("input_consultante_telefono"),
        )
        OutlinedTextField(
          value = email,
          onValueChange = { email = it },
          label = { Text("Correo electrónico (opcional)") },
          placeholder = { Text("Ej. maria@correo.com") },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
          colors = clientFieldColors(),
          modifier = Modifier.fillMaxWidth().testTag("input_consultante_correo"),
        )
        OutlinedTextField(
          value = reason,
          onValueChange = { reason = it },
          label = { Text("Motivo de consulta / Objetivo") },
          placeholder = { Text("Ej. Insomnio, estrés laboral, calma...") },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          colors = clientFieldColors(),
          modifier = Modifier.fillMaxWidth().testTag("input_consultante_objetivo"),
        )
        OutlinedTextField(
          value = plan,
          onValueChange = { plan = it },
          label = { Text("Tratamiento o frecuencia recomendada") },
          placeholder = { Text("Ej. Sueño Profundo / 528 Hz") },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          colors = clientFieldColors(),
          modifier = Modifier.fillMaxWidth().testTag("input_consultante_plan"),
        )

        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          ClientPlanSuggestions.options.forEach { option ->
            TutaOptionPill(
              label = option,
              selected = plan == option,
              onClick = { plan = option },
            )
          }
        }

        OutlinedTextField(
          value = notes,
          onValueChange = { notes = it },
          label = { Text("Observaciones / Sensibilidad (opcional)") },
          placeholder = { Text("Ej. Usar luz baja, audífonos suaves...") },
          minLines = 2,
          maxLines = 4,
          shape = RoundedCornerShape(12.dp),
          colors = clientFieldColors(),
          modifier = Modifier.fillMaxWidth().testTag("input_consultante_notas"),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = { onSave(fullName, idNumber, phone, email, reason, plan, notes) },
        enabled = fullName.isNotBlank(),
        colors = ButtonDefaults.buttonColors(containerColor = HealingGreenDarkEnd),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.testTag("btn_guardar_consultante"),
      ) {
        Text("Guardar", color = Color.White, fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      OutlinedButton(
        onClick = onDismiss,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MoonAmber.copy(alpha = 0.5f)),
      ) {
        Text("Cancelar", color = MoonGoldWarm)
      }
    },
  )
}

@Composable
private fun clientFieldColors() =
  OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    focusedContainerColor = NightIndigoBg,
    unfocusedContainerColor = NightIndigoBg,
    focusedBorderColor = MoonGold,
    unfocusedBorderColor = MoonAmber.copy(alpha = 0.35f),
    focusedLabelColor = MoonGold,
    unfocusedLabelColor = MutedLavender,
    cursorColor = MoonGold,
  )
