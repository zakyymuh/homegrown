package dev.zakyymuh.timebox.ui.collection

import dev.zakyymuh.timebox.ui.sales.rememberNow
import dev.zakyymuh.timebox.ui.sales.SaleTypeSheet
import dev.zakyymuh.timebox.ui.sales.SaleMenuItem
import dev.zakyymuh.timebox.ui.sales.SaleMenuBar
import dev.zakyymuh.timebox.ui.sales.OfferSheet
import dev.zakyymuh.timebox.ui.sales.BookDialog
import dev.zakyymuh.timebox.core.collection.SaleType
import dev.zakyymuh.timebox.core.collection.Listings
import dev.zakyymuh.timebox.core.icons.PixelIcon
import dev.zakyymuh.timebox.ui.icons.PixelGlyph
import dev.zakyymuh.timebox.ui.icons.PixelText
import dev.zakyymuh.timebox.ui.icons.pixel
import dev.zakyymuh.timebox.ui.icons.IconButtonRound
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FabPosition
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.zakyymuh.timebox.core.collection.Dex
import dev.zakyymuh.timebox.core.collection.DexEntry
import dev.zakyymuh.timebox.core.collection.DexForm
import dev.zakyymuh.timebox.core.collection.DexShot
import dev.zakyymuh.timebox.core.collection.DexSort
import dev.zakyymuh.timebox.core.dictionary.Dictionary
import dev.zakyymuh.timebox.core.dictionary.Species
import dev.zakyymuh.timebox.core.dictionary.SpeciesCatalog
import androidx.compose.material3.LocalTextStyle
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontStyle
import dev.zakyymuh.timebox.core.location.Location
import dev.zakyymuh.timebox.core.location.Moves
import dev.zakyymuh.timebox.ui.location.LocationIcon
import dev.zakyymuh.timebox.ui.location.LocationPicker
import dev.zakyymuh.timebox.ui.location.LocationRow
import dev.zakyymuh.timebox.ui.location.MoveDialog
import dev.zakyymuh.timebox.ui.location.MovesSection
import dev.zakyymuh.timebox.ui.location.SelectionBar
import dev.zakyymuh.timebox.ui.location.named
import dev.zakyymuh.timebox.core.motor.Money
import dev.zakyymuh.timebox.core.plants.Encyclopedia
import dev.zakyymuh.timebox.ui.common.AddButton
import dev.zakyymuh.timebox.ui.common.AddButtonClearance
import dev.zakyymuh.timebox.ui.common.Pill
import dev.zakyymuh.timebox.ui.common.RoundButton
import dev.zakyymuh.timebox.ui.common.SoftCard
import dev.zakyymuh.timebox.ui.common.TopBar
import dev.zakyymuh.timebox.ui.plants.Choice
import dev.zakyymuh.timebox.ui.sales.AskingPriceDialog
import androidx.compose.foundation.layout.BoxScope
import dev.zakyymuh.timebox.ui.sales.SoldDialog
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import dev.zakyymuh.timebox.ui.common.DateField
import dev.zakyymuh.timebox.ui.common.softFieldColors
import dev.zakyymuh.timebox.ui.theme.Fresh
import dev.zakyymuh.timebox.ui.theme.Label
import dev.zakyymuh.timebox.ui.theme.Small
import java.time.format.DateTimeFormatter

private val sinceFormat = DateTimeFormatter.ofPattern("d MMM yyyy")

/** "got 3 Mar 2026", telling same-species plants apart; blank when the day isn't known. */
internal fun gotOn(e: DexEntry): String = e.acquired?.let { "got ${it.format(sinceFormat)}" }.orEmpty()

