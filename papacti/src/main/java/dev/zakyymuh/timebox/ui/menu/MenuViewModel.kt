package dev.zakyymuh.timebox.ui.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zakyymuh.timebox.core.feed.WaterToday
import dev.zakyymuh.timebox.core.feed.WateringPosts
import dev.zakyymuh.timebox.data.PlantRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.Clock
import java.time.LocalDate

/** The Menu page's "Water today" card. */
class MenuViewModel(plants: PlantRepository, private val clock: Clock) : ViewModel() {

    private val todayDate = MutableStateFlow(LocalDate.now(clock))

    /** What to water today, or what was watered; null until the database has answered, so nothing flashes. */
    val waterToday: StateFlow<WaterToday?> = combine(plants.plantsFlow(), plants.wateringsFlow(), todayDate) { plantList, waterings, date ->
        WateringPosts.today(plantList, waterings, date)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** Re-reads today, for when the app comes back after midnight. */
    fun refresh() {
        todayDate.value = LocalDate.now(clock)
    }
}
