package io.github.artcraftandroid.wordcraft.ui.editor

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import io.github.artcraftandroid.wordcraft.core.shapeGallery
import io.github.artcraftandroid.wordcraft.ui.AppViewModel
import io.github.artcraftandroid.wordcraft.ui.LucideIcons
import io.github.artcraftandroid.wordcraft.ui.WordColors
import java.util.Locale
import kotlin.math.abs

// ============================================================================
// CLASSIC DESKTOP OFFICE DROPDOWN PRIMITIVES
// ============================================================================

/**
 * Crisp classic desktop Office popover container: flat [WordColors.CardSurface] background
 * (zero Material 3 lavender tonal tint and zero default 8dp top/bottom gap), 4dp corners,
 * subtle drop shadow, 1dp border, and reliable anchoring directly below the ribbon button.
 */
@Composable
internal fun ClassicDropdown(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    width: Dp? = null,
    maxHeight: Dp? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (!expanded) return
    val keyboard = LocalSoftwareKeyboardController.current
    LaunchedEffect(Unit) { keyboard?.hide() }

    val density = LocalDensity.current
    val config = LocalConfiguration.current
    val screenWidthDp = config.screenWidthDp.dp
    val screenHeightDp = config.screenHeightDp.dp
    val gapPx = with(density) { 4.dp.roundToPx() }
    val edgeMarginPx = with(density) { 10.dp.roundToPx() }
    val screenWidthPx = with(density) { screenWidthDp.roundToPx() }
    val screenHeightPx = with(density) { screenHeightDp.roundToPx() }

    val positionProvider = remember(gapPx, edgeMarginPx, screenWidthPx, screenHeightPx) {
        object : PopupPositionProvider {
            override fun calculatePosition(
                anchorBounds: IntRect,
                windowSize: IntSize,
                layoutDirection: LayoutDirection,
                popupContentSize: IntSize,
            ): IntOffset {
                val maxW = maxOf(windowSize.width, screenWidthPx)
                val maxH = maxOf(windowSize.height, screenHeightPx)
                val x = anchorBounds.left.coerceIn(
                    edgeMarginPx,
                    (maxW - popupContentSize.width - edgeMarginPx).coerceAtLeast(edgeMarginPx),
                )
                val yBelow = anchorBounds.bottom + gapPx
                val y = if (yBelow + popupContentSize.height + edgeMarginPx <= maxH) {
                    yBelow
                } else {
                    yBelow.coerceAtMost((maxH - popupContentSize.height - edgeMarginPx).coerceAtLeast(yBelow))
                }
                return IntOffset(x, y)
            }
        }
    }

    val safeMaxHeight = minOf(maxHeight ?: 540.dp, (screenHeightDp - 172.dp).coerceAtLeast(240.dp))

    Popup(
        popupPositionProvider = positionProvider,
        onDismissRequest = onDismissRequest,
        properties = PopupProperties(
            focusable = true,
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            clippingEnabled = false,
        ),
    ) {
        Surface(
            shape = RoundedCornerShape(4.dp),
            color = WordColors.CardSurface,
            tonalElevation = 0.dp,
            shadowElevation = 8.dp,
            border = BorderStroke(1.dp, WordColors.CardBorder),
            modifier = Modifier
                .let { m -> if (width != null) m.width(width) else m.widthIn(min = 204.dp) }
                .heightIn(max = safeMaxHeight),
        ) {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                content()
            }
        }
    }
}