/** The dex: two tabs, a grid of numbered cards. Wishes are grey until you get them. */
@Composable
fun CollectionScreen(
    viewModel: CollectionViewModel,
    onBack: (() -> Unit)?,
    onOpen: (Long) -> Unit,
    /** The +: a new plant, or a new wish from the wishlist. */
    onRegister: (owned: Boolean) -> Unit,
    onDictionary: () -> Unit,
    /** Told when picking plants starts and stops, so the page bar can step aside. */
    onSelecting: (Boolean) -> Unit = {},
    /** A tab to show (0 collection, 1 wishlist), e.g. after registering; [onTabShown] once it is. */
    requestTab: Int? = null,
    onTabShown: () -> Unit = {},
) {
    val all by viewModel.lists.collectAsStateWithLifecycle()
    // Page 0 is the collection, page 1 the wishlist; tap a tab to move (a swipe changes app page).
    val pager = rememberPagerState { 2 }
    LaunchedEffect(requestTab) {
        if (requestTab != null) {
            pager.scrollToPage(requestTab)
            onTabShown()
        }
    }
    val wishlist = pager.currentPage == 1
    val scope = rememberCoroutineScope()
    var sort by rememberSaveable { mutableStateOf(DexSort.Date) }
    // The lists open on All; wishes have no place, so the filter is the collection's only.
    var place by rememberSaveable { mutableStateOf<Location?>(null) }
    // ★ shows only starred plants, on either tab, together with the place filter.
    var starredOnly by rememberSaveable { mutableStateOf(false) }
    // Long-press starts picking plants, like a gallery; picked ids, in the order picked.
    var picked by rememberSaveable { mutableStateOf(emptyList<Long>()) }
    var moving by rememberSaveable { mutableStateOf(false) }
    val selecting = picked.isNotEmpty()
    // The sale type chosen for the marked plants, and the plant whose price is being set.
    var offering by rememberSaveable { mutableStateOf<SaleType?>(null) }
    var pricing by rememberSaveable { mutableStateOf<Long?>(null) }
    val context = LocalContext.current
    BackHandler(enabled = selecting) { picked = emptyList() }
    LaunchedEffect(selecting) { onSelecting(selecting) }

    if (moving && selecting) {
        val at = all?.grid?.filter { it.id in picked }?.mapNotNull { it.location }.orEmpty()
        MoveDialog(
            title = if (picked.size == 1) "Move 1 plant" else "Move ${picked.size} plants",
            choices = Location.entries,
            initial = if (at.isNotEmpty() && at.all { it == Location.INDOOR }) Location.FARM else Location.INDOOR,
            today = viewModel.todayDate(),
            onMove = { to, on, note ->
                moving = false
                viewModel.move(picked, to, on, note) { moved ->
                    picked = emptyList()
                    val text = when (moved) {
                        0 -> "They're already at ${to.named}"
                        1 -> "Moved 1 plant to ${to.named}"
                        else -> "Moved $moved plants to ${to.named}"
                    }
                    Toast.makeText(context, text, Toast.LENGTH_SHORT).show()
                }
            },
            onDismiss = { moving = false },
        )
    }

    offering?.let { type ->
        val marked = all?.grid?.filter { it.id in picked && it.canList }.orEmpty()
        if (marked.isNotEmpty()) {
            OfferSheet(
                viewModel.saleMenu,
                type,
                marked,
                onDone = {
                    offering = null
                    picked = emptyList()
                },
                onDismiss = { offering = null },
            )
        }
    }
    pricing?.let { id ->
        all?.grid?.firstOrNull { it.id == id }?.let { plant ->
            AskingPriceDialog(
                title = "Price for ${plant.name}",
                asking = plant.askingPrice,
                required = false,
                onSave = { price ->
                    pricing = null
                    viewModel.saleMenu.setPrice(id, price)
                },
                onDismiss = { pricing = null },
            )
        }
    }
    val mark: (Long) -> Unit = { id ->
        if (id in picked || all?.grid?.any { it.id == id && it.canList } == true) {
            picked = picked.toggled(id)
        } else {
            Toast.makeText(context, "Add a price first, then you can mark it", Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        containerColor = Fresh.Page,
        bottomBar = {
            if (selecting) {
                SaleMenuBar(onPick = { offering = it }) { SaleMenuItem(PixelIcon.FARM, "Move") { moving = true } }
            }
        },
    ) { insets ->
        Column(Modifier.padding(insets).fillMaxSize()) {
            Column(Modifier.padding(horizontal = 20.dp)) {
                if (selecting) {
                    SelectionBar(picked.size, onClose = { picked = emptyList() })
                } else {
                    TopBar(title = "My plants", onBack = onBack) {
                        RoundButton(onClick = { onRegister(!wishlist) }, size = 40.dp, description = if (wishlist) "Add a wish" else "Register a plant") {
                            PixelGlyph(PixelIcon.ADD, size = 24.dp)
                        }
                        Spacer(Modifier.width(8.dp))
                        RoundButton(onClick = onDictionary, size = 40.dp, description = "Dictionary") {
                            PixelGlyph(PixelIcon.DICTIONARY, size = 24.dp)
                        }
                        Spacer(Modifier.width(8.dp))
                        if (all != null) {
                            // Price is only kept for wishes, so the collection sorts by date or name.
                            val sorts = if (wishlist) DexSort.entries else listOf(DexSort.Date, DexSort.Name)
                            SortMenu(sort = if (sort in sorts) sort else DexSort.Date, sorts = sorts) { sort = it }
                        }
                    }
                }
            }
            val lists = all ?: return@Column
            // A plant up for sale is on the Sales shelf, not here; the count matches the grid.
            val owned = lists.grid
            val wished = lists.wishlist
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp),
            ) {
                Choice("Collection · ${owned.size}", selected = !wishlist) { scope.launch { pager.animateScrollToPage(0) } }
                Choice("Wishlist · ${wished.size}", selected = wishlist) { scope.launch { pager.animateScrollToPage(1) } }
            }
            Spacer(Modifier.height(10.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp),
            ) {
                Choice("Starred", selected = starredOnly, icon = if (starredOnly) PixelIcon.STAR else PixelIcon.STAR_OUTLINE) { starredOnly = !starredOnly }
                // The place chips sit in this same row (a scroll inside a scroll would not measure).
                if (!wishlist) {
                    Choice("All", selected = place == null) { place = null }
                    Location.entries.forEach { at -> Choice(at.named, selected = place == at, icon = at.pixel) { place = at } }
                }
            }
            Spacer(Modifier.height(16.dp))

            // While picking, the pages stay put: only collection plants move.
            HorizontalPager(
                state = pager,
                userScrollEnabled = false,
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.Top,
            ) { page ->
                val isWish = page == 1
                val pageSort = if (!isWish && sort == DexSort.Price) DexSort.Date else sort
                val onStar: (DexEntry) -> Unit = { e -> viewModel.setStarred(e.id, !e.starred) }
                if (isWish) {
                    DexGrid(pageSort.apply(Dex.starred(wished, starredOnly)), wishlist = true, onOpen = onOpen, onStar = onStar, starredOnly = starredOnly)
                } else {
                    DexGrid(
                        pageSort.apply(Dex.starred(Moves.filter(owned, place) { it.location }, starredOnly)),
                        wishlist = false,
                        gone = Dex.starred(Moves.filter(lists.gone, place) { it.location }, starredOnly),
                        onStar = onStar,
                        starredOnly = starredOnly,
                        picked = picked,
                        onOpen = { id -> if (selecting) mark(id) else onOpen(id) },
                        onPick = mark,
                        onPrice = if (selecting) null else { id -> pricing = id },
                    )
                }
            }
        }
    }
}

private fun List<Long>.toggled(id: Long): List<Long> = if (id in this) this - id else this + id

/**
 * One page of the collection screen: the grid, or a hint when it is empty. With [onPick],
 * a long-press picks a plant; [picked] are ringed.
 */
@Composable
private fun DexGrid(
    shown: List<DexEntry>,
    wishlist: Boolean,
    onOpen: (Long) -> Unit,
    picked: List<Long> = emptyList(),
    onPick: ((Long) -> Unit)? = null,
    /** Tapping the price on a tile. */
    onPrice: ((Long) -> Unit)? = null,
    /** Plants that died: greyed at the bottom, under their own heading; never picked. */
    gone: List<DexEntry> = emptyList(),
    /** The ☆ on each tile. */
    onStar: ((DexEntry) -> Unit)? = null,
    /** Only starred plants are shown, so an empty page says so. */
    starredOnly: Boolean = false,
) {
    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        if (shown.isEmpty() && gone.isEmpty() && starredOnly) {
            Text(
                "No starred plants here yet.",
                style = MaterialTheme.typography.headlineSmall,
                color = Fresh.InkSoft.copy(alpha = 0.75f),
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Tap the star on a plant to keep it here.",
                style = MaterialTheme.typography.bodyMedium,
                color = Fresh.InkSoft.copy(alpha = 0.6f),
            )
        } else if (shown.isEmpty() && gone.isEmpty()) {
            Text(
                if (wishlist) "Plants you dream of go here." else "Every plant you own, with its photo.",
                style = MaterialTheme.typography.headlineSmall,
                color = Fresh.InkSoft.copy(alpha = 0.75f),
            )
            Spacer(Modifier.height(8.dp))
            Text(
                if (wishlist) "Tap + to add one." else "Tap + to register one.",
                style = MaterialTheme.typography.bodyMedium,
                color = Fresh.InkSoft.copy(alpha = 0.6f),
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = dev.zakyymuh.timebox.ui.pages.PillBarClearance),
            ) {
                items(shown, key = { it.id }) { entry ->
                    DexCard(
                        entry,
                        picked = entry.id in picked,
                        onLongClick = onPick?.let { pick -> { pick(entry.id) } },
                        onStar = onStar?.takeIf { picked.isEmpty() }?.let { star -> { star(entry) } },
                        showPrice = !wishlist,
                        onPrice = onPrice?.let { price -> { price(entry.id) } },
                    ) { onOpen(entry.id) }
                }
                if (gone.isNotEmpty()) {
                    item(key = "gone", span = { GridItemSpan(maxLineSpan) }) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 12.dp)) {
                            Box(Modifier.weight(1f).height(1.dp).background(Fresh.InkSoft.copy(alpha = 0.25f)))
                            PixelGlyph(PixelIcon.DIED, size = 16.dp, modifier = Modifier.padding(start = 12.dp))
                            Text(
                                "Gone, ${gone.size}",
                                style = Label,
                                color = Fresh.InkSoft,
                                modifier = Modifier.padding(horizontal = 12.dp),
                            )
                            Box(Modifier.weight(1f).height(1.dp).background(Fresh.InkSoft.copy(alpha = 0.25f)))
                        }
                    }
                    items(gone, key = { "gone-${it.id}" }) { entry ->
                        DexCard(entry) { if (picked.isEmpty()) onOpen(entry.id) }
                    }
                }
            }
        }
    }
}

/** The order, e.g. Newest: opens the choice of order. */
@Composable
private fun SortMenu(sort: DexSort, sorts: List<DexSort>, onPick: (DexSort) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.clip(CircleShape).background(Fresh.Card).clickable { open = true }.padding(horizontal = 12.dp, vertical = 6.dp),
        ) {
            PixelGlyph(PixelIcon.SORT, size = 16.dp)
            Spacer(Modifier.width(6.dp))
            Text(sort.label, style = Small, color = Fresh.Ink)
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }, containerColor = Fresh.Page) {
            sorts.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            option.label,
                            color = Fresh.Ink,
                            fontWeight = if (option == sort) FontWeight.Bold else FontWeight.Normal,
                        )
                    },
                    onClick = {
                        open = false
                        onPick(option)
                    },
                )
            }
        }
    }
}

/**
 * A card: photo, title (genus and species), when it was got or a wish's price. [overlay] is
 * laid over the photo, in its box: the Sales shelf puts the price pill and share button there.
 * With [onStar], a ☆/★ in the photo's corner stars it.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun DexCard(
    entry: DexEntry,
    modifier: Modifier = Modifier,
    overlay: @Composable BoxScope.() -> Unit = {},
    picked: Boolean = false,
    onLongClick: (() -> Unit)? = null,
    onStar: (() -> Unit)? = null,
    /** The card's price under the name, or "Add a price"; [onPrice] changes it. */
    showPrice: Boolean = false,
    onPrice: (() -> Unit)? = null,
    onClick: () -> Unit,
) {
    Column(
        modifier
            .clip(RoundedCornerShape(24.dp))
            .background(Fresh.Card)
            .then(if (picked) Modifier.border(3.dp, Fresh.Green, RoundedCornerShape(24.dp)) else Modifier)
            .combinedClickable(onLongClickLabel = onLongClick?.let { "Select" }, onClick = onClick, onLongClick = onLongClick)
            .padding(8.dp),
    ) {
        Box(Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(18.dp))) {
            DexPhoto(entry.photo, Modifier.matchParentSize(), wished = !entry.owned || entry.died)
            overlay()
            if (onStar != null && !picked) {
                StarButton(entry.starred, onStar, Modifier.align(Alignment.TopEnd))
            }
            if (picked) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.align(Alignment.TopEnd).padding(8.dp).size(28.dp).clip(CircleShape).background(Color.White),
                ) {
                    PixelGlyph(PixelIcon.CHECK, size = 18.dp, description = "Picked")
                }
            }
        }
        Column(Modifier.padding(horizontal = 6.dp, vertical = 8.dp)) {
            Text(
                entry.name,
                style = MaterialTheme.typography.titleMedium,
                color = if (entry.owned && !entry.died) Fresh.Ink else Fresh.InkSoft,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (showPrice) {
                Text(
                    entry.askingPrice?.takeIf { entry.hasPrice }?.let(Money::rupiah) ?: "Add a price",
                    style = Label,
                    color = if (entry.hasPrice) Fresh.GreenDeep else Fresh.InkSoft,
                    maxLines = 1,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .then(if (onPrice != null) Modifier.clickable(onClickLabel = "Change the price", onClick = onPrice) else Modifier)
                        .padding(vertical = 6.dp),
                )
            }
            if (entry.owned) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        gotOn(entry),
                        style = Small,
                        color = Fresh.InkSoft,
                        maxLines = 1,
                        modifier = Modifier.weight(1f),
                    )
                    LocationIcon(entry.location)
                }
            }
            if (!entry.owned) {
                // A wish has no place yet, so its tile shows what it will need instead.
                SpeciesCatalog.find(entry.species)?.let { s ->
                    PixelText("${s.sunIcons} ${s.gritIcons}", style = Small, maxLines = 1)
                }
                Dex.price(entry.priceLow, entry.priceHigh)?.let {
                    Text(it, style = Small, color = Fresh.GreenDeep, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

/** One plant as a post: title and ☰ menu, photo diary, the note as its caption and its facts; children, actions and moves under it. */
@Composable
fun DexDetailScreen(
    viewModel: DexDetailViewModel,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onOpenEntry: (String) -> Unit,
    onOpenSpecies: (String) -> Unit,
    onOpenPlant: (Long) -> Unit,
    onBreed: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val shots by viewModel.shots.collectAsStateWithLifecycle()
    val origin by viewModel.origin.collectAsStateWithLifecycle()
    val children by viewModel.children.collectAsStateWithLifecycle()
    val moves by viewModel.moves.collectAsStateWithLifecycle()
    val diedIds by viewModel.diedIds.collectAsStateWithLifecycle()
    var repotting by rememberSaveable { mutableStateOf(false) }
    var dying by rememberSaveable { mutableStateOf(false) }
    var moving by rememberSaveable { mutableStateOf(false) }
    // How to sell it, then that offer; its price; holding it for a buyer; and the Sold pop-up.
    var listing by rememberSaveable { mutableStateOf(false) }
    var offering by rememberSaveable { mutableStateOf<SaleType?>(null) }
    var listAfterPrice by rememberSaveable { mutableStateOf(false) }
    var booking by rememberSaveable { mutableStateOf(false) }
    val now = rememberNow(viewModel.saleMenu::now)
    var pricing by rememberSaveable { mutableStateOf(false) }
    var selling by rememberSaveable { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    // The picked photos are framed square, then wait here while their note is asked for.
    var picked by remember { mutableStateOf<List<Uri>?>(null) }
    var framed by remember { mutableStateOf<List<Pair<Uri, android.graphics.RectF?>>?>(null) }
    var editing by remember { mutableStateOf<DexShot?>(null) }
    var deleting by remember { mutableStateOf<DexShot?>(null) }
    val pick = rememberPhotosPicker { uris -> picked = uris }
    picked?.let { uris ->
        FrameDialog(uris, onDone = { picked = null; framed = it }, onCancel = { picked = null })
    }
    framed?.let { uris ->
        PhotoNoteDialog(
            title = if (uris.size > 1) "Add a note · ${uris.size} photos" else "Add a note",
            hint = if (uris.size > 1) "It goes on every one; tap a photo later to change its own." else null,
            confirm = if (uris.size > 1) "Save ${uris.size} photos" else "Save photo",
            onSave = { note ->
                framed = null
                viewModel.addPhotos(uris, note) { failed ->
                    if (failed > 0) {
                        val text = if (failed == uris.size) "Couldn't read that photo" else "Couldn't read $failed of the photos"
                        Toast.makeText(context, text, Toast.LENGTH_SHORT).show()
                    }
                }
            },
            onDismiss = { framed = null },
        )
    }
    editing?.let { shot ->
        PhotoNoteDialog(
            initial = shot.note,
            title = if (shot.note.isBlank()) "Add a note" else "Change the note",
            confirm = "Save",
            onSave = { note ->
                editing = null
                viewModel.setNote(shot.id, note)
            },
            onDismiss = { editing = null },
            onShare = state.entry?.let { e ->
                {
                    scope.launch { ShareCard.sharePlant(context, shot.file, e.name, e.species, e.note) }
                }
            },
            onDelete = {
                editing = null
                deleting = shot
            },
            onMakeDefault = if (shot.file != state.entry?.photo) {
                {
                    editing = null
                    viewModel.setCover(shot.id)
                }
            } else {
                null
            },
        )
    }
    deleting?.let { shot ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            containerColor = Fresh.Page,
            title = { Text("Delete this photo?") },
            text = { Text("It's removed from your phone too. This can't be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    deleting = null
                    viewModel.deletePhoto(shot.id)
                }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Cancel") } },
        )
    }

    val parent = state.entry
    if (repotting && parent != null) {
        var removeOld by rememberSaveable { mutableStateOf(false) }
        CountDialog(
            title = "Repot ${parent.name}",
            text = "How many plants came out? Each joins your collection as ${parent.name}'s child.",
            confirm = { "Add $it" },
            onConfirm = { count ->
                repotting = false
                viewModel.repot(count, removeOld) { added ->
                    Toast.makeText(context, "$added plants added from ${parent.name}", Toast.LENGTH_SHORT).show()
                }
            },
            onDismiss = { repotting = false },
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clip(RoundedCornerShape(12.dp)).clickable { removeOld = !removeOld },
            ) {
                Checkbox(
                    checked = removeOld,
                    onCheckedChange = { removeOld = it },
                    colors = CheckboxDefaults.colors(checkedColor = Fresh.GreenDeep),
                )
                Column {
                    Text("The old pot is empty now", style = MaterialTheme.typography.bodyMedium, color = Fresh.Ink)
                    Text("Removes ${parent.name} and its photos; the new plants keep its name.", style = Small, color = Fresh.InkSoft)
                }
            }
        }
    }

    val kept = state.entry?.takeIf { it.inCollection }
    if (pricing && kept != null) {
        AskingPriceDialog(
            title = "Price for ${kept.name}",
            asking = kept.askingPrice,
            required = kept.forSale || listAfterPrice,
            onSave = { price ->
                pricing = false
                viewModel.saleMenu.setPrice(kept.id, price)
                if (listAfterPrice) listing = true
                listAfterPrice = false
            },
            onDismiss = {
                pricing = false
                listAfterPrice = false
            },
        )
    }
    // In the collection: Sale asks how, then it goes to the Sale page and leaves the grid, so go back there.
    if (listing && kept?.canList == true) {
        SaleTypeSheet(
            kept.name,
            onPick = {
                listing = false
                offering = it
            },
            onDismiss = { listing = false },
        )
    }
    offering?.let { type ->
        if (kept?.canList == true) {
            OfferSheet(
                viewModel.saleMenu,
                type,
                listOf(kept),
                onDone = {
                    offering = null
                    onBack()
                },
                onDismiss = { offering = null },
            )
        }
    }
    // On the Sale page: hold it for a buyer, or sell it.
    val shelved = kept?.takeIf { it.forSale }
    if (booking && shelved != null) {
        BookDialog(
            name = shelved.name,
            price = shelved.salePrice,
            auction = shelved.listing?.type == SaleType.AUCTION,
            onBook = { buyer, price ->
                booking = false
                viewModel.book(buyer, price) { booked ->
                    if (!booked) Toast.makeText(context, "Couldn't book it", Toast.LENGTH_SHORT).show()
                }
            },
            onDismiss = { booking = false },
        )
    }
    if (selling && shelved != null) {
        SoldDialog(
            name = shelved.name,
            asking = shelved.salePrice,
            onSold = { negotiated ->
                selling = false
                viewModel.sold(negotiated) { kept ->
                    if (kept) {
                        onBack()
                    } else {
                        Toast.makeText(context, "Couldn't save that sale", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            onDismiss = { selling = false },
        )
    }

    val movable = state.entry?.takeIf { it.inCollection }
    val here = movable?.location
    if (moving && movable != null && here != null) {
        MoveDialog(
            title = "Move ${movable.name}",
            choices = listOf(here.other),
            initial = here.other,
            today = viewModel.todayDate(),
            onMove = { to, on, note ->
                moving = false
                viewModel.move(to, on, note)
            },
            onDismiss = { moving = false },
        )
    }

    val living = state.entry?.takeIf { it.inCollection }
    if (dying && living != null) {
        DiedDialog(
            name = living.name,
            today = viewModel.todayDate(),
            onSave = { on, note ->
                dying = false
                viewModel.markDied(on, note)
            },
            onDismiss = { dying = false },
        )
    }

    // Deleted from the edit screen: nothing left to show here.
    LaunchedEffect(state) { if (state.loaded && state.entry == null) onBack() }

    Scaffold(containerColor = Fresh.Page) { insets ->
        Column(
            Modifier.padding(insets).padding(horizontal = 16.dp).fillMaxSize().verticalScroll(rememberScrollState()),
        ) {
            val e = state.entry
            // Up for sale: on the Sales shelf, with no Edit, Repot, Breed or sale button.
            val onShelf = e != null && e.inCollection && e.forSale
            TopBar(title = "", onBack = onBack)
            if (e == null) return@Column

            val share: () -> Unit = {
                scope.launch {
                    if (onShelf) {
                        ShareCard.sharePlantForSale(context, e.photo, e.name, e.salePrice, e.species, e.note)
                    } else {
                        ShareCard.sharePlant(context, e.photo, e.name, e.species, e.note)
                    }
                }
            }
            val place = e.location
            val menu = buildList {
                if (!e.readOnly && !onShelf) add(PostMenuItem("Edit", PixelIcon.EDIT, onClick = onEdit))
                add(PostMenuItem(if (e.starred) "Remove star" else "Star", if (e.starred) PixelIcon.STAR else PixelIcon.STAR_OUTLINE) { viewModel.setStarred(!e.starred) })
                if (!e.readOnly) add(PostMenuItem("Add photo", PixelIcon.ADD_PHOTO, onClick = pick))
                add(PostMenuItem("Share", PixelIcon.SHARE, onClick = share))
                if (e.inCollection && place != null) {
                    add(PostMenuItem(if (place.other == dev.zakyymuh.timebox.core.location.Location.FARM) "Move to farm" else "Move indoor", place.other.pixel) { moving = true })
                }
                if (e.inCollection) add(PostMenuItem("Mark as died", PixelIcon.DIED, danger = true) { dying = true })
            }

            // The plant as one post: header, photo, the note as its caption, then its facts.
            Column(Modifier.fillMaxWidth().clip(PostShape).background(Fresh.Card)) {
                PostHeader(e, menu)
                Box(Modifier.padding(horizontal = 8.dp)) {
                    PhotoDiary(
                        shots ?: emptyList(),
                        wished = !e.owned,
                        onAdd = null,
                        onEditNote = if (e.readOnly) null else { shot -> editing = shot },
                        cover = e.photo,
                        framed = onShelf,
                        onMakeDefault = if (e.readOnly) null else { shot -> viewModel.setCover(shot.id) },
                    )
                }
                Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 18.dp)) {
                    if (e.note.isNotBlank()) {
                        Text(e.note, style = MaterialTheme.typography.bodyLarge, color = Fresh.Ink, modifier = Modifier.padding(bottom = 12.dp))
                    }
                    PostFacts(
                        e,
                        sale = Listings.summary(e, now, viewModel.saleMenu.zone),
                        onPrice = if (e.inCollection) ({ pricing = true }) else null,
                        onSpecies = { onOpenSpecies(Dictionary.keyOf(e.species)) },
                    )
                    origin?.let { OriginLine(it, onOpenPlant, Modifier.padding(top = 8.dp), died = diedIds) }
                    val info = Encyclopedia.matching(e.name) ?: e.species.takeIf { it.isNotBlank() }?.let(Encyclopedia::matching)
                    if (info != null) {
                        FactLine(PixelIcon.DICTIONARY, "Read about ${info.name}", link = true, onClick = { onOpenEntry(info.id) }, modifier = Modifier.padding(top = 8.dp))
                    }
                }
            }

            ChildrenStack(children, onOpenPlant, Modifier.padding(top = 16.dp))

            Spacer(Modifier.height(20.dp))
            val soldOn = e.soldOn
            val diedOn = e.diedOn
            when {
                soldOn != null -> Text(
                    "Sold on ${soldOn.format(sinceFormat)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Fresh.InkSoft,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
                )
                diedOn != null -> {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 4.dp)) {
                        Text("Died on ${diedOn.format(sinceFormat)}", style = MaterialTheme.typography.bodyMedium, color = Fresh.InkSoft, modifier = Modifier.weight(1f))
                        TextButton(onClick = { viewModel.undoDied() }, modifier = Modifier.heightIn(min = 44.dp)) { Text("Undo", color = Fresh.GreenDeep) }
                    }
                    if (e.diedNote.isNotBlank()) {
                        Text(e.diedNote, style = Small, color = Fresh.InkSoft, modifier = Modifier.padding(horizontal = 4.dp))
                    }
                }
                onShelf -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    val booked = e.listing?.booked == true
                    val auction = e.listing?.type == SaleType.AUCTION
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { selling = true },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = Fresh.Ink, contentColor = Fresh.Page),
                            modifier = Modifier.weight(1f).height(56.dp),
                        ) {
                            PixelGlyph(PixelIcon.SOLD, size = 20.dp)
                            Spacer(Modifier.width(8.dp))
                            Text("Sold", style = MaterialTheme.typography.labelLarge)
                        }
                        OutlinedButton(
                            onClick = { if (booked) viewModel.release() else booking = true },
                            shape = CircleShape,
                            border = BorderStroke(1.5.dp, Fresh.Ink),
                            modifier = Modifier.weight(1f).height(56.dp),
                        ) {
                            PixelGlyph(if (booked) PixelIcon.UNLOCK else PixelIcon.ACCOUNT, size = 20.dp)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (booked) "Release" else if (auction) "Winner" else "Book",
                                style = MaterialTheme.typography.labelLarge,
                                color = Fresh.Ink,
                            )
                        }
                    }
                    if (!booked) {
                        TextButton(onClick = { viewModel.saleMenu.unlist(listOf(e.id)) }, modifier = Modifier.heightIn(min = 44.dp)) {
                            Text(if (e.listing?.ended(now) == true) "No bids, back to collection" else "Take off sale", color = Fresh.InkSoft)
                        }
                    }
                }
                e.inGrid -> Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { repotting = true },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = Fresh.Ink, contentColor = Fresh.Page),
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        modifier = Modifier.weight(1f).height(56.dp),
                    ) {
                        PixelGlyph(PixelIcon.COLLECTION, size = 20.dp)
                        Spacer(Modifier.width(6.dp))
                        Text("Repot", style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedButton(
                        onClick = onBreed,
                        shape = CircleShape,
                        border = BorderStroke(1.5.dp, Fresh.Ink),
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        modifier = Modifier.weight(1f).height(56.dp),
                    ) {
                        PixelGlyph(PixelIcon.BREEDING, size = 20.dp)
                        Spacer(Modifier.width(6.dp))
                        Text("Breed", style = MaterialTheme.typography.labelLarge, color = Fresh.Ink)
                    }
                    OutlinedButton(
                        onClick = {
                            if (e.canList) {
                                listing = true
                            } else {
                                listAfterPrice = true
                                pricing = true
                            }
                        },
                        shape = CircleShape,
                        border = BorderStroke(1.5.dp, Fresh.Ink),
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        modifier = Modifier.weight(1f).height(56.dp),
                    ) {
                        PixelGlyph(PixelIcon.SALE, size = 20.dp)
                        Spacer(Modifier.width(6.dp))
                        Text("Sale", style = MaterialTheme.typography.labelLarge, color = Fresh.Ink)
                    }
                }
                !e.owned -> Button(
                    onClick = {
                        viewModel.gotIt()
                        Toast.makeText(context, "Welcome home, ${e.name}!", Toast.LENGTH_SHORT).show()
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Fresh.Ink, contentColor = Fresh.Page),
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                ) {
                    PixelGlyph(PixelIcon.COLLECTION, size = 20.dp)
                    Spacer(Modifier.width(8.dp))
                    Text("Got it!", style = MaterialTheme.typography.labelLarge)
                }
            }

            MovesSection(
                e.name,
                moves,
                onDelete = if (e.readOnly) null else { move -> viewModel.deleteMove(move.id) },
                modifier = Modifier.padding(top = 12.dp),
                titled = false,
            )
            Spacer(Modifier.height(32.dp))
        }
    }
}

