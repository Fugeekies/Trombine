package io.github.fugeekies.trombine.ui.sheet

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import io.github.fugeekies.trombine.R
import io.github.fugeekies.trombine.ui.Palette
import io.github.fugeekies.trombine.ui.title

/** Asks before deleting a sheet or a link: a bin is easily touched by mistake. */
@Composable
fun DeleteDialog(question: String, consequence: String, onDelete: () -> Unit, onClose: () -> Unit) {
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(question, style = title(22.sp)) },
        text = { Text(consequence) },
        confirmButton = { TextButton(onDelete) { Text(stringResource(R.string.delete), color = Palette.Alert, fontWeight = FontWeight.Bold) } },
        dismissButton = { TextButton(onClose) { Text(stringResource(R.string.cancel)) } },
    )
}
