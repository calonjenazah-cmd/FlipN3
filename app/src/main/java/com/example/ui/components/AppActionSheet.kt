package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppEntry
import com.example.data.AppIconCache
import com.example.data.LaunchMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppActionSheet(
    entry: AppEntry,
    iconCache: AppIconCache,
    isPinned: Boolean,
    onDismiss: () -> Unit,
    onLaunchWithMode: (LaunchMode) -> Unit,
    onTogglePin: () -> Unit,
    onMovePin: (Int) -> Unit,
    onHideApp: () -> Unit,
    onOpenAppInfo: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 20.dp)
                .testTag("app_action_sheet")
        ) {
            // App identity header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                AppIconImage(
                    entry = entry,
                    iconCache = iconCache,
                    size = 44.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = entry.label,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = entry.packageName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(8.dp))

            ActionRowItem(
                icon = Icons.Rounded.Fullscreen,
                title = "Buka Penuh di Layar Cover",
                subtitle = "Mode stabil otomatis Display ID",
                tint = MaterialTheme.colorScheme.primary,
                onClick = { onLaunchWithMode(LaunchMode.COVER_AUTO) },
                testTag = "action_open_cover_auto"
            )

            ActionRowItem(
                icon = Icons.AutoMirrored.Rounded.OpenInNew,
                title = "Paksa Instance Baru (Multi-Task)",
                subtitle = "Cocok untuk aplikasi yang pindah ke layar dalam",
                tint = MaterialTheme.colorScheme.secondary,
                onClick = { onLaunchWithMode(LaunchMode.MULTI_TASK_FORCE) },
                testTag = "action_open_multitask"
            )

            ActionRowItem(
                icon = Icons.Rounded.PushPin,
                title = if (isPinned) "Lepas dari Halaman Cepat" else "Sematkan ke Halaman Cepat",
                subtitle = if (isPinned) "Hapus dari grid favorit cover" else "Tampilkan di layar utama FlipDeck",
                tint = MaterialTheme.colorScheme.tertiary,
                onClick = onTogglePin,
                testTag = "action_toggle_pin"
            )

            if (isPinned) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CompactMovePill(
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        label = "Geser Kiri",
                        onClick = { onMovePin(-1) },
                        modifier = Modifier.weight(1f)
                    )
                    CompactMovePill(
                        icon = Icons.AutoMirrored.Rounded.ArrowForward,
                        label = "Geser Kanan",
                        onClick = { onMovePin(1) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            ActionRowItem(
                icon = Icons.Rounded.VisibilityOff,
                title = "Sembunyikan Aplikasi",
                subtitle = "Bersihkan daftar cover screen (bisa dipulihkan)",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                onClick = onHideApp,
                testTag = "action_hide_app"
            )

            ActionRowItem(
                icon = Icons.Rounded.Info,
                title = "Info Aplikasi",
                subtitle = "Buka pengaturan izin & penyimpanan sistem",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                onClick = onOpenAppInfo,
                testTag = "action_app_info"
            )
        }
    }
}

@Composable
private fun ActionRowItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun CompactMovePill(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
