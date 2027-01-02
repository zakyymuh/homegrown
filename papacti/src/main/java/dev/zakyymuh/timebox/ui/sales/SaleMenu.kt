package dev.zakyymuh.timebox.ui.sales

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.zakyymuh.timebox.core.collection.DexEntry
import dev.zakyymuh.timebox.core.collection.DexForm
import dev.zakyymuh.timebox.core.collection.Listings
import dev.zakyymuh.timebox.core.collection.Offer
import dev.zakyymuh.timebox.core.collection.SaleEvent
import dev.zakyymuh.timebox.core.collection.SaleType
import dev.zakyymuh.timebox.core.icons.PixelIcon
import dev.zakyymuh.timebox.core.motor.Money
import dev.zakyymuh.timebox.data.SaleRepository
import dev.zakyymuh.timebox.ui.common.DateField
import dev.zakyymuh.timebox.ui.common.softFieldColors
import dev.zakyymuh.timebox.ui.icons.IconButtonRound
import dev.zakyymuh.timebox.ui.icons.PixelGlyph
import dev.zakyymuh.timebox.ui.plants.Choice
import dev.zakyymuh.timebox.ui.theme.Fresh
import dev.zakyymuh.timebox.ui.theme.Label
import dev.zakyymuh.timebox.ui.theme.Small
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/** What the sale menu needs, the same from Collection, the Sale page and a plant's page. */
class SaleMenu(private val repo: SaleRepository, private val scope: CoroutineScope) {
    val events: StateFlow<List<SaleEvent>> = repo.eventsFlow()
        .stateIn(scope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val zone: ZoneId get() = repo.zone

    fun now(): Instant = repo.now()

    /** Puts plants on sale; [onDone] gets how many went. */
    fun list(percents: Map<Long, Int>, offer: Offer, onDone: (Int) -> Unit) {
        scope.launch { onDone(repo.list(percents, offer)) }
    }

    fun unlist(ids: Collection<Long>) {
        scope.launch { repo.unlist(ids) }
    }

    fun setPrice(id: Long, price: Long?) {
        scope.launch { repo.setPrice(id, price) }
    }
}

/** The time, read again every 20 seconds, so "5h left" keeps up while the page is open. */
@Composable
fun rememberNow(read: () -> Instant): Instant {
    val now by produceState(read()) {
        while (true) {
            delay(20_000)
            value = read()
        }
    }
    return now
}

/** The four ways to sell, then [extra]: what else the marked plants can do. */
@Composable
fun SaleTypeRow(onPick: (SaleType) -> Unit, modifier: Modifier = Modifier, extra: @Composable () -> Unit = {}) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
        SaleType.entries.forEach { type -> SaleMenuItem(type.icon, type.label) { onPick(type) } }
        extra()
    }
}

@Composable
fun SaleMenuItem(icon: PixelIcon, label: String, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clip(RoundedCornerShape(16.dp)).clickable(onClick = onClick).padding(horizontal = 6.dp, vertical = 8.dp),
    ) {
        PixelGlyph(icon, size = 34.dp)
        Text(label, style = Small, color = Fresh.Ink, maxLines = 1, modifier = Modifier.padding(top = 6.dp))
    }
}

/** Slides up at the bottom while plants are marked. */
@Composable
fun SaleMenuBar(onPick: (SaleType) -> Unit, extra: @Composable () -> Unit) {
    SaleTypeRow(
        onPick,
        Modifier
            .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
            .background(Fresh.Pastel)
            .navigationBarsPadding()
            .padding(horizontal = 8.dp, vertical = 10.dp),
        extra,
    )
}

