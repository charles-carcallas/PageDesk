package io.github.artcraftandroid.wordcraft.ui.editor

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import io.github.artcraftandroid.wordcraft.core.FormatState
import io.github.artcraftandroid.wordcraft.core.PageSetup
import io.github.artcraftandroid.wordcraft.ui.AppViewModel
import io.github.artcraftandroid.wordcraft.ui.LucideIcons
import io.github.artcraftandroid.wordcraft.ui.ViewMode
import io.github.artcraftandroid.wordcraft.ui.WordColors
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.roundToInt
import org.json.JSONObject

/**
 * Live horizontal Document Ruler aligned to [DocumentViewport.pageRect] and [PageSetup] margins.
 * Shows shaded left/right margins, inch or centimetre ticks, and live paragraph indent markers.
 */
@Composable
fun DocumentRuler(
    viewport: DocumentViewport,
    pageSetup: PageSetup?,
    format: FormatState?,
    leftPaneOffsetPx: Float = 0f,
    modifier: Modifier = Modifier,
) {
    val measurer = rememberTextMeasurer()
    val usesInches = remember { Locale.getDefault().country in setOf("US", "LR", "MM") }
    val bg = WordColors.SurfaceElevated
    val trackBg = WordColors.CardSurface
    val marginShade = if (WordColors.dark) Color(0xFF232934) else Color(0xFFE3E8F0)
    val tickColor = WordColors.MutedText
    val accent = WordColors.Accent
    val borderCol = WordColors.CardBorder

    Box(
        modifier
            .fillMaxWidth()
            .height(26.dp)
            .background(bg),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val scale = viewport.scale
            if (scale <= 0f) return@Canvas
            val activePage = viewport.visiblePages().firstOrNull() ?: 0
            val rect = viewport.pageRect(activePage)
            if (rect.width <= 1f) return@Canvas

            val pageLeftPx = rect.left + leftPaneOffsetPx
            val pageW = rect.width
            val pageWPt = pageW / scale
            val mLeftPt = (pageSetup?.marginLeft ?: 72f).coerceIn(0f, pageWPt * 0.45f)
            val mRightPt = (pageSetup?.marginRight ?: 72f).coerceIn(0f, pageWPt * 0.45f)
            val textWidthPt = (pageWPt - mLeftPt - mRightPt).coerceAtLeast(18f)

            val h = size.height
            val trackTop = 3f
            val trackH = h - 6f

            // Page track background & shaded margin zones
            drawRect(marginShade, Offset(pageLeftPx, trackTop), Size(pageW, trackH))
            val bodyLeftPx = pageLeftPx + mLeftPt * scale
            val bodyW = textWidthPt * scale
            drawRect(trackBg, Offset(bodyLeftPx, trackTop), Size(bodyW, trackH))
            drawLine(borderCol, Offset(0f, h - 1f), Offset(size.width, h - 1f), strokeWidth = 1f)

            // Major & minor ticks from body left margin (0) outward left & right
            val unitPt = if (usesInches) 72f else 72f / 2.54f
            val subDiv = if (usesInches) 8 else 4
            val subPt = unitPt / subDiv
            val minStepIdx = -ceil(mLeftPt / subPt).toInt()
            val maxStepIdx = ceil((textWidthPt + mRightPt) / subPt).toInt()
            val labelStyle = TextStyle(color = tickColor, fontSize = 9.sp, fontWeight = FontWeight.Medium)

            for (step in minStepIdx..maxStepIdx) {
                val xPt = mLeftPt + step * subPt
                if (xPt < 0f || xPt > pageWPt) continue
                val xPx = pageLeftPx + xPt * scale
                if (xPx < -24f || xPx > size.width + 24f) continue
                val isMajor = step % subDiv == 0
                val isHalf = !isMajor && step % (subDiv / 2) == 0
                val tickH = when {
                    isMajor -> 0f // major positions show number label
                    isHalf -> 8f
                    else -> 4.5f
                }
                if (isMajor && step != 0) {
                    val num = kotlin.math.abs(step / subDiv).toString()
                    val layout = measurer.measure(num, style = labelStyle)
                    drawText(
                        layout,
                        topLeft = Offset(xPx - layout.size.width / 2f, (h - layout.size.height) / 2f),
                    )
                } else if (tickH > 0f) {
                    drawLine(
                        tickColor.copy(alpha = if (isHalf) 0.7f else 0.45f),
                        Offset(xPx, (h - tickH) / 2f),
                        Offset(xPx, (h + tickH) / 2f),
                        strokeWidth = 1f,
                    )
                }
            }

            // Margin edge dividers
            drawLine(borderCol, Offset(bodyLeftPx, trackTop), Offset(bodyLeftPx, trackTop + trackH), strokeWidth = 1.2f)
            drawLine(borderCol, Offset(bodyLeftPx + bodyW, trackTop), Offset(bodyLeftPx + bodyW, trackTop + trackH), strokeWidth = 1.2f)

            // Live paragraph indent markers (First-Line top triangle, Left-Indent bottom pentagon, Right-Indent triangle)
            val indentL = (format?.indentLeft ?: 0f).coerceIn(0f, textWidthPt)
            val firstL = (indentL + (format?.firstLine ?: 0f)).coerceIn(0f, textWidthPt)
            val indentR = (format?.indentRight ?: 0f).coerceIn(0f, textWidthPt)

            val firstPx = bodyLeftPx + firstL * scale
            val leftPx = bodyLeftPx + indentL * scale
            val rightPx = bodyLeftPx + (textWidthPt - indentR) * scale

            // Top downward triangle (First Line Indent)
            val topTri = Path().apply {
                moveTo(firstPx - 5f, trackTop)
                lineTo(firstPx + 5f, trackTop)
                lineTo(firstPx, trackTop + 7f)
                close()
            }
            drawPath(topTri, accent)

            // Bottom upward triangle (Left Indent)
            val leftTri = Path().apply {
                moveTo(leftPx - 5f, trackTop + trackH)
                lineTo(leftPx + 5f, trackTop + trackH)
                lineTo(leftPx, trackTop + trackH - 7f)
                close()
            }
            drawPath(leftTri, accent.copy(alpha = 0.85f))

            // Right Indent upward triangle
            val rightTri = Path().apply {
                moveTo(rightPx - 5f, trackTop + trackH)
                lineTo(rightPx + 5f, trackTop + trackH)
                lineTo(rightPx, trackTop + trackH - 7f)
                close()
            }
            drawPath(rightTri, accent.copy(alpha = 0.85f))
        }
    }
}

