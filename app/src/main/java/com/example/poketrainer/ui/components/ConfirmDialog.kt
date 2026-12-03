package com.example.poketrainer.ui.components

import android.app.AlertDialog
import android.icu.text.CaseMap
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title) },
        text = {Text(text = message)},
        confirmButton = {
            Button(onClick = onConfirm) {Text("Aceptar")}
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar")}
        }
    )
}