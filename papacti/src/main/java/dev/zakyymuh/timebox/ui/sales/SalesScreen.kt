package dev.zakyymuh.timebox.ui.sales

import java.time.ZoneId
import java.time.Instant
import dev.zakyymuh.timebox.ui.pages.PillBarClearance
import dev.zakyymuh.timebox.ui.location.SelectionBar
import dev.zakyymuh.timebox.ui.collection.DexPhoto
import dev.zakyymuh.timebox.core.icons.PixelIcon
import dev.zakyymuh.timebox.core.collection.SaleType
import dev.zakyymuh.timebox.core.collection.SaleKind
import dev.zakyymuh.timebox.core.collection.Listings
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.activity.compose.BackHandler
import android.widget.Toast
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.background
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.zakyymuh.timebox.core.collection.Sale
import dev.zakyymuh.timebox.core.collection.SaleForm
import dev.zakyymuh.timebox.core.collection.Sales
import dev.zakyymuh.timebox.core.collection.SalesTotals
import dev.zakyymuh.timebox.core.motor.Money
import androidx.compose.ui.platform.LocalContext
import dev.zakyymuh.timebox.core.collection.DexEntry
import dev.zakyymuh.timebox.ui.collection.DexCard
import dev.zakyymuh.timebox.ui.collection.ShareCard
import dev.zakyymuh.timebox.ui.common.SoftCard
import dev.zakyymuh.timebox.ui.common.TopBar
import dev.zakyymuh.timebox.ui.plants.Choice
import dev.zakyymuh.timebox.ui.theme.Fresh
import dev.zakyymuh.timebox.ui.theme.Label
import dev.zakyymuh.timebox.ui.theme.Small
import kotlinx.coroutines.launch
import java.time.format.DateTimeFormatter

private val soldFormat = DateTimeFormatter.ofPattern("d MMM yyyy")

/**
 * The Sale page: the totals, then two tabs. For sale is a grid of the plants up for sale, the
 * soonest to end first, which the chips narrow to one type; hold one to mark several and change
 * how they are sold. Sold is every sale as a photo card, newest first: tap opens the plant, a
 * long press changes or deletes the sale.
 */
