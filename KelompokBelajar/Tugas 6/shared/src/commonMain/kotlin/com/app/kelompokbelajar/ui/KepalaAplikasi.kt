package com.app.kelompokbelajar.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun KepalaAplikasi() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Tema 15: Kelompok Belajar",
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "R. Askarrofi Prabularizda Anggoro (124140070)",
            style = MaterialTheme.typography.bodySmall
        )
        Text(
            text = "Jalaludin Mufadhol Al Faruq (124140154)",
            style = MaterialTheme.typography.bodySmall
        )
        Text(
            text = "Mahawira Athaya Fikri (124140050)",
            style = MaterialTheme.typography.bodySmall
        )
    }
}
