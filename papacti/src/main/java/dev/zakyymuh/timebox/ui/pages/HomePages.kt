package dev.zakyymuh.timebox.ui.pages

import dev.zakyymuh.timebox.core.icons.PixelIcon
import dev.zakyymuh.timebox.ui.icons.PixelGlyph
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.zakyymuh.timebox.ui.theme.Fresh
import kotlinx.coroutines.launch

/** How much room a page leaves at the bottom of its list, clear of the floating bar. */
val PillBarClearance = 112.dp

/** The three pages, left to right. The app opens on [SALE]. */
enum class Page(val icon: PixelIcon, val label: String) {
    SALE(PixelIcon.SALE, "Sale"),
    COLLECTION(PixelIcon.COLLECTION, "Collection"),
    MENU(PixelIcon.MENU, "Menu"),
}

/** The pages' slider, plus what other screens ask of it. */
@Stable
class Pages internal constructor(val pager: PagerState) {
    /** A Collection tab to show next (0 collection, 1 wishlist); cleared once shown. */
    var collectionTab by mutableStateOf<Int?>(null)

    /** True while plants are being picked on Sale or Collection: the bar steps aside and swipes pause. */
    var selecting by mutableStateOf(false)

    suspend fun show(page: Page) = pager.animateScrollToPage(page.ordinal)
}

@Composable
fun rememberPages(): Pages {
    val pager = rememberPagerState(initialPage = Page.SALE.ordinal) { Page.entries.size }
    return remember(pager) { Pages(pager) }
}

/**
 * Sale, Collection and Menu side by side: swipe between them, or tap the floating bar. Back
 * on any page but Sale goes to Sale.
 */
@Composable
fun HomePages(
    pages: Pages,
    sale: @Composable () -> Unit,
    collection: @Composable () -> Unit,
    menu: @Composable () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val pager = pages.pager
    BackHandler(enabled = pager.currentPage != Page.SALE.ordinal && !pages.selecting) {
        scope.launch { pages.show(Page.SALE) }
    }
    Box(Modifier.fillMaxSize()) {
        HorizontalPager(
            state = pager,
            userScrollEnabled = !pages.selecting,
            key = { it },
            modifier = Modifier.fillMaxSize(),
        ) { page ->
            when (Page.entries[page]) {
                Page.SALE -> sale()
                Page.COLLECTION -> collection()
                Page.MENU -> menu()
            }
        }
        AnimatedVisibility(
            visible = !pages.selecting,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 16.dp),
        ) {
            PillBar(current = Page.entries[pager.currentPage]) { page -> scope.launch { pages.show(page) } }
        }
    }
}

/** A white rounded pill with an 8-bit icon for each page; the page shown sits in a soft circle. */
@Composable
private fun PillBar(current: Page, onPick: (Page) -> Unit) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .shadow(14.dp, CircleShape)
            .clip(CircleShape)
            .background(Fresh.Page)
            .padding(horizontal = 10.dp, vertical = 6.dp),
    ) {
        Page.entries.forEach { page ->
            val on = page == current
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(if (on) Fresh.Pastel else Color.Transparent)
                    .clickable { onPick(page) }
                    .semantics {
                        contentDescription = page.label
                        selected = on
                    },
            ) {
                PixelGlyph(page.icon, size = 32.dp)
            }
        }
    }
}