/** The same four ways in a sheet, from one plant's page. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SaleTypeSheet(name: String, onPick: (SaleType) -> Unit, onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = Fresh.Page) {
        Text("How to sell $name", style = MaterialTheme.typography.titleLarge, color = Fresh.Ink, modifier = Modifier.padding(horizontal = 20.dp))
        SaleTypeRow(onPick, Modifier.padding(horizontal = 8.dp, vertical = 20.dp))
    }
}

/**
 * One offer for [plants]: the settings they share, then each plant with its price worked out
 * from its card. A discount is set for all of them, and can differ per plant.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfferSheet(menu: SaleMenu, type: SaleType, plants: List<DexEntry>, onDone: () -> Unit, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val events by menu.events.collectAsStateWithLifecycle()
    val zone = menu.zone
    val now = rememberNow(menu::now)
    val today = remember { menu.now().atZone(zone).toLocalDate() }

    var percent by remember { mutableIntStateOf(type.percents.first) }
    val own = remember { mutableStateMapOf<Long, Int>() }
    var hours by remember { mutableIntStateOf(Listings.DEFAULT_FLASH_HOURS) }
    // A running or coming event, or null while making a new one.
    var event by remember { mutableStateOf<SaleEvent?>(null) }
    var makingNew by remember { mutableStateOf(false) }
    var eventName by remember { mutableStateOf("") }
    var firstDay by remember { mutableStateOf(today) }
    var lastDay by remember { mutableStateOf(today.plusDays(13)) }
    var endDay by remember { mutableStateOf(today.plusDays(1)) }
    var endTime by remember { mutableStateOf(LocalTime.of(21, 0)) }
    var saving by remember { mutableStateOf(false) }

    LaunchedEffect(events) {
        if (type == SaleType.SEASONAL && event == null && !makingNew) {
            events.firstOrNull()?.let {
                event = it
                percent = it.percent
            }
        }
    }

    val offer = when (type) {
        SaleType.BASIC -> Offer.Basic
        SaleType.SEASONAL -> Offer.Seasonal(event ?: SaleEvent(0, eventName, firstDay, lastDay, percent))
        SaleType.FLASH -> Offer.Flash(hours)
        SaleType.AUCTION -> Offer.Auction(endDay.atTime(endTime).atZone(zone).toInstant())
    }
    val discounted = type == SaleType.SEASONAL || type == SaleType.FLASH

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Fresh.Page,
    ) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PixelGlyph(type.icon, size = 34.dp)
                Spacer(Modifier.width(12.dp))
                Text(type.label, style = MaterialTheme.typography.headlineSmall, color = Fresh.Ink)
            }
            Spacer(Modifier.height(16.dp))

            when (type) {
                SaleType.BASIC -> Unit
                SaleType.SEASONAL -> {
                    if (events.isNotEmpty()) {
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            events.forEach { e ->
                                Choice(e.name, selected = event?.id == e.id) {
                                    event = e
                                    makingNew = false
                                    percent = e.percent
                                }
                            }
                            Choice("New", selected = event == null, icon = PixelIcon.ADD) {
                                event = null
                                makingNew = true
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                    }
                    if (event == null) {
                        TextField(
                            value = eventName,
                            onValueChange = { eventName = it.take(SaleEvent.MAX_NAME) },
                            placeholder = { Text("Name, e.g. Lebaran Sale", color = Fresh.InkSoft, style = Small) },
                            singleLine = true,
                            shape = RoundedCornerShape(20.dp),
                            colors = softFieldColors(),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(Modifier.height(10.dp))
                        DateField("First day", firstDay) {
                            firstDay = it
                            if (lastDay < it) lastDay = it
                        }
                        Spacer(Modifier.height(10.dp))
                        DateField("Last day", lastDay) { lastDay = it }
                        if (lastDay < firstDay || lastDay < today) Hint("The last day can't be before the first, or already over.")
                    }
                }
                SaleType.FLASH -> Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Listings.FLASH_HOURS.forEach { h -> Choice("$h hours", selected = hours == h) { hours = h } }
                }
                SaleType.AUCTION -> {
                    DateField("Ends on", endDay) { endDay = it }
                    Spacer(Modifier.height(10.dp))
                    Stepper("Closes at", endTime.toString(), onLess = { endTime = endTime.minusMinutes(30) }, onMore = { endTime = endTime.plusMinutes(30) })
                    if (!offer.isValid(now, zone)) Hint("Pick a time that hasn't passed yet.")
                    Hint("OB is 10% under the card's price. Each next bid (MB) adds ${Money.rupiah(Listings.BID_STEP)}.")
                }
            }
            if (discounted) {
                Spacer(Modifier.height(10.dp))
                Stepper(
                    "Discount",
                    "$percent%",
                    onLess = { percent = (percent - Listings.PERCENT_STEP).coerceIn(type.percents) },
                    onMore = { percent = (percent + Listings.PERCENT_STEP).coerceIn(type.percents) },
                )
            }

            Spacer(Modifier.height(18.dp))
            plants.forEach { plant ->
                val off = when {
                    type == SaleType.BASIC -> 0
                    discounted -> own[plant.id] ?: percent
                    else -> type.percents.first
                }
                OfferLine(
                    plant,
                    type,
                    off,
                    onOff = if (discounted && plants.size > 1) ({ own[plant.id] = it.coerceIn(type.percents) }) else null,
                )
            }

            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {
                    saving = true
                    menu.list(plants.associate { it.id to (own[it.id] ?: percent) }, offer) { went ->
                        saving = false
                        val text = when (went) {
                            0 -> "Nothing went on sale. Check the dates."
                            1 -> "1 plant is on the Sale page"
                            else -> "$went plants are on the Sale page"
                        }
                        Toast.makeText(context, text, Toast.LENGTH_SHORT).show()
                        if (went > 0) onDone()
                    }
                },
                enabled = !saving && plants.isNotEmpty() && offer.isValid(now, zone),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = Fresh.Ink, contentColor = Fresh.Page),
                modifier = Modifier.fillMaxWidth().height(56.dp),
            ) {
                Text(if (plants.size == 1) "Put 1 plant on sale" else "Put ${plants.size} plants on sale", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

/** One plant in the offer: its name, the card's price crossed out, and what it goes for. */
@Composable
private fun OfferLine(plant: DexEntry, type: SaleType, percent: Int, onOff: ((Int) -> Unit)?) {
    val card = plant.askingPrice ?: return
    val price = Listings.price(card, percent)
    Column(Modifier.fillMaxWidth().padding(bottom = 10.dp).clip(RoundedCornerShape(20.dp)).background(Fresh.Card).padding(horizontal = 16.dp, vertical = 12.dp)) {
        Text(plant.name, style = MaterialTheme.typography.titleMedium, color = Fresh.Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                if (price != card) Text(Money.rupiah(card), style = Small, color = Fresh.InkSoft, textDecoration = TextDecoration.LineThrough)
                Text(
                    if (type == SaleType.AUCTION) "OB ${Money.rupiah(price)}" else Money.rupiah(price),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Fresh.GreenDeep,
                )
                if (type == SaleType.AUCTION) Text("MB ${Money.rupiah(Listings.nextBid(price))}", style = Small, color = Fresh.InkSoft)
            }
            if (onOff != null) {
                StepButtons("$percent%", plant.name, onLess = { onOff(percent - Listings.PERCENT_STEP) }, onMore = { onOff(percent + Listings.PERCENT_STEP) })
            }
        }
    }
}