@Composable
internal fun ClassicMenuHeader(title: String) {
    Column(Modifier.fillMaxWidth().background(WordColors.SurfaceElevated)) {
        Text(
            text = title,
            color = WordColors.MutedText,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Box(Modifier.fillMaxWidth().height(1.dp).background(WordColors.CardBorder))
    }
}

@Composable
internal fun ClassicMenuDivider() {
    HorizontalDivider(modifier = Modifier.padding(vertical = 3.dp), color = WordColors.CardBorder)
}

@Composable
internal fun ClassicMenuItem(
    title: String,
    subtitle: String? = null,
    icon: ImageVector? = null,
    leadingContent: (@Composable () -> Unit)? = null,
    selected: Boolean = false,
    enabled: Boolean = true,
    accent: Boolean = false,
    destructive: Boolean = false,
    onClick: () -> Unit,
) {
    val fg = when {
        !enabled -> WordColors.Disabled
        destructive -> Color(0xFFDC2626)
        selected || accent -> WordColors.Accent
        else -> WordColors.OnPill
    }
    Row(
        Modifier
            .fillMaxWidth()
            .background(if (selected) WordColors.AccentSoft.copy(alpha = 0.65f) else Color.Transparent)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = if (subtitle != null) 7.dp else 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (leadingContent != null) {
            leadingContent()
        } else if (icon != null) {
            Box(Modifier.size(20.dp), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = if (!enabled) WordColors.Disabled else if (destructive) Color(0xFFDC2626) else if (selected || accent) WordColors.Accent else WordColors.MutedText, modifier = Modifier.size(16.dp))
            }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                text = title,
                color = fg,
                fontSize = 13.sp,
                fontWeight = if (selected || accent) FontWeight.SemiBold else FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    color = if (enabled) WordColors.MutedText else WordColors.Disabled,
                    fontSize = 11.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (selected) {
            Icon(LucideIcons.Check, contentDescription = null, tint = WordColors.Accent, modifier = Modifier.size(15.dp))
        }
    }
}

private fun classicUsesInches(): Boolean = Locale.getDefault().country in setOf("US", "LR", "MM")
private fun classicLength(pt: Float): String =
    if (classicUsesInches()) "%.2f".format(pt / 72f).trimEnd('0').trimEnd('.') + "\""
    else "%.2f".format(pt / 72f * 2.54f).trimEnd('0').trimEnd('.') + " cm"

private fun classicFontFamilyPreview(name: String): FontFamily {
    val n = name.lowercase(Locale.ROOT)
    return when {
        listOf("mono", "courier", "consolas").any { it in n } -> FontFamily.Monospace
        "sans" !in n && listOf("times", "cambria", "georgia", "garamond", "serif", "caladea", "tinos", "book", "palatino", "baskerville").any { it in n } -> FontFamily.Serif
        else -> FontFamily.SansSerif
    }
}

// ============================================================================
// FILE MENU
// ============================================================================

@Composable
internal fun ClassicFileMenu(expanded: Boolean, vm: AppViewModel, onDismiss: () -> Unit) {
    ClassicDropdown(expanded, onDismiss, width = 252.dp) {
        ClassicMenuHeader("Document")
        ClassicMenuItem("New Blank Document", icon = LucideIcons.FilePlus2) { onDismiss(); vm.newDocument("blank") }
        ClassicMenuItem("Save", subtitle = "Save changes to current file", icon = LucideIcons.Save) { onDismiss(); vm.save() }
        ClassicMenuItem("Save As…", subtitle = "Save a copy to another folder", icon = LucideIcons.FileDown) { onDismiss(); vm.saveAs() }
        ClassicMenuHeader("Share & Export")
        ClassicMenuItem("Share as DOCX", icon = LucideIcons.Share2) { onDismiss(); vm.share(asPdf = false) }
        ClassicMenuItem("Export / Share as PDF", icon = LucideIcons.FileText) { onDismiss(); vm.share(asPdf = true) }
        ClassicMenuItem("Print", icon = LucideIcons.Printer) { onDismiss(); vm.print() }
        ClassicMenuDivider()
        ClassicMenuItem("Settings", icon = LucideIcons.Settings) { onDismiss(); vm.openSettings() }
    }
}

// ============================================================================
// HOME TAB MENUS (FONT, SIZE, CASE, HIGHLIGHT, COLOR, LINE SPACING, STYLES)
// ============================================================================

@Composable
internal fun ClassicFontFamilyMenu(expanded: Boolean, vm: AppViewModel, currentFont: String?, onDismiss: () -> Unit) {
    ClassicDropdown(expanded, onDismiss, width = 236.dp, maxHeight = 420.dp) {
        val theme = vm.themeFonts.distinct()
        val standard = AppViewModel.OFFICE_STANDARD_FONTS.filterNot { fam -> theme.any { it.equals(fam, ignoreCase = true) } }
        val shownTop = (theme + standard).map { it.lowercase() }.toSet()
        val others = vm.fonts.filterNot { it.lowercase() in shownTop }.distinct()

        if (theme.isNotEmpty()) {
            ClassicMenuHeader("Theme Fonts")
            for (fam in theme) {
                ClassicFontRow(fam, selected = fam.equals(currentFont, ignoreCase = true)) {
                    onDismiss()
                    vm.command("format.font", json("name" to fam))
                }
            }
        }
        if (standard.isNotEmpty()) {
            ClassicMenuHeader("Standard Fonts")
            for (fam in standard) {
                ClassicFontRow(fam, selected = fam.equals(currentFont, ignoreCase = true)) {
                    onDismiss()
                    vm.command("format.font", json("name" to fam))
                }
            }
        }
        if (others.isNotEmpty()) {
            ClassicMenuHeader("All Fonts")
            for (fam in others) {
                ClassicFontRow(fam, selected = fam.equals(currentFont, ignoreCase = true)) {
                    onDismiss()
                    vm.command("format.font", json("name" to fam))
                }
            }
        }
    }
}

@Composable
private fun ClassicFontRow(family: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(if (selected) WordColors.AccentSoft.copy(alpha = 0.65f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = family,
            fontFamily = classicFontFamilyPreview(family),
            fontSize = 14.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = if (selected) WordColors.Accent else WordColors.OnPill,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (selected) {
            Icon(LucideIcons.Check, contentDescription = null, tint = WordColors.Accent, modifier = Modifier.size(14.dp))
        }
    }
}

private val CLASSIC_FONT_SIZES = listOf(8f, 9f, 10f, 11f, 12f, 14f, 16f, 18f, 20f, 22f, 24f, 28f, 36f, 48f, 72f)

@Composable
internal fun ClassicFontSizeMenu(expanded: Boolean, vm: AppViewModel, currentSize: Float?, onDismiss: () -> Unit) {
    ClassicDropdown(expanded, onDismiss, width = 104.dp, maxHeight = 320.dp) {
        ClassicMenuHeader("Size (pt)")
        for (sz in CLASSIC_FONT_SIZES) {
            val active = currentSize != null && abs(currentSize - sz) < 0.2f
            ClassicMenuItem(title = sizeLabel(sz), selected = active) {
                onDismiss()
                vm.command("format.size", json("size" to sz))
            }
        }
    }
}

@Composable
internal fun ClassicChangeCaseMenu(expanded: Boolean, vm: AppViewModel, onDismiss: () -> Unit) {
    ClassicDropdown(expanded, onDismiss, width = 224.dp) {
        ClassicMenuHeader("Change Case")
        for ((label, mode) in listOf(
            "Sentence case." to "sentence",
            "lowercase" to "lower",
            "UPPERCASE" to "upper",
            "Capitalize Each Word" to "title",
            "tOGGLE cASE" to "toggle",
        )) {
            ClassicMenuItem(title = label) {
                onDismiss()
                vm.command("format.changeCase", json("mode" to mode))
            }
        }
    }
}

@Composable
internal fun ClassicHighlightMenu(expanded: Boolean, vm: AppViewModel, onDismiss: () -> Unit) {
    ClassicDropdown(expanded, onDismiss, width = 236.dp) {
        ClassicMenuHeader("Text Highlight Color")
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            val hlSwatches = vm.colors?.highlights.orEmpty()
            for (row in hlSwatches.chunked(5)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (sw in row) {
                        val active = vm.lastHighlight.first == sw.name && sw.name != "none"
                        Box(
                            Modifier
                                .weight(1f)
                                .height(30.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(hexColor(sw.hex))
                                .border(if (active) 2.dp else 1.dp, if (active) WordColors.Accent else WordColors.CardBorder, RoundedCornerShape(3.dp))
                                .clickable {
                                    onDismiss()
                                    vm.applyHighlight(sw.name, sw.hex)
                                },
                        )
                    }
                    repeat(5 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
        ClassicMenuDivider()
        ClassicMenuItem("No Color", icon = LucideIcons.X, accent = true) {
            onDismiss()
            vm.applyHighlight("none", "")
        }
    }
}

@Composable
internal fun ClassicColorSwatchMenu(
    expanded: Boolean,
    vm: AppViewModel,
    title: String,
    autoLabel: String,
    onPick: (String?) -> Unit,
    onDismiss: () -> Unit,
) {
    ClassicDropdown(expanded, onDismiss, width = 276.dp) {
        ClassicMenuHeader(title)
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            val themeRows = vm.colors?.theme?.take(6).orEmpty()
            if (themeRows.isNotEmpty()) {
                Text("Theme Colors", color = WordColors.MutedText, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                for (row in themeRows) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        for (sw in row) {
                            Box(
                                Modifier
                                    .weight(1f)
                                    .height(20.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(hexColor(sw.hex))
                                    .border(0.5.dp, WordColors.CardBorder, RoundedCornerShape(2.dp))
                                    .clickable { onPick(sw.hex) },
                            )
                        }
                    }
                }
            }
            val std = vm.colors?.standard.orEmpty()
            if (std.isNotEmpty()) {
                Spacer(Modifier.height(3.dp))
                Text("Standard Colors", color = WordColors.MutedText, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    for (sw in std) {
                        Box(
                            Modifier
                                .weight(1f)
                                .height(20.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(hexColor(sw.hex))
                                .border(0.5.dp, WordColors.CardBorder, RoundedCornerShape(2.dp))
                                .clickable { onPick(sw.hex) },
                        )
                    }
                }
            }
        }
        ClassicMenuDivider()
        ClassicMenuItem(autoLabel, icon = LucideIcons.X, accent = true) { onPick(null) }
    }
}

@Composable
internal fun ClassicLineSpacingMenu(expanded: Boolean, vm: AppViewModel, onDismiss: () -> Unit) {
    val f = vm.format
    ClassicDropdown(expanded, onDismiss, width = 258.dp) {
        ClassicMenuHeader("Line Spacing")
        for ((label, mult) in listOf(
            "1.0  (Single)" to 1.0,
            "1.15" to 1.15,
            "1.5" to 1.5,
            "2.0  (Double)" to 2.0,
            "2.5" to 2.5,
            "3.0" to 3.0,
        )) {
            val active = f?.lineSpacing == sizeLabel(mult.toFloat())
            ClassicMenuItem(title = label, selected = active) {
                onDismiss()
                vm.command("para.lineSpacing", json("value" to mult))
            }
        }
        ClassicMenuHeader("Paragraph Spacing")
        val hasBefore = (f?.spaceBefore ?: 0f) > 0.5f
        val hasAfter = (f?.spaceAfter ?: 0f) > 0.5f
        ClassicMenuItem(
            title = if (hasBefore) "Remove Space Before Paragraph" else "Add Space Before Paragraph",
            subtitle = if (hasBefore) "Currently ${(f?.spaceBefore ?: 0f).toInt()} pt" else "Sets 12 pt before paragraph",
            icon = LucideIcons.ArrowUpDown,
        ) {
            onDismiss()
            vm.command("para.spacing", json("before" to if (hasBefore) 0.0 else 12.0))
        }
        ClassicMenuItem(
            title = if (hasAfter) "Remove Space After Paragraph" else "Add Space After Paragraph",
            subtitle = if (hasAfter) "Currently ${(f?.spaceAfter ?: 0f).toInt()} pt" else "Sets 10 pt after paragraph",
            icon = LucideIcons.ArrowUpDown,
        ) {
            onDismiss()
            vm.command("para.spacing", json("after" to if (hasAfter) 0.0 else 10.0))
        }
        ClassicMenuHeader("Special Indents")
        ClassicMenuItem("First-Line Indent (0.5\")", icon = LucideIcons.ListIndentIncrease) {
            onDismiss(); vm.command("para.indents", json("firstLine" to 36.0))
        }
        ClassicMenuItem("Hanging Indent (0.5\")", icon = LucideIcons.ListIndentDecrease) {
            onDismiss(); vm.command("para.indents", json("left" to 36.0, "firstLine" to -36.0))
        }
        ClassicMenuItem("Reset Paragraph Indents", icon = LucideIcons.RemoveFormatting) {
            onDismiss(); vm.command("para.indents", json("left" to 0.0, "right" to 0.0, "firstLine" to 0.0))
        }
    }
}

@Composable
internal fun ClassicStylesMenu(expanded: Boolean, vm: AppViewModel, onDismiss: () -> Unit) {
    val currentStyle = vm.format?.styleName
    ClassicDropdown(expanded, onDismiss, width = 252.dp, maxHeight = 380.dp) {
        ClassicMenuHeader("Styles")
        val looks = vm.styleLooks
        if (looks.isEmpty()) {
            for (st in listOf("Normal", "Title", "Subtitle", "Heading 1", "Heading 2", "Heading 3", "Quote")) {
                ClassicMenuItem(st, selected = st == currentStyle) {
                    onDismiss()
                    vm.command("para.style", json("name" to st))
                }
            }
        } else {
            for (st in looks.take(24)) {
                val active = st.name == currentStyle
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(if (active) WordColors.AccentSoft.copy(alpha = 0.65f) else Color.Transparent)
                        .clickable {
                            onDismiss()
                            vm.command(if (st.character) "format.style" else "para.style", json("name" to st.id))
                        }
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = st.name,
                        fontFamily = classicFontFamilyPreview(st.font),
                        fontWeight = if (st.bold || active) FontWeight.Bold else FontWeight.Normal,
                        fontStyle = if (st.italic) FontStyle.Italic else FontStyle.Normal,
                        color = if (active) WordColors.Accent else st.color?.let { hexColor(it) } ?: WordColors.OnPill,
                        fontSize = (st.size * 1.15f).coerceIn(12f, 19f).sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).padding(start = (st.indent * 0.45f).coerceAtMost(24f).dp),
                    )
                    if (active) {
                        Icon(LucideIcons.Check, contentDescription = null, tint = WordColors.Accent, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }
    }
}

// ============================================================================
// INSERT TAB MENUS (TABLE, PICTURES, SHAPES, HEADER & FOOTER)
// ============================================================================

@Composable
internal fun ClassicTableInsertMenu(expanded: Boolean, vm: AppViewModel, onDismiss: () -> Unit) {
    var customRows by remember { mutableIntStateOf(3) }
    var customCols by remember { mutableIntStateOf(3) }
    val gridRows = 6
    val gridCols = 6

    ClassicDropdown(expanded, onDismiss, width = 266.dp) {
        ClassicMenuHeader("Insert Table  ·  ${customRows} × ${customCols}")
        Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text(
                "Tap a cell to insert, or set custom size below",
                color = WordColors.MutedText,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            // Column headers (1..6)
            Row(Modifier.fillMaxWidth().padding(start = 18.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                for (c in 1..gridCols) {
                    Text(
                        "$c",
                        color = if (c <= customCols) WordColors.Accent else WordColors.MutedText,
                        fontSize = 10.sp,
                        fontWeight = if (c <= customCols) FontWeight.SemiBold else FontWeight.Normal,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // 6x6 classic crisp empty grid cells
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                for (r in 1..gridRows) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            "$r",
                            color = if (r <= customRows) WordColors.Accent else WordColors.MutedText,
                            fontSize = 10.sp,
                            fontWeight = if (r <= customRows) FontWeight.SemiBold else FontWeight.Normal,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.width(14.dp),
                        )
                        for (c in 1..gridCols) {
                            val inPreview = r <= customRows && c <= customCols
                            Box(
                                Modifier
                                    .weight(1f)
                                    .height(22.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(if (inPreview) WordColors.AccentSoft else WordColors.CardSurface)
                                    .border(
                                        width = if (inPreview) 1.2.dp else 1.dp,
                                        color = if (inPreview) WordColors.Accent else WordColors.CardBorder,
                                        shape = RoundedCornerShape(2.dp),
                                    )
                                    .clickable {
                                        onDismiss()
                                        vm.insertTable(r, c)
                                    }
                                    .semantics { contentDescription = "Insert $r by $c table" },
                            )
                        }
                    }
                }
            }

            // Quick preset chips
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for ((r, c) in listOf(2 to 2, 3 to 3, 4 to 3, 5 to 4)) {
                    Box(
                        Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(3.dp))
                            .background(WordColors.SurfaceElevated)
                            .border(1.dp, WordColors.CardBorder, RoundedCornerShape(3.dp))
                            .clickable {
                                onDismiss()
                                vm.insertTable(r, c)
                            }
                            .padding(vertical = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("${r}×$c", color = WordColors.OnPill, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }

        ClassicMenuHeader("Custom Dimensions")
        Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ClassicCompactSpin("Rows", customRows, 1..20, Modifier.weight(1f)) { customRows = it }
                ClassicCompactSpin("Cols", customCols, 1..20, Modifier.weight(1f)) { customCols = it }
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(32.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(WordColors.Accent)
                    .clickable {
                        onDismiss()
                        vm.insertTable(customRows, customCols)
                    },
                contentAlignment = Alignment.Center,
            ) {
                Text("Insert ${customRows} × ${customCols} Table", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun ClassicCompactSpin(label: String, value: Int, range: IntRange, modifier: Modifier, onChange: (Int) -> Unit) {
    Row(
        modifier
            .height(30.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(WordColors.SurfaceElevated)
            .border(1.dp, WordColors.CardBorder, RoundedCornerShape(3.dp))
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, color = WordColors.MutedText, fontSize = 11.sp)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Box(
                Modifier
                    .size(20.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(WordColors.CardSurface)
                    .border(1.dp, WordColors.CardBorder, RoundedCornerShape(2.dp))
                    .clickable(enabled = value > range.first) { onChange((value - 1).coerceIn(range)) },
                contentAlignment = Alignment.Center,
            ) {
                Text("−", color = if (value > range.first) WordColors.OnPill else WordColors.Disabled, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            Text("$value", color = WordColors.OnPill, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center, modifier = Modifier.width(20.dp))
            Box(
                Modifier
                    .size(20.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(WordColors.CardSurface)
                    .border(1.dp, WordColors.CardBorder, RoundedCornerShape(2.dp))
                    .clickable(enabled = value < range.last) { onChange((value + 1).coerceIn(range)) },
                contentAlignment = Alignment.Center,
            ) {
                Text("+", color = if (value < range.last) WordColors.OnPill else WordColors.Disabled, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
internal fun ClassicPicturesMenu(expanded: Boolean, vm: AppViewModel, onDismiss: () -> Unit) {
    ClassicDropdown(expanded, onDismiss, width = 274.dp) {
        ClassicMenuHeader("Insert Picture From")
        ClassicMenuItem(
            title = "This Device / Photos",
            subtitle = "Browse photos or image files",
            leadingContent = { ClassicFramedIcon(LucideIcons.Images) },
        ) {
            onDismiss()
            vm.pictureRequests.trySend("photos")
        }
        ClassicMenuItem(
            title = "Camera",
            subtitle = "Take a photo and insert at cursor",
            leadingContent = { ClassicFramedIcon(LucideIcons.Camera) },
        ) {
            onDismiss()
            vm.pictureRequests.trySend("camera")
        }
        ClassicMenuItem(
            title = "Scan Document",
            subtitle = "Capture a printed page with camera",
            leadingContent = { ClassicFramedIcon(LucideIcons.ScanText) },
        ) {
            onDismiss()
            vm.pictureRequests.trySend("camera")
        }
    }
}

@Composable
private fun ClassicFramedIcon(icon: ImageVector) {
    Box(
        Modifier
            .size(34.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(WordColors.SurfaceElevated)
            .border(1.dp, WordColors.CardBorder, RoundedCornerShape(4.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = WordColors.Accent, modifier = Modifier.size(18.dp))
    }
}

/**
 * Classic Office visual Shapes Gallery popover: renders ALL real Rust DrawingML vector shapes
 * using [ShapeIcon] grouped into Recently Used, Lines, Rectangles, Basic Shapes, Block Arrows,
 * Flowchart, Callouts, Stars and Banners — 7 crisp tiles per row.
 */
@Composable
internal fun ClassicShapesMenu(expanded: Boolean, vm: AppViewModel, onDismiss: () -> Unit) {
    val groups = remember { runCatching { shapeGallery() }.getOrDefault(emptyList()) }
    ClassicDropdown(expanded, onDismiss, width = 342.dp, maxHeight = 490.dp) {
        if (vm.recentShapes.isNotEmpty()) {
            ClassicShapeSection("Recently Used Shapes", vm.recentShapes.take(14)) { key ->
                onDismiss()
                vm.insertShape(key)
            }
        }
        ClassicShapeSection("Lines", LINE_ITEMS) { key ->
            onDismiss()
            vm.insertShape(key)
        }
        for (g in groups) {
            if (g.name == "Lines") continue
            val items = if (g.name == "Basic Shapes") listOf(TEXT_BOX) + g.presets else g.presets
            if (items.isNotEmpty()) {
                ClassicShapeSection(g.name, items) { key ->
                    onDismiss()
                    vm.insertShape(key)
                }
            }
        }
    }
}

@Composable
private fun ClassicShapeSection(title: String, items: List<String>, onPick: (String) -> Unit) {
    ClassicMenuHeader(title)
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 7.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        for (row in items.chunked(7)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                for (key in row) {
                    Box(
                        Modifier
                            .weight(1f)
                            .height(38.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(WordColors.SurfaceElevated.copy(alpha = 0.45f))
                            .border(0.5.dp, WordColors.CardBorder.copy(alpha = 0.7f), RoundedCornerShape(3.dp))
                            .clickable { onPick(key) }
                            .semantics { contentDescription = shapeName(key) },
                        contentAlignment = Alignment.Center,
                    ) {
                        ShapeIcon(key, iconSize = 24.dp)
                    }
                }
                repeat(7 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
internal fun ClassicHeaderFooterMenu(expanded: Boolean, vm: AppViewModel, onDismiss: () -> Unit) {
    ClassicDropdown(expanded, onDismiss, width = 266.dp) {
        ClassicMenuHeader("Header & Footer")
        ClassicMenuItem(
            title = "Edit Header",
            subtitle = "Edit text in the top page margin",
            leadingContent = { HeaderFooterThumb(isHeader = true) },
        ) {
            onDismiss()
            vm.command("insert.editHeader")
        }
        ClassicMenuItem(
            title = "Edit Footer",
            subtitle = "Edit text in the bottom page margin",
            leadingContent = { HeaderFooterThumb(isHeader = false) },
        ) {
            onDismiss()
            vm.command("insert.editFooter")
        }
        ClassicMenuDivider()
        ClassicMenuItem("Remove Header", icon = LucideIcons.X, destructive = false) {
            onDismiss()
            vm.command("insert.removeHeader")
        }
        ClassicMenuItem("Remove Footer", icon = LucideIcons.X, destructive = false) {
            onDismiss()
            vm.command("insert.removeFooter")
        }
    }
}

@Composable
private fun HeaderFooterThumb(isHeader: Boolean) {
    val borderColor = WordColors.CardBorder
    val accent = WordColors.Accent
    val bodyLine = WordColors.MutedText.copy(alpha = 0.35f)
    Canvas(Modifier.size(26.dp, 32.dp)) {
        drawRect(Color.White, Offset.Zero, size)
        drawRect(borderColor, Offset.Zero, size, style = Stroke(1.dp.toPx()))
        val bandH = 5.dp.toPx()
        if (isHeader) {
            drawRect(accent.copy(alpha = 0.22f), Offset(2.dp.toPx(), 2.dp.toPx()), Size(size.width - 4.dp.toPx(), bandH))
            drawLine(accent, Offset(4.dp.toPx(), 4.5.dp.toPx()), Offset(size.width - 6.dp.toPx(), 4.5.dp.toPx()), 1.4.dp.toPx())
        } else {
            val by = size.height - bandH - 2.dp.toPx()
            drawRect(accent.copy(alpha = 0.22f), Offset(2.dp.toPx(), by), Size(size.width - 4.dp.toPx(), bandH))
            drawLine(accent, Offset(4.dp.toPx(), by + 2.5.dp.toPx()), Offset(size.width - 6.dp.toPx(), by + 2.5.dp.toPx()), 1.4.dp.toPx())
        }
        // Subtle body text lines
        val startY = 11.dp.toPx()
        for (i in 0..3) {
            val y = startY + i * 3.5.dp.toPx()
            drawLine(bodyLine, Offset(4.dp.toPx(), y), Offset(size.width - (if (i == 3) 9 else 4).dp.toPx(), y), 1.dp.toPx())
        }
    }
}

// ============================================================================
// DRAW TAB MENUS (INK COLOR, THICKNESS)
// ============================================================================

private val CLASSIC_INK_COLORS = listOf(
    "000000", "495057", "E03131", "F76707", "FCC419", "37B24D", "0CA678", "15AABF",
    "1C7ED6", "1864AB", "5F3DC4", "9C36B5", "D6336C", "F783AC", "868E96", "A61E4D",
)

@Composable
internal fun ClassicInkColorMenu(expanded: Boolean, vm: AppViewModel, onDismiss: () -> Unit) {
    val current = if (vm.inkTool == "highlighter") vm.highlighterColor else vm.penColor
    ClassicDropdown(expanded, onDismiss, width = 220.dp) {
        ClassicMenuHeader(if (vm.inkTool == "highlighter") "Highlighter Color" else "Ink Color")
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (row in CLASSIC_INK_COLORS.chunked(4)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    for (hex in row) {
                        val active = current.equals(hex, ignoreCase = true)
                        Box(
                            Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(if (active) WordColors.AccentSoft else Color.Transparent)
                                .border(if (active) 1.5.dp else 0.dp, if (active) WordColors.Accent else Color.Transparent, CircleShape)
                                .clickable {
                                    onDismiss()
                                    vm.setInkColor(hex)
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(hexColor(hex))
                                    .border(0.5.dp, Color.Black.copy(alpha = 0.2f), CircleShape),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun ClassicThicknessMenu(expanded: Boolean, vm: AppViewModel, onDismiss: () -> Unit) {
    val current = if (vm.inkTool == "highlighter") vm.highlighterWidth else vm.penWidth
    val inkColor = hexColor(if (vm.inkTool == "highlighter") vm.highlighterColor else vm.penColor)
    ClassicDropdown(expanded, onDismiss, width = 236.dp) {
        ClassicMenuHeader("Stroke Thickness")
        for (mm in listOf(0.25f, 0.35f, 0.5f, 0.7f, 1.0f, 1.5f, 2.0f, 3.5f, 5.0f)) {
            val pt = mm * 72f / 25.4f
            val active = abs(current - pt) < 0.08f
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(if (active) WordColors.AccentSoft.copy(alpha = 0.65f) else Color.Transparent)
                    .clickable {
                        onDismiss()
                        vm.setInkWidth(pt)
                    }
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    "${sizeLabel(mm)} mm",
                    color = if (active) WordColors.Accent else WordColors.OnPill,
                    fontSize = 12.sp,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                    modifier = Modifier.width(56.dp),
                )
                Box(
                    Modifier
                        .weight(1f)
                        .height((pt * 1.15f).coerceIn(1.2f, 14f).dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(inkColor),
                )
                if (active) {
                    Icon(LucideIcons.Check, contentDescription = null, tint = WordColors.Accent, modifier = Modifier.size(14.dp))
                }
            }
        }
    }
}

// ============================================================================
// LAYOUT TAB MENUS (MARGINS, ORIENTATION, PAPER SIZE, COLUMNS, BREAKS)
// ============================================================================

private val CLASSIC_MARGINS = listOf(
    Triple("Normal", "normal", listOf(72f, 72f, 72f, 72f)),
    Triple("Narrow", "narrow", listOf(36f, 36f, 36f, 36f)),
    Triple("Moderate", "moderate", listOf(72f, 72f, 54f, 54f)),
    Triple("Wide", "wide", listOf(72f, 72f, 144f, 144f)),
    Triple("Mirrored", "mirrored", listOf(72f, 72f, 90f, 72f)),
)

@Composable
internal fun ClassicMarginsMenu(expanded: Boolean, vm: AppViewModel, onDismiss: () -> Unit) {
    val p = vm.pageSetup
    fun near(a: Float, b: Float) = abs(a - b) < 0.6f
    ClassicDropdown(expanded, onDismiss, width = 304.dp) {
        ClassicMenuHeader("Page Margins")
        for ((name, preset, m) in CLASSIC_MARGINS) {
            val mirrored = preset == "mirrored"
            val active = p != null && near(p.marginTop, m[0]) && near(p.marginBottom, m[1]) && near(p.marginLeft, m[2]) && near(p.marginRight, m[3])
            val (lLbl, rLbl) = if (mirrored) "Inside" to "Outside" else "Left" to "Right"
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(if (active) WordColors.AccentSoft.copy(alpha = 0.65f) else Color.Transparent)
                    .clickable {
                        onDismiss()
                        vm.command("layout.margins", json("preset" to preset))
                    }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(Modifier.width(48.dp), contentAlignment = Alignment.Center) {
                    MarginIcon(m, mirrored)
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        name,
                        color = if (active) WordColors.Accent else WordColors.OnPill,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Row(Modifier.fillMaxWidth()) {
                        Text("Top: ${classicLength(m[0])}", color = WordColors.MutedText, fontSize = 11.sp, modifier = Modifier.weight(1f))
                        Text("Bottom: ${classicLength(m[1])}", color = WordColors.MutedText, fontSize = 11.sp, modifier = Modifier.weight(1f))
                    }
                    Row(Modifier.fillMaxWidth()) {
                        Text("$lLbl: ${classicLength(m[2])}", color = WordColors.MutedText, fontSize = 11.sp, modifier = Modifier.weight(1f))
                        Text("$rLbl: ${classicLength(m[3])}", color = WordColors.MutedText, fontSize = 11.sp, modifier = Modifier.weight(1f))
                    }
                }
                if (active) {
                    Icon(LucideIcons.Check, contentDescription = null, tint = WordColors.Accent, modifier = Modifier.size(15.dp))
                }
            }
            if (preset != "mirrored") {
                HorizontalDivider(color = WordColors.CardBorder.copy(alpha = 0.55f))
            }
        }
    }
}

@Composable
internal fun ClassicOrientationMenu(expanded: Boolean, vm: AppViewModel, onDismiss: () -> Unit) {
    val isLandscape = vm.pageSetup?.landscape == true
    ClassicDropdown(expanded, onDismiss, width = 236.dp) {
        ClassicMenuHeader("Page Orientation")
        Row(Modifier.fillMaxWidth().padding(10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OrientationCard(label = "Portrait", landscape = false, selected = !isLandscape, modifier = Modifier.weight(1f)) {
                onDismiss()
                vm.command("layout.orientation", json("value" to "portrait"))
            }
            OrientationCard(label = "Landscape", landscape = true, selected = isLandscape, modifier = Modifier.weight(1f)) {
                onDismiss()
                vm.command("layout.orientation", json("value" to "landscape"))
            }
        }
    }
}

@Composable
private fun OrientationCard(label: String, landscape: Boolean, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val lineColor = WordColors.MutedText.copy(alpha = 0.5f)
    val edgeColor = if (selected) WordColors.Accent else WordColors.OnStrip
    Column(
        modifier
            .clip(RoundedCornerShape(4.dp))
            .background(if (selected) WordColors.AccentSoft.copy(alpha = 0.7f) else WordColors.SurfaceElevated)
            .border(if (selected) 1.5.dp else 1.dp, if (selected) WordColors.Accent else WordColors.CardBorder, RoundedCornerShape(4.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(Modifier.size(48.dp, 44.dp), contentAlignment = Alignment.Center) {
            val pw = if (landscape) 44.dp else 30.dp
            val ph = if (landscape) 30.dp else 42.dp
            Canvas(Modifier.size(pw, ph)) {
                drawRect(Color.White, Offset.Zero, size)
                drawRect(edgeColor, Offset.Zero, size, style = Stroke(1.2.dp.toPx()))
                val lines = if (landscape) 4 else 6
                val pad = 4.dp.toPx()
                val gap = (size.height - pad * 2) / (lines + 0.5f)
                for (i in 0 until lines) {
                    val y = pad + (i + 0.5f) * gap
                    val right = if (i == lines - 1) size.width * 0.65f else size.width - pad
                    drawLine(lineColor, Offset(pad, y), Offset(right, y), 1.2.dp.toPx())
                }
            }
        }
        Text(
            label,
            color = if (selected) WordColors.Accent else WordColors.OnPill,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
        )
    }
}

private val CLASSIC_PAPERS = listOf(
    Triple("Letter", "Letter", 612f to 792f),
    Triple("Legal", "Legal", 612f to 1008f),
    Triple("A4", "A4", 595.28f to 841.89f),
    Triple("A5", "A5", 419.53f to 595.28f),
    Triple("A3", "A3", 841.89f to 1190.55f),
    Triple("JIS B4", "B4 (JIS)", 728.5f to 1031.8f),
    Triple("JIS B5", "B5 (JIS)", 515.9f to 728.5f),
)

@Composable
internal fun ClassicPaperSizeMenu(expanded: Boolean, vm: AppViewModel, onDismiss: () -> Unit) {
    val p = vm.pageSetup
    ClassicDropdown(expanded, onDismiss, width = 256.dp, maxHeight = 490.dp) {
        ClassicMenuHeader("Paper Size")
        for ((label, engineName, dims) in CLASSIC_PAPERS) {
            val (w, h) = dims
            val active = p != null && ((abs(p.width - w) < 1.5f && abs(p.height - h) < 1.5f) || (abs(p.width - h) < 1.5f && abs(p.height - w) < 1.5f))
            ClassicMenuItem(
                title = label,
                subtitle = "${classicLength(w)} × ${classicLength(h)}",
                selected = active,
                leadingContent = {
                    Box(Modifier.size(36.dp, 38.dp), contentAlignment = Alignment.Center) {
                        PaperIcon(w, h)
                    }
                },
            ) {
                onDismiss()
                vm.command("layout.size", json("name" to engineName))
            }
        }
    }
}

@Composable
internal fun ClassicColumnsMenu(expanded: Boolean, vm: AppViewModel, onDismiss: () -> Unit) {
    ClassicDropdown(expanded, onDismiss, width = 244.dp) {
        ClassicMenuHeader("Columns")
        val items = listOf(
            Triple("One", "Single column", "1"),
            Triple("Two", "Two equal columns", "2"),
            Triple("Three", "Three equal columns", "3"),
            Triple("Left", "Narrow left column", "left"),
            Triple("Right", "Narrow right column", "right"),
        )
        for ((title, sub, kind) in items) {
            ClassicMenuItem(
                title = title,
                subtitle = sub,
                leadingContent = { ColumnsThumb(kind) },
            ) {
                onDismiss()
                when (kind) {
                    "1" -> vm.command("layout.columns", json("count" to 1))
                    "2" -> vm.command("layout.columns", json("count" to 2))
                    "3" -> vm.command("layout.columns", json("count" to 3))
                    else -> vm.command("layout.columns", json("preset" to kind))
                }
            }
        }
    }
}

@Composable
private fun ColumnsThumb(kind: String) {
    val edge = WordColors.OnStrip
    val line = WordColors.Accent.copy(alpha = 0.78f)
    Canvas(Modifier.size(26.dp, 30.dp)) {
        drawRect(Color.White, Offset.Zero, size)
        drawRect(edge, Offset.Zero, size, style = Stroke(1.dp.toPx()))
        val pad = 3.dp.toPx()
        val gap = 2.dp.toPx()
        val avail = size.width - pad * 2
        val cols: List<Pair<Float, Float>> = when (kind) {
            "2" -> {
                val cw = (avail - gap) / 2f
                listOf(pad to cw, pad + cw + gap to cw)
            }
            "3" -> {
                val cw = (avail - gap * 2) / 3f
                listOf(pad to cw, pad + cw + gap to cw, pad + (cw + gap) * 2 to cw)
            }
            "left" -> {
                val leftW = (avail - gap) * 0.34f
                val rightW = avail - gap - leftW
                listOf(pad to leftW, pad + leftW + gap to rightW)
            }
            "right" -> {
                val leftW = (avail - gap) * 0.66f
                val rightW = avail - gap - leftW
                listOf(pad to leftW, pad + leftW + gap to rightW)
            }
            else -> listOf(pad to avail)
        }
        for ((cx, cw) in cols) {
            for (r in 0..4) {
                val y = 5.dp.toPx() + r * 4.5.dp.toPx()
                drawLine(line, Offset(cx, y), Offset(cx + cw, y), 1.3.dp.toPx())
            }
        }
    }
}

@Composable
internal fun ClassicBreaksMenu(expanded: Boolean, vm: AppViewModel, onDismiss: () -> Unit) {
    ClassicDropdown(expanded, onDismiss, width = 280.dp) {
        ClassicMenuHeader("Page Breaks")
        ClassicMenuItem("Page", "Start next page at current cursor", leadingContent = { BreakThumb(section = false) }) {
            onDismiss(); vm.command("layout.break", json("kind" to "page"))
        }
        ClassicMenuItem("Column", "Continue text in the next column", leadingContent = { ColumnsThumb("2") }) {
            onDismiss(); vm.command("layout.break", json("kind" to "column"))
        }
        ClassicMenuItem("Text Wrapping", "Separate text around objects", icon = LucideIcons.SeparatorHorizontal) {
            onDismiss(); vm.command("layout.break", json("kind" to "textWrapping"))
        }
        ClassicMenuHeader("Section Breaks")
        ClassicMenuItem("Next Page", "New section starts on the next page", leadingContent = { BreakThumb(section = true) }) {
            onDismiss(); vm.command("layout.break", json("kind" to "nextPage"))
        }
        ClassicMenuItem("Continuous", "New section starts on the same page", leadingContent = { BreakThumb(section = true, continuous = true) }) {
            onDismiss(); vm.command("layout.break", json("kind" to "continuous"))
        }
        ClassicMenuItem("Even Page", "New section starts on next even page", leadingContent = { BreakThumb(section = true) }) {
            onDismiss(); vm.command("layout.break", json("kind" to "evenPage"))
        }
        ClassicMenuItem("Odd Page", "New section starts on next odd page", leadingContent = { BreakThumb(section = true) }) {
            onDismiss(); vm.command("layout.break", json("kind" to "oddPage"))
        }
    }
}

@Composable
private fun BreakThumb(section: Boolean, continuous: Boolean = false) {
    val edge = WordColors.OnStrip
    val muted = WordColors.MutedText.copy(alpha = 0.45f)
    val accent = WordColors.Accent
    Canvas(Modifier.size(26.dp, 30.dp)) {
        drawRect(Color.White, Offset.Zero, size)
        drawRect(edge, Offset.Zero, size, style = Stroke(1.dp.toPx()))
        val pad = 3.5.dp.toPx()
        drawLine(muted, Offset(pad, 6.dp.toPx()), Offset(size.width - pad, 6.dp.toPx()), 1.2.dp.toPx())
        drawLine(muted, Offset(pad, 9.5.dp.toPx()), Offset(size.width * 0.7f, 9.5.dp.toPx()), 1.2.dp.toPx())
        val midY = size.height * 0.5f
        val dash = PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 2.dp.toPx()))
        drawLine(accent, Offset(2.dp.toPx(), midY), Offset(size.width - 2.dp.toPx(), midY), 1.3.dp.toPx(), pathEffect = dash)
        if (section) {
            val y2 = if (continuous) midY + 3.dp.toPx() else midY + 2.5.dp.toPx()
            drawLine(accent, Offset(2.dp.toPx(), y2), Offset(size.width - 2.dp.toPx(), y2), 1.3.dp.toPx(), pathEffect = dash)
        }
        drawLine(muted, Offset(pad, size.height - 8.dp.toPx()), Offset(size.width - pad, size.height - 8.dp.toPx()), 1.2.dp.toPx())
        drawLine(muted, Offset(pad, size.height - 4.5.dp.toPx()), Offset(size.width * 0.65f, size.height - 4.5.dp.toPx()), 1.2.dp.toPx())
    }
}

// ============================================================================
// OBJECT POSITION (9-POINT VISUAL GRID) & WRAP TEXT VISUAL DIAGRAMS
// ============================================================================

private val CLASSIC_POSITIONS = listOf(
    listOf("topLeft" to "Top Left", "topCenter" to "Top Center", "topRight" to "Top Right"),
    listOf("middleLeft" to "Middle Left", "middleCenter" to "Middle Center", "middleRight" to "Middle Right"),
    listOf("bottomLeft" to "Bottom Left", "bottomCenter" to "Bottom Center", "bottomRight" to "Bottom Right"),
)

@Composable
internal fun ClassicPositionMenu(expanded: Boolean, vm: AppViewModel, onDismiss: () -> Unit) {
    ClassicDropdown(expanded, onDismiss, width = 248.dp) {
        ClassicMenuHeader("In Line with Text")
        ClassicMenuItem(
            title = "In Line with Text",
            subtitle = "Moves with surrounding text",
            leadingContent = { WrapTextThumb("inline") },
        ) {
            onDismiss()
            vm.command("arrange.wrap", json("wrap" to "inline"))
        }
        ClassicMenuHeader("With Text Wrapping")
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for ((rIdx, row) in CLASSIC_POSITIONS.withIndex()) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for ((cIdx, item) in row.withIndex()) {
                        val (preset, desc) = item
                        Box(
                            Modifier
                                .weight(1f)
                                .height(62.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(WordColors.SurfaceElevated)
                                .border(1.dp, WordColors.CardBorder, RoundedCornerShape(3.dp))
                                .clickable {
                                    onDismiss()
                                    vm.command("arrange.position", json("preset" to preset))
                                }
                                .semantics { contentDescription = "Position $desc" },
                            contentAlignment = Alignment.Center,
                        ) {
                            PositionPageThumb(rowIndex = rIdx, colIndex = cIdx)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PositionPageThumb(rowIndex: Int, colIndex: Int) {
    val edge = WordColors.OnStrip
    val textLine = WordColors.MutedText.copy(alpha = 0.42f)
    val accent = WordColors.Accent
    Canvas(Modifier.size(38.dp, 48.dp)) {
        drawRect(Color.White, Offset.Zero, size)
        drawRect(edge, Offset.Zero, size, style = Stroke(1.dp.toPx()))
        val pad = 4.dp.toPx()
        val boxW = 10.dp.toPx()
        val boxH = 10.dp.toPx()
        val bx = when (colIndex) {
            0 -> pad
            1 -> (size.width - boxW) / 2f
            else -> size.width - pad - boxW
        }
        val by = when (rowIndex) {
            0 -> pad
            1 -> (size.height - boxH) / 2f
            else -> size.height - pad - boxH
        }
        // Subtle text lines behind/around the box
        for (i in 0..7) {
            val y = pad + 1.5.dp.toPx() + i * 5.2.dp.toPx()
            if (y < size.height - pad) {
                drawLine(textLine, Offset(pad, y), Offset(size.width - pad, y), 1.dp.toPx())
            }
        }
        // White halo + crisp blue object square at exact 9-point slot
        drawRect(Color.White, Offset(bx - 1.dp.toPx(), by - 1.dp.toPx()), Size(boxW + 2.dp.toPx(), boxH + 2.dp.toPx()))
        drawRect(accent, Offset(bx, by), Size(boxW, boxH))
    }
}

@Composable
internal fun ClassicWrapTextMenu(expanded: Boolean, vm: AppViewModel, onDismiss: () -> Unit) {
    ClassicDropdown(expanded, onDismiss, width = 248.dp) {
        ClassicMenuHeader("Wrap Text")
        for ((label, wrap) in listOf(
            "In Line with Text" to "inline",
            "Square" to "square",
            "Tight" to "tight",
            "Through" to "through",
            "Top and Bottom" to "topAndBottom",
            "Behind Text" to "behindText",
            "In Front of Text" to "inFrontOfText",
        )) {
            ClassicMenuItem(
                title = label,
                leadingContent = { WrapTextThumb(wrap) },
            ) {
                onDismiss()
                vm.command("arrange.wrap", json("wrap" to wrap))
            }
        }
    }
}

@Composable
private fun WrapTextThumb(wrap: String) {
    val lineColor = WordColors.MutedText.copy(alpha = 0.72f)
    val accent = WordColors.Accent
    val fillSoft = WordColors.Accent.copy(alpha = 0.25f)
    Canvas(Modifier.size(28.dp, 24.dp)) {
        val stroke = 1.2.dp.toPx()
        val pad = 2.dp.toPx()
        val boxW = 10.dp.toPx()
        val boxH = 10.dp.toPx()
        val bx = (size.width - boxW) / 2f
        val by = (size.height - boxH) / 2f

        fun drawTextLines(skipMid: Boolean, topBottomOnly: Boolean = false) {
            for (i in 0..4) {
                val y = 3.dp.toPx() + i * 4.5.dp.toPx()
                val isMid = i in 1..3
                if (topBottomOnly && isMid) continue
                if (skipMid && isMid) {
                    val gap = if (wrap == "tight" || wrap == "through") 1.dp.toPx() else 2.5.dp.toPx()
                    drawLine(lineColor, Offset(pad, y), Offset(bx - gap, y), stroke)
                    drawLine(lineColor, Offset(bx + boxW + gap, y), Offset(size.width - pad, y), stroke)
                } else {
                    drawLine(lineColor, Offset(pad, y), Offset(size.width - pad, y), stroke)
                }
            }
        }

        when (wrap) {
            "inline" -> {
                drawLine(lineColor, Offset(pad, 4.dp.toPx()), Offset(size.width - pad, 4.dp.toPx()), stroke)
                drawRect(fillSoft, Offset(pad, 7.dp.toPx()), Size(9.dp.toPx(), 9.dp.toPx()))
                drawRect(accent, Offset(pad, 7.dp.toPx()), Size(9.dp.toPx(), 9.dp.toPx()), style = Stroke(1.dp.toPx()))
                drawLine(lineColor, Offset(pad + 11.dp.toPx(), 15.dp.toPx()), Offset(size.width - pad, 15.dp.toPx()), stroke)
                drawLine(lineColor, Offset(pad, 20.dp.toPx()), Offset(size.width - pad, 20.dp.toPx()), stroke)
            }
            "topAndBottom" -> {
                drawTextLines(skipMid = false, topBottomOnly = true)
                drawRect(fillSoft, Offset(bx, by), Size(boxW, boxH))
                drawRect(accent, Offset(bx, by), Size(boxW, boxH), style = Stroke(1.dp.toPx()))
            }
            "behindText" -> {
                drawRect(fillSoft, Offset(bx, by), Size(boxW, boxH))
                drawRect(accent.copy(alpha = 0.6f), Offset(bx, by), Size(boxW, boxH), style = Stroke(1.dp.toPx()))
                drawTextLines(skipMid = false)
            }
            "inFrontOfText" -> {
                drawTextLines(skipMid = false)
                drawRect(Color.White, Offset(bx, by), Size(boxW, boxH))
                drawRect(fillSoft, Offset(bx, by), Size(boxW, boxH))
                drawRect(accent, Offset(bx, by), Size(boxW, boxH), style = Stroke(1.2.dp.toPx()))
            }
            else -> {
                drawTextLines(skipMid = true)
                if (wrap == "tight" || wrap == "through") {
                    drawCircle(fillSoft, radius = boxW * 0.55f, center = Offset(size.width / 2f, size.height / 2f))
                    drawCircle(accent, radius = boxW * 0.55f, center = Offset(size.width / 2f, size.height / 2f), style = Stroke(1.dp.toPx()))
                } else {
                    drawRect(fillSoft, Offset(bx, by), Size(boxW, boxH))
                    drawRect(accent, Offset(bx, by), Size(boxW, boxH), style = Stroke(1.dp.toPx()))
                }
            }
        }
    }
}

// ============================================================================
// TABLE TAB MENUS (BORDERS WITH APA 3-LINE, 3x3 CELL ALIGN, INSERT, DELETE, AUTOFIT)
// ============================================================================

@Composable
internal fun ClassicTableBordersMenu(expanded: Boolean, vm: AppViewModel, onDismiss: () -> Unit) {
    ClassicDropdown(expanded, onDismiss, width = 276.dp, maxHeight = 520.dp) {
        ClassicMenuHeader("Table Borders")
        for ((label, sub, kind) in listOf(
            Triple("All Borders", null, "all"),
            Triple("Outside Borders", null, "outside"),
            Triple("Inside Borders", null, "inside"),
            Triple("Horizontal Borders Only", null, "horizontal"),
        )) {
            ClassicMenuItem(label, sub, leadingContent = { BorderPresetThumb(kind) }) {
                onDismiss(); vm.command("table.borders", json("kind" to kind))
            }
        }
        ClassicMenuDivider()
        ClassicMenuItem(
            title = "Academic / APA 3-Line",
            subtitle = "Top rule, header divider & bottom rule",
            accent = true,
            leadingContent = { BorderPresetThumb("academic") },
        ) {
            onDismiss(); vm.command("table.borders", json("kind" to "academic"))
        }
        ClassicMenuDivider()
        for ((label, kind) in listOf(
            "Top Border" to "top",
            "Bottom Border" to "bottom",
            "Left Border" to "left",
            "Right Border" to "right",
        )) {
            ClassicMenuItem(label, leadingContent = { BorderPresetThumb(kind) }) {
                onDismiss(); vm.command("table.borders", json("kind" to kind))
            }
        }
        ClassicMenuDivider()
        ClassicMenuItem("No Borders", leadingContent = { BorderPresetThumb("none") }) {
            onDismiss(); vm.command("table.borders", json("kind" to "none"))
        }
    }
}

@Composable
private fun BorderPresetThumb(kind: String) {
    val ghost = WordColors.CardBorder
    val solid = if (kind == "academic") WordColors.Accent else WordColors.OnPill
    Canvas(Modifier.size(22.dp)) {
        val m = 2.dp.toPx()
        val w = size.width - m * 2
        val h = size.height - m * 2
        val midX = m + w / 2f
        val midY = m + h / 2f
        val headY = m + h * 0.34f
        val dash = PathEffect.dashPathEffect(floatArrayOf(2.dp.toPx(), 2.dp.toPx()))
        val gStroke = 0.8.dp.toPx()
        val sStroke = 1.8.dp.toPx()

        // Ghost 2x2 grid guides
        drawRect(ghost, Offset(m, m), Size(w, h), style = Stroke(gStroke, pathEffect = dash))
        drawLine(ghost, Offset(midX, m), Offset(midX, m + h), gStroke, pathEffect = dash)
        drawLine(ghost, Offset(m, midY), Offset(m + w, midY), gStroke, pathEffect = dash)

        fun top() = drawLine(solid, Offset(m, m), Offset(m + w, m), sStroke)
        fun bottom() = drawLine(solid, Offset(m, m + h), Offset(m + w, m + h), sStroke)
        fun left() = drawLine(solid, Offset(m, m), Offset(m, m + h), sStroke)
        fun right() = drawLine(solid, Offset(m + w, m), Offset(m + w, m + h), sStroke)
        fun hMid(y: Float = midY) = drawLine(solid, Offset(m, y), Offset(m + w, y), sStroke)
        fun vMid() = drawLine(solid, Offset(midX, m), Offset(midX, m + h), sStroke)

        when (kind) {
            "all" -> { top(); bottom(); left(); right(); hMid(); vMid() }
            "outside" -> { top(); bottom(); left(); right() }
            "inside" -> { hMid(); vMid() }
            "horizontal" -> { top(); hMid(); bottom() }
            "academic" -> { top(); hMid(headY); bottom() }
            "top" -> top()
            "bottom" -> bottom()
            "left" -> left()
            "right" -> right()
        }
    }
}

@Composable
internal fun ClassicCellAlignMenu(expanded: Boolean, vm: AppViewModel, onDismiss: () -> Unit) {
    val grid = listOf(
        listOf(Triple("Top Left", "left", "top"), Triple("Top Center", "center", "top"), Triple("Top Right", "right", "top")),
        listOf(Triple("Middle Left", "left", "middle"), Triple("Middle Center", "center", "middle"), Triple("Middle Right", "right", "middle")),
        listOf(Triple("Bottom Left", "left", "bottom"), Triple("Bottom Center", "center", "bottom"), Triple("Bottom Right", "right", "bottom")),
    )
    ClassicDropdown(expanded, onDismiss, width = 220.dp) {
        ClassicMenuHeader("Cell Alignment")
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            for (row in grid) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for ((label, h, v) in row) {
                        Box(
                            Modifier
                                .weight(1f)
                                .height(46.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(WordColors.SurfaceElevated)
                                .border(1.dp, WordColors.CardBorder, RoundedCornerShape(3.dp))
                                .clickable {
                                    onDismiss()
                                    vm.command("para.align", json("value" to h))
                                    vm.command("table.cellAlign", json("value" to v))
                                }
                                .semantics { contentDescription = "Align $label" },
                            contentAlignment = Alignment.Center,
                        ) {
                            CellAlignThumb(h, v)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CellAlignThumb(h: String, v: String) {
    val edge = WordColors.OnStrip
    val accent = WordColors.Accent
    Canvas(Modifier.size(34.dp, 28.dp)) {
        drawRect(Color.White, Offset.Zero, size)
        drawRect(edge, Offset.Zero, size, style = Stroke(1.dp.toPx()))
        val pad = 4.dp.toPx()
        val lineGap = 3.2.dp.toPx()
        val blockH = lineGap * 2
        val y0 = when (v) {
            "top" -> pad + 1.dp.toPx()
            "bottom" -> size.height - pad - blockH - 1.dp.toPx()
            else -> (size.height - blockH) / 2f
        }
        val widths = listOf(size.width - pad * 2, (size.width - pad * 2) * 0.72f, (size.width - pad * 2) * 0.86f)
        for ((i, lw) in widths.withIndex()) {
            val y = y0 + i * lineGap
            val x0 = when (h) {
                "left" -> pad
                "right" -> size.width - pad - lw
                else -> (size.width - lw) / 2f
            }
            drawLine(accent, Offset(x0, y), Offset(x0 + lw, y), 1.4.dp.toPx())
        }
    }
}

@Composable
internal fun ClassicTableInsertRowsMenu(expanded: Boolean, vm: AppViewModel, onDismiss: () -> Unit) {
    ClassicDropdown(expanded, onDismiss, width = 224.dp) {
        ClassicMenuHeader("Insert Rows & Columns")
        ClassicMenuItem("Insert Row Above", icon = LucideIcons.ChevronUp) { onDismiss(); vm.command("table.insertRowAbove") }
        ClassicMenuItem("Insert Row Below", icon = LucideIcons.ChevronDown) { onDismiss(); vm.command("table.insertRowBelow") }
        ClassicMenuDivider()
        ClassicMenuItem("Insert Column Left", icon = LucideIcons.ChevronLeft) { onDismiss(); vm.command("table.insertColumnLeft") }
        ClassicMenuItem("Insert Column Right", icon = LucideIcons.ChevronRight) { onDismiss(); vm.command("table.insertColumnRight") }
    }
}

@Composable
internal fun ClassicTableDeleteMenu(expanded: Boolean, vm: AppViewModel, onDismiss: () -> Unit) {
    ClassicDropdown(expanded, onDismiss, width = 204.dp) {
        ClassicMenuHeader("Delete")
        ClassicMenuItem("Delete Row", icon = LucideIcons.Minus) { onDismiss(); vm.command("table.deleteRow") }
        ClassicMenuItem("Delete Column", icon = LucideIcons.Columns2) { onDismiss(); vm.command("table.deleteColumn") }
        ClassicMenuDivider()
        ClassicMenuItem("Delete Table", icon = LucideIcons.X, destructive = true) { onDismiss(); vm.command("table.deleteTable") }
    }
}

@Composable
internal fun ClassicTableAutoFitMenu(expanded: Boolean, vm: AppViewModel, onDismiss: () -> Unit) {
    ClassicDropdown(expanded, onDismiss, width = 232.dp) {
        ClassicMenuHeader("AutoFit")
        ClassicMenuItem("AutoFit Contents", "Size columns to fit text") { onDismiss(); vm.command("table.autofit", json("mode" to "contents")) }
        ClassicMenuItem("AutoFit Window", "Stretch table to page margins") { onDismiss(); vm.command("table.autofit", json("mode" to "window")) }
        ClassicMenuItem("Fixed Column Width", "Keep current column widths") { onDismiss(); vm.command("table.autofit", json("mode" to "fixed")) }
        ClassicMenuHeader("Distribute")
        ClassicMenuItem("Distribute Rows", icon = LucideIcons.ArrowUpDown) { onDismiss(); vm.command("table.distributeRows") }
        ClassicMenuItem("Distribute Columns", icon = LucideIcons.ArrowLeftRight) { onDismiss(); vm.command("table.distributeColumns") }
    }
}

// ============================================================================
// PICTURE, HEADER/FOOTER, REVIEW, CHART & SMARTART CLASSIC MENUS
// ============================================================================

@Composable
internal fun ClassicPictureStylesMenu(expanded: Boolean, vm: AppViewModel, onDismiss: () -> Unit) {
    val thumbH = 52.dp
    val widthPx = with(LocalDensity.current) { (thumbH * (90f / 72f)).roundToPx() }
    var pictures by remember { mutableStateOf<List<Pair<String, ImageBitmap>>>(emptyList()) }
    LaunchedEffect(expanded) {
        if (expanded && pictures.isEmpty()) {
            vm.pictureStyleGallery(widthPx) { list -> pictures = list.map { (id, bmp) -> id to bmp.asImageBitmap() } }
        }
    }

    ClassicDropdown(expanded, onDismiss, width = 286.dp, maxHeight = 360.dp) {
        ClassicMenuHeader("Picture Styles")
        if (pictures.isNotEmpty()) {
            Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                for (row in pictures.chunked(3)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        for ((id, bmp) in row) {
                            Box(
                                Modifier
                                    .weight(1f)
                                    .height(58.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(WordColors.SurfaceElevated)
                                    .border(1.dp, WordColors.CardBorder, RoundedCornerShape(3.dp))
                                    .clickable {
                                        onDismiss()
                                        vm.command("picture.style", json("style" to id))
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Image(bmp, contentDescription = id, modifier = Modifier.height(thumbH))
                            }
                        }
                        repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        } else {
            for ((label, id) in listOf(
                "None / Plain" to "none",
                "Simple Frame, White" to "simpleWhite",
                "Simple Frame, Black" to "simpleBlack",
                "Drop Shadow Rectangle" to "dropShadow",
                "Soft Edge Oval" to "softOval",
                "Rounded Diagonal Corner" to "rounded",
            )) {
                ClassicMenuItem(label, icon = LucideIcons.SwatchBook) {
                    onDismiss()
                    vm.command("picture.style", json("style" to id))
                }
            }
        }
    }
}

@Composable
internal fun ClassicArrangeMenu(expanded: Boolean, vm: AppViewModel, canRotate: Boolean, onDismiss: () -> Unit) {
    val floating = vm.format?.objectInline == false
    ClassicDropdown(expanded, onDismiss, width = 236.dp) {
        ClassicMenuHeader("Stacking Order")
        ClassicMenuItem("Bring Forward", enabled = floating) { onDismiss(); vm.command("arrange.bringForward") }
        ClassicMenuItem("Bring to Front", enabled = floating) { onDismiss(); vm.command("arrange.bringToFront") }
        ClassicMenuItem("Bring in Front of Text", enabled = floating) { onDismiss(); vm.command("arrange.wrap", json("wrap" to "inFrontOfText")) }
        ClassicMenuDivider()
        ClassicMenuItem("Send Backward", enabled = floating) { onDismiss(); vm.command("arrange.sendBackward") }
        ClassicMenuItem("Send to Back", enabled = floating) { onDismiss(); vm.command("arrange.sendToBack") }
        ClassicMenuItem("Send Behind Text", enabled = floating) { onDismiss(); vm.command("arrange.wrap", json("wrap" to "behindText")) }
        if (canRotate) {
            ClassicMenuHeader("Rotate")
            ClassicMenuItem("Rotate Right 90°", icon = LucideIcons.RotateCcwSquare) { onDismiss(); vm.command("arrange.rotate", json("direction" to "right")) }
            ClassicMenuItem("Rotate Left 90°", icon = LucideIcons.RotateCcwSquare) { onDismiss(); vm.command("arrange.rotate", json("direction" to "left")) }
        }
    }
}

@Composable
internal fun ClassicDocInfoMenu(expanded: Boolean, vm: AppViewModel, onDismiss: () -> Unit) {
    ClassicDropdown(expanded, onDismiss, width = 236.dp) {
        ClassicMenuHeader("Document Properties")
        ClassicMenuItem("Document Title", icon = LucideIcons.FileText) { onDismiss(); vm.command("insert.docProperty", json("name" to "Title")) }
        ClassicMenuItem("Author", icon = LucideIcons.Type) { onDismiss(); vm.command("insert.docProperty", json("name" to "Author")) }
        ClassicMenuItem("Subject", icon = LucideIcons.FileText) { onDismiss(); vm.command("insert.docProperty", json("name" to "Subject")) }
        ClassicMenuItem("Keywords", icon = LucideIcons.Hash) { onDismiss(); vm.command("insert.docProperty", json("name" to "Keywords")) }
        ClassicMenuDivider()
        ClassicMenuItem("Current Date", icon = LucideIcons.Clock) { onDismiss(); vm.command("insert.dateTime", json("format" to "MMMM d, yyyy")) }
    }
}

@Composable
internal fun ClassicMarkupMenu(expanded: Boolean, vm: AppViewModel, onDismiss: () -> Unit) {
    val cur = vm.review?.markup ?: "allMarkup"
    ClassicDropdown(expanded, onDismiss, width = 224.dp) {
        ClassicMenuHeader("Display for Review")
        for ((id, label, sub) in listOf(
            Triple("allMarkup", "All Markup", "Show all edits & comments"),
            Triple("simpleMarkup", "Simple Markup", "Clean view with margin bars"),
            Triple("noMarkup", "No Markup", "Preview final accepted text"),
            Triple("original", "Original", "View document before edits"),
        )) {
            ClassicMenuItem(label, sub, selected = cur == id) {
                onDismiss()
                vm.chooseMarkupView(id)
            }
        }
    }
}

@Composable
internal fun ClassicAcceptMenu(expanded: Boolean, vm: AppViewModel, onDismiss: () -> Unit) {
    ClassicDropdown(expanded, onDismiss, width = 226.dp) {
        ClassicMenuHeader("Accept Changes")
        ClassicMenuItem("Accept & Move to Next", icon = LucideIcons.Check) {
            onDismiss()
            vm.command("review.accept")
            vm.command("review.nextChange")
        }
        ClassicMenuItem("Accept All Changes", icon = LucideIcons.CheckCheck) {
            onDismiss()
            vm.command("review.acceptAll")
        }
    }
}

@Composable
internal fun ClassicRejectMenu(expanded: Boolean, vm: AppViewModel, onDismiss: () -> Unit) {
    ClassicDropdown(expanded, onDismiss, width = 226.dp) {
        ClassicMenuHeader("Reject Changes")
        ClassicMenuItem("Reject & Move to Next", icon = LucideIcons.X) {
            onDismiss()
            vm.command("review.reject")
            vm.command("review.nextChange")
        }
        ClassicMenuItem("Reject All Changes", icon = LucideIcons.XCircle, destructive = true) {
            onDismiss()
            vm.command("review.rejectAll")
        }
    }
}

@Composable
internal fun ClassicChartTypeMenu(expanded: Boolean, vm: AppViewModel, onDismiss: () -> Unit) {
    ClassicDropdown(expanded, onDismiss, width = 200.dp) {
        ClassicMenuHeader("Chart Type")
        for ((label, id) in listOf("Column" to "column", "Bar" to "bar", "Line" to "line", "Pie" to "pie", "Area" to "area")) {
            ClassicMenuItem(label, icon = LucideIcons.ChartColumn) {
                onDismiss()
                vm.command("chart.type", json("type" to id))
            }
        }
    }
}

@Composable
internal fun ClassicChartLegendMenu(expanded: Boolean, vm: AppViewModel, onDismiss: () -> Unit) {
    ClassicDropdown(expanded, onDismiss, width = 196.dp) {
        ClassicMenuHeader("Legend Position")
        for ((label, pos) in listOf("None" to "none", "Top" to "top", "Bottom" to "bottom", "Left" to "left", "Right" to "right")) {
            ClassicMenuItem(label) {
                onDismiss()
                vm.command("chart.legend", json("pos" to pos))
            }
        }
    }
}

@Composable
internal fun ClassicSmartArtLayoutMenu(expanded: Boolean, vm: AppViewModel, onDismiss: () -> Unit) {
    ClassicDropdown(expanded, onDismiss, width = 216.dp) {
        ClassicMenuHeader("SmartArt Layout")
        for ((label, id) in listOf(
            "Basic List" to "basicList",
            "Process" to "process",
            "Cycle" to "cycle",
            "Hierarchy" to "hierarchy",
            "Pyramid" to "pyramid",
            "Radial" to "radial",
            "Matrix" to "matrix",
            "Venn" to "venn",
        )) {
            ClassicMenuItem(label, icon = LucideIcons.LayoutTemplate) {
                onDismiss()
                vm.command("smartArt.layout", json("layout" to id))
            }
        }
    }
}
