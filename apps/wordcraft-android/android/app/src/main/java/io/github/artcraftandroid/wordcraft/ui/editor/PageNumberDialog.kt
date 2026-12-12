package io.github.artcraftandroid.wordcraft.ui.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import io.github.artcraftandroid.wordcraft.core.PageNumberPreview
import io.github.artcraftandroid.wordcraft.core.SectionSummary
import io.github.artcraftandroid.wordcraft.ui.AppViewModel
import io.github.artcraftandroid.wordcraft.ui.LucideIcons
import io.github.artcraftandroid.wordcraft.ui.WordColors

/** All 6 original WordCraft page number formats preserved in classic order. */
internal val CLASSIC_NUMBER_FORMATS = listOf(
    "decimal" to "1, 2, 3, …",
    "numberInDash" to "- 1 -, - 2 -, - 3 -, …",
    "lowerLetter" to "a, b, c, …",
    "upperLetter" to "A, B, C, …",
    "lowerRoman" to "i, ii, iii, …",
    "upperRoman" to "I, II, III, …",
)

/** All 6 original WordCraft page placements (Top/Bottom × Left/Center/Right). */
internal val CLASSIC_TOP_POSITIONS = listOf(
    "topLeft" to "Top Left",
    "topCenter" to "Top Center",
    "topRight" to "Top Right",
)

internal val CLASSIC_BOTTOM_POSITIONS = listOf(
    "bottomLeft" to "Bottom Left",
    "bottomCenter" to "Bottom Center",
    "bottomRight" to "Bottom Right",
)

/**
 * Classic Office `# Page Number ▾` dropdown menu used on the Insert and Header & Footer ribbon tabs.
 * Preserves every original WordCraft option (6-slot visual grid, Include Page Count, Current
 * Position, Remove Page Numbers) alongside one-click access to the Classic Format & Sections dialog.
 */
@Composable
fun ClassicPageNumberMenu(
    expanded: Boolean,
    vm: AppViewModel,
    onDismiss: () -> Unit,
) {
    LaunchedEffect(expanded) { if (expanded) vm.loadSections() }
    val view = vm.sectionsView
    val currentPos = view?.placement ?: "none"
    val includeCount = view?.sections?.any { it.includePageCount } == true

    ClassicDropdown(
        expanded = expanded,
        onDismissRequest = onDismiss,
        width = 286.dp,
    ) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Top of Page", color = WordColors.MutedText, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for ((id, label) in CLASSIC_TOP_POSITIONS) {
                    ClassicPageThumb(
                        positionId = id,
                        caption = label.removePrefix("Top "),
                        selected = currentPos == id,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            onDismiss()
                            vm.setPageNumberPlacement(id, includeCount)
                        },
                    )
                }
            }

            Text("Bottom of Page", color = WordColors.MutedText, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for ((id, label) in CLASSIC_BOTTOM_POSITIONS) {
                    ClassicPageThumb(
                        positionId = id,
                        caption = label.removePrefix("Bottom "),
                        selected = currentPos == id,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            onDismiss()
                            vm.setPageNumberPlacement(id, includeCount)
                        },
                    )
                }
            }
        }

        HorizontalDivider(color = WordColors.CardBorder)

        // Original WordCraft "Include Page Count" (Page X of Y) checkbox
        Row(
            Modifier
                .fillMaxWidth()
                .clickable {
                    val targetPos = if (currentPos == "none") "bottomCenter" else currentPos
                    vm.setPageNumberPlacement(targetPos, !includeCount)
                }
                .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(
                checked = includeCount,
                onCheckedChange = { checked ->
                    val targetPos = if (currentPos == "none") "bottomCenter" else currentPos
                    vm.setPageNumberPlacement(targetPos, checked)
                },
                colors = CheckboxDefaults.colors(checkedColor = WordColors.Accent),
                modifier = Modifier.size(32.dp),
            )
            Spacer(Modifier.width(4.dp))
            Text("Include Page Count (Page X of Y)", color = WordColors.OnPill, fontSize = 12.sp)
        }

        DropdownMenuItem(
            text = { Text("Insert at Current Position", fontSize = 13.sp) },
            onClick = {
                onDismiss()
                vm.command("insert.pageNumber", json("position" to "current"))
            },
        )

        HorizontalDivider(color = WordColors.CardBorder)

        DropdownMenuItem(
            text = {
                Text(
                    "Format Page Numbers & Sections…",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = WordColors.Accent,
                )
            },
            onClick = {
                onDismiss()
                vm.openPageNumberDialog()
            },
        )

        DropdownMenuItem(
            text = { Text("Remove Page Numbers", fontSize = 13.sp, color = WordColors.MutedText) },
            onClick = {
                onDismiss()
                vm.setPageNumberPlacement("none", null)
            },
        )
    }
}