@Composable
private fun Stepper(label: String, value: String, onLess: () -> Unit, onMore: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Fresh.Card).padding(start = 18.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = Fresh.Ink, modifier = Modifier.weight(1f))
        StepButtons(value, label, onLess, onMore)
    }
}

@Composable
private fun StepButtons(value: String, of: String, onLess: () -> Unit, onMore: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButtonRound(PixelIcon.MINUS, onClick = onLess, description = "$of: less", container = Fresh.Page, size = 40.dp)
        Text(value, style = MaterialTheme.typography.titleMedium, color = Fresh.Ink, textAlign = TextAlign.Center, modifier = Modifier.width(60.dp))
        IconButtonRound(PixelIcon.ADD, onClick = onMore, description = "$of: more", container = Fresh.Page, size = 40.dp)
    }
}

@Composable
private fun Hint(text: String) {
    Text(text, style = Small, color = Fresh.InkSoft, modifier = Modifier.padding(start = 4.dp, top = 8.dp))
}

/**
 * Holds a plant for a buyer. An auction asks for the winning bid; anything else starts at
 * today's [price], which a negotiated one can replace.
 */
@Composable
fun BookDialog(name: String, price: Long?, auction: Boolean, onBook: (buyer: String, price: Long?) -> Unit, onDismiss: () -> Unit) {
    var buyer by remember { mutableStateOf("") }
    var agreed by remember { mutableStateOf(if (auction) null else price) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Fresh.Page,
        title = { Text(if (auction) "Who won $name?" else "Book $name") },
        text = {
            Column {
                TextField(
                    value = buyer,
                    onValueChange = { buyer = it.take(SaleRepository.MAX_BUYER) },
                    placeholder = { Text("Buyer's name", color = Fresh.InkSoft, style = Small) },
                    singleLine = true,
                    shape = RoundedCornerShape(20.dp),
                    colors = softFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(12.dp))
                Text(if (auction) "Winning bid" else "Agreed price", style = Label, color = Fresh.InkSoft, modifier = Modifier.padding(start = 4.dp, bottom = 6.dp))
                RupiahField(agreed, price?.let { (if (auction) "OB " else "") + Money.rupiah(it) } ?: "Rp", Modifier.fillMaxWidth()) { agreed = it }
                Hint("It stays on the Sale page, held for them, until you tap Sold or Release.")
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onBook(buyer, agreed) },
                enabled = buyer.isNotBlank() && (agreed ?: 0) in 1..DexForm.MAX_PRICE,
            ) { Text("Book") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