private val PostShape = RoundedCornerShape(28.dp)

/** One line of the post's ☰ menu; [danger] draws it in red. */
private class PostMenuItem(val label: String, val icon: PixelIcon, val danger: Boolean = false, val onClick: () -> Unit)

/** The post's head: the plant's title, a star when it's starred, and ☰ with everything you can do. */
@Composable
private fun PostHeader(e: DexEntry, menu: List<PostMenuItem>) {
    var open by remember { mutableStateOf(false) }
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 10.dp, bottom = 10.dp)) {
        Text(
            e.name,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            color = Fresh.Ink,
            modifier = Modifier.weight(1f, fill = false),
        )
        if (e.starred) PixelGlyph(PixelIcon.STAR, size = 20.dp, description = "Starred", modifier = Modifier.padding(start = 6.dp))
        Spacer(Modifier.weight(1f))
        Box {
            IconButtonRound(PixelIcon.MORE, onClick = { open = true }, description = "More", container = Fresh.Card, size = 44.dp)
            DropdownMenu(expanded = open, onDismissRequest = { open = false }, containerColor = Fresh.Page) {
                menu.forEach { item ->
                    val color = if (item.danger) Fresh.Error else Fresh.Ink
                    DropdownMenuItem(
                        text = { Text(item.label, color = color) },
                        leadingIcon = { PixelGlyph(item.icon, size = 20.dp) },
                        onClick = {
                            open = false
                            item.onClick()
                        },
                    )
                }
            }
        }
    }
}