/**
 * Classic Desktop Office "Page Number Format & Sections" Dialog.
 * Structured, restrained classic UI (crisp 1dp rules, flat group boxes, combo box for all 6
 * WordCraft number formats, classic radio buttons & checkboxes, 6-position thumbnails, and a
 * compact dynamic N-page section strip with Split/Remove Break controls between every page pair).
 */
@Composable
fun PageNumberDialog(vm: AppViewModel, onDismiss: () -> Unit) {
    LaunchedEffect(Unit) { vm.loadSections() }
    val view = vm.sectionsView
    var selectedSectionIdx by remember { mutableIntStateOf(0) }

    // Keep selected section index valid if sections merge/shrink
    val sections = view?.sections.orEmpty()
    if (sections.isNotEmpty() && selectedSectionIdx >= sections.size) {
        selectedSectionIdx = sections.lastIndex
    }
    val activeSec = sections.getOrNull(selectedSectionIdx)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = WordColors.CardSurface,
            shadowElevation = 10.dp,
            modifier = Modifier
                .widthIn(min = 520.dp, max = 720.dp)
                .fillMaxWidth(0.88f)
                .heightIn(max = 660.dp)
                .border(1.dp, WordColors.CardBorder, RoundedCornerShape(6.dp)),
        ) {
            Column(Modifier.fillMaxWidth()) {
                // Classic Dialog Title Bar
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(WordColors.SurfaceElevated)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(LucideIcons.Hash, contentDescription = null, tint = WordColors.Accent, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Page Number Format",
                        color = WordColors.OnPill,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                    )
                    if (view != null) {
                        val pCount = view.pages.size
                        val sCount = view.sections.size
                        Text(
                            "$pCount ${if (pCount == 1) "page" else "pages"} · $sCount ${if (sCount == 1) "section" else "sections"}",
                            color = WordColors.MutedText,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(end = 10.dp),
                        )
                    }
                    Box(
                        Modifier
                            .size(26.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(LucideIcons.X, contentDescription = "Close", tint = WordColors.MutedText, modifier = Modifier.size(16.dp))
                    }
                }
                Box(Modifier.fillMaxWidth().height(1.dp).background(WordColors.CardBorder))

                if (view == null || activeSec == null) {
                    Box(Modifier.fillMaxWidth().height(180.dp), contentAlignment = Alignment.Center) {
                        Text("Loading page numbering…", color = WordColors.MutedText, fontSize = 13.sp)
                    }
                    return@Column
                }

                Column(
                    Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    // 1. Classic Pages & Section Breaks Strip
                    ClassicGroupBox(title = "Document Pages & Section Breaks") {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            view.pages.forEachIndexed { idx, pg ->
                                val secIdx = pg.sectionIndex.toInt()
                                val isSelectedSec = secIdx == selectedSectionIdx
                                val secPos = sections.getOrNull(secIdx)?.position ?: view.placement
                                ClassicMiniPage(
                                    page = pg,
                                    placement = secPos,
                                    selected = isSelectedSec,
                                    onClick = { selectedSectionIdx = secIdx },
                                )
                                if (idx < view.pages.lastIndex) {
                                    val nextPg = view.pages[idx + 1]
                                    val hasBreak = nextPg.sectionIndex != pg.sectionIndex
                                    ClassicBreakButton(
                                        hasBreak = hasBreak,
                                        onClick = {
                                            if (hasBreak) {
                                                vm.mergeSectionWithPrevious(nextPg.sectionIndex.toInt())
                                                if (selectedSectionIdx >= nextPg.sectionIndex.toInt()) {
                                                    selectedSectionIdx = (selectedSectionIdx - 1).coerceAtLeast(0)
                                                }
                                            } else {
                                                vm.splitSectionBeforePage(nextPg.physicalPage.toInt())
                                                selectedSectionIdx = (secIdx + 1)
                                            }
                                        },
                                    )
                                }
                            }
                        }

                        // Classic Section Tab Strip (when multiple sections exist, or shows Section 1 summary)
                        Spacer(Modifier.height(6.dp))
                        Row(
                            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            sections.forEachIndexed { i, s ->
                                val active = i == selectedSectionIdx
                                val range = if (s.startPage == s.endPage) "Pg ${s.startPage}" else "Pgs ${s.startPage}–${s.endPage}"
                                Box(
                                    Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (active) WordColors.AccentSoft else WordColors.SurfaceElevated)
                                        .border(1.dp, if (active) WordColors.Accent else WordColors.CardBorder, RoundedCornerShape(4.dp))
                                        .clickable { selectedSectionIdx = i }
                                        .padding(horizontal = 10.dp, vertical = 5.dp),
                                ) {
                                    Text(
                                        "Section ${i + 1} ($range)",
                                        color = if (active) WordColors.Accent else WordColors.OnPill,
                                        fontSize = 12.sp,
                                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                    )
                                }
                            }
                            if (view.pages.size == 1) {
                                Text(
                                    "Add a Page Break to split into multiple sections.",
                                    color = WordColors.MutedText,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(start = 6.dp),
                                )
                            }
                        }
                    }

                    // 2. Classic Two-Column Office Settings Body for the selected section
                    val effectivePos = if (activeSec.position != "none") activeSec.position
                    else if (view.placement != "none") view.placement
                    else "bottomCenter"
                    val startVal = activeSec.pageNumStart?.toInt()

                    fun applySec(
                        format: String = activeSec.pageNumFormat,
                        start: Int? = startVal,
                        titlePage: Boolean = activeSec.titlePage,
                        showNumbers: Boolean = activeSec.showNumbers,
                        position: String = effectivePos,
                        includeCount: Boolean = activeSec.includePageCount,
                    ) {
                        vm.updateSectionNumbering(
                            sectionIndex = activeSec.index.toInt(),
                            format = format,
                            start = start,
                            titlePage = titlePage,
                            showNumbers = showNumbers,
                            position = if (showNumbers) position else "none",
                            includePageCount = includeCount,
                        )
                    }

                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        // Left Column: Position (6-grid) + Display Checkboxes
                        ClassicGroupBox(
                            title = "Position — Section ${activeSec.index.toInt() + 1}",
                            modifier = Modifier.weight(1f),
                        ) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                for ((id, label) in CLASSIC_TOP_POSITIONS) {
                                    ClassicPageThumb(
                                        positionId = id,
                                        caption = label.removePrefix("Top "),
                                        selected = activeSec.showNumbers && activeSec.position == id,
                                        modifier = Modifier.weight(1f),
                                        onClick = { applySec(showNumbers = true, position = id) },
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                for ((id, label) in CLASSIC_BOTTOM_POSITIONS) {
                                    ClassicPageThumb(
                                        positionId = id,
                                        caption = label.removePrefix("Bottom "),
                                        selected = activeSec.showNumbers && activeSec.position == id,
                                        modifier = Modifier.weight(1f),
                                        onClick = { applySec(showNumbers = true, position = id) },
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            ClassicCheckboxLine(
                                label = "Show page numbers in Section ${activeSec.index.toInt() + 1}",
                                checked = activeSec.showNumbers,
                                onCheckedChange = { applySec(showNumbers = it) },
                            )
                            ClassicCheckboxLine(
                                label = "Different first page",
                                subtitle = "Counts page ${activeSec.startPage}, hides printed number",
                                checked = activeSec.titlePage,
                                onCheckedChange = { applySec(titlePage = it) },
                            )
                        }

                        // Right Column: Classic Number Format ComboBox + Page Numbering Radios
                        ClassicGroupBox(
                            title = "Number Format & Numbering",
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("Number format:", color = WordColors.OnPill, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            Spacer(Modifier.height(4.dp))
                            var fmtMenu by remember { mutableStateOf(false) }
                            val currentFmtLabel = CLASSIC_NUMBER_FORMATS.firstOrNull { it.first == activeSec.pageNumFormat }?.second ?: "1, 2, 3, …"
                            Box(Modifier.fillMaxWidth()) {
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .height(34.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(WordColors.CardSurface)
                                        .border(1.dp, WordColors.CardBorder, RoundedCornerShape(4.dp))
                                        .clickable { fmtMenu = true }
                                        .padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(currentFmtLabel, color = WordColors.OnPill, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Icon(LucideIcons.ChevronDown, contentDescription = "Choose format", tint = WordColors.MutedText, modifier = Modifier.size(15.dp))
                                }
                                DropdownMenu(
                                    expanded = fmtMenu,
                                    onDismissRequest = { fmtMenu = false },
                                    containerColor = WordColors.CardSurface,
                                    modifier = Modifier.width(220.dp),
                                ) {
                                    for ((fmtId, fmtLabel) in CLASSIC_NUMBER_FORMATS) {
                                        val isCur = fmtId == activeSec.pageNumFormat
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    fmtLabel,
                                                    fontSize = 13.sp,
                                                    fontWeight = if (isCur) FontWeight.SemiBold else FontWeight.Normal,
                                                    color = if (isCur) WordColors.Accent else WordColors.OnPill,
                                                )
                                            },
                                            onClick = {
                                                fmtMenu = false
                                                applySec(format = fmtId)
                                            },
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(6.dp))
                            ClassicCheckboxLine(
                                label = "Include page count (Page X of Y)",
                                checked = activeSec.includePageCount,
                                onCheckedChange = { applySec(showNumbers = true, includeCount = it) },
                            )

                            Spacer(Modifier.height(8.dp))
                            Text("Page numbering:", color = WordColors.OnPill, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            Spacer(Modifier.height(4.dp))

                            val canContinue = activeSec.index.toInt() > 0
                            val isContinue = canContinue && startVal == null

                            // Radio 1: Continue from previous section
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(4.dp))
                                    .clickable(enabled = canContinue) { applySec(start = null) }
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                RadioButton(
                                    selected = isContinue,
                                    enabled = canContinue,
                                    onClick = { applySec(start = null) },
                                    colors = RadioButtonDefaults.colors(selectedColor = WordColors.Accent),
                                    modifier = Modifier.size(30.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    "Continue from previous section",
                                    color = if (canContinue) WordColors.OnPill else WordColors.Disabled,
                                    fontSize = 12.sp,
                                )
                            }

                            // Radio 2: Start at [ N ]
                            val shownStart = startVal ?: 1
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(4.dp))
                                    .clickable { applySec(start = shownStart) }
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                RadioButton(
                                    selected = !isContinue,
                                    onClick = { applySec(start = shownStart) },
                                    colors = RadioButtonDefaults.colors(selectedColor = WordColors.Accent),
                                    modifier = Modifier.size(30.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                                Text("Start at:", color = WordColors.OnPill, fontSize = 12.sp)
                                Spacer(Modifier.width(8.dp))
                                // Classic flat-bordered numeric spinbox
                                Row(
                                    Modifier
                                        .height(28.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(WordColors.CardSurface)
                                        .border(1.dp, if (!isContinue) WordColors.Accent else WordColors.CardBorder, RoundedCornerShape(4.dp)),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        Modifier
                                            .size(26.dp, 28.dp)
                                            .background(WordColors.SurfaceElevated)
                                            .clickable { applySec(start = (shownStart - 1).coerceAtLeast(0)) },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text("−", color = WordColors.OnPill, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Box(Modifier.width(1.dp).height(28.dp).background(WordColors.CardBorder))
                                    Text(
                                        "$shownStart",
                                        color = WordColors.OnPill,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.width(34.dp),
                                    )
                                    Box(Modifier.width(1.dp).height(28.dp).background(WordColors.CardBorder))
                                    Box(
                                        Modifier
                                            .size(26.dp, 28.dp)
                                            .background(WordColors.SurfaceElevated)
                                            .clickable { applySec(start = (shownStart + 1).coerceAtMost(999)) },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text("+", color = WordColors.OnPill, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            if (canContinue) {
                                Spacer(Modifier.height(10.dp))
                                Box(
                                    Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .border(1.dp, WordColors.CardBorder, RoundedCornerShape(4.dp))
                                        .clickable {
                                            vm.mergeSectionWithPrevious(activeSec.index.toInt())
                                            selectedSectionIdx = (selectedSectionIdx - 1).coerceAtLeast(0)
                                        }
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                ) {
                                    Text("Merge Section ${activeSec.index.toInt() + 1} with Previous", color = WordColors.MutedText, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                    }
                }

                // Classic Dialog Footer
                Box(Modifier.fillMaxWidth().height(1.dp).background(WordColors.CardBorder))
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(WordColors.SurfaceElevated)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ClassicDialogButton(
                        label = "Remove Page Numbers",
                        primary = false,
                        onClick = { vm.setPageNumberPlacement("none", null) },
                    )
                    ClassicDialogButton(
                        label = "Insert at Caret",
                        primary = false,
                        onClick = {
                            vm.command("insert.pageNumber", json("position" to "current"))
                            onDismiss()
                        },
                    )
                    Spacer(Modifier.weight(1f))
                    ClassicDialogButton(
                        label = "OK",
                        primary = true,
                        onClick = onDismiss,
                    )
                }
            }
        }
    }
}

/** Crisp classic miniature page thumbnail showing `#` in the exact Top/Bottom × Left/Center/Right corner. */
@Composable
internal fun ClassicPageThumb(
    positionId: String,
    caption: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val align = when (positionId) {
        "topLeft" -> Alignment.TopStart
        "topCenter" -> Alignment.TopCenter
        "topRight" -> Alignment.TopEnd
        "bottomLeft" -> Alignment.BottomStart
        "bottomCenter" -> Alignment.BottomCenter
        else -> Alignment.BottomEnd
    }
    Column(
        modifier
            .clip(RoundedCornerShape(4.dp))
            .background(if (selected) WordColors.AccentSoft else WordColors.CardSurface)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) WordColors.Accent else WordColors.CardBorder,
                shape = RoundedCornerShape(4.dp),
            )
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            Modifier
                .size(34.dp, 42.dp)
                .background(if (WordColors.dark) Color(0xFF1F242D) else Color.White)
                .border(1.dp, if (selected) WordColors.Accent else WordColors.MutedText.copy(alpha = 0.5f))
                .padding(3.dp),
        ) {
            // Subtle body lines
            Column(Modifier.align(Alignment.Center).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Box(Modifier.fillMaxWidth(0.8f).height(1.5.dp).background(WordColors.CardBorder))
                Box(Modifier.fillMaxWidth().height(1.5.dp).background(WordColors.CardBorder))
                Box(Modifier.fillMaxWidth(0.65f).height(1.5.dp).background(WordColors.CardBorder))
            }
            Text(
                "#",
                color = WordColors.Accent,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 9.sp,
                modifier = Modifier.align(align),
            )
        }
        Text(
            caption,
            color = if (selected) WordColors.Accent else WordColors.MutedText,
            fontSize = 10.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1,
        )
    }
}

@Composable
private fun ClassicGroupBox(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(
        modifier
            .clip(RoundedCornerShape(4.dp))
            .background(WordColors.HomeBg)
            .border(1.dp, WordColors.CardBorder, RoundedCornerShape(4.dp))
            .padding(12.dp),
    ) {
        Text(title, color = WordColors.MutedText, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        content()
    }
}

@Composable
private fun ClassicMiniPage(
    page: PageNumberPreview,
    placement: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val badgeAlign = when (placement) {
        "topLeft" -> Alignment.TopStart
        "topCenter" -> Alignment.TopCenter
        "topRight" -> Alignment.TopEnd
        "bottomLeft" -> Alignment.BottomStart
        "bottomCenter" -> Alignment.BottomCenter
        else -> Alignment.BottomEnd
    }
    Column(
        Modifier
            .width(62.dp)
            .clip(RoundedCornerShape(4.dp))
            .clickable(onClick = onClick)
            .padding(2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Box(
            Modifier
                .size(50.dp, 60.dp)
                .background(if (WordColors.dark) Color(0xFF1F242D) else Color.White)
                .border(
                    width = if (selected) 1.5.dp else 1.dp,
                    color = if (selected) WordColors.Accent else WordColors.CardBorder,
                )
                .padding(4.dp),
        ) {
            Column(Modifier.align(Alignment.Center).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Box(Modifier.fillMaxWidth(0.75f).height(2.dp).background(WordColors.CardBorder))
                Box(Modifier.fillMaxWidth().height(2.dp).background(WordColors.CardBorder))
                Box(Modifier.fillMaxWidth(0.85f).height(2.dp).background(WordColors.CardBorder))
            }
            if (page.shownLabel.isNotEmpty()) {
                Text(
                    page.shownLabel,
                    color = if (selected) WordColors.Accent else WordColors.OnPill,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    modifier = Modifier.align(badgeAlign),
                )
            } else if (page.hiddenByFirstPage) {
                Text(
                    "(${page.formattedLabel})",
                    color = WordColors.MutedText,
                    fontSize = 8.sp,
                    maxLines = 1,
                    modifier = Modifier.align(badgeAlign),
                )
            }
        }
        Text(
            "Pg ${page.physicalPage}",
            color = if (selected) WordColors.Accent else WordColors.OnPill,
            fontSize = 10.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
        )
        Text(
            when {
                page.hiddenByFirstPage -> "hidden (${page.formattedLabel})"
                page.shownLabel.isNotEmpty() -> page.shownLabel
                else -> "—"
            },
            color = WordColors.MutedText,
            fontSize = 9.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ClassicBreakButton(hasBreak: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(if (hasBreak) WordColors.AccentSoft else WordColors.CardSurface)
            .border(1.dp, if (hasBreak) WordColors.Accent else WordColors.CardBorder, RoundedCornerShape(4.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 4.dp),
    ) {
        Text(
            if (hasBreak) "Break ×" else "+ Split",
            color = if (hasBreak) WordColors.Accent else WordColors.MutedText,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun ClassicCheckboxLine(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    subtitle: String? = null,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(4.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(checkedColor = WordColors.Accent),
            modifier = Modifier.size(30.dp),
        )
        Spacer(Modifier.width(4.dp))
        Column(Modifier.weight(1f)) {
            Text(label, color = WordColors.OnPill, fontSize = 12.sp)
            if (subtitle != null) {
                Text(subtitle, color = WordColors.MutedText, fontSize = 10.sp, lineHeight = 13.sp)
            }
        }
    }
}

@Composable
private fun ClassicDialogButton(label: String, primary: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .height(32.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(if (primary) WordColors.Accent else WordColors.CardSurface)
            .border(1.dp, if (primary) WordColors.Accent else WordColors.CardBorder, RoundedCornerShape(4.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = if (primary) 22.dp else 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            color = if (primary) Color.White else WordColors.OnPill,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}
