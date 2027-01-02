package dev.zakyymuh.timebox.ui.menu

import androidx.room.Room
import dev.zakyymuh.timebox.TestClock
import dev.zakyymuh.timebox.core.feed.WaterToday
import dev.zakyymuh.timebox.core.plants.PlantColour
import dev.zakyymuh.timebox.core.plants.PlantForm
import dev.zakyymuh.timebox.data.PlantRepository
import dev.zakyymuh.timebox.data.TimeboxDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class MenuViewModelTest {

    // 18:00 Saturday 7 Nov in Jakarta; +7h is 01:00 Sunday 8 Nov.
    private val clock = TestClock(Instant.parse("2026-11-07T11:00:00Z"), ZoneId.of("Asia/Jakarta"))
    private val afterMidnight = Instant.parse("2026-11-07T18:00:00Z")

    private lateinit var db: TimeboxDatabase
    private lateinit var plants: PlantRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        db = Room.inMemoryDatabaseBuilder(RuntimeEnvironment.getApplication(), TimeboxDatabase::class.java)
            .allowMainThreadQueries().build()
        plants = PlantRepository(db.plantDao(), clock)
    }

    @After
    fun tearDown() {
        db.close()
        Dispatchers.resetMain()
    }

    private suspend fun MenuViewModel.await(check: (WaterToday) -> Boolean) =
        withTimeout(5_000) { waterToday.filterNotNull().first(check) }

    private fun d(day: Int) = LocalDate.of(2026, 11, day)

    private suspend fun plant(name: String, everyDays: Int, lastWatered: LocalDate) =
        plants.save(0, PlantForm(
            name = name, colour = PlantColour.MOSS, repeats = true,
            everyDays = everyDays, onceDate = d(7), lastWatered = lastWatered,
        ))

    @Test
    fun `water today lists what is due, then what was watered`() = runBlocking {
        val aloe = plant("Aloe", everyDays = 3, lastWatered = d(4)) // due today, the 7th
        plant("Cactus", everyDays = 5, lastWatered = d(3)) // due the 8th
        val model = MenuViewModel(plants, clock)
        assertEquals(listOf("Aloe"), model.await { it.due.isNotEmpty() }.due.map { it.name })

        plants.water(aloe)
        val after = model.await { it.due.isEmpty() }
        assertEquals(listOf("Aloe"), after.watered.map { it.name })
        assertTrue(after.allDone)
    }

    @Test
    fun `after midnight refresh shows the new day`() = runBlocking {
        plant("Cactus", everyDays = 5, lastWatered = d(3)) // due the 8th
        val model = MenuViewModel(plants, clock)
        assertTrue(model.await { true }.due.isEmpty())

        clock.now = afterMidnight
        model.refresh()

        assertEquals(listOf("Cactus"), model.await { it.due.isNotEmpty() }.due.map { it.name })
    }
}