/**
 * The plant's facts, each said once on its own line: the price seen for a wish or the card's
 * own price (tap to change it), how it is being sold, and its care, which opens the species.
 */
@Composable
private fun PostFacts(e: DexEntry, sale: String?, onPrice: (() -> Unit)?, onSpecies: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (!e.owned) Dex.price(e.priceLow, e.priceHigh)?.let { FactLine(PixelIcon.SALE, "Seen for $it") }
        val price = e.askingPrice?.takeIf { e.hasPrice }
        if (e.owned && (price != null || onPrice != null)) {
            FactLine(PixelIcon.BASIC, price?.let { "Price ${Money.rupiah(it)}" } ?: "Add a price", link = onPrice != null, onClick = onPrice)
        }
        e.listing?.let { listing -> sale?.let { FactLine(listing.type.icon, it) } }
        SpeciesCatalog.find(e.species)?.let { s ->
            FactLine(PixelIcon.LIGHT, "${s.sunIcons}  ${s.gritIcons}  ${s.habitat.label}", onClick = onSpecies)
        }
    }
}

/** One fact: a small icon and its words; [link] shows it in green when it opens something. */
@Composable
private fun FactLine(
    icon: PixelIcon,
    text: String,
    modifier: Modifier = Modifier,
    link: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .heightIn(min = 32.dp),
    ) {
        PixelGlyph(icon, size = 20.dp)
        Spacer(Modifier.width(10.dp))
        PixelText(text, style = MaterialTheme.typography.bodyMedium, color = if (link) Fresh.GreenDeep else Fresh.Ink)
    }
}


/**
 * Add or edit: photo, name, species and genus, the day you got it, and notes. A new plant
 * starts on its photo, like a new post, then goes on to the rest with the photo small at the
 * top. A delete goes [onDeleted]: back to the list.
 */