@Composable
fun SalesScreen(
    viewModel: SalesViewModel,
    onBack: (() -> Unit)?,
    onOpenPlant: (Long) -> Unit,
    /** True while plants are being marked. */
    onSelecting: (Boolean) -> Unit = {},
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val pager = rememberPagerState { 2 }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val now = rememberNow(viewModel.saleMenu::now)
    val zone = viewModel.saleMenu.zone
    var editing by remember { mutableStateOf<Sale?>(null) }
    // One type, or null for all; the marked plants; and the type they are changing to.
    var filter by rememberSaveable { mutableStateOf<SaleType?>(null) }
    var picked by rememberSaveable { mutableStateOf(emptyList<Long>()) }
    var offering by rememberSaveable { mutableStateOf<SaleType?>(null) }
    // A marked plant can go home by itself when its timer ends, so only those still here count.
    val marked = state?.forSale?.filter { it.id in picked }.orEmpty()
    val selecting = marked.isNotEmpty()
    BackHandler(enabled = selecting) { picked = emptyList() }
    LaunchedEffect(selecting) { onSelecting(selecting) }

    offering?.let { type ->
        val ready = marked.filter { it.canList }
        if (ready.isNotEmpty()) {
            OfferSheet(
                viewModel.saleMenu,
                type,
                ready,
                onDone = {
                    offering = null
                    picked = emptyList()
                },
                onDismiss = { offering = null },
            )
        }
    }
    val mark: (DexEntry) -> Unit = { plant ->
        when {
            plant.id in picked -> picked = picked - plant.id
            plant.canList -> picked = picked + plant.id
            else -> Toast.makeText(context, "It's booked. Open it and tap Release first", Toast.LENGTH_SHORT).show()
        }
    }

    editing?.let { sale ->
        RecordSaleSheet(
            title = "Change this sale",
            initial = SaleForm(sale.kind, sale.quantity, sale.price, sale.soldOn, sale.note),
            onSave = { form ->
                editing = null
                viewModel.edit(sale.id, form)
            },
            onDismiss = { editing = null },
            onDelete = {
                editing = null
                viewModel.delete(sale.id)
            },
        )
    }

    Scaffold(
        containerColor = Fresh.Page,
        bottomBar = {
            if (selecting) {
                SaleMenuBar(onPick = { offering = it }) {
                    SaleMenuItem(PixelIcon.COLLECTION, "Take off") {
                        viewModel.saleMenu.unlist(marked.map { it.id })
                        picked = emptyList()
                    }
                }
            }
        },
    ) { insets ->
        Column(Modifier.padding(insets).fillMaxSize()) {
            Column(Modifier.padding(horizontal = 20.dp)) {
                if (selecting) {
                    SelectionBar(marked.size, onClose = { picked = emptyList() })
                } else {
                    TopBar(title = "Sales", onBack = onBack)
                }
            }
            val s = state ?: return@Column
            TotalsCard(s.totals, Modifier.padding(horizontal = 20.dp))
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(horizontal = 20.dp)) {
                Choice("For sale · ${s.forSale.size}", selected = pager.currentPage == 0) { scope.launch { pager.animateScrollToPage(0) } }
                Choice("Sold · ${s.sold.size}", selected = pager.currentPage == 1) {
                    picked = emptyList()
                    scope.launch { pager.animateScrollToPage(1) }
                }
            }
            Spacer(Modifier.height(16.dp))
            // Tabs change by tapping: a swipe moves between the app's pages.
            HorizontalPager(state = pager, userScrollEnabled = false, modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.Top) { page ->
                Column(Modifier.fillMaxSize()) {
                    if (page == 0) {
                        if (s.forSale.isEmpty()) {
                            Hint("Nothing for sale. In Collection, hold a plant to mark it, then pick how to sell it.")
                        } else {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp),
                            ) {
                                Choice("All", selected = filter == null) { filter = null }
                                SaleType.entries.forEach { type ->
                                    Choice(type.label, selected = filter == type, icon = type.icon) { filter = type }
                                }
                            }
                            Spacer(Modifier.height(16.dp))
                            val shelf = Listings.shelf(s.forSale, filter)
                            if (shelf.isEmpty()) Hint("Nothing of this type right now.")
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(2),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = PillBarClearance),
                            ) {
                                items(shelf, key = { it.id }) { plant ->
                                    ForSaleCard(
                                        plant,
                                        now,
                                        zone,
                                        picked = plant.id in picked,
                                        onOpen = { if (selecting) mark(plant) else onOpenPlant(plant.id) },
                                        onHold = { mark(plant) },
                                        onShare = if (selecting) {
                                            null
                                        } else {
                                            {
                                                scope.launch {
                                                    ShareCard.sharePlantForSale(context, plant.photo, plant.name, plant.salePrice, plant.species, plant.note)
                                                }
                                            }
                                        },
                                    )
                                }
                            }
                        }
                    } else if (s.sold.isEmpty()) {
                        Hint("Nothing sold yet.")
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = PillBarClearance),
                        ) {
                            items(s.sold, key = { it.id }) { sale ->
                                SoldCard(
                                    sale,
                                    photo = sale.dexId?.let { s.photos[it] },
                                    onOpen = { sale.dexId?.let(onOpenPlant) },
                                    onHold = { editing = sale },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * A plant on the shelf: the rose frame, its type and time left on the photo, what it goes for
 * with the card's price struck out, and a round share button that shares it as a story without
 * opening the card (none while plants are being marked).
 */
@Composable
private fun ForSaleCard(
    plant: DexEntry,
    now: Instant,
    zone: ZoneId,
    picked: Boolean,
    onOpen: () -> Unit,
    onHold: () -> Unit,
    onShare: (() -> Unit)?,
) {
    DexCard(
        plant,
        modifier = if (picked) Modifier else Modifier.saleBorder(24.dp),
        overlay = {
            plant.listing?.let { SaleTag(it, now, zone, Modifier.align(Alignment.TopStart).padding(8.dp)) }
            plant.salePrice?.let { price ->
                val auction = plant.listing?.type == SaleType.AUCTION && plant.listing?.booked != true
                PricePill(
                    price,
                    Modifier.align(Alignment.BottomStart).padding(8.dp),
                    old = plant.askingPrice?.takeIf { it > price && !auction },
                    label = if (auction) "OB" else null,
                )
            }
            if (onShare != null) StoryShareButton(onClick = onShare, modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp))
        },
        picked = picked,
        onLongClick = onHold,
        onClick = onOpen,
    )
}

@Composable
private fun TotalsCard(totals: SalesTotals, modifier: Modifier) {
    SoftCard(color = Fresh.Pastel, corner = 24.dp, modifier = modifier.fillMaxWidth()) {
        Text("All time", style = Label, color = Fresh.GreenDeep.copy(alpha = 0.75f))
        Text(
            "${totals.items} sold · ${Money.rupiah(totals.earned)}",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = Fresh.GreenDeep,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            "This month: ${totals.monthItems} · ${Money.rupiah(totals.monthEarned)}",
            style = MaterialTheme.typography.bodyMedium,
            color = Fresh.GreenDeep,
        )
    }
}

/** A sale: the plant's photo with what it sold for, its name, the day, and the note (who bought it). */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SoldCard(sale: Sale, photo: String?, onOpen: () -> Unit, onHold: () -> Unit) {
    Column(
        Modifier
            .clip(RoundedCornerShape(24.dp))
            .background(Fresh.Card)
            .combinedClickable(onClickLabel = "Open plant", onLongClickLabel = "Change sale", onClick = onOpen, onLongClick = onHold)
            .padding(8.dp),
    ) {
        Box(Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(18.dp))) {
            DexPhoto(photo, Modifier.matchParentSize(), wished = false)
            PricePill(sale.price, Modifier.align(Alignment.BottomStart).padding(8.dp))
        }
        Column(Modifier.padding(horizontal = 6.dp, vertical = 8.dp)) {
            Text(sale.plantName, style = MaterialTheme.typography.titleMedium, color = Fresh.Ink, maxLines = 2, overflow = TextOverflow.Ellipsis)
            // An old pup or cutting sale says what it was; the rest are whole plants.
            if (sale.kind != SaleKind.WHOLE) Text("${sale.kind.label}, ${sale.quantity}", style = Small, color = Fresh.InkSoft, maxLines = 1)
            Text("Sold ${sale.soldOn.format(soldFormat)}", style = Small, color = Fresh.InkSoft, maxLines = 1)
            if (sale.note.isNotBlank()) Text(sale.note, style = Small, color = Fresh.InkSoft, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun Hint(text: String) {
    Text(text, style = MaterialTheme.typography.bodyLarge, color = Fresh.InkSoft.copy(alpha = 0.75f), modifier = Modifier.padding(horizontal = 20.dp))
}
