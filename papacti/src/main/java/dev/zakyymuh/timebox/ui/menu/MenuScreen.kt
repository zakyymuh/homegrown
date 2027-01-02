package dev.zakyymuh.timebox.ui.menu

import dev.zakyymuh.timebox.core.icons.PixelIcon
import dev.zakyymuh.timebox.ui.icons.PixelGlyph
import dev.zakyymuh.timebox.ui.icons.pixel
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.zakyymuh.timebox.core.feed.WaterToday
import dev.zakyymuh.timebox.core.plants.Plant
import dev.zakyymuh.timebox.ui.common.RoundButton
import dev.zakyymuh.timebox.ui.common.SettingsScreen
import dev.zakyymuh.timebox.ui.common.SoftCard
import dev.zakyymuh.timebox.ui.common.TopBar
import dev.zakyymuh.timebox.ui.pages.PillBarClearance
import dev.zakyymuh.timebox.ui.plants.toColor
import dev.zakyymuh.timebox.ui.theme.Fresh

/** One tile of the menu. */
private class MenuItem(val icon: PixelIcon, val label: String, val onOpen: () -> Unit)

/** Everything that isn't selling: what to water today, then a tile for each of the other screens. */
@Composable
fun MenuScreen(
    viewModel: MenuViewModel,
    onOpenWatering: () -> Unit,
    onOpenLight: () -> Unit,
    onOpenSoil: () -> Unit,
    onOpenBreeding: () -> Unit,
    onOpenHistory: () -> Unit,
) {
    val waterToday by viewModel.waterToday.collectAsStateWithLifecycle()

    LifecycleResumeEffect(Unit) {
        viewModel.refresh()
        onPauseOrDispose { }
    }
    // Saved: picking light or dark recreates the activity, and Settings should stay open.
    var settings by rememberSaveable { mutableStateOf(false) }
    val items = listOf(
        MenuItem(PixelIcon.WATERING, "Watering schedule", onOpenWatering),
        MenuItem(PixelIcon.LIGHT, "Lighting", onOpenLight),
        MenuItem(PixelIcon.SOIL, "Soil water", onOpenSoil),
        MenuItem(PixelIcon.BREEDING, "Breeding", onOpenBreeding),
        MenuItem(PixelIcon.HISTORY, "History", onOpenHistory),
    )

    Scaffold(containerColor = Fresh.Page) { insets ->
        Box(Modifier.padding(insets).fillMaxSize()) {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
                TopBar(title = "Menu", onBack = null) {
                    RoundButton(onClick = { settings = true }, size = 44.dp, description = "Settings") {
                        PixelGlyph(PixelIcon.SETTINGS, size = 26.dp)
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    waterToday?.let { WaterTodayCard(it, onOpenWatering) }
                    // Two a row; an odd one out takes the whole row.
                    items.chunked(2).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            row.forEach { MenuTile(it, Modifier.weight(1f)) }
                        }
                    }
                }
                // Clear of the floating page bar.
                Spacer(Modifier.height(PillBarClearance))
            }
            if (settings) SettingsScreen(onClose = { settings = false })
        }
    }
}

@Composable
private fun MenuTile(item: MenuItem, modifier: Modifier) {
    SoftCard(onClick = item.onOpen, modifier = modifier) {
        PixelGlyph(item.icon, size = 56.dp)
        Spacer(Modifier.height(12.dp))
        Text(item.label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = Fresh.Ink)
    }
}

@Composable
private fun WaterTodayCard(today: WaterToday, onOpen: () -> Unit) {
    SoftCard(color = Fresh.Pastel, onClick = onOpen) {
        Text("Water today", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Fresh.GreenDeep)
        Spacer(Modifier.height(8.dp))
        if (today.due.isEmpty()) {
            Text(
                if (today.allDone) "All watered today" else "Nothing to water today",
                style = MaterialTheme.typography.bodyLarge,
                color = Fresh.GreenDeep,
            )
        }
        today.due.forEach { ScheduleLine(it, done = false) }
        today.watered.forEach { ScheduleLine(it, done = true) }
    }
}

/** A schedule item: its colour, its place and its name, ticked once [done]. */
@Composable
private fun ScheduleLine(plant: Plant, done: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 3.dp)) {
        Box(Modifier.size(10.dp).clip(CircleShape).background(plant.colour.toColor()))
        Spacer(Modifier.width(10.dp))
        PixelGlyph(plant.location.pixel, size = 20.dp, description = plant.location.label)
        Spacer(Modifier.width(6.dp))
        Text(plant.name, style = MaterialTheme.typography.bodyLarge, color = if (done) Fresh.InkSoft else Fresh.Ink)
        if (done) {
            Spacer(Modifier.width(6.dp))
            PixelGlyph(PixelIcon.CHECK, size = 20.dp, description = "Watered")
        }
    }
}
