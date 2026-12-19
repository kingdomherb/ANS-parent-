package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.Announcement
import com.example.data.AnsBranches
import com.example.data.AnsFormatters
import com.example.data.CalendarEvent
import com.example.ui.components.AnsEmptyState
import com.example.ui.components.BranchSelectorRow
import com.example.ui.components.StatusBadge

@Composable
fun InfoScreen(
    initialTab: Int = 0,
    isAdmin: Boolean,
    announcements: List<Announcement>,
    calendarEvents: List<CalendarEvent>,
    onDeleteAnnouncement: (String) -> Unit,
    onDeleteCalendarEvent: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    var branchFilter by remember { mutableStateOf("all") }
    var categoryFilter by remember { mutableStateOf("all") }

    val filteredAnnouncements = announcements.filter { item ->
        val matchBranch = branchFilter == "all" || item.branchId == "all" || item.branchId == branchFilter
        val matchCat = categoryFilter == "all" || item.category == categoryFilter
        matchBranch && matchCat
    }
    val filteredEvents = calendarEvents.filter { ev ->
        branchFilter == "all" || ev.branchId == "all" || ev.branchId == branchFilter
    }

    Column(modifier = modifier.fillMaxSize()) {
        PrimaryTabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Pengumuman") },
                modifier = Modifier.testTag("info_tab_announcements")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Kalender Sekolah") },
                modifier = Modifier.testTag("info_tab_calendar")
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BranchSelectorRow(
                selectedBranchId = branchFilter,
                includeAllOption = true,
                onSelectBranch = { branchFilter = it }
            )
            if (selectedTab == 0) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        "all" to "Semua",
                        "pengumuman" to "Pengumuman",
                        "lomba" to "Info Lomba",
                        "agenda" to "Agenda",
                        "libur" to "Libur"
                    ).forEach { (code, label) ->
                        FilterChip(
                            selected = categoryFilter == code,
                            onClick = { categoryFilter = code },
                            label = { Text(label) }
                        )
                    }
                }
            }
        }

        if (selectedTab == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 100.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (filteredAnnouncements.isEmpty()) {
                    item {
                        AnsEmptyState(
                            icon = Icons.Filled.Campaign,
                            title = "Belum Ada Pengumuman",
                            description = "Pengumuman sekolah, info lomba, agenda parenting, dan libur akan tampil di sini."
                        )
                    }
                } else {
                    items(filteredAnnouncements, key = { it.id }) { item ->
                        AnnouncementCard(
                            item = item,
                            canDelete = isAdmin && !item.id.startsWith("ann_def_"),
                            onDelete = { onDeleteAnnouncement(item.id) }
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 100.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (filteredEvents.isEmpty()) {
                    item {
                        AnsEmptyState(
                            icon = Icons.Filled.CalendarMonth,
                            title = "Belum Ada Agenda Kalender",
                            description = "Jadwal kegiatan, libur sekolah, dan lomba akan ditampilkan di sini."
                        )
                    }
                } else {
                    items(filteredEvents, key = { it.id }) { ev ->
                        CalendarEventCard(
                            event = ev,
                            canDelete = isAdmin && !ev.id.startsWith("ev_def_"),
                            onDelete = { onDeleteCalendarEvent(ev.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AnnouncementCard(
    item: Announcement,
    canDelete: Boolean,
    onDelete: () -> Unit
) {
    val (bg, fg) = when (item.category) {
        "lomba" -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
        "libur" -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
        "agenda" -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        else -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
    }
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (item.pinned) 1.5.dp else 1.dp,
            color = if (item.pinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusBadge(AnsFormatters.announcementCategoryLabel(item.category), bg, fg)
                    StatusBadge(
                        AnsBranches.displayName(item.branchId),
                        MaterialTheme.colorScheme.surfaceVariant,
                        MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (item.pinned) {
                        Icon(
                            Icons.Filled.PushPin,
                            contentDescription = "Disematkan",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                if (canDelete) {
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Filled.Delete, contentDescription = "Hapus pengumuman", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            Text(item.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(item.body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(item.authorName, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                Text(item.dateStr, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun CalendarEventCard(
    event: CalendarEvent,
    canDelete: Boolean,
    onDelete: () -> Unit
) {
    val accent = when (event.eventType) {
        "lomba" -> Color(0xFFD99A00)
        "libur" -> Color(0xFFD9382E)
        "agenda" -> Color(0xFF4E9A3E)
        else -> Color(0xFF0B7DC2)
    }
    val dayText = event.eventDate.substringAfterLast("-").ifBlank { "—" }
    val monthText = when (event.eventDate.split("-").getOrNull(1)) {
        "12" -> "DES"
        "01" -> "JAN"
        "02" -> "FEB"
        else -> "BLN"
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(56.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.14f))
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(dayText, style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold), color = accent)
                    Text(monthText, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = accent)
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    StatusBadge(AnsFormatters.eventTypeLabel(event.eventType), accent.copy(alpha = 0.15f), accent)
                    if (event.eventType == "lomba") {
                        Icon(Icons.Filled.EmojiEvents, null, tint = accent, modifier = Modifier.size(16.dp))
                    }
                }
                Text(event.title, style = MaterialTheme.typography.titleSmall)
                if (event.timeLabel.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Filled.Schedule, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                        Text(event.timeLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                if (event.location.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Filled.LocationOn, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                        Text(event.location, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                if (event.description.isNotBlank()) {
                    Text(event.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                }
            }
            if (canDelete) {
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.Delete, contentDescription = "Hapus jadwal", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
