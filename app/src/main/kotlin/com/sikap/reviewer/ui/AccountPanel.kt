package com.sikap.reviewer.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.sikap.reviewer.R

@Composable
fun AccountPanel(state: AccountState, viewModel: AccountViewModel) {
    val account = state.account
    Text(
        text = stringResource(R.string.account_title),
        style = MaterialTheme.typography.headlineSmall,
        modifier = Modifier.semantics { heading() },
    )
    if (state.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
    state.error?.let {
        Text(
            stringResource(it),
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        )
    }
    state.message?.let {
        Text(stringResource(it), modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
    }
    when {
        !state.configured -> Text(stringResource(R.string.account_unconfigured))
        account != null -> {
            Text(stringResource(R.string.account_signed_in_as, account.email))
            TextButton(onClick = viewModel::signOut, enabled = !state.busy) {
                Text(stringResource(R.string.account_sign_out))
            }
        }
        state.restoreFailed -> {
            TextButton(onClick = viewModel::restore, enabled = !state.busy) { Text(stringResource(R.string.retry)) }
            TextButton(onClick = viewModel::signOut, enabled = !state.busy) { Text(stringResource(R.string.account_sign_out)) }
        }
        else -> AccountFields(state, viewModel)
    }
}

@Composable
private fun AccountFields(state: AccountState, viewModel: AccountViewModel) {
    val form = state.form
    var email by remember { mutableStateOf("") }
    var password by remember(form) { mutableStateOf("") }
    var code by remember(form) { mutableStateOf("") }
    val address = email.trim()
    val validEmail = address.length <= 254 && address.count { it == '@' } == 1 &&
        address.substringBefore('@').isNotEmpty() && address.substringAfter('@').isNotEmpty() &&
        address.none { it.isWhitespace() || it.isISOControl() }
    val newPassword = form == AccountForm.SignUp || form == AccountForm.Reset
    val needsPassword = form == AccountForm.SignIn || newPassword
    val needsCode = form == AccountForm.Confirm || form == AccountForm.Reset
    val validPassword = !needsPassword || (password.isNotEmpty() &&
        (!newPassword || (password.length >= 8 && password.encodeToByteArray().size <= 72)))
    val canSubmit = !state.busy && validEmail && validPassword && (!needsCode || code.length == 6)
    OutlinedTextField(
        value = email,
        onValueChange = { if (it.length <= 254) email = it },
        enabled = !state.busy,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        label = { Text(stringResource(R.string.account_email)) },
        modifier = Modifier.fillMaxWidth(),
    )
    if (needsCode) {
        OutlinedTextField(
            value = code,
            onValueChange = { code = it.filter { value -> value in '0'..'9' }.take(6) },
            enabled = !state.busy,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            label = { Text(stringResource(R.string.account_code)) },
            modifier = Modifier.fillMaxWidth(),
        )
    }
    if (needsPassword) {
        OutlinedTextField(
            value = password,
            onValueChange = { if (it.length <= 256) password = it },
            enabled = !state.busy,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            visualTransformation = PasswordVisualTransformation(),
            label = { Text(stringResource(if (newPassword) R.string.account_new_password else R.string.account_password)) },
            supportingText = { if (newPassword) Text(stringResource(R.string.account_password_hint)) },
            modifier = Modifier.fillMaxWidth(),
        )
    }
    val label = when (form) {
        AccountForm.SignIn -> R.string.account_sign_in
        AccountForm.SignUp -> R.string.account_sign_up
        AccountForm.Confirm -> R.string.account_confirm
        AccountForm.Recovery -> R.string.account_send_recovery
        AccountForm.Reset -> R.string.account_reset
    }
    Button(
        onClick = { viewModel.submit(address, password, code) },
        enabled = canSubmit,
        modifier = Modifier.heightIn(min = 48.dp),
    ) { Text(stringResource(label)) }
    when (form) {
        AccountForm.SignIn -> {
            FormLink(R.string.account_sign_up, AccountForm.SignUp, state.busy, viewModel)
            FormLink(R.string.account_forgot, AccountForm.Recovery, state.busy, viewModel)
            FormLink(R.string.account_confirm, AccountForm.Confirm, state.busy, viewModel)
        }
        AccountForm.Confirm -> {
            TextButton(onClick = { viewModel.resend(address) }, enabled = validEmail && !state.busy) {
                Text(stringResource(R.string.account_resend))
            }
            FormLink(R.string.account_back_sign_in, AccountForm.SignIn, state.busy, viewModel)
        }
        AccountForm.Reset -> {
            FormLink(R.string.account_send_recovery, AccountForm.Recovery, state.busy, viewModel)
            FormLink(R.string.account_back_sign_in, AccountForm.SignIn, state.busy, viewModel)
        }
        else -> FormLink(R.string.account_back_sign_in, AccountForm.SignIn, state.busy, viewModel)
    }
}

@Composable
private fun FormLink(label: Int, form: AccountForm, busy: Boolean, viewModel: AccountViewModel) {
    TextButton(onClick = { viewModel.show(form) }, enabled = !busy) { Text(stringResource(label)) }
}