/**
 * Desktop-style bottom Status Bar for the Tablet Editor:
 * Page X of Y · N sections (opens Page Number manager), live Word Count, status pills,
 * Print/Mobile switcher, and live Zoom controls.
 */
@Composable
fun TabletStatusBar(
    vm: AppViewModel,
    viewport: DocumentViewport,
    modifier: Modifier = Modifier,
) {
    val info = vm.info ?: return
    val density = LocalDensity.current.density
    val hundredScale = density * 160f / 72f
    val zoomPct = if (hundredScale > 0f && viewport.scale > 0f) (viewport.scale / hundredScale * 100f).roundToInt().coerceIn(10, 500) else 100
    val totalPages = info.pages.size.coerceAtLeast(1)
    val visiblePages = viewport.visiblePages()
    val caretPage = vm.selection?.focus?.page?.toInt()
    val activePage = if (caretPage != null && caretPage in visiblePages) caretPage else viewport.primaryVisiblePage()
    val currentPage = (activePage + 1).coerceIn(1, totalPages)
    val sectionCount = vm.sectionsView?.sections?.size ?: 1
    val words = info.wordCount.toInt()
    val mobile = vm.viewMode == ViewMode.Mobile
    val story = vm.format?.story

    Column(modifier.fillMaxWidth().background(WordColors.CardSurface)) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(WordColors.CardBorder))
        Row(
            Modifier.fillMaxWidth().height(32.dp).padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Page & Section chip -> opens Dynamic Page Number & Section Manager
            StatusChip(
                text = "Page $currentPage of $totalPages · $sectionCount ${if (sectionCount == 1) "section" else "sections"}",
                accent = false,
                onClick = vm::openPageNumberDialog,
            )

            StatusDivider()

            // Live Word Count -> opens detailed Word Count dialog
            StatusChip(
                text = "%,d ${if (words == 1) "word" else "words"}".format(words),
                accent = false,
                onClick = { vm.wordCountDialogOpen = true },
            )

            if (story == "header" || story == "footer") {
                StatusDivider()
                StatusChip(
                    text = if (story == "header") "Editing Header" else "Editing Footer",
                    accent = true,
                    onClick = { vm.command("insert.closeHeader") },
                )
            }

            if (vm.review?.trackChanges == true) {
                StatusDivider()
                StatusChip(
                    text = "Track Changes: ON",
                    accent = true,
                    onClick = { vm.command("review.trackChanges") },
                )
            }

            if (vm.format?.showMarks == true) {
                StatusDivider()
                StatusChip(
                    text = "¶ Marks",
                    accent = true,
                    onClick = vm::toggleShowMarks,
                )
            }

            Spacer(Modifier.weight(1f))

            // Print / Mobile toggle
            Row(
                Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(WordColors.SurfaceElevated)
                    .padding(2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StatusIconButton(
                    icon = LucideIcons.FileText,
                    label = "Print View",
                    active = !mobile,
                    onClick = { if (mobile) vm.toggleMobileView() },
                )
                StatusIconButton(
                    icon = LucideIcons.Smartphone,
                    label = "Mobile Reflow View",
                    active = mobile,
                    onClick = { if (!mobile) vm.toggleMobileView() },
                )
            }

            StatusDivider()

            // Zoom controls
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                Box(
                    Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .clickable { vm.zoom("out") },
                    contentAlignment = Alignment.Center,
                ) {
                    Text("−", color = WordColors.OnPill, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
                Text(
                    "$zoomPct%",
                    color = WordColors.OnPill,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(5.dp))
                        .clickable { vm.zoom(if (zoomPct == 100) "pageWidth" else "100") }
                        .padding(horizontal = 6.dp, vertical = 3.dp),
                )
                Box(
                    Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .clickable { vm.zoom("in") },
                    contentAlignment = Alignment.Center,
                ) {
                    Text("+", color = WordColors.OnPill, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
                if (!mobile) {
                    Text(
                        "Fit",
                        color = WordColors.MutedText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .clip(RoundedCornerShape(5.dp))
                            .clickable { vm.zoom("pageWidth") }
                            .padding(horizontal = 6.dp, vertical = 3.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusDivider() {
    Box(Modifier.width(1.dp).height(14.dp).background(WordColors.CardBorder))
}

@Composable
private fun StatusChip(text: String, accent: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .clip(RoundedCornerShape(5.dp))
            .background(if (accent) WordColors.AccentSoft else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 3.dp),
    ) {
        Text(
            text = text,
            color = if (accent) WordColors.Accent else WordColors.MutedText,
            fontSize = 11.sp,
            fontWeight = if (accent) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun StatusIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
) {
    Box(
        Modifier
            .size(26.dp, 22.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(if (active) WordColors.AccentSoft else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = label, tint = if (active) WordColors.Accent else WordColors.MutedText, modifier = Modifier.size(14.dp))
    }
}

/** Detailed Word Count modal dialog opened from the Review tab or Tablet Status Bar. */
@Composable
fun WordCountDialog(vm: AppViewModel, onDismiss: () -> Unit) {
    var counts by remember { mutableStateOf<JSONObject?>(null) }
    val withBoxes = vm.countWithBoxes
    LaunchedEffect(withBoxes, vm.info?.revision) {
        vm.query("review.wordCount", json("includeTextBoxes" to withBoxes)) { counts = it }
    }
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = WordColors.CardSurface,
            modifier = Modifier.fillMaxWidth().border(1.dp, WordColors.CardBorder, RoundedCornerShape(16.dp)),
        ) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Word Count", color = WordColors.OnPill, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Box(Modifier.size(30.dp).clip(CircleShape).clickable(onClick = onDismiss), contentAlignment = Alignment.Center) {
                        Icon(LucideIcons.X, contentDescription = "Close", tint = WordColors.MutedText, modifier = Modifier.size(18.dp))
                    }
                }
                Box(Modifier.fillMaxWidth().height(1.dp).background(WordColors.CardBorder))
                val rows = listOf(
                    "Pages" to "pages",
                    "Words" to "words",
                    "Characters (no spaces)" to "characters",
                    "Characters (with spaces)" to "charactersWithSpaces",
                    "Paragraphs" to "paragraphs",
                    "Lines" to "lines",
                )
                for ((label, key) in rows) {
                    val v = counts?.takeIf { it.has(key) }?.optLong(key) ?: continue
                    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(label, color = WordColors.MutedText, fontSize = 14.sp)
                        Text("%,d".format(v), color = WordColors.OnPill, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                Box(Modifier.fillMaxWidth().height(1.dp).background(WordColors.CardBorder))
                Row(
                    Modifier.fillMaxWidth().clickable { vm.chooseCountWithBoxes(!withBoxes) }.padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Include text boxes, footnotes & endnotes", color = WordColors.OnPill, fontSize = 13.sp, modifier = Modifier.weight(1f))
                    SmallSwitch(withBoxes)
                }
            }
        }
    }
}

/** Tablet Tell Me dialog: wraps WordCraft's existing [TellMeSheet] inside a clean floating modal. */
@Composable
fun TellMeDialog(vm: AppViewModel, onFind: () -> Unit, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = WordColors.CardSurface,
            modifier = Modifier
                .fillMaxWidth()
                .height(440.dp)
                .border(1.dp, WordColors.CardBorder, RoundedCornerShape(16.dp)),
        ) {
            TellMeSheet(vm, onFind = { onDismiss(); onFind() }, modifier = Modifier.fillMaxSize())
        }
    }
}
