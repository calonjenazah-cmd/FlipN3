package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppEntry
import com.example.data.AppIconCache
import com.example.data.DisplayDiagnostics
import com.example.data.IconSizeMode
import com.example.data.LaunchMode
import com.example.data.LauncherPreferences
import com.example.data.SwipeUpAction
import com.example.ui.components.AppIconImage

@Composable
fun SettingsPage(
    preferences: LauncherPreferences,
    diagnostics: DisplayDiagnostics,
    hiddenApps: List<AppEntry>,
    iconCache: AppIconCache,
    isCompactCover: Boolean,
    onSetGridColumns: (Int) -> Unit,
    onSetIconSize: (IconSizeMode) -> Unit,
    onSetShowLabels: (Boolean) -> Unit,
    onSetAmoledBlack: (Boolean) -> Unit,
    onSetCoverPreview: (Boolean) -> Unit,
    onSetSwipeDownSearch: (Boolean) -> Unit,
    onSetSwipeUpAction: (SwipeUpAction) -> Unit,
    onSetLaunchMode: (LaunchMode) -> Unit,
    onUnhideApp: (String) -> Unit,
    onRequestAddQuickTile: () -> Unit,
    onToggleCoverNotification: (Boolean) -> Unit,
    onOpenDisplaySettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    var guideExpanded by rememberSaveable { mutableStateOf(true) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("settings_page"),
        contentPadding = PaddingValues(
            start = if (isCompactCover) 10.dp else 14.dp,
            end = if (isCompactCover) 10.dp else 14.dp,
            top = 4.dp,
            bottom = 104.dp
        ),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 0. Cover Screen Access Triggers (Works even when ColorOS hides custom apps from Mini Apps / Widgets)
        item(key = "card_cover_access") {
            SettingsCard(
                icon = Icons.Rounded.AddToHomeScreen,
                title = "Pemicu Cover Screen (ColorOS 17)"
            ) {
                Text(
                    text = "ColorOS membatasi menu Aplikasi Mini & Widget Layar Depan hanya untuk aplikasi whitelist OPPO. Aktifkan pemicu resmi di bawah ini untuk membuka FlipDeck langsung di Cover Screen:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = onRequestAddQuickTile,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("add_quick_tile_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DashboardCustomize,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Tambah Ubin Pengaturan Cepat",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Cara pakai: Usap ke bawah di Cover Screen > ketuk ubin FlipDeck.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                ToggleSettingRow(
                    title = "Pintasan Notifikasi Cover (Senyap)",
                    subtitle = "Usap ke atas di Cover Screen lalu ketuk notifikasi FlipDeck untuk buka instan",
                    checked = preferences.coverNotificationEnabled,
                    onCheckedChange = onToggleCoverNotification,
                    testTag = "switch_cover_notification"
                )
            }
        }

        // 1. Cover Screen Layout Settings
        item(key = "card_layout") {
            SettingsCard(
                icon = Icons.Rounded.GridView,
                title = "Tata Letak Cover Screen"
            ) {
                Text(
                    text = "Jumlah Kolom Ikon",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(3, 4, 5).forEach { cols ->
                        SelectablePill(
                            label = "$cols Kolom",
                            selected = preferences.gridColumns == cols,
                            onClick = { onSetGridColumns(cols) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("grid_cols_$cols")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Ukuran Ikon",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconSizeMode.entries.forEach { sizeMode ->
                        SelectablePill(
                            label = sizeMode.title,
                            selected = preferences.iconSize == sizeMode,
                            onClick = { onSetIconSize(sizeMode) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("icon_size_${sizeMode.name.lowercase()}")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                ToggleSettingRow(
                    title = "Tampilkan Nama Aplikasi",
                    subtitle = "Matikan agar grid 3.26\" makin bersih",
                    checked = preferences.showAppLabels,
                    onCheckedChange = onSetShowLabels,
                    testTag = "switch_show_labels"
                )
                ToggleSettingRow(
                    title = "Hitam AMOLED Pekat (#000)",
                    subtitle = "Hemat baterai & menyatu dengan bezel cover",
                    checked = preferences.amoledTrueBlack,
                    onCheckedChange = onSetAmoledBlack,
                    testTag = "switch_amoled_black"
                )
                ToggleSettingRow(
                    title = "Simulasi Layar 3.26\" N3 Flip",
                    subtitle = "Uji rasio 17:9 cover screen saat dibuka di layar utama",
                    checked = preferences.coverPreviewMode,
                    onCheckedChange = onSetCoverPreview,
                    testTag = "switch_cover_preview"
                )
            }
        }

        // 2. Gesture Navigation Settings
        item(key = "card_gestures") {
            SettingsCard(
                icon = Icons.Rounded.Gesture,
                title = "Navigasi Gestur Cepat"
            ) {
                ToggleSettingRow(
                    title = "Tarik Bawah untuk Cari Cepat",
                    subtitle = "Usap ke bawah dari bagian atas untuk langsung ketik nama app",
                    checked = preferences.swipeDownSearch,
                    onCheckedChange = onSetSwipeDownSearch,
                    testTag = "switch_swipe_down_search"
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Aksi Usap Atas dari Bar Bawah",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SwipeUpAction.entries.forEach { action ->
                        SelectablePill(
                            label = action.title,
                            selected = preferences.swipeUpAction == action,
                            onClick = { onSetSwipeUpAction(action) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("swipe_up_${action.name.lowercase()}")
                        )
                    }
                }
            }
        }

        // 3. Android 17 / ColorOS 17 Safe Launch Strategy
        item(key = "card_launch_engine") {
            SettingsCard(
                icon = Icons.Rounded.RocketLaunch,
                title = "Mesin Peluncuran Android 17"
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    LaunchMode.entries.forEach { mode ->
                        val selected = preferences.launchMode == mode
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (selected) {
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerHigh
                                    }
                                )
                                .border(
                                    width = if (selected) 1.2.dp else 0.8.dp,
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.outlineVariant
                                    },
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable { onSetLaunchMode(mode) }
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                .testTag("launch_mode_${mode.name.lowercase()}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = mode.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = mode.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (selected) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Aktif",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. OPPO Find N3 Flip ColorOS 17 Setup Guide
        item(key = "card_coloros_guide") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant,
                        RoundedCornerShape(18.dp)
                    )
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 40.dp)
                        .clickable { guideExpanded = !guideExpanded }
                        .testTag("toggle_coloros_guide"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Panduan Cover Screen Find N3 Flip",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Icon(
                        imageVector = if (guideExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (guideExpanded) "Tutup panduan" else "Buka panduan",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                AnimatedVisibility(visible = guideExpanded) {
                    Column(modifier = Modifier.padding(top = 10.dp)) {
                        GuideStep(
                            step = "1",
                            text = "Metode Tercepat (Usap Bawah): Tekan 'Tambah Ubin Pengaturan Cepat' di atas. Saat HP terlipat, usap layar cover ke bawah lalu ketuk ubin FlipDeck."
                        )
                        GuideStep(
                            step = "2",
                            text = "Metode Alternatif (Usap Atas): Aktifkan 'Pintasan Notifikasi Cover (Senyap)'. Saat HP terlipat, usap layar cover ke atas lalu ketuk kartu FlipDeck."
                        )
                        GuideStep(
                            step = "3",
                            text = "Catatan ColorOS: Menu 'Aplikasi Mini' & 'Widget Layar Depan' bawaan OPPO memang mengunci daftar paket tertentu saja (whitelist sistem), sehingga pemicu Quick Tile & Notifikasi di atas adalah jalur paling stabil tanpa root di Android 17."
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = onOpenDisplaySettings,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.primary
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("open_display_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Buka Pengaturan Layar",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }

        // 5. Hidden Apps Manager (only shown when user has hidden apps)
        if (hiddenApps.isNotEmpty()) {
            item(key = "card_hidden_apps") {
                SettingsCard(
                    icon = Icons.Rounded.VisibilityOff,
                    title = "Aplikasi Tersembunyi (${hiddenApps.size})"
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        hiddenApps.forEach { app ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                    .clickable { onUnhideApp(app.packageName) }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                    .testTag("unhide_${app.packageName}"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AppIconImage(
                                    entry = app,
                                    iconCache = iconCache,
                                    size = 30.dp
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = app.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = Icons.Rounded.Visibility,
                                    contentDescription = "Tampilkan ${app.label}",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 6. Android 17 Stability & Cover Display Diagnostics
        item(key = "card_diagnostics") {
            SettingsCard(
                icon = Icons.Rounded.Shield,
                title = "Stabilitas & Diagnostik Android 17"
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Anti-Crash Guard Aktif • Zero Private API Reflection",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                DiagnosticRow("Sistem OS", "Android ${diagnostics.androidRelease} (API ${diagnostics.sdkInt})")
                DiagnosticRow("Perangkat", "${diagnostics.manufacturer} ${diagnostics.deviceModel}")
                DiagnosticRow(
                    "Layar Aktif",
                    "Display #${diagnostics.activeDisplayId} (${diagnostics.displayCount} layar terdeteksi)"
                )
                DiagnosticRow(
                    "Resolusi / DPI",
                    "${diagnostics.widthPx}×${diagnostics.heightPx}px • ${diagnostics.densityDpi} dpi"
                )
                DiagnosticRow(
                    "Status Cover Screen",
                    if (diagnostics.isLikelyCoverDisplay) "Layar Eksternal Aktif" else "Layar Utama"
                )
                DiagnosticRow("Aplikasi Terbaca", "${diagnostics.installedAppCount} aplikasi")
                diagnostics.lastLaunchNote?.let { note ->
                    DiagnosticRow("Peluncuran Terakhir", note)
                }
            }
        }
    }
}

@Composable
private fun SettingsCard(
    icon: ImageVector,
    title: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .border(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant,
                RoundedCornerShape(18.dp)
            )
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        content()
    }
}

@Composable
private fun SelectablePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .heightIn(min = 44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHigh
                }
            )
            .border(
                width = 0.8.dp,
                color = if (selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.outlineVariant
                },
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) {
                MaterialTheme.colorScheme.onPrimary
            } else {
                MaterialTheme.colorScheme.onSurface
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ToggleSettingRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 6.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = MaterialTheme.colorScheme.primary
            )
        )
    }
}

@Composable
private fun GuideStep(step: String, text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = step,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun DiagnosticRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
