package com.sikap.reviewer.ui

import android.content.ActivityNotFoundException
import android.content.ContentResolver
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sikap.reviewer.R

@Composable
fun DocumentsContent() {
    val context = LocalContext.current
    var error by rememberSaveable { mutableStateOf<Int?>(null) }
    val choosePdf = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null && uri.scheme != ContentResolver.SCHEME_CONTENT) {
            error = R.string.pdf_open_failed
        } else if (uri != null) {
            val intent = Intent.createChooser(
                Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, "application/pdf")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                },
                context.getString(R.string.pdf_choose_viewer),
            )
            try {
                context.startActivity(intent)
                error = null
            } catch (_: ActivityNotFoundException) {
                error = R.string.pdf_viewer_missing
            } catch (_: SecurityException) {
                error = R.string.pdf_open_failed
            }
        }
    }
    Text(stringResource(R.string.pdf_open_note), color = MaterialTheme.colorScheme.onSurfaceVariant)
    Button(
        onClick = {
            error = null
            try {
                choosePdf.launch(arrayOf("application/pdf"))
            } catch (_: ActivityNotFoundException) {
                error = R.string.pdf_picker_missing
            }
        },
        modifier = Modifier.heightIn(min = 48.dp),
    ) { Text(stringResource(R.string.pdf_choose)) }
    error?.let { Text(stringResource(it), color = MaterialTheme.colorScheme.error) }
}
