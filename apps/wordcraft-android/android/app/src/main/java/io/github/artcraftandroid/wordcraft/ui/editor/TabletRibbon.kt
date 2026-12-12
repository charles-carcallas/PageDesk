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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.artcraftandroid.wordcraft.ui.AppViewModel
import io.github.artcraftandroid.wordcraft.ui.LucideIcons
import io.github.artcraftandroid.wordcraft.ui.PageDeskIcons
import io.github.artcraftandroid.wordcraft.ui.ViewMode
import io.github.artcraftandroid.wordcraft.ui.WordColors
import java.util.Locale
import kotlin.math.abs

private val RIBBON_CORE_TABS = listOf("Home", "Insert", "Draw", "Layout", "Review", "View")
private val RIBBON_PEN_COLORS = listOf("000000" to "Black", "E03131" to "Red", "1C7ED6" to "Blue", "37B24D" to "Green")

/**
 * Top Desk Suite blue title bar for Tablet Editor: Back, File menu, Undo/Redo, title + save pill,
 * Tell Me, Comments toggle, Share, and Ribbon Collapse toggle.
 */
@Composable
fun TabletTitleBar(vm: AppViewModel, title: String) {
    val info = vm.info
    var fileMenu by remember { mutableStateOf(false) }
    val commentCount = vm.review?.comments?.toInt() ?: 0

    Row(
        Modifier
            .fillMaxWidth()
            .height(44.dp)
            .background(WordColors.DeskHeader)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        HeaderIconBtn(LucideIcons.ArrowLeft, "Back to Home", onClick = vm::close)

        // File menu
        Box {
            Row(
                Modifier
                    .height(32.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(Color.White.copy(alpha = 0.14f))
                    .clickable { fileMenu = true }
                    .padding(horizontal = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text("File", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Icon(LucideIcons.ChevronDown, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
            }
            ClassicFileMenu(fileMenu, vm) { fileMenu = false }
        }

        HeaderDivider()

        HeaderIconBtn(LucideIcons.Undo2, "Undo", enabled = info?.canUndo == true, onClick = vm::undo)
        HeaderIconBtn(LucideIcons.Redo2, "Redo", enabled = info?.canRedo == true, onClick = vm::redo)

        Spacer(Modifier.width(8.dp))

        // Document title + AutoSave / Saved status
        Row(
            Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                title.ifBlank { "Document" },
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
            val statusText = when {
                info?.dirty == true -> "Unsaved"
                vm.document?.uri != null && vm.autoSaveOn -> "AutoSave On"
                vm.document?.uri != null -> "Saved"
                else -> "Draft"
            }
            Box(
                Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White.copy(alpha = 0.16f))
                    .clickable(onClick = vm::save)
                    .padding(horizontal = 8.dp, vertical = 2.dp),
            ) {
                Text(statusText, color = Color.White.copy(alpha = 0.92f), fontSize = 10.sp, fontWeight = FontWeight.Medium)
            }
        }

        // Tell Me quick command search
        Row(
            Modifier
                .height(30.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(Color.White.copy(alpha = 0.14f))
                .clickable { vm.tellMeOpen = true }
                .padding(horizontal = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(LucideIcons.Lightbulb, contentDescription = "Tell Me", tint = Color.White, modifier = Modifier.size(15.dp))
            Text("Tell Me", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }

        // Comments pane toggle
        Row(
            Modifier
                .height(30.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(if (vm.commentsOpen) Color.White.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.12f))
                .clickable { if (vm.commentsOpen) vm.closeComments() else vm.openComments() }
                .padding(horizontal = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(LucideIcons.MessageSquare, contentDescription = "Comments", tint = Color.White, modifier = Modifier.size(14.dp))
            Text(if (commentCount > 0) "Comments ($commentCount)" else "Comments", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }

        HeaderIconBtn(LucideIcons.Share2, "Share", onClick = { vm.share(asPdf = false) })
        HeaderIconBtn(
            if (vm.ribbonCollapsed) LucideIcons.ChevronDown else LucideIcons.ChevronUp,
            if (vm.ribbonCollapsed) "Expand Ribbon" else "Collapse Ribbon",
            onClick = { vm.ribbonCollapsed = !vm.ribbonCollapsed },
        )
    }
}

@Composable
private fun HeaderIconBtn(icon: ImageVector, label: String, enabled: Boolean = true, onClick: () -> Unit) {
    Box(
        Modifier
            .size(34.dp)
            .clip(RoundedCornerShape(7.dp))
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = label, tint = if (enabled) Color.White else Color.White.copy(alpha = 0.35f), modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun HeaderDivider() {
    Box(Modifier.width(1.dp).height(18.dp).background(Color.White.copy(alpha = 0.25f)))
}

/**
 * Ribbon Tab Strip: Core tabs (`Home`, `Insert`, `Draw`, `Layout`, `Review`, `View`) plus
 * automatically highlighted contextual tab (`Table`, `Picture`, `Header & Footer`, `Shape`, etc.).
 */
@Composable
fun RibbonTabStrip(vm: AppViewModel) {
    val ctxTab = contextTab(vm.format)

    // Auto-select contextual tab when entering Header/Footer or selecting an object, and recover if it disappears
    var lastCtx by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(ctxTab) {
        if (ctxTab != null && ctxTab != lastCtx) {
            vm.ribbonTab = ctxTab
            if (vm.ribbonCollapsed) vm.ribbonCollapsed = false
        } else if (ctxTab == null && vm.ribbonTab !in RIBBON_CORE_TABS) {
            vm.ribbonTab = "Home"
        }
        lastCtx = ctxTab
    }

    Column(Modifier.fillMaxWidth().background(WordColors.CardSurface)) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(36.dp)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            for (tab in RIBBON_CORE_TABS) {
                RibbonTabItem(
                    label = tab,
                    selected = vm.ribbonTab == tab && !vm.ribbonCollapsed,
                    contextual = false,
                    onClick = {
                        if (vm.ribbonTab == tab && !vm.ribbonCollapsed) {
                            vm.ribbonCollapsed = true
                        } else {
                            vm.ribbonTab = tab
                            vm.ribbonCollapsed = false
                        }
                    },
                )
            }
            if (ctxTab != null) {
                Spacer(Modifier.width(4.dp))
                Box(Modifier.width(1.dp).height(18.dp).background(WordColors.CardBorder))
                Spacer(Modifier.width(4.dp))
                RibbonTabItem(
                    label = ctxTab,
                    selected = vm.ribbonTab == ctxTab && !vm.ribbonCollapsed,
                    contextual = true,
                    onClick = {
                        vm.ribbonTab = ctxTab
                        vm.ribbonCollapsed = false
                    },
                )
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(WordColors.CardBorder))
    }
}

@Composable
private fun RibbonTabItem(label: String, selected: Boolean, contextual: Boolean, onClick: () -> Unit) {
    val ctxAccent = Color(0xFF0F766E)
    val fg = when {
        selected && contextual -> ctxAccent
        selected -> WordColors.Accent
        contextual -> ctxAccent.copy(alpha = 0.85f)
        else -> WordColors.MutedText
    }
    Column(
        Modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp))
            .background(
                when {
                    contextual && selected -> ctxAccent.copy(alpha = 0.12f)
                    contextual -> ctxAccent.copy(alpha = 0.06f)
                    selected -> WordColors.AccentSoft.copy(alpha = 0.55f)
                    else -> Color.Transparent
                },
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Spacer(Modifier.height(2.dp))
        Text(
            label,
            color = fg,
            fontSize = 13.sp,
            fontWeight = if (selected || contextual) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
        )
        Box(
            Modifier
                .width(if (selected) 26.dp else 0.dp)
                .height(2.5.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(if (contextual) ctxAccent else WordColors.Accent),
        )
    }
}

/**
 * Collapsible, horizontally scrollable Ribbon Command Strip (54 dp tall).
 * Never steals keyboard focus from [EditorInputView].
 */
@Composable
fun RibbonCommandStrip(vm: AppViewModel) {
    Column(Modifier.fillMaxWidth().background(WordColors.SurfaceElevated)) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(52.dp)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            when (vm.ribbonTab) {
                "Home" -> HomeRibbonRow(vm)
                "Insert" -> InsertRibbonRow(vm)
                "Draw" -> DrawRibbonRow(vm)
                "Layout" -> LayoutRibbonRow(vm)
                "Review" -> ReviewRibbonRow(vm)
                "View" -> ViewRibbonRow(vm)
                "Table" -> TableRibbonRow(vm)
                "Picture" -> PictureRibbonRow(vm)
                "Header & Footer" -> HeaderFooterRibbonRow(vm)
                "Shape" -> ShapeRibbonRow(vm)
                "Chart" -> ChartRibbonRow(vm)
                "SmartArt" -> SmartArtRibbonRow(vm)
                "Graphics" -> GraphicsRibbonRow(vm)
                else -> HomeRibbonRow(vm)
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(WordColors.CardBorder))
    }
}

// ============================================================================
// CORE RIBBON TABS
// ============================================================================

@Composable
private fun HomeRibbonRow(vm: AppViewModel) {
    val f = vm.format
    var fontMenu by remember { mutableStateOf(false) }
    var sizeMenu by remember { mutableStateOf(false) }
    var caseMenu by remember { mutableStateOf(false) }
    var hlMenu by remember { mutableStateOf(false) }
    var colorMenu by remember { mutableStateOf(false) }
    var spacingMenu by remember { mutableStateOf(false) }
    var stylesMenu by remember { mutableStateOf(false) }

    // 1. Font family dropdown
    Box {
        RibbonDropdownChip(
            text = f?.font ?: "Calibri",
            minWidth = 108.dp,
            onClick = {
                vm.ensureFontsLoaded()
                fontMenu = true
            },
        )
        ClassicFontFamilyMenu(fontMenu, vm, f?.font) { fontMenu = false }
    }

    // 2. Font size dropdown
    Box {
        val curSize = f?.size
        val szText = curSize?.let { sizeLabel(it) } ?: "11"
        RibbonDropdownChip(text = szText, minWidth = 52.dp, onClick = { sizeMenu = true })
        ClassicFontSizeMenu(sizeMenu, vm, curSize) { sizeMenu = false }
    }

    RibbonDivider()

    // 3. B I U S X2 X²
    RibbonTextToggle("B", f?.bold == true, bold = true) { vm.command("format.bold") }
    RibbonTextToggle("I", f?.italic == true, italic = true) { vm.command("format.italic") }
    RibbonTextToggle("U", f?.underline == true, underline = true) { vm.command("format.underline") }
    RibbonTextToggle("S", f?.strikethrough == true, strike = true) { vm.command("format.strikethrough") }
    RibbonIconBtn(LucideIcons.Subscript, "Subscript", active = f?.subscript == true) { vm.command("format.subscript") }
    RibbonIconBtn(LucideIcons.Superscript, "Superscript", active = f?.superscript == true) { vm.command("format.superscript") }

    // Change Case
    Box {
        RibbonIconBtn(LucideIcons.CaseSensitive, "Change Case", onClick = { caseMenu = true })
        ClassicChangeCaseMenu(caseMenu, vm) { caseMenu = false }
    }

    RibbonDivider()

    // 4. Highlight & Font Color popovers + Clear Formatting
    Box {
        RibbonColorButton(
            icon = LucideIcons.Highlighter,
            barColor = hexColor(vm.lastHighlight.second),
            label = "Highlight",
            onClick = { hlMenu = true },
        )
        ClassicHighlightMenu(hlMenu, vm) { hlMenu = false }
    }

    Box {
        RibbonColorButton(
            icon = LucideIcons.Baseline,
            barColor = hexColor(vm.lastFontColor),
            label = "Font Color",
            onClick = { colorMenu = true },
        )
        ClassicColorSwatchMenu(
            expanded = colorMenu,
            vm = vm,
            title = "Font Color",
            autoLabel = "Automatic",
            onPick = { hex ->
                colorMenu = false
                vm.applyFontColor(hex ?: "auto")
            },
            onDismiss = { colorMenu = false },
        )
    }

    RibbonIconBtn(LucideIcons.RemoveFormatting, "Clear Formatting") { vm.command("format.clear") }

    RibbonDivider()

    // 5. Lists, Indents, Alignment
    RibbonIconBtn(LucideIcons.List, "Bullets", active = f?.bullets == true) { vm.command("para.bullets") }
    RibbonIconBtn(LucideIcons.ListOrdered, "Numbering", active = f?.numbering == true) { vm.command("para.numbering") }
    RibbonIconBtn(LucideIcons.ListIndentDecrease, "Decrease Indent") { vm.command("para.outdent") }
    RibbonIconBtn(LucideIcons.ListIndentIncrease, "Increase Indent") { vm.command("para.indent") }

    RibbonDivider()

    RibbonIconBtn(LucideIcons.AlignLeft, "Align Left", active = f?.align == "left") { vm.command("para.align", json("value" to "left")) }
    RibbonIconBtn(LucideIcons.AlignCenter, "Center", active = f?.align == "center") { vm.command("para.align", json("value" to "center")) }
    RibbonIconBtn(LucideIcons.AlignRight, "Align Right", active = f?.align == "right") { vm.command("para.align", json("value" to "right")) }
    RibbonIconBtn(LucideIcons.AlignJustify, "Justify", active = f?.align == "justify") { vm.command("para.align", json("value" to "justify")) }

    // 6. Line & Paragraph Spacing popover
    Box {
        RibbonPillBtn(
            icon = LucideIcons.ArrowUpDown,
            label = f?.lineSpacing ?: "1.15",
            hasArrow = true,
            onClick = { spacingMenu = true },
        )
        ClassicLineSpacingMenu(spacingMenu, vm) { spacingMenu = false }
    }

    // 7. Show/Hide Formatting Marks (¶)
    RibbonIconBtn(LucideIcons.Pilcrow, "Show/Hide Formatting Marks", active = f?.showMarks == true, onClick = vm::toggleShowMarks)

    RibbonDivider()

    // 8. Styles dropdown
    Box {
        RibbonDropdownChip(
            text = f?.styleName ?: "Normal",
            minWidth = 92.dp,
            onClick = {
                vm.loadStyleLooks()
                stylesMenu = true
            },
        )
        ClassicStylesMenu(stylesMenu, vm) { stylesMenu = false }
    }

    // 9. Find & Replace
    RibbonPillBtn(LucideIcons.Search, "Find", active = vm.findOpen, onClick = { if (vm.findOpen) vm.closeFind() else vm.openFind() })
}

@Composable
private fun InsertRibbonRow(vm: AppViewModel) {
    var breakMenu by remember { mutableStateOf(false) }
    var tableMenu by remember { mutableStateOf(false) }
    var picMenu by remember { mutableStateOf(false) }
    var shapesMenu by remember { mutableStateOf(false) }
    var pageNumMenu by remember { mutableStateOf(false) }
    var hfMenu by remember { mutableStateOf(false) }

    RibbonPillBtn(LucideIcons.FilePlus2, "Blank Page") { vm.command("insert.blankPage") }

    // Page Break + Breaks popover
    RibbonPillBtn(LucideIcons.SeparatorHorizontal, "Page Break") { vm.command("insert.pageBreak") }
    Box {
        RibbonIconBtn(LucideIcons.ChevronDown, "More Breaks", onClick = { breakMenu = true })
        ClassicBreaksMenu(breakMenu, vm) { breakMenu = false }
    }

    RibbonDivider()

    // Interactive Table Grid Picker (6x6 + Quick Presets + Custom Rows/Cols)
    Box {
        RibbonPillBtn(LucideIcons.Table, "Table", hasArrow = true, onClick = { tableMenu = true })
        ClassicTableInsertMenu(tableMenu, vm) { tableMenu = false }
    }

    // Pictures (This Device / Camera / Scan Document)
    Box {
        RibbonPillBtn(LucideIcons.Image, "Pictures", hasArrow = true, onClick = { picMenu = true })
        ClassicPicturesMenu(picMenu, vm) { picMenu = false }
    }

    // Full Visual Vector Shapes Gallery
    Box {
        RibbonPillBtn(LucideIcons.Shapes, "Shapes", hasArrow = true, onClick = { shapesMenu = true })
        ClassicShapesMenu(shapesMenu, vm) { shapesMenu = false }
    }

    RibbonPillBtn(LucideIcons.TextCursorInput, "Text Box") { vm.command("insert.textBox") }

    RibbonDivider()

    // Classic # Page Number dropdown (6-position grid + Include Page Count + Current Position + Format & Sections)
    Box {
        RibbonPillBtn(LucideIcons.Hash, "Page Number", hasArrow = true, onClick = { pageNumMenu = true })
        ClassicPageNumberMenu(pageNumMenu, vm) { pageNumMenu = false }
    }

    Box {
        RibbonPillBtn(LucideIcons.PanelTop, "Header & Footer", hasArrow = true, onClick = { hfMenu = true })
        ClassicHeaderFooterMenu(hfMenu, vm) { hfMenu = false }
    }

    RibbonDivider()

    RibbonPillBtn(LucideIcons.Link, "Link") { vm.linkPane = true }
    RibbonPillBtn(LucideIcons.MessageSquarePlus, "Comment") { vm.openComments(write = true) }
    RibbonPillBtn(LucideIcons.Sigma, "Equation") { vm.command("insert.equation") }
    RibbonPillBtn(LucideIcons.Superscript, "Footnote") { vm.command("references.footnote") }
    RibbonPillBtn(LucideIcons.Subscript, "Endnote") { vm.command("references.endnote") }
}

@Composable
private fun DrawRibbonRow(vm: AppViewModel) {
    val canDraw = vm.viewMode != ViewMode.Mobile
    var inkColorMenu by remember { mutableStateOf(false) }
    var thickMenu by remember { mutableStateOf(false) }

    RibbonPillBtn(LucideIcons.Pencil, "Draw with Touch", active = vm.inkOn, enabled = canDraw) { vm.setInk(!vm.inkOn) }
    RibbonDivider()
    RibbonPillBtn(LucideIcons.PenTool, "Pen", active = vm.inkOn && vm.inkTool == "pen", enabled = canDraw) { vm.pickTool("pen") }
    RibbonPillBtn(LucideIcons.Highlighter, "Highlighter", active = vm.inkOn && vm.inkTool == "highlighter", enabled = canDraw) { vm.pickTool("highlighter") }
    RibbonPillBtn(LucideIcons.Eraser, "Eraser", active = vm.inkOn && vm.inkTool == "eraser", enabled = canDraw) { vm.pickTool("eraser") }

    RibbonDivider()

    // Quick pen colors
    for ((hex, name) in RIBBON_PEN_COLORS) {
        val active = vm.inkOn && vm.inkTool == "pen" && vm.penColor.equals(hex, ignoreCase = true)
        Box(
            Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(if (active) WordColors.AccentSoft else Color.Transparent)
                .clickable(enabled = canDraw) {
                    vm.pickTool("pen")
                    vm.setInkColor(hex)
                },
            contentAlignment = Alignment.Center,
        ) {
            Box(Modifier.size(18.dp).clip(CircleShape).background(if (canDraw) hexColor(hex) else WordColors.Disabled))
        }
    }

    Box {
        RibbonPillBtn(LucideIcons.Palette, "Color", hasArrow = true, enabled = canDraw, onClick = { inkColorMenu = true })
        ClassicInkColorMenu(inkColorMenu, vm) { inkColorMenu = false }
    }

    Box {
        RibbonPillBtn(LucideIcons.Minus, "Thickness", hasArrow = true, enabled = canDraw, onClick = { thickMenu = true })
        ClassicThicknessMenu(thickMenu, vm) { thickMenu = false }
    }

    RibbonDivider()

    RibbonPillBtn(LucideIcons.PenLine, "Ink Editor", active = vm.inkEditor, enabled = canDraw) { vm.useInkEditor(!vm.inkEditor) }
}

@Composable
private fun LayoutRibbonRow(vm: AppViewModel) {
    val f = vm.format
    val ps = vm.pageSetup
    var marginsMenu by remember { mutableStateOf(false) }
    var orientMenu by remember { mutableStateOf(false) }
    var sizeMenu by remember { mutableStateOf(false) }
    var colsMenu by remember { mutableStateOf(false) }
    var breaksMenu by remember { mutableStateOf(false) }
    var posMenu by remember { mutableStateOf(false) }
    var wrapMenu by remember { mutableStateOf(false) }

    // Margins
    Box {
        RibbonPillBtn(LucideIcons.SquareDashed, "Margins", hasArrow = true, onClick = { marginsMenu = true })
        ClassicMarginsMenu(marginsMenu, vm) { marginsMenu = false }
    }

    // Orientation
    Box {
        RibbonPillBtn(
            LucideIcons.RotateCcwSquare,
            if (ps?.landscape == true) "Landscape" else "Portrait",
            hasArrow = true,
            onClick = { orientMenu = true },
        )
        ClassicOrientationMenu(orientMenu, vm) { orientMenu = false }
    }

    // Paper Size
    Box {
        fun matchSize(w: Float, h: Float, tw: Float, th: Float) =
            (abs(w - tw) < 2f && abs(h - th) < 2f) || (abs(w - th) < 2f && abs(h - tw) < 2f)
        val curSizeLabel = ps?.let { setup ->
            when {
                matchSize(setup.width, setup.height, 612f, 792f) -> "Letter"
                matchSize(setup.width, setup.height, 612f, 1008f) -> "Legal"
                matchSize(setup.width, setup.height, 595.28f, 841.89f) -> "A4"
                matchSize(setup.width, setup.height, 419.53f, 595.28f) -> "A5"
                matchSize(setup.width, setup.height, 841.89f, 1190.55f) -> "A3"
                matchSize(setup.width, setup.height, 728.5f, 1031.8f) -> "JIS B4"
                matchSize(setup.width, setup.height, 515.9f, 728.5f) -> "JIS B5"
                else -> "Size"
            }
        } ?: "Size"
        RibbonPillBtn(LucideIcons.File, curSizeLabel, hasArrow = true, onClick = { sizeMenu = true })
        ClassicPaperSizeMenu(sizeMenu, vm) { sizeMenu = false }
    }

    // Columns
    Box {
        RibbonPillBtn(LucideIcons.Columns2, "Columns", hasArrow = true, onClick = { colsMenu = true })
        ClassicColumnsMenu(colsMenu, vm) { colsMenu = false }
    }

    // Breaks
    Box {
        RibbonPillBtn(LucideIcons.SeparatorHorizontal, "Breaks", hasArrow = true, onClick = { breaksMenu = true })
        ClassicBreaksMenu(breaksMenu, vm) { breaksMenu = false }
    }

    RibbonDivider()

    // Live Indent Left / Right steppers
    val usesInches = remember { Locale.getDefault().country in setOf("US", "LR", "MM") }
    fun fmtLen(pt: Float) = if (usesInches) "%.2f\"".format(pt / 72f) else "%.1fcm".format(pt / 72f * 2.54f)
    RibbonCompactStepper("Indent L", fmtLen(f?.indentLeft ?: 0f), onMinus = { vm.stepIndent(deltaLeftPt = -18f) }, onPlus = { vm.stepIndent(deltaLeftPt = 18f) })
    RibbonCompactStepper("Indent R", fmtLen(f?.indentRight ?: 0f), onMinus = { vm.stepIndent(deltaRightPt = -18f) }, onPlus = { vm.stepIndent(deltaRightPt = 18f) })

    RibbonDivider()

    // Live Spacing Before / After steppers
    RibbonCompactStepper("Before", "${(f?.spaceBefore ?: 0f).toInt()}pt", onMinus = { vm.stepParaSpacing(deltaBeforePt = -6f) }, onPlus = { vm.stepParaSpacing(deltaBeforePt = 6f) })
    RibbonCompactStepper("After", "${(f?.spaceAfter ?: 0f).toInt()}pt", onMinus = { vm.stepParaSpacing(deltaAfterPt = -6f) }, onPlus = { vm.stepParaSpacing(deltaAfterPt = 6f) })

    RibbonDivider()

    // Position 9-point grid + Wrap Text (active when an object is selected)
    val hasObj = f?.`object` != null
    Box {
        RibbonPillBtn(LucideIcons.LayoutTemplate, "Position", hasArrow = true, enabled = hasObj, onClick = { posMenu = true })
        ClassicPositionMenu(posMenu, vm) { posMenu = false }
    }
    Box {
        RibbonPillBtn(LucideIcons.Shapes, "Wrap Text", hasArrow = true, enabled = hasObj, onClick = { wrapMenu = true })
        ClassicWrapTextMenu(wrapMenu, vm) { wrapMenu = false }
    }
}

@Composable
private fun ReviewRibbonRow(vm: AppViewModel) {
    val r = vm.review
    var markupMenu by remember { mutableStateOf(false) }
    var acceptMenu by remember { mutableStateOf(false) }
    var rejectMenu by remember { mutableStateOf(false) }

    RibbonPillBtn(LucideIcons.SpellCheck, "Spelling", active = vm.checkOpen) {
        if (vm.checkOpen) vm.checkOpen = false else vm.openCheck()
    }
    RibbonPillBtn(LucideIcons.FileDigit, "Word Count") { vm.wordCountDialogOpen = true }
    RibbonPillBtn(LucideIcons.AudioLines, "Read Aloud", active = vm.reading) {
        if (vm.reading) vm.stopReadAloud() else vm.startReadAloud()
    }

    RibbonDivider()

    RibbonPillBtn(LucideIcons.MessageSquarePlus, "New Comment") { vm.openComments(write = true) }
    RibbonIconBtn(LucideIcons.ChevronLeft, "Previous Comment") { vm.command("review.previousComment") }
    RibbonIconBtn(LucideIcons.ChevronRight, "Next Comment") { vm.command("review.nextComment") }
    RibbonIconBtn(LucideIcons.CheckCheck, "Resolve Comment", enabled = r?.commentHere == true) { vm.command("review.resolveComment") }
    RibbonIconBtn(LucideIcons.MessageSquareX, "Delete Comment", enabled = r?.commentHere == true) { vm.command("review.deleteComment") }

    RibbonDivider()

    RibbonPillBtn(LucideIcons.FilePenLine, "Track Changes", active = r?.trackChanges == true) { vm.command("review.trackChanges") }

    Box {
        val mLabel = when (r?.markup) {
            "simpleMarkup" -> "Simple Markup"
            "noMarkup" -> "No Markup"
            "original" -> "Original"
            else -> "All Markup"
        }
        RibbonDropdownChip(text = mLabel, minWidth = 104.dp, onClick = { markupMenu = true })
        ClassicMarkupMenu(markupMenu, vm) { markupMenu = false }
    }

    Box {
        RibbonPillBtn(LucideIcons.Check, "Accept", hasArrow = true, onClick = { acceptMenu = true })
        ClassicAcceptMenu(acceptMenu, vm) { acceptMenu = false }
    }
    Box {
        RibbonPillBtn(LucideIcons.X, "Reject", hasArrow = true, onClick = { rejectMenu = true })
        ClassicRejectMenu(rejectMenu, vm) { rejectMenu = false }
    }
}

@Composable
private fun ViewRibbonRow(vm: AppViewModel) {
    val mobile = vm.viewMode == ViewMode.Mobile

    RibbonPillBtn(LucideIcons.FileText, "Print View", active = !mobile) { if (mobile) vm.toggleMobileView() }
    RibbonPillBtn(LucideIcons.Smartphone, "Mobile View", active = mobile) { if (!mobile) vm.toggleMobileView() }

    RibbonDivider()

    RibbonPillBtn(PageDeskIcons.Ruler, "Ruler", active = vm.showRuler, enabled = !mobile) { vm.showRuler = !vm.showRuler }
    RibbonPillBtn(PageDeskIcons.Grid3x3, "Gridlines", active = vm.showGridlines, enabled = !mobile) { vm.showGridlines = !vm.showGridlines }
    RibbonPillBtn(LucideIcons.ListTree, "Headings", active = vm.headingsOpen) { vm.headingsOpen = !vm.headingsOpen }

    RibbonDivider()

    val themeDark = WordColors.dark
    RibbonPillBtn(LucideIcons.SunMoon, if (vm.pagesDark) "Light Page" else "Dark Page", active = vm.pagesDark) {
        vm.toggleDarkPages(themeDark)
    }

    RibbonDivider()

    if (!mobile) {
        RibbonPillBtn(LucideIcons.Percent, "100%") { vm.zoom("100") }
        RibbonPillBtn(LucideIcons.File, "One Page") { vm.zoom("onePage") }
        RibbonPillBtn(LucideIcons.ArrowLeftRight, "Page Width") { vm.zoom("pageWidth") }
    }
    RibbonIconBtn(LucideIcons.ZoomOut, "Zoom Out") { vm.zoom("out") }
    RibbonIconBtn(LucideIcons.ZoomIn, "Zoom In") { vm.zoom("in") }
}

// ============================================================================
// CONTEXTUAL RIBBON TABS
// ============================================================================

@Composable
private fun TableRibbonRow(vm: AppViewModel) {
    var insertMenu by remember { mutableStateOf(false) }
    var deleteMenu by remember { mutableStateOf(false) }
    var bordersMenu by remember { mutableStateOf(false) }
    var shadingMenu by remember { mutableStateOf(false) }
    var alignMenu by remember { mutableStateOf(false) }
    var autofitMenu by remember { mutableStateOf(false) }

    Box {
        RibbonPillBtn(LucideIcons.Plus, "Insert", hasArrow = true, onClick = { insertMenu = true })
        ClassicTableInsertRowsMenu(insertMenu, vm) { insertMenu = false }
    }

    Box {
        RibbonPillBtn(LucideIcons.X, "Delete", hasArrow = true, onClick = { deleteMenu = true })
        ClassicTableDeleteMenu(deleteMenu, vm) { deleteMenu = false }
    }

    RibbonDivider()

    RibbonPillBtn(LucideIcons.Table, "Merge") { vm.command("table.mergeCells") }
    RibbonPillBtn(LucideIcons.Columns2, "Split") { vm.command("table.splitCell") }

    RibbonDivider()

    // Borders popover (with Academic / APA 3-Line + visual border diagrams!)
    Box {
        RibbonPillBtn(PageDeskIcons.Grid3x3, "Borders", hasArrow = true, accentFilled = true, onClick = { bordersMenu = true })
        ClassicTableBordersMenu(bordersMenu, vm) { bordersMenu = false }
    }

    // Cell Shading
    Box {
        RibbonPillBtn(LucideIcons.Paintbrush, "Shading", hasArrow = true, onClick = { shadingMenu = true })
        ClassicColorSwatchMenu(
            expanded = shadingMenu,
            vm = vm,
            title = "Cell Shading",
            autoLabel = "No Color",
            onPick = { hex ->
                shadingMenu = false
                vm.command("table.shading", if (hex == null) """{"color":null}""" else json("color" to hex))
            },
            onDismiss = { shadingMenu = false },
        )
    }

    // 3x3 Visual Cell Alignment Grid
    Box {
        RibbonPillBtn(LucideIcons.AlignCenter, "Align", hasArrow = true, onClick = { alignMenu = true })
        ClassicCellAlignMenu(alignMenu, vm) { alignMenu = false }
    }

    // AutoFit
    Box {
        RibbonPillBtn(LucideIcons.ArrowLeftRight, "AutoFit", hasArrow = true, onClick = { autofitMenu = true })
        ClassicTableAutoFitMenu(autofitMenu, vm) { autofitMenu = false }
    }

    RibbonPillBtn(LucideIcons.PanelTop, "Repeat Header") { vm.command("table.repeatHeader") }
}

@Composable
private fun PictureRibbonRow(vm: AppViewModel) {
    var posMenu by remember { mutableStateOf(false) }
    var wrapMenu by remember { mutableStateOf(false) }
    var styleMenu by remember { mutableStateOf(false) }
    var arrangeMenu by remember { mutableStateOf(false) }

    // 9-point Position grid
    Box {
        RibbonPillBtn(LucideIcons.LayoutTemplate, "Position", hasArrow = true, onClick = { posMenu = true })
        ClassicPositionMenu(posMenu, vm) { posMenu = false }
    }

    // Wrap Text
    Box {
        RibbonPillBtn(LucideIcons.Shapes, "Wrap Text", hasArrow = true, onClick = { wrapMenu = true })
        ClassicWrapTextMenu(wrapMenu, vm) { wrapMenu = false }
    }

    RibbonDivider()

    // Interactive Crop Mode toggle + Reset Crop
    RibbonPillBtn(LucideIcons.Crop, if (vm.cropping) "Done Crop" else "Crop", active = vm.cropping, accentFilled = vm.cropping) {
        vm.cropping = !vm.cropping
    }
    RibbonPillBtn(LucideIcons.RotateCcwSquare, "Reset Crop") {
        vm.cropping = false
        vm.command("picture.crop", """{"left":0,"top":0,"right":0,"bottom":0}""")
    }

    RibbonDivider()

    // Picture Styles (real engine thumbnails)
    Box {
        RibbonPillBtn(LucideIcons.SwatchBook, "Styles", hasArrow = true, onClick = { styleMenu = true })
        ClassicPictureStylesMenu(styleMenu, vm) { styleMenu = false }
    }

    // Arrange / Rotate
    Box {
        RibbonPillBtn(LucideIcons.FlipVertical2, "Arrange", hasArrow = true, onClick = { arrangeMenu = true })
        ClassicArrangeMenu(arrangeMenu, vm, canRotate = true) { arrangeMenu = false }
    }

    RibbonDivider()

    RibbonPillBtn(LucideIcons.Images, "Replace") { vm.pictureRequests.trySend("replace") }
    RibbonPillBtn(LucideIcons.RemoveFormatting, "Reset") { vm.command("picture.reset") }
    RibbonIconBtn(LucideIcons.X, "Delete Picture") { vm.command("text.delete") }
}

@Composable
private fun HeaderFooterRibbonRow(vm: AppViewModel) {
    var pageNumMenu by remember { mutableStateOf(false) }
    var docInfoMenu by remember { mutableStateOf(false) }

    RibbonPillBtn(LucideIcons.PanelTop, "Header", active = vm.format?.story == "header") { vm.command("insert.editHeader") }
    RibbonPillBtn(LucideIcons.PanelTop, "Footer", active = vm.format?.story == "footer") { vm.command("insert.editFooter") }

    RibbonDivider()

    RibbonPillBtn(LucideIcons.ChevronLeft, "Prev Section") { vm.command("hf.previous") }
    RibbonPillBtn(LucideIcons.ChevronRight, "Next Section") { vm.command("hf.next") }

    RibbonDivider()

    Box {
        RibbonPillBtn(LucideIcons.Hash, "Page Number", hasArrow = true, onClick = { pageNumMenu = true })
        ClassicPageNumberMenu(pageNumMenu, vm) { pageNumMenu = false }
    }

    Box {
        RibbonPillBtn(LucideIcons.FileText, "Doc Info", hasArrow = true, onClick = { docInfoMenu = true })
        ClassicDocInfoMenu(docInfoMenu, vm) { docInfoMenu = false }
    }

    RibbonDivider()

    RibbonPillBtn(LucideIcons.Check, "Different First Page") { vm.command("layout.differentFirstPage") }
    RibbonPillBtn(LucideIcons.Columns2, "Odd & Even") { vm.command("layout.differentOddEven") }
    RibbonPillBtn(LucideIcons.Link, "Link to Previous") { vm.command("layout.linkToPrevious") }

    RibbonDivider()

    // Prominent Close Header & Footer button
    Row(
        Modifier
            .height(34.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFFDC2626))
            .clickable { vm.command("insert.closeHeader") }
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Icon(LucideIcons.X, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
        Text("Close Header & Footer", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun ShapeRibbonRow(vm: AppViewModel) {
    var fillMenu by remember { mutableStateOf(false) }
    var outlineMenu by remember { mutableStateOf(false) }
    var posMenu by remember { mutableStateOf(false) }
    var wrapMenu by remember { mutableStateOf(false) }
    var arrangeMenu by remember { mutableStateOf(false) }

    RibbonPillBtn(LucideIcons.Type, "Edit Text") { vm.editObjectText() }
    RibbonDivider()
    Box {
        RibbonPillBtn(LucideIcons.Paintbrush, "Shape Fill", hasArrow = true, onClick = { fillMenu = true })
        ClassicColorSwatchMenu(fillMenu, vm, "Shape Fill", "No Fill", { hex ->
            fillMenu = false
            vm.command("shape.fill", if (hex == null) """{"color":null}""" else json("color" to hex))
        }) { fillMenu = false }
    }
    Box {
        RibbonPillBtn(LucideIcons.PenTool, "Outline", hasArrow = true, onClick = { outlineMenu = true })
        ClassicColorSwatchMenu(outlineMenu, vm, "Shape Outline", "No Outline", { hex ->
            outlineMenu = false
            vm.command("shape.outline", if (hex == null) """{"color":null}""" else json("color" to hex))
        }) { outlineMenu = false }
    }
    RibbonDivider()
    Box {
        RibbonPillBtn(LucideIcons.LayoutTemplate, "Position", hasArrow = true, onClick = { posMenu = true })
        ClassicPositionMenu(posMenu, vm) { posMenu = false }
    }
    Box {
        RibbonPillBtn(LucideIcons.Shapes, "Wrap Text", hasArrow = true, onClick = { wrapMenu = true })
        ClassicWrapTextMenu(wrapMenu, vm) { wrapMenu = false }
    }
    Box {
        RibbonPillBtn(LucideIcons.FlipVertical2, "Arrange", hasArrow = true, onClick = { arrangeMenu = true })
        ClassicArrangeMenu(arrangeMenu, vm, canRotate = true) { arrangeMenu = false }
    }
    RibbonIconBtn(LucideIcons.X, "Delete Shape") { vm.command("text.delete") }
}

@Composable
private fun ChartRibbonRow(vm: AppViewModel) {
    var typeMenu by remember { mutableStateOf(false) }
    var legendMenu by remember { mutableStateOf(false) }
    var wrapMenu by remember { mutableStateOf(false) }

    Box {
        RibbonPillBtn(LucideIcons.ChartColumn, "Chart Type", hasArrow = true, onClick = { typeMenu = true })
        ClassicChartTypeMenu(typeMenu, vm) { typeMenu = false }
    }
    Box {
        RibbonPillBtn(LucideIcons.List, "Legend", hasArrow = true, onClick = { legendMenu = true })
        ClassicChartLegendMenu(legendMenu, vm) { legendMenu = false }
    }
    Box {
        RibbonPillBtn(LucideIcons.Shapes, "Wrap Text", hasArrow = true, onClick = { wrapMenu = true })
        ClassicWrapTextMenu(wrapMenu, vm) { wrapMenu = false }
    }
    RibbonIconBtn(LucideIcons.X, "Delete Chart") { vm.command("text.delete") }
}

@Composable
private fun SmartArtRibbonRow(vm: AppViewModel) {
    var layoutMenu by remember { mutableStateOf(false) }
    RibbonPillBtn(LucideIcons.Plus, "Add Shape") { vm.command("smartArt.addShape") }
    RibbonPillBtn(LucideIcons.Plus, "Add Below") { vm.command("smartArt.addShape", json("below" to true)) }
    Box {
        RibbonPillBtn(LucideIcons.LayoutTemplate, "Layout", hasArrow = true, onClick = { layoutMenu = true })
        ClassicSmartArtLayoutMenu(layoutMenu, vm) { layoutMenu = false }
    }
    RibbonIconBtn(LucideIcons.X, "Delete SmartArt") { vm.command("text.delete") }
}

@Composable
private fun GraphicsRibbonRow(vm: AppViewModel) {
    var fillMenu by remember { mutableStateOf(false) }
    var wrapMenu by remember { mutableStateOf(false) }
    Box {
        RibbonPillBtn(LucideIcons.Paintbrush, "Graphic Fill", hasArrow = true, onClick = { fillMenu = true })
        ClassicColorSwatchMenu(fillMenu, vm, "Graphic Fill", "Default", { hex ->
            fillMenu = false
            vm.command("graphic.fill", if (hex == null) """{"color":null}""" else json("color" to hex))
        }) { fillMenu = false }
    }
    Box {
        RibbonPillBtn(LucideIcons.Shapes, "Wrap Text", hasArrow = true, onClick = { wrapMenu = true })
        ClassicWrapTextMenu(wrapMenu, vm) { wrapMenu = false }
    }
    RibbonIconBtn(LucideIcons.X, "Delete Graphic") { vm.command("text.delete") }
}

// ============================================================================
// SHARED RIBBON CONTROLS
// ============================================================================

@Composable
private fun RibbonDivider() {
    Box(Modifier.padding(horizontal = 4.dp).width(1.dp).height(28.dp).background(WordColors.CardBorder))
}

@Composable
private fun RibbonDropdownChip(text: String, minWidth: androidx.compose.ui.unit.Dp, onClick: () -> Unit) {
    Row(
        Modifier
            .widthIn(min = minWidth, max = 148.dp)
            .height(34.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(WordColors.CardSurface)
            .border(1.dp, WordColors.CardBorder, RoundedCornerShape(7.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text, color = WordColors.OnPill, fontSize = 12.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
        Spacer(Modifier.width(4.dp))
        Icon(LucideIcons.ChevronDown, contentDescription = null, tint = WordColors.MutedText, modifier = Modifier.size(13.dp))
    }
}

@Composable
private fun RibbonTextToggle(
    letter: String,
    active: Boolean,
    bold: Boolean = false,
    italic: Boolean = false,
    underline: Boolean = false,
    strike: Boolean = false,
    onClick: () -> Unit,
) {
    Box(
        Modifier
            .size(34.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(if (active) WordColors.AccentSoft else Color.Transparent)
            .border(if (active) 1.dp else 0.dp, if (active) WordColors.Accent.copy(alpha = 0.4f) else Color.Transparent, RoundedCornerShape(7.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            letter,
            color = if (active) WordColors.Accent else WordColors.OnPill,
            fontSize = 14.sp,
            fontWeight = if (bold) FontWeight.ExtraBold else FontWeight.SemiBold,
            fontStyle = if (italic) FontStyle.Italic else FontStyle.Normal,
            textDecoration = when {
                underline -> TextDecoration.Underline
                strike -> TextDecoration.LineThrough
                else -> TextDecoration.None
            },
        )
    }
}

@Composable
private fun RibbonIconBtn(
    icon: ImageVector,
    label: String,
    active: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    Box(
        Modifier
            .size(34.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(if (active) WordColors.AccentSoft else Color.Transparent)
            .border(if (active) 1.dp else 0.dp, if (active) WordColors.Accent.copy(alpha = 0.4f) else Color.Transparent, RoundedCornerShape(7.dp))
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            icon,
            contentDescription = label,
            tint = when {
                !enabled -> WordColors.Disabled
                active -> WordColors.Accent
                else -> WordColors.OnPill
            },
            modifier = Modifier.size(17.dp),
        )
    }
}

@Composable
private fun RibbonColorButton(icon: ImageVector, barColor: Color, label: String, onClick: () -> Unit) {
    Column(
        Modifier
            .size(36.dp, 34.dp)
            .clip(RoundedCornerShape(7.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Icon(icon, contentDescription = label, tint = WordColors.OnPill, modifier = Modifier.size(16.dp))
        Box(Modifier.width(18.dp).height(3.5.dp).clip(RoundedCornerShape(2.dp)).background(barColor))
    }
}

@Composable
private fun RibbonPillBtn(
    icon: ImageVector,
    label: String,
    active: Boolean = false,
    enabled: Boolean = true,
    hasArrow: Boolean = false,
    accentFilled: Boolean = false,
    onClick: () -> Unit,
) {
    val bg = when {
        accentFilled -> WordColors.Accent
        active -> WordColors.AccentSoft
        else -> Color.Transparent
    }
    val fg = when {
        !enabled -> WordColors.Disabled
        accentFilled -> Color.White
        active -> WordColors.Accent
        else -> WordColors.OnPill
    }
    Row(
        Modifier
            .height(34.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(bg)
            .border(
                width = if (active && !accentFilled) 1.dp else 0.dp,
                color = if (active && !accentFilled) WordColors.Accent.copy(alpha = 0.4f) else Color.Transparent,
                shape = RoundedCornerShape(7.dp),
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(16.dp))
        Text(label, color = fg, fontSize = 12.sp, fontWeight = if (active || accentFilled) FontWeight.SemiBold else FontWeight.Medium, maxLines = 1)
        if (hasArrow) {
            Icon(LucideIcons.ChevronDown, contentDescription = null, tint = fg.copy(alpha = 0.75f), modifier = Modifier.size(12.dp))
        }
    }
}

@Composable
private fun RibbonCompactStepper(label: String, value: String, onMinus: () -> Unit, onPlus: () -> Unit) {
    Row(
        Modifier
            .height(34.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(WordColors.CardSurface)
            .border(1.dp, WordColors.CardBorder, RoundedCornerShape(7.dp))
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(label, color = WordColors.MutedText, fontSize = 10.sp, fontWeight = FontWeight.Medium)
        Box(
            Modifier.size(22.dp).clip(CircleShape).background(WordColors.SurfaceElevated).clickable(onClick = onMinus),
            contentAlignment = Alignment.Center,
        ) {
            Text("−", color = WordColors.OnPill, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
        Text(value, color = WordColors.OnPill, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.widthIn(min = 32.dp))
        Box(
            Modifier.size(22.dp).clip(CircleShape).background(WordColors.SurfaceElevated).clickable(onClick = onPlus),
            contentAlignment = Alignment.Center,
        ) {
            Text("+", color = WordColors.OnPill, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
    }
}
