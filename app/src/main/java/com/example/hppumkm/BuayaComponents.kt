
package com.example.hppumkm

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hppumkm.ui.theme.*

// HEADER HALAMAN
@Composable
fun BuayaHeader(
    title: String,
    subtitle: String = "",
    onBack: () -> Unit
) {

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {

        FilledTonalIconButton(
            onClick = onBack,
            modifier = Modifier.size(48.dp),
            colors = IconButtonDefaults
                .filledTonalIconButtonColors(
                    containerColor = BuayaSurface,
                    contentColor = BuayaPrimary
                )
        ) {
            Text(
                text = "←",
                fontSize = 24.sp
            )
        }

        Spacer(Modifier.width(14.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {

            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = BuayaText
            )

            if (subtitle.isNotBlank()) {

                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = BuayaTextSecondary
                )
            }
        }
    }
}

// JUDUL BAGIAN
@Composable
fun BuayaSectionTitle(
    title: String,
    subtitle: String = ""
) {

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {

        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = BuayaText
        )

        if (subtitle.isNotBlank()) {

            Spacer(Modifier.height(4.dp))

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = BuayaTextSecondary
            )
        }
    }
}

// KARTU INFORMASI
@Composable
fun BuayaCard(
    modifier: Modifier = Modifier,
    containerColor: Color = BuayaSurface,
    content: @Composable ColumnScope.() -> Unit
) {

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = containerColor
        ),
        border = BorderStroke(
            1.dp,
            BuayaBorder
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

// TOMBOL UTAMA
@Composable
fun BuayaPrimaryButton(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {

    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = BuayaPrimary,
            contentColor = Color.White
        )
    ) {

        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )
    }
}

// TOMBOL PENDUKUNG
@Composable
fun BuayaSecondaryButton(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {

    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            1.dp,
            if (enabled) BuayaPrimary else BuayaBorder
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = BuayaPrimary
        )
    ) {

        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge
        )
    }
}
