package com.example.ui.screens

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.DoctorContact
import com.example.data.local.DoctorContactStore
import com.example.data.model.UserProfile
import com.example.i18n.LocalAppStrings
import com.example.i18n.LocalCareStrings
import com.example.i18n.LocalExtendedStrings
import com.example.wellness.WarmHapticEngine

private const val EMERGENCY_NUMBER = "112"

/**
 * Warning signs, and a quick way to call. The signs come from the app's own quiz and kick guide;
 * a doctor must confirm any change to them.
 */
@Composable
fun DoctorCallScreen(
    profile: UserProfile,
    haptics: WarmHapticEngine,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val care = LocalCareStrings.current
    val ext = LocalExtendedStrings.current
    val store = remember(context) { DoctorContactStore(context) }
    var contact by remember(profile.userId) { mutableStateOf(store.load(profile.userId)) }
    var editing by remember { mutableStateOf(false) }

    fun call(number: String) {
        haptics.softBlossomTap(profile.warmHapticsEnabled)
        if (!openDialer(context, number)) onShowMessage(care.cannotOpenPhone.format(number))
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(text = care.callIfNotice, style = MaterialTheme.typography.titleLarge)
                        listOf(
                            care.signBleeding,
                            care.signFluid,
                            care.signHeadache,
                            care.signSwelling,
                            care.signFever,
                            care.signLessMovement
                        ).forEach { sign ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.WarningAmber,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onErrorContainer
                                )
                                Text(text = sign, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (contact.canCall) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = contact.name.ifBlank { care.yourDoctor },
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = contact.phone,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                TextButton(
                                    onClick = { editing = true },
                                    modifier = Modifier.testTag("edit_doctor_contact")
                                ) { Text(ext.edit) }
                            }
                        }
                        CallButton(
                            label = if (contact.canCall) care.callMyDoctor else care.addDoctorPhone,
                            urgent = false,
                            testTag = "call_doctor_button",
                            onClick = { if (contact.canCall) call(contact.dialable) else editing = true }
                        )
                        CallButton(
                            label = care.callEmergency,
                            urgent = true,
                            testTag = "call_emergency_button",
                            onClick = { call(EMERGENCY_NUMBER) }
                        )
                    }
                }
            }

            item {
                Text(
                    text = care.worriedNote,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        }
    }

    if (editing) {
        DoctorContactDialog(
            initial = contact,
            onSave = { updated ->
                store.save(profile.userId, updated)
                contact = updated
                editing = false
            },
            onDismiss = { editing = false }
        )
    }
}

/** Opens the phone app with the number filled in; she presses call herself. False if there is none. */
private fun openDialer(context: Context, number: String): Boolean = try {
    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", number, null)))
    true
} catch (_: ActivityNotFoundException) {
    false
}

@Composable
private fun CallButton(label: String, urgent: Boolean, testTag: String, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(28.dp),
        colors = if (urgent) {
            ButtonDefaults.buttonColors(containerColor = colors.errorContainer, contentColor = colors.onErrorContainer)
        } else {
            ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary)
        },
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .testTag(testTag)
    ) {
        Icon(imageVector = Icons.Filled.Call, contentDescription = null)
        Spacer(modifier = Modifier.width(10.dp))
        Text(text = label, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun DoctorContactDialog(
    initial: DoctorContact,
    onSave: (DoctorContact) -> Unit,
    onDismiss: () -> Unit
) {
    val care = LocalCareStrings.current
    var name by remember { mutableStateOf(initial.name) }
    var phone by remember { mutableStateOf(initial.phone) }
    val edited = DoctorContact(name.trim(), phone.trim())
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(care.addDoctorPhone, style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(80) },
                    label = { Text(care.doctorName) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it.take(20) },
                    label = { Text(care.doctorPhone) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("doctor_phone_input")
                )
                Text(
                    text = care.savedOnThisPhone,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(edited) }, enabled = edited.canCall) {
                Text(LocalAppStrings.current.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(LocalExtendedStrings.current.cancel) }
        }
    )
}

/** The way to [DoctorCallScreen] from Home, Care and the kick counter. */
@Composable
internal fun DoctorCallLink(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null
) {
    val content = MaterialTheme.colorScheme.onErrorContainer
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = content
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("open_doctor_call")
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(imageVector = Icons.Filled.Call, contentDescription = null)
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                if (subtitle != null) Text(text = subtitle, style = MaterialTheme.typography.bodyMedium)
            }
            Icon(imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
        }
    }
}
