package com.fruscio.reader.ui.components.home

import androidx.compose.foundation.background
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import com.fruscio.reader.R
import com.fruscio.reader.data.EbookEntity
import com.fruscio.reader.ui.LocalAppColors
import com.fruscio.reader.ui.TitleFont
import com.fruscio.reader.ui.components.common.BookCover
import com.fruscio.reader.ui.components.common.ProgressLine
import com.fruscio.reader.ui.displayAuthor
import com.fruscio.reader.ui.displayTitle
import com.fruscio.reader.ui.rememberCoverFieldColor
import kotlin.math.roundToInt

private fun percent(book: EbookEntity) = (book.progression.coerceIn(0.0, 1.0) * 100).roundToInt()

// A huge book can be started and still round to 0%: say "just started", not "0%".
@Composable
private fun percentLabel(pct: Int) = if (pct == 0) stringResource(R.string.just_started) else stringResource(R.string.read_percent_format, pct.toString())

// Ochre of the dark theme: the only one light enough to read on a darkened field.
private val FieldProgress = Color(0xFFD3A84A)

/** The books being read, above the library: the last one large, the others in a row. */
@Composable
fun RecentBooks(reading: List<EbookEntity>, onOpenBook: (EbookEntity) -> Unit, onLongClick: (EbookEntity) -> Unit) {
    val last = reading.firstOrNull() ?: return
    Column(Modifier.padding(top = dimensionResource(R.dimen.spacing_lg))) {
        ContinueCard(last, { onOpenBook(last) }, { onLongClick(last) })
        if (reading.size > 1) {
            Text(
                stringResource(R.string.other_reading), style = MaterialTheme.typography.titleLarge, color = LocalAppColors.current.onBg,
                modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_16), bottom = dimensionResource(R.dimen.spacing_sm))
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_16))) {
                items(reading.drop(1), key = { it.id }) { book -> ShelfBook(book, { onOpenBook(book) }, { onLongClick(book) }) }
            }
        }
    }
}

/** The book to pick up again, on a field coloured from its cover. The whole card opens the book. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ContinueCard(book: EbookEntity, onClick: () -> Unit, onLongClick: () -> Unit) {
    val dark = LocalAppColors.current.bg.luminance() < 0.2f
    val field = rememberCoverFieldColor(book.coverPath, dark)
    val text = if (dark) Color(0xFFE8E6E1) else Color.White
    val pct = percent(book)
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(dimensionResource(R.dimen.radius_button))).background(field)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(dimensionResource(R.dimen.spacing_16))
    ) {
        // Never more than 30% of the screen: on a phone the text and the button need the rest.
        BookCover(book, Modifier.width((LocalConfiguration.current.screenWidthDp * 0.3f).dp.coerceAtMost(dimensionResource(R.dimen.home_other_cover))))
        Column(Modifier.weight(1f).padding(start = dimensionResource(R.dimen.spacing_16))) {
            Text(book.displayTitle(), style = MaterialTheme.typography.titleLarge, color = text, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(
                book.author?.displayAuthor() ?: stringResource(R.string.unknown_author), style = MaterialTheme.typography.bodyMedium,
                color = text.copy(alpha = 0.85f), maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_xs))
            )
            ProgressLine(
                pct / 100f, Modifier.padding(top = dimensionResource(R.dimen.spacing_16)).widthIn(max = dimensionResource(R.dimen.home_progress_max)).fillMaxWidth().height(dimensionResource(R.dimen.progress_thick)),
                track = text.copy(alpha = 0.25f), fill = FieldProgress
            )
            Text(percentLabel(pct), style = MaterialTheme.typography.bodyMedium, color = text, modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_sm)))
            Box(
                Modifier
                    .padding(top = dimensionResource(R.dimen.spacing_md))
                    .clip(RoundedCornerShape(dimensionResource(R.dimen.radius_button)))
                    .background(text)
                    .clickable(role = Role.Button, onClick = onClick)
                    .heightIn(min = dimensionResource(R.dimen.touch_target_min))
                    .padding(horizontal = dimensionResource(R.dimen.spacing_lg)),
                contentAlignment = Alignment.Center
            ) { Text(stringResource(R.string.button_continue), style = MaterialTheme.typography.titleMedium, color = field, maxLines = 1) }
        }
    }
}

/** Another started book: cover, title and how far it is. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ShelfBook(book: EbookEntity, onClick: () -> Unit, onLongClick: () -> Unit) {
    val colors = LocalAppColors.current
    Column(Modifier.width(dimensionResource(R.dimen.home_other_cover)).combinedClickable(onClick = onClick, onLongClick = onLongClick)) {
        BookCover(book, Modifier.fillMaxWidth())
        Text(
            book.displayTitle(), style = MaterialTheme.typography.bodyMedium.copy(fontFamily = TitleFont), maxLines = 2, overflow = TextOverflow.Ellipsis,
            color = colors.onBg, modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_sm))
        )
        ProgressLine(percent(book) / 100f, Modifier.padding(top = dimensionResource(R.dimen.spacing_xs)).fillMaxWidth().height(dimensionResource(R.dimen.progress_thin)))
        Text(percentLabel(percent(book)), style = MaterialTheme.typography.bodySmall, color = colors.onBgMuted, modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_xs)))
    }
}
