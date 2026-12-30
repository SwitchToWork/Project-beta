package com.pebblify.tg.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.pebblify.tg.R
import com.pebblify.tg.tg.AuthStage
import com.pebblify.tg.ui.components.PebbleField
import com.pebblify.tg.ui.theme.pebble

/** The sign-in: API credentials, phone, code, two-step password — one step at a time. */
@Composable
fun LoginScreen(
    stage: AuthStage,
    hasCredentials: Boolean,
    error: String?,
    onSaveCredentials: (Int, String) -> Unit,
    onPhone: (String) -> Unit,
    onCode: (String) -> Unit,
    onPassword: (String) -> Unit,
) {
    var apiId by rememberSaveable { mutableStateOf("") }
    var apiHash by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var code by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 48.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier =
                Modifier
                    .size(76.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(pebble.accent),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Rounded.Send,
                contentDescription = null,
                tint = pebble.onAccent,
                modifier = Modifier.size(36.dp),
            )
        }
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineLarge,
            color = pebble.ink,
        )

        Surface(
            color = pebble.card,
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (!hasCredentials) {
                    Text(
                        stringResource(R.string.connect_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = pebble.ink,
                    )
                    Text(
                        stringResource(R.string.connect_body),
                        style = MaterialTheme.typography.bodyMedium,
                        color = pebble.muted,
                    )
                    PebbleField(
                        value = apiId,
                        onValueChange = { value -> apiId = value.filter { it.isDigit() } },
                        placeholder = stringResource(R.string.api_id),
                        keyboardType = KeyboardType.Number,
                    )
                    PebbleField(
                        value = apiHash,
                        onValueChange = { apiHash = it },
                        placeholder = stringResource(R.string.api_hash),
                    )
                    Text(
                        stringResource(R.string.get_api_credentials),
                        style = MaterialTheme.typography.labelMedium,
                        color = pebble.muted,
                    )
                    Button(
                        onClick = {
                            val id = apiId.toIntOrNull()
                            if (id != null && apiHash.isNotBlank()) onSaveCredentials(id, apiHash)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(50),
                    ) {
                        Text(stringResource(R.string.continue_label))
                    }
                } else {
                    when (stage) {
                        AuthStage.Starting ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                CircularProgressIndicator(color = pebble.accent)
                                Text(
                                    stringResource(R.string.starting),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = pebble.muted,
                                )
                            }

                        AuthStage.NeedsPhone -> {
                            Text(
                                stringResource(R.string.phone_title),
                                style = MaterialTheme.typography.titleLarge,
                                color = pebble.ink,
                            )
                            PebbleField(
                                value = phone,
                                onValueChange = { phone = it },
                                placeholder = stringResource(R.string.phone_hint),
                                keyboardType = KeyboardType.Phone,
                                imeAction = ImeAction.Send,
                                onIme = { if (phone.isNotBlank()) onPhone(phone.trim()) },
                            )
                            Button(
                                onClick = { onPhone(phone.trim()) },
                                enabled = phone.isNotBlank(),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(50),
                            ) {
                                Text(stringResource(R.string.phone_send))
                            }
                        }

                        AuthStage.NeedsCode -> {
                            Text(
                                stringResource(R.string.code_title),
                                style = MaterialTheme.typography.titleLarge,
                                color = pebble.ink,
                            )
                            PebbleField(
                                value = code,
                                onValueChange = { code = it.filter { c -> c.isDigit() } },
                                placeholder = stringResource(R.string.code_hint),
                                keyboardType = KeyboardType.NumberPassword,
                                imeAction = ImeAction.Done,
                                onIme = { if (code.isNotBlank()) onCode(code.trim()) },
                            )
                            Button(
                                onClick = { onCode(code.trim()) },
                                enabled = code.isNotBlank(),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(50),
                            ) {
                                Text(stringResource(R.string.code_verify))
                            }
                        }

                        is AuthStage.NeedsPassword -> {
                            Text(
                                stringResource(R.string.password_title),
                                style = MaterialTheme.typography.titleLarge,
                                color = pebble.ink,
                            )
                            if (!stage.hint.isNullOrBlank()) {
                                Text(
                                    stage.hint,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = pebble.muted,
                                )
                            }
                            PebbleField(
                                value = password,
                                onValueChange = { password = it },
                                placeholder = stringResource(R.string.password_hint),
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done,
                                onIme = { if (password.isNotBlank()) onPassword(password) },
                            )
                            Button(
                                onClick = { onPassword(password) },
                                enabled = password.isNotBlank(),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(50),
                            ) {
                                Text(stringResource(R.string.password_submit))
                            }
                        }

                        AuthStage.Ready -> Unit

                        is AuthStage.Failed ->
                            Text(
                                stage.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = pebble.danger,
                            )
                    }
                }

                if (!error.isNullOrBlank()) {
                    Text(
                        text = error,
                        style = MaterialTheme.typography.bodySmall,
                        color = pebble.danger,
                    )
                }
            }
        }
    }
}