@Composable
fun DexEditScreen(
    viewModel: DexEditViewModel,
    onDone: () -> Unit,
    onDeleted: () -> Unit,
    /**
     * Registering: a Collection | Wish switch, [onSaved] after Save (with whether it was
     * a plant of your own) and [onDone] for ✕, which drops what was started.
     */
    register: Boolean = false,
    onSaved: ((owned: Boolean) -> Unit)? = null,
) {
    val form by viewModel.form.collectAsStateWithLifecycle()
    val owned by viewModel.owned.collectAsStateWithLifecycle()
    val photo by viewModel.photo.collectAsStateWithLifecycle()
    val acquired by viewModel.acquired.collectAsStateWithLifecycle()
    val loaded by viewModel.loaded.collectAsStateWithLifecycle()
    val location by viewModel.location.collectAsStateWithLifecycle()
    val genus by viewModel.genus.collectAsStateWithLifecycle()
    val species by viewModel.species.collectAsStateWithLifecycle()
    val canSave = viewModel.canSave(form, genus)
    var confirmDelete by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val unreadable: (Boolean) -> Unit = { ok ->
        if (!ok) Toast.makeText(context, "Couldn't read that photo", Toast.LENGTH_SHORT).show()
    }

    // Something new starts on the photo step, like a new post.
    val photoFirst = viewModel.isNew
    var onPhotoStep by rememberSaveable { mutableStateOf(photoFirst) }
    var chosen by rememberSaveable { mutableStateOf<Uri?>(null) }
    val frame = remember { FrameState() }
    val save = { viewModel.save { onSaved?.invoke(owned) ?: onDone() } }
    if (photoFirst && onPhotoStep) {
        PhotoStep(
            title = if (owned) "New plant" else "New wish",
            kindSwitch = if (register) { { KindSwitch(owned, viewModel::setOwned) } } else null,
            chosen = chosen,
            onChoose = { chosen = it },
            frame = frame,
            onClose = onDone,
            onSkip = { onPhotoStep = false },
            onNext = { uri ->
                viewModel.changePhoto(uri, frame.square(), unreadable)
                onPhotoStep = false
            },
        )
        return
    }
    BackHandler(enabled = photoFirst) { onPhotoStep = true }

    // Elsewhere a picked photo is framed square first.
    var framing by remember { mutableStateOf<Uri?>(null) }
    val pick = rememberPhotoPicker { uri -> framing = uri }
    framing?.let { uri ->
        FrameDialog(
            listOf(uri),
            onDone = { framed ->
                framing = null
                framed.firstOrNull()?.let { (u, square) -> viewModel.changePhoto(u, square, unreadable) }
            },
            onCancel = { framing = null },
        )
    }

    val speciesFocus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    LaunchedEffect(photoFirst) {
        if (photoFirst) {
            runCatching { speciesFocus.requestFocus() }
            keyboard?.show()
        }
    }

    Scaffold(containerColor = Fresh.Page) { insets ->
        Column(
            Modifier.padding(insets).padding(horizontal = 20.dp).fillMaxSize().verticalScroll(rememberScrollState()),
        ) {
            TopBar(
                title = when {
                    !viewModel.isNew -> "Edit"
                    owned -> "New plant"
                    else -> "New wish"
                },
                onBack = if (photoFirst) { { onPhotoStep = true } } else onDone,
                actions = {
                    if (photoFirst) {
                        TextButton(onClick = save, enabled = canSave) {
                            Text("Save", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = if (canSave) Fresh.GreenDeep else Fresh.InkSoft)
                        }
                    }
                },
            )
            if (!loaded) return@Column
            if (register) {
                KindSwitch(owned, viewModel::setOwned, Modifier.align(Alignment.CenterHorizontally).padding(bottom = 14.dp))
            }

            if (photoFirst) {
                // The photo small at the top left, the species beside it, like a post's caption.
                Row(verticalAlignment = Alignment.Top) {
                    Box(
                        Modifier.size(92.dp).clip(RoundedCornerShape(16.dp)).clickable { onPhotoStep = true },
                    ) {
                        DexPhoto(photo, Modifier.matchParentSize(), wished = !owned, side = 480, emojiSize = 32.sp, peek = true)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        SpeciesBox(species, viewModel::setSpecies, Modifier.focusRequester(speciesFocus))
                    }
                }
                NameSuggestions(species, genus, form.species, viewModel::pickSpecies)
                Spacer(Modifier.height(12.dp))
                GenusBox(genus, viewModel::setGenus)
                FullName(form.species)
            } else {
                Box(
                    Modifier.fillMaxWidth().aspectRatio(1.6f).clip(RoundedCornerShape(24.dp)).clickable(onClick = pick),
                    contentAlignment = Alignment.Center,
                ) {
                    DexPhoto(photo, Modifier.matchParentSize(), wished = !owned, side = 1080, emojiSize = 56.sp, peek = true)
                    if (photo == null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 14.dp)
                                .clip(CircleShape).background(Fresh.Page).padding(horizontal = 12.dp, vertical = 6.dp),
                        ) {
                            PixelGlyph(PixelIcon.ADD_PHOTO, size = 16.dp)
                            Spacer(Modifier.width(6.dp))
                            Text("Add a photo", style = Small, color = Fresh.Ink)
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                SpeciesBox(species, viewModel::setSpecies)
                NameSuggestions(species, genus, form.species, viewModel::pickSpecies)
                Spacer(Modifier.height(12.dp))
                GenusBox(genus, viewModel::setGenus)
                FullName(form.species)
            }
            if (owned) {
                Spacer(Modifier.height(10.dp))
                DateField("Got it on", acquired, viewModel::setAcquired)
                Spacer(Modifier.height(14.dp))
                Text("Lives at", style = Label, color = Fresh.InkSoft, modifier = Modifier.padding(start = 4.dp, bottom = 6.dp))
                if (viewModel.isNew) {
                    LocationPicker(location ?: Location.INDOOR, viewModel::setLocation)
                } else {
                    // Moving is on the plant's page, so every move is logged with its day.
                    location?.let { LocationRow(it, onMove = null) }
                }
            } else {
                Spacer(Modifier.height(10.dp))
                PriceFields(form) { viewModel.update(it) }
            }
            Spacer(Modifier.height(10.dp))
            TextField(
                value = form.note,
                onValueChange = { viewModel.update(form.copy(note = it.take(DexForm.MAX_NOTE))) },
                placeholder = {
                    Text(
                        if (owned) "Notes: where it's from, price, how it's doing…" else "Notes: where to find it, price…",
                        color = Fresh.InkSoft,
                    )
                },
                minLines = 3,
                shape = RoundedCornerShape(20.dp),
                colors = softFieldColors(),
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(28.dp))
            Button(
                onClick = save,
                enabled = canSave,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Fresh.Ink,
                    contentColor = Fresh.Page,
                    disabledContainerColor = Fresh.Card,
                    disabledContentColor = Fresh.InkSoft,
                ),
                modifier = Modifier.fillMaxWidth().height(56.dp),
            ) {
                Text("Save", style = MaterialTheme.typography.labelLarge)
            }
            if (!viewModel.isNew) {
                TextButton(onClick = { confirmDelete = true }, modifier = Modifier.padding(top = 8.dp)) {
                    Text(if (owned) "Remove from collection" else "Remove from wishlist", color = Fresh.Error)
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Remove ${form.name.trim()}?") },
            text = { Text("Its photos and notes go too. This can't be undone.") },
            confirmButton = {
                TextButton(onClick = { confirmDelete = false; viewModel.delete(onDeleted) }) { Text("Remove") }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancel") } },
        )
    }
}

/** When it died, and what happened (optional). It stays, greyed, at the bottom of the collection. */
@Composable
private fun DiedDialog(name: String, today: java.time.LocalDate, onSave: (java.time.LocalDate, String) -> Unit, onDismiss: () -> Unit) {
    var on by rememberSaveable { mutableStateOf(today) }
    var note by rememberSaveable { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Fresh.Page,
        title = { Text("Mark $name as died?") },
        text = {
            Column {
                Text(
                    "It leaves your collection but keeps its page, photos and history. You can undo this.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Fresh.InkSoft,
                )
                Spacer(Modifier.height(12.dp))
                DateField("Died on", on) { picked -> on = minOf(picked, today) }
                Spacer(Modifier.height(10.dp))
                TextField(
                    value = note,
                    onValueChange = { note = it.take(Dex.MAX_DIED_NOTE) },
                    placeholder = { Text("What happened? e.g. root rot (optional)", color = Fresh.InkSoft) },
                    singleLine = true,
                    shape = RoundedCornerShape(20.dp),
                    colors = softFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = { TextButton(onClick = { onSave(on, note) }) { Text("Mark as died") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

/** Collection | Wish: what the Register page is adding. A floating rounded pill. */
@Composable
internal fun KindSwitch(owned: Boolean, onChange: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .shadow(8.dp, CircleShape)
            .clip(CircleShape)
            .background(Fresh.Page)
            .padding(4.dp),
    ) {
        listOf(true to "Collection", false to "Wish").forEach { (mine, label) ->
            val on = owned == mine
            Text(
                label,
                style = MaterialTheme.typography.labelLarge,
                color = if (on) Fresh.Page else Fresh.Ink,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (on) Fresh.Ink else Color.Transparent)
                    .clickable { onChange(mine) }
                    .padding(horizontal = 18.dp, vertical = 10.dp),
            )
        }
    }
}

/** The star on a tile's photo: small, in a dark circle, with room around it to tap. */
@Composable
private fun StarButton(starred: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(40.dp)
            .clip(CircleShape)
            .clickable(onClickLabel = if (starred) "Remove star" else "Star", onClick = onClick)
            .semantics { contentDescription = if (starred) "Starred" else "Not starred" },
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(26.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.28f)), contentAlignment = Alignment.Center) {
            PixelGlyph(if (starred) PixelIcon.STAR else PixelIcon.STAR_OUTLINE, size = 15.dp)
        }
    }
}

/** A labelled box with its hint always showing underneath, so it's clear what goes where. */
@Composable
private fun LabelledBox(label: String, value: String, example: String, hint: String, onChange: (String) -> Unit, modifier: Modifier) {
    Text(label, style = Label, color = Fresh.InkSoft, modifier = Modifier.padding(start = 4.dp, bottom = 6.dp))
    TextField(
        value = value,
        onValueChange = onChange,
        placeholder = { Text(example, color = Fresh.InkSoft, fontStyle = FontStyle.Italic) },
        singleLine = true,
        shape = RoundedCornerShape(20.dp),
        colors = softFieldColors(),
        textStyle = LocalTextStyle.current.copy(fontStyle = FontStyle.Italic),
        modifier = modifier.fillMaxWidth(),
    )
    Text(hint, style = Small, color = Fresh.InkSoft, modifier = Modifier.padding(start = 4.dp, top = 6.dp))
}

/** The species: the second word of the name, which says which plant in its genus. */
@Composable
private fun SpeciesBox(value: String, onChange: (String) -> Unit, modifier: Modifier = Modifier) {
    LabelledBox(
        label = "Species · optional",
        value = value,
        example = "e.g. asterias",
        hint = "Which plant it is. Written second, in lower case.",
        onChange = onChange,
        modifier = modifier,
    )
}

/** The genus: the first word of the name, the group the plant belongs to. */
@Composable
private fun GenusBox(value: String, onChange: (String) -> Unit) {
    LabelledBox(
        label = "Genus · needed",
        value = value,
        example = "e.g. Astrophytum",
        hint = "Its group. Written first, with a capital.",
        onChange = onChange,
        modifier = Modifier,
    )
}

/** The species papacti knows that fit both boxes; tapping one fills both. Anything else can still be typed. */
@Composable
private fun NameSuggestions(species: String, genus: String, full: String, onPick: (Species) -> Unit) {
    val suggestions = SpeciesCatalog.suggestions(species, genus)
    if (suggestions.isEmpty() || suggestions.any { SpeciesCatalog.normalize(it.name) == SpeciesCatalog.normalize(full) }) return
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(top = 8.dp).horizontalScroll(rememberScrollState()),
    ) {
        suggestions.forEach { s ->
            Pill(
                s.name,
                color = Fresh.Pastel,
                textColor = Fresh.GreenDeep,
                modifier = Modifier.clickable { onPick(s) },
            )
        }
    }
}

/** The whole name as it is written and saved, genus first. */
@Composable
private fun FullName(full: String) {
    if (full.isBlank()) return
    Text(
        full,
        style = MaterialTheme.typography.titleMedium,
        fontStyle = FontStyle.Italic,
        color = Fresh.GreenDeep,
        modifier = Modifier.padding(start = 4.dp, top = 10.dp),
    )
}

/**
 * The price you last saw a wish for: one price, or a range (fill both). Digits only; shown
 * back formatted underneath so a missing zero is easy to spot.
 */
@Composable
private fun PriceFields(form: DexForm, onChange: (DexForm) -> Unit) {
    Text("Price seen (optional)", style = Label, color = Fresh.InkSoft, modifier = Modifier.padding(start = 4.dp, bottom = 6.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        PriceField(form.priceLow, "Rp, e.g. 150000", Modifier.weight(1f)) { onChange(form.copy(priceLow = it)) }
        Text("–", style = MaterialTheme.typography.titleMedium, color = Fresh.InkSoft)
        PriceField(form.priceHigh, "up to (optional)", Modifier.weight(1f)) { onChange(form.copy(priceHigh = it)) }
    }
    Dex.price(form.priceLow, form.priceHigh)?.let {
        Text(it, style = Small, color = Fresh.GreenDeep, modifier = Modifier.padding(start = 4.dp, top = 6.dp))
    }
}

@Composable
private fun PriceField(value: Long?, hint: String, modifier: Modifier, onChange: (Long?) -> Unit) {
    TextField(
        value = value?.toString() ?: "",
        onValueChange = { text -> onChange(text.filter(Char::isDigit).take(9).toLongOrNull()) },
        placeholder = { Text(hint, color = Fresh.InkSoft, style = Small) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = RoundedCornerShape(20.dp),
        colors = softFieldColors(),
        modifier = modifier,
    )
}
