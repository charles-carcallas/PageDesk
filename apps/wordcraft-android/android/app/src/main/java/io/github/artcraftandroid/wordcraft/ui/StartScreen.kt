package io.github.artcraftandroid.wordcraft.ui

import android.text.format.DateUtils
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import io.github.artcraftandroid.wordcraft.R
import io.github.artcraftandroid.wordcraft.engine.FolderCrumb
import io.github.artcraftandroid.wordcraft.engine.FolderEntry
import io.github.artcraftandroid.wordcraft.engine.PinnedFolder
import io.github.artcraftandroid.wordcraft.engine.RecentFile
import io.github.artcraftandroid.wordcraft.ui.editor.SettingsContent
import java.util.Calendar

private enum class HomeSection { Start, Settings }
private enum class DocFilterTab { Recent, Favorites }

private data class TemplateSpec(
    val id: String,
    val title: String,
    val subtitle: String,
    val accent: Color,
)

private val CORE_TEMPLATES = listOf(
    TemplateSpec("blank", "Blank Document", "Start with a clean page", Color(0xFF1B5EC9)),
    TemplateSpec("sample", "Sample", "Explore formatting & layout", Color(0xFF2563EB)),
    TemplateSpec("letter", "Letter", "Formal & school correspondence", Color(0xFF15803D)),
    TemplateSpec("resume", "Resume", "Education & skills layout", Color(0xFF7C3AED)),
    TemplateSpec("report", "Report", "Structured headings & sections", Color(0xFFD97706)),
)

/**
 * PageDesk responsive Home screen:
 * - Landscape tablets (`maxWidth > maxHeight && maxWidth >= 600.dp`): Left Navigation Rail
 *   (`Start` | `Settings`), pill search bar, compact single top row (`Open a Document` +
 *   `Blank Document` + `more >` beside the `Browse` storage panel), and `Recent` | `Favorites`.
 * - Portrait tablets & phones: Pill search bar, horizontally scrollable template strip,
 *   `Browse` strip, `Recent` | `Favorites` list, and Bottom Navigation Bar (`Start` | `Settings`).
 */
@Composable
fun StartScreen(
    vm: AppViewModel,
    onOpen: () -> Unit,
    onAddFolder: () -> Unit = {},
    engineVersion: String = "",
) {
    var section by remember { mutableStateOf(HomeSection.Start) }
    var docFilter by remember { mutableStateOf(DocFilterTab.Recent) }
    var query by remember { mutableStateOf("") }
    var showTemplatesDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = showTemplatesDialog || query.isNotEmpty() || vm.activeFolder != null || section == HomeSection.Settings) {
        when {
            showTemplatesDialog -> showTemplatesDialog = false
            query.isNotEmpty() -> query = ""
            vm.activeFolder != null -> vm.navigateFolderUp()
            section == HomeSection.Settings -> section = HomeSection.Start
        }
    }

    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .background(WordColors.HomeBg)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        val isTabletWidth = maxWidth >= 600.dp
        val isLandscapeTablet = maxWidth > maxHeight && isTabletWidth
        androidx.compose.runtime.LaunchedEffect(isTabletWidth) { vm.tabletMode = isTabletWidth }

        if (isLandscapeTablet) {
            Row(Modifier.fillMaxSize()) {
                LeftNavigationRail(
                    selected = section,
                    onSelect = { section = it },
                )
                Box(Modifier.weight(1f).fillMaxHeight()) {
                    when (section) {
                        HomeSection.Start -> StartMainContent(
                            vm = vm,
                            isLandscapeTablet = true,
                            isPortraitTablet = false,
                            query = query,
                            onQueryChange = { query = it },
                            docFilter = docFilter,
                            onDocFilterChange = {
                                vm.closeFolder()
                                docFilter = it
                            },
                            onOpen = onOpen,
                            onAddFolder = onAddFolder,
                            onMoreTemplates = { showTemplatesDialog = true },
                        )
                        HomeSection.Settings -> SettingsContent(vm, engineVersion, Modifier.fillMaxSize())
                    }
                }
            }
        } else {
            Column(Modifier.fillMaxSize()) {
                Box(Modifier.weight(1f).fillMaxWidth()) {
                    when (section) {
                        HomeSection.Start -> StartMainContent(
                            vm = vm,
                            isLandscapeTablet = false,
                            isPortraitTablet = isTabletWidth,
                            query = query,
                            onQueryChange = { query = it },
                            docFilter = docFilter,
                            onDocFilterChange = {
                                vm.closeFolder()
                                docFilter = it
                            },
                            onOpen = onOpen,
                            onAddFolder = onAddFolder,
                            onMoreTemplates = { showTemplatesDialog = true },
                        )
                        HomeSection.Settings -> SettingsContent(vm, engineVersion, Modifier.fillMaxSize())
                    }
                }
                PortraitBottomBar(
                    selected = section,
                    onSelect = { section = it },
                )
            }
        }

        if (showTemplatesDialog) {
            TemplatesModal(
                enabled = vm.engine != null,
                onPick = { templateId ->
                    showTemplatesDialog = false
                    vm.newDocument(templateId)
                },
                onDismiss = { showTemplatesDialog = false },
            )
        }
    }
}

@Composable
private fun LeftNavigationRail(selected: HomeSection, onSelect: (HomeSection) -> Unit) {
    Column(
        Modifier
            .width(96.dp)
            .fillMaxHeight()
            .background(WordColors.CardSurface)
            .border(width = 0.dp, color = Color.Transparent),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(Modifier.fillMaxSize()) {
            Column(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(horizontal = 8.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // PageDesk brand mark
                Image(
                    painter = painterResource(R.drawable.ic_launcher_tile),
                    contentDescription = "PageDesk",
                    modifier = Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)),
                )
                Text(
                    "PageDesk",
                    color = WordColors.OnPill,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    modifier = Modifier.padding(top = 5.dp, bottom = 18.dp),
                )

                RailNavItem(
                    label = "Start",
                    icon = PageDeskIcons.Home,
                    selected = selected == HomeSection.Start,
                    onClick = { onSelect(HomeSection.Start) },
                )
                Spacer(Modifier.height(6.dp))
                RailNavItem(
                    label = "Settings",
                    icon = LucideIcons.Settings,
                    selected = selected == HomeSection.Settings,
                    onClick = { onSelect(HomeSection.Settings) },
                )

                Spacer(Modifier.weight(1f))

                // Desk Suite family strip
                Box(Modifier.fillMaxWidth().height(1.dp).background(WordColors.CardBorder))
                Spacer(Modifier.height(10.dp))
                Text(
                    "DESK SUITE",
                    color = WordColors.MutedText,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.6.sp,
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    SuiteDot("P", Color(0xFF1B5EC9), active = true)
                    SuiteDot("G", Color(0xFF1E8A4C), active = false)
                    SuiteDot("S", Color(0xFFD65B26), active = false)
                    SuiteDot("D", Color(0xFFC9303E), active = false)
                }
            }
            Box(Modifier.width(1.dp).fillMaxHeight().background(WordColors.CardBorder))
        }
    }
}

@Composable
private fun SuiteDot(letter: String, color: Color, active: Boolean) {
    Box(
        Modifier
            .size(16.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(if (active) color else color.copy(alpha = 0.35f)),
        contentAlignment = Alignment.Center,
    ) {
        Text(letter, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun RailNavItem(label: String, icon: ImageVector, selected: Boolean, onClick: () -> Unit) {
    val bg = if (selected) WordColors.AccentSoft else Color.Transparent
    val fg = if (selected) WordColors.Accent else WordColors.MutedText
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(icon, contentDescription = label, tint = fg, modifier = Modifier.size(22.dp))
        Text(label, color = fg, fontSize = 12.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium)
    }
}

@Composable
private fun PortraitBottomBar(selected: HomeSection, onSelect: (HomeSection) -> Unit) {
    Column(Modifier.fillMaxWidth().background(WordColors.CardSurface)) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(WordColors.CardBorder))
        Row(
            Modifier.fillMaxWidth().height(60.dp).padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PortraitNavButton(
                label = "Start",
                icon = PageDeskIcons.Home,
                selected = selected == HomeSection.Start,
                modifier = Modifier.weight(1f),
                onClick = { onSelect(HomeSection.Start) },
            )
            PortraitNavButton(
                label = "Settings",
                icon = LucideIcons.Settings,
                selected = selected == HomeSection.Settings,
                modifier = Modifier.weight(1f),
                onClick = { onSelect(HomeSection.Settings) },
            )
        }
    }
}

@Composable
private fun PortraitNavButton(label: String, icon: ImageVector, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val fg = if (selected) WordColors.Accent else WordColors.MutedText
    Row(
        modifier
            .height(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) WordColors.AccentSoft else Color.Transparent)
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = label, tint = fg, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(label, color = fg, fontSize = 14.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium)
    }
}

@Composable
private fun StartMainContent(
    vm: AppViewModel,
    isLandscapeTablet: Boolean,
    isPortraitTablet: Boolean,
    query: String,
    onQueryChange: (String) -> Unit,
    docFilter: DocFilterTab,
    onDocFilterChange: (DocFilterTab) -> Unit,
    onOpen: () -> Unit,
    onAddFolder: () -> Unit,
    onMoreTemplates: () -> Unit,
) {
    val engineReady = vm.engine != null
    val activeFolder = vm.activeFolder
    val favoriteCount = remember(vm.recent) { vm.recent.count { it.favorite } }
    val filteredDocs = remember(vm.recent, docFilter, query) {
        vm.recent.filter { file ->
            val matchesTab = docFilter == DocFilterTab.Recent || file.favorite
            val matchesQuery = query.isBlank() ||
                file.name.contains(query, ignoreCase = true) ||
                file.place.contains(query, ignoreCase = true)
            matchesTab && matchesQuery
        }
    }
    val filteredFolderEntries = remember(vm.folderEntries, query) {
        if (query.isBlank()) vm.folderEntries
        else vm.folderEntries.filter { it.name.contains(query, ignoreCase = true) }
    }

    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = if (isLandscapeTablet) 20.dp else 14.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // 1. Pill Search Bar (plus subtle brand mark in Portrait where there's no left rail)
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (!isLandscapeTablet) {
                Image(
                    painter = painterResource(R.drawable.ic_launcher_tile),
                    contentDescription = "PageDesk",
                    modifier = Modifier.size(36.dp).clip(RoundedCornerShape(9.dp)),
                )
            }
            SearchPillBar(
                query = query,
                placeholder = if (activeFolder != null) {
                    "Search inside ${vm.folderTrail.lastOrNull()?.name ?: activeFolder.name}…"
                } else {
                    "Search documents in Recent or Favorites…"
                },
                onQueryChange = onQueryChange,
                modifier = Modifier.weight(1f),
            )
        }

        // 2. Top Action Area: Compact single row in Landscape, Stacked strip + Browse bar in Portrait
        if (isLandscapeTablet) {
            Row(
                Modifier.fillMaxWidth().height(148.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                QuickActionCard(
                    title = "Open a Document",
                    isBlank = false,
                    enabled = true,
                    onClick = onOpen,
                    modifier = Modifier.width(132.dp).fillMaxHeight(),
                )
                QuickActionCard(
                    title = "Blank Document",
                    isBlank = true,
                    enabled = engineReady,
                    onClick = { vm.newDocument("blank") },
                    modifier = Modifier.width(132.dp).fillMaxHeight(),
                )
                // "more >" button matching the landscape wireframe
                Column(
                    Modifier
                        .width(56.dp)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(14.dp))
                        .background(WordColors.SurfaceElevated)
                        .border(1.dp, WordColors.CardBorder, RoundedCornerShape(14.dp))
                        .clickable(enabled = engineReady, onClick = onMoreTemplates),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        "more",
                        color = if (engineReady) WordColors.Accent else WordColors.Disabled,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.height(2.dp))
                    Icon(
                        LucideIcons.ChevronRight,
                        contentDescription = "More templates",
                        tint = if (engineReady) WordColors.Accent else WordColors.Disabled,
                        modifier = Modifier.size(18.dp),
                    )
                }

                // Side-by-side Browse Folders panel (SAF pinned folders)
                LandscapeBrowsePanel(
                    folders = vm.pinnedFolders,
                    activeFolder = activeFolder,
                    onAddFolder = onAddFolder,
                    onSelectFolder = { folder ->
                        if (activeFolder?.treeUri == folder.treeUri) vm.closeFolder() else vm.openFolder(folder)
                    },
                    onUnpinFolder = { vm.unpinFolder(it.treeUri) },
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
            }
        } else {
            // Portrait: Evenly spread 6 cards on tablets, horizontally scrollable strip on narrow phones
            val stripModifier = if (isPortraitTablet) {
                Modifier.fillMaxWidth()
            } else {
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
            }
            Row(
                stripModifier,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                val cardMod = if (isPortraitTablet) Modifier.weight(1f).height(132.dp) else Modifier.width(106.dp).height(132.dp)
                QuickActionCard(
                    title = "Open a Document",
                    isBlank = false,
                    enabled = true,
                    onClick = onOpen,
                    modifier = cardMod,
                )
                for (tpl in CORE_TEMPLATES) {
                    if (tpl.id == "blank") {
                        QuickActionCard(
                            title = tpl.title,
                            isBlank = true,
                            enabled = engineReady,
                            onClick = { vm.newDocument(tpl.id) },
                            modifier = cardMod,
                        )
                    } else {
                        TemplateMiniCard(
                            spec = tpl,
                            enabled = engineReady,
                            onClick = { vm.newDocument(tpl.id) },
                            modifier = cardMod,
                        )
                    }
                }
            }

            PortraitBrowseStrip(
                folders = vm.pinnedFolders,
                activeFolder = activeFolder,
                onAddFolder = onAddFolder,
                onSelectFolder = { folder ->
                    if (activeFolder?.treeUri == folder.treeUri) vm.closeFolder() else vm.openFolder(folder)
                },
            )
        }

        // 3. Segmented Toggle Pill: Recent | Favorites (tapping either exits active Folder Browser)
        SegmentedDocToggle(
            selected = if (activeFolder == null) docFilter else null,
            favoriteCount = favoriteCount,
            onSelect = onDocFilterChange,
        )

        // 4. Document List or Active Folder Browser
        Box(Modifier.weight(1f).fillMaxWidth()) {
            if (activeFolder != null) {
                FolderBrowserArea(
                    folder = activeFolder,
                    trail = vm.folderTrail,
                    entries = filteredFolderEntries,
                    loading = vm.folderLoading,
                    error = vm.folderError,
                    hasActiveQuery = query.isNotBlank(),
                    onClearQuery = { onQueryChange("") },
                    onNavigateUp = vm::navigateFolderUp,
                    onNavigateCrumb = vm::navigateFolderTo,
                    onRefresh = vm::refreshActiveFolder,
                    onOpenEntry = vm::openFolderEntry,
                    onUnpin = { vm.unpinFolder(activeFolder.treeUri) },
                    onReaddFolder = onAddFolder,
                    onClose = vm::closeFolder,
                )
            } else {
                DocumentListArea(
                    vm = vm,
                    files = filteredDocs,
                    docFilter = docFilter,
                    hasActiveQuery = query.isNotBlank(),
                    onClearFilters = { onQueryChange("") },
                    onOpen = onOpen,
                    onNewSample = { vm.newDocument("sample") },
                    onNewBlank = { vm.newDocument("blank") },
                )
            }
        }
    }
}

@Composable
private fun SearchPillBar(
    query: String,
    placeholder: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier
            .height(46.dp)
            .clip(RoundedCornerShape(23.dp))
            .background(WordColors.CardSurface)
            .border(1.dp, WordColors.CardBorder, RoundedCornerShape(23.dp))
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(LucideIcons.Search, contentDescription = "Search", tint = WordColors.MutedText, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (query.isEmpty()) {
                Text(
                    placeholder,
                    color = WordColors.MutedText,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = TextStyle(color = WordColors.OnPill, fontSize = 14.sp),
                cursorBrush = SolidColor(WordColors.Accent),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (query.isNotEmpty()) {
            Box(
                Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .clickable { onQueryChange("") },
                contentAlignment = Alignment.Center,
            ) {
                Icon(LucideIcons.X, contentDescription = "Clear search", tint = WordColors.MutedText, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun QuickActionCard(
    title: String,
    isBlank: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = if (enabled) WordColors.Accent else WordColors.Disabled
    Column(
        modifier
            .clip(RoundedCornerShape(14.dp))
            .background(WordColors.CardSurface)
            .border(1.dp, WordColors.CardBorder, RoundedCornerShape(14.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Spacer(Modifier.height(4.dp))
        if (isBlank) {
            Box(Modifier.size(48.dp, 58.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    drawRoundRect(
                        color = accent,
                        cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                        style = Stroke(
                            width = 1.8.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f),
                        ),
                    )
                }
                Icon(LucideIcons.Plus, contentDescription = null, tint = accent, modifier = Modifier.size(24.dp))
            }
        } else {
            Box(
                Modifier
                    .size(48.dp, 58.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(WordColors.AccentSoft),
                contentAlignment = Alignment.Center,
            ) {
                Icon(LucideIcons.FolderOpen, contentDescription = null, tint = accent, modifier = Modifier.size(24.dp))
            }
        }
        Text(
            title,
            color = if (enabled) WordColors.OnPill else WordColors.Disabled,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            lineHeight = 15.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun TemplateMiniCard(
    spec: TemplateSpec,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .clip(RoundedCornerShape(14.dp))
            .background(WordColors.CardSurface)
            .border(1.dp, WordColors.CardBorder, RoundedCornerShape(14.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Spacer(Modifier.height(2.dp))
        // Clean miniature page preview illustration
        Column(
            Modifier
                .size(48.dp, 58.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(spec.accent.copy(alpha = 0.10f))
                .border(1.dp, spec.accent.copy(alpha = 0.30f), RoundedCornerShape(8.dp))
                .padding(7.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Box(Modifier.fillMaxWidth(0.75f).height(5.dp).clip(RoundedCornerShape(2.dp)).background(spec.accent.copy(alpha = 0.65f)))
            Box(Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(2.dp)).background(spec.accent.copy(alpha = 0.30f)))
            Box(Modifier.fillMaxWidth(0.85f).height(3.dp).clip(RoundedCornerShape(2.dp)).background(spec.accent.copy(alpha = 0.30f)))
            if (spec.id == "report" || spec.id == "sample") {
                Box(Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(2.dp)).background(spec.accent.copy(alpha = 0.18f)))
            } else {
                Box(Modifier.fillMaxWidth(0.60f).height(3.dp).clip(RoundedCornerShape(2.dp)).background(spec.accent.copy(alpha = 0.25f)))
            }
        }
        Text(
            spec.title,
            color = if (enabled) WordColors.OnPill else WordColors.Disabled,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun LandscapeBrowsePanel(
    folders: List<PinnedFolder>,
    activeFolder: PinnedFolder?,
    onAddFolder: () -> Unit,
    onSelectFolder: (PinnedFolder) -> Unit,
    onUnpinFolder: (PinnedFolder) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .clip(RoundedCornerShape(14.dp))
            .background(WordColors.CardSurface)
            .border(1.dp, WordColors.CardBorder, RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Browse Folders", color = WordColors.MutedText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Text(
                if (folders.isEmpty()) "Pin local folders · Offline" else "${folders.size} pinned · Offline",
                color = WordColors.MutedText,
                fontSize = 11.sp,
            )
        }
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Primary Add Folder tile (SAF OpenDocumentTree)
            Column(
                Modifier
                    .width(98.dp)
                    .height(84.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(WordColors.AccentSoft)
                    .clickable(onClick = onAddFolder)
                    .padding(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(PageDeskIcons.FolderPlus, contentDescription = "Add Folder", tint = WordColors.Accent, modifier = Modifier.size(24.dp))
                Spacer(Modifier.height(6.dp))
                Text("Add Folder", color = WordColors.Accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
            }

            if (folders.isEmpty()) {
                Column(
                    Modifier
                        .height(84.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(WordColors.SurfaceElevated)
                        .clickable(onClick = onAddFolder)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        "Pin a school or project folder",
                        color = WordColors.OnPill,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        "Browse subfolders and open .docx, .odt, .rtf, or .txt files right in the list below.",
                        color = WordColors.MutedText,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                    )
                }
            } else {
                for (folder in folders) {
                    val active = activeFolder?.treeUri == folder.treeUri
                    var menu by remember(folder.treeUri) { mutableStateOf(false) }
                    Box {
                        Column(
                            Modifier
                                .width(108.dp)
                                .height(84.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (active) WordColors.Accent else WordColors.SurfaceElevated)
                                .border(
                                    width = if (active) 0.dp else 1.dp,
                                    color = if (active) Color.Transparent else WordColors.CardBorder,
                                    shape = RoundedCornerShape(12.dp),
                                )
                                .clickable { onSelectFolder(folder) }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                PageDeskIcons.Folder,
                                contentDescription = folder.name,
                                tint = if (active) Color.White else WordColors.Accent,
                                modifier = Modifier.size(22.dp),
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                folder.name,
                                color = if (active) Color.White else WordColors.OnPill,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Box(
                            Modifier
                                .align(Alignment.TopEnd)
                                .padding(3.dp)
                                .size(22.dp)
                                .clip(CircleShape)
                                .clickable { menu = true },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                LucideIcons.EllipsisVertical,
                                contentDescription = "Folder options",
                                tint = if (active) Color.White.copy(alpha = 0.85f) else WordColors.MutedText,
                                modifier = Modifier.size(13.dp),
                            )
                        }
                        DropdownMenu(menu, onDismissRequest = { menu = false }) {
                            DropdownMenuItem(
                                text = { Text("Open folder") },
                                onClick = {
                                    menu = false
                                    onSelectFolder(folder)
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Unpin folder") },
                                onClick = {
                                    menu = false
                                    onUnpinFolder(folder)
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PortraitBrowseStrip(
    folders: List<PinnedFolder>,
    activeFolder: PinnedFolder?,
    onAddFolder: () -> Unit,
    onSelectFolder: (PinnedFolder) -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(WordColors.CardSurface)
            .border(1.dp, WordColors.CardBorder, RoundedCornerShape(14.dp))
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 10.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(WordColors.AccentSoft)
                .clickable(onClick = onAddFolder)
                .padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(PageDeskIcons.FolderPlus, contentDescription = "Add Folder", tint = WordColors.Accent, modifier = Modifier.size(18.dp))
            Text("Add Folder", color = WordColors.Accent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
        if (folders.isEmpty()) {
            Text(
                "Pin a local folder (School, Thesis…) to browse its documents here",
                color = WordColors.MutedText,
                fontSize = 12.sp,
                modifier = Modifier.padding(horizontal = 6.dp),
            )
        } else {
            for (folder in folders) {
                val active = activeFolder?.treeUri == folder.treeUri
                Row(
                    Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) WordColors.Accent else WordColors.SurfaceElevated)
                        .clickable { onSelectFolder(folder) }
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        PageDeskIcons.Folder,
                        contentDescription = null,
                        tint = if (active) Color.White else WordColors.Accent,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        folder.name,
                        color = if (active) Color.White else WordColors.OnPill,
                        fontSize = 13.sp,
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                    )
                }
            }
        }
    }
}

@Composable
private fun SegmentedDocToggle(
    selected: DocFilterTab?,
    favoriteCount: Int,
    onSelect: (DocFilterTab) -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(WordColors.CardSurface)
            .border(1.dp, WordColors.CardBorder, RoundedCornerShape(22.dp))
            .padding(4.dp),
    ) {
        SegmentButton(
            label = "Recent",
            selected = selected == DocFilterTab.Recent,
            modifier = Modifier.weight(1f),
            onClick = { onSelect(DocFilterTab.Recent) },
        )
        SegmentButton(
            label = if (favoriteCount > 0) "Favorites ($favoriteCount)" else "Favorites",
            selected = selected == DocFilterTab.Favorites,
            modifier = Modifier.weight(1f),
            onClick = { onSelect(DocFilterTab.Favorites) },
        )
    }
}

@Composable
private fun FolderBrowserArea(
    folder: PinnedFolder,
    trail: List<FolderCrumb>,
    entries: List<FolderEntry>,
    loading: Boolean,
    error: String?,
    hasActiveQuery: Boolean,
    onClearQuery: () -> Unit,
    onNavigateUp: () -> Unit,
    onNavigateCrumb: (Int) -> Unit,
    onRefresh: () -> Unit,
    onOpenEntry: (FolderEntry) -> Unit,
    onUnpin: () -> Unit,
    onReaddFolder: () -> Unit,
    onClose: () -> Unit,
) {
    val dirCount = entries.count { it.isDirectory }
    val docCount = entries.size - dirCount
    val countLabel = buildList {
        if (dirCount > 0) add("$dirCount ${if (dirCount == 1) "folder" else "folders"}")
        if (docCount > 0) add("$docCount ${if (docCount == 1) "document" else "documents"}")
    }.joinToString(" · ").ifEmpty { "Empty" }

    Column(
        Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(14.dp))
            .background(WordColors.CardSurface)
            .border(1.dp, WordColors.CardBorder, RoundedCornerShape(14.dp)),
    ) {
        // Folder Browser Header (breadcrumbs + actions)
        Row(
            Modifier
                .fillMaxWidth()
                .background(WordColors.SurfaceElevated)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (trail.size > 1) {
                Box(
                    Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onNavigateUp),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(LucideIcons.ArrowLeft, contentDescription = "Up one folder", tint = WordColors.OnPill, modifier = Modifier.size(18.dp))
                }
            } else {
                Icon(PageDeskIcons.Folder, contentDescription = null, tint = WordColors.Accent, modifier = Modifier.size(20.dp))
            }

            // Clickable breadcrumb trail
            Row(
                Modifier.weight(1f).horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                trail.forEachIndexed { idx, crumb ->
                    val isLast = idx == trail.lastIndex
                    Text(
                        crumb.name,
                        color = if (isLast) WordColors.OnPill else WordColors.Accent,
                        fontSize = 14.sp,
                        fontWeight = if (isLast) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(enabled = !isLast) { onNavigateCrumb(idx) }
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                    )
                    if (!isLast) {
                        Icon(LucideIcons.ChevronRight, contentDescription = null, tint = WordColors.MutedText, modifier = Modifier.size(14.dp))
                    }
                }
                if (!loading && error == null) {
                    Text(
                        "· $countLabel",
                        color = WordColors.MutedText,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(start = 6.dp),
                    )
                }
            }

            Box(
                Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onRefresh),
                contentAlignment = Alignment.Center,
            ) {
                Icon(PageDeskIcons.RefreshCw, contentDescription = "Refresh folder", tint = WordColors.MutedText, modifier = Modifier.size(16.dp))
            }
            Box(
                Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onUnpin)
                    .padding(horizontal = 8.dp, vertical = 5.dp),
            ) {
                Text("Unpin", color = WordColors.MutedText, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
            Box(
                Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onClose),
                contentAlignment = Alignment.Center,
            ) {
                Icon(LucideIcons.X, contentDescription = "Close folder", tint = WordColors.MutedText, modifier = Modifier.size(17.dp))
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(WordColors.CardBorder))

        // Body
        when {
            loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Loading ${folder.name}…", color = WordColors.MutedText, fontSize = 14.sp)
                }
            }
            error != null -> {
                Column(
                    Modifier.fillMaxSize().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(PageDeskIcons.Folder, contentDescription = null, tint = WordColors.MutedText, modifier = Modifier.size(32.dp))
                    Spacer(Modifier.height(10.dp))
                    Text(error, color = WordColors.OnPill, fontSize = 14.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        EmptyActionChip("Pick Folder Again", primary = true, onClick = onReaddFolder)
                        EmptyActionChip("Unpin", primary = false, onClick = onUnpin)
                    }
                }
            }
            entries.isEmpty() -> {
                Column(
                    Modifier.fillMaxSize().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        if (hasActiveQuery) LucideIcons.Search else PageDeskIcons.Folder,
                        contentDescription = null,
                        tint = WordColors.MutedText,
                        modifier = Modifier.size(32.dp),
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        if (hasActiveQuery) "No matching items in this folder." else "No documents in this folder yet.",
                        color = WordColors.OnPill,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        if (hasActiveQuery) "Clear your search to see everything in ${trail.lastOrNull()?.name ?: folder.name}."
                        else "Shows subfolders and .docx, .odt, .rtf, .txt, and .md files.",
                        color = WordColors.MutedText,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                    )
                    if (hasActiveQuery) {
                        Spacer(Modifier.height(14.dp))
                        EmptyActionChip("Clear Search", primary = true, onClick = onClearQuery)
                    }
                }
            }
            else -> {
                LazyColumn(
                    Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(entries, key = { it.documentId }) { entry ->
                        FolderEntryRow(entry = entry, onClick = { onOpenEntry(entry) })
                    }
                }
            }
        }
    }
}

@Composable
private fun FolderEntryRow(entry: FolderEntry, onClick: () -> Unit) {
    val ext = entry.name.substringAfterLast('.', "").uppercase().take(4).ifEmpty { "DOC" }
    val sizeText = remember(entry.sizeBytes) {
        when {
            entry.sizeBytes <= 0L -> null
            entry.sizeBytes < 1024L -> "${entry.sizeBytes} B"
            entry.sizeBytes < 1024L * 1024L -> "${entry.sizeBytes / 1024L} KB"
            else -> String.format("%.1f MB", entry.sizeBytes / (1024f * 1024f))
        }
    }
    val dateText = remember(entry.lastModified) {
        if (entry.lastModified > 0L) {
            DateUtils.getRelativeTimeSpanString(entry.lastModified, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS).toString()
        } else null
    }
    val meta = if (entry.isDirectory) {
        "Folder"
    } else {
        listOfNotNull(dateText, sizeText).joinToString(" · ").ifEmpty { ext }
    }

    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(WordColors.HomeBg)
            .border(1.dp, WordColors.CardBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (entry.isDirectory) {
            Box(
                Modifier
                    .size(40.dp, 40.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(WordColors.AccentSoft),
                contentAlignment = Alignment.Center,
            ) {
                Icon(PageDeskIcons.Folder, contentDescription = null, tint = WordColors.Accent, modifier = Modifier.size(20.dp))
            }
        } else {
            Box(
                Modifier
                    .size(40.dp, 44.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(WordColors.AccentSoft),
                contentAlignment = Alignment.Center,
            ) {
                Text(ext, color = WordColors.Accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                if (entry.isDirectory) entry.name else entry.name.substringBeforeLast('.', entry.name),
                color = WordColors.OnPill,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                meta,
                color = WordColors.MutedText,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
        if (entry.isDirectory) {
            Icon(LucideIcons.ChevronRight, contentDescription = null, tint = WordColors.MutedText, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun SegmentButton(label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(18.dp))
            .background(if (selected) WordColors.Accent else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            color = if (selected) Color.White else WordColors.MutedText,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

/** Today, Yesterday, This week, Earlier. */
private fun groupOf(time: Long): String {
    val now = Calendar.getInstance()
    val then = Calendar.getInstance().apply { timeInMillis = time }
    val days = ((now.apply { set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0) }.timeInMillis - then.timeInMillis) / DateUtils.DAY_IN_MILLIS).toInt()
    return when {
        then.timeInMillis >= now.timeInMillis -> "Today"
        days < 1 -> "Yesterday"
        days < 7 -> "This week"
        else -> "Earlier"
    }
}

@Composable
private fun DocumentListArea(
    vm: AppViewModel,
    files: List<RecentFile>,
    docFilter: DocFilterTab,
    hasActiveQuery: Boolean,
    onClearFilters: () -> Unit,
    onOpen: () -> Unit,
    onNewSample: () -> Unit,
    onNewBlank: () -> Unit,
) {
    if (files.isEmpty()) {
        Column(
            Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(14.dp))
                .background(WordColors.CardSurface)
                .border(1.dp, WordColors.CardBorder, RoundedCornerShape(14.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                if (docFilter == DocFilterTab.Favorites) PageDeskIcons.StarOutline else LucideIcons.FileText,
                contentDescription = null,
                tint = WordColors.MutedText,
                modifier = Modifier.size(34.dp),
            )
            Spacer(Modifier.height(10.dp))
            Text(
                when {
                    hasActiveQuery -> "No matching documents found."
                    docFilter == DocFilterTab.Favorites -> "No favorite documents yet."
                    else -> "Documents you open will show up here."
                },
                color = WordColors.OnPill,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                when {
                    hasActiveQuery -> "Try a different search term or clear your filter."
                    docFilter == DocFilterTab.Favorites -> "Tap the star on any recent file to pin important school docs here."
                    else -> "Open a file from your tablet or start with a Blank or Sample document."
                },
                color = WordColors.MutedText,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (hasActiveQuery) {
                    EmptyActionChip("Clear Filters", primary = true, onClick = onClearFilters)
                } else if (docFilter == DocFilterTab.Recent) {
                    EmptyActionChip("Open Document", primary = true, onClick = onOpen)
                    if (vm.engine != null) {
                        EmptyActionChip("Blank Document", primary = false, onClick = onNewBlank)
                        EmptyActionChip("Try Sample", primary = false, onClick = onNewSample)
                    }
                }
            }
        }
        return
    }

    val groups = files.groupBy { groupOf(it.opened) }
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (docFilter == DocFilterTab.Favorites) {
            items(files, key = { "fav-${it.uri}" }) { r -> DocumentRowCard(vm, r) }
        } else {
            for (g in listOf("Today", "Yesterday", "This week", "Earlier")) {
                val list = groups[g] ?: continue
                item(key = "h-$g") {
                    Text(
                        g,
                        color = WordColors.MutedText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(start = 6.dp, top = 6.dp, bottom = 2.dp),
                    )
                }
                items(list, key = { it.uri }) { r -> DocumentRowCard(vm, r) }
            }
        }
    }
}

@Composable
private fun EmptyActionChip(label: String, primary: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (primary) WordColors.Accent else WordColors.SurfaceElevated)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 9.dp),
    ) {
        Text(
            label,
            color = if (primary) Color.White else WordColors.OnPill,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun DocumentRowCard(vm: AppViewModel, r: RecentFile) {
    var menu by remember { mutableStateOf(false) }
    val ext = r.name.substringAfterLast('.', "").uppercase().take(4).ifEmpty { "DOC" }
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(WordColors.CardSurface)
            .border(1.dp, WordColors.CardBorder, RoundedCornerShape(12.dp))
            .clickable { vm.openRecent(r) }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(40.dp, 44.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(WordColors.AccentSoft),
            contentAlignment = Alignment.Center,
        ) {
            Text(ext, color = WordColors.Accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                r.name.substringBeforeLast('.', r.name),
                color = WordColors.OnPill,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                r.place.ifBlank { "This device" },
                color = WordColors.MutedText,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
        // One-tap Star toggle for Favorites
        Box(
            Modifier
                .size(40.dp)
                .clip(CircleShape)
                .clickable { vm.toggleFavorite(r.uri) }
                .semantics { contentDescription = if (r.favorite) "Remove from Favorites" else "Add to Favorites" },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                if (r.favorite) PageDeskIcons.StarFilled else PageDeskIcons.StarOutline,
                contentDescription = null,
                tint = if (r.favorite) WordColors.FavoriteGold else WordColors.MutedText,
                modifier = Modifier.size(20.dp),
            )
        }
        Box {
            Box(
                Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable { menu = true },
                contentAlignment = Alignment.Center,
            ) {
                Icon(LucideIcons.EllipsisVertical, contentDescription = "More options", tint = WordColors.MutedText, modifier = Modifier.size(18.dp))
            }
            DropdownMenu(menu, onDismissRequest = { menu = false }) {
                DropdownMenuItem(
                    text = { Text(if (r.favorite) "Remove from Favorites" else "Add to Favorites") },
                    onClick = {
                        menu = false
                        vm.toggleFavorite(r.uri)
                    },
                )
                DropdownMenuItem(
                    text = { Text("Add to Home screen") },
                    onClick = {
                        menu = false
                        vm.pinToHome(r)
                    },
                )
                DropdownMenuItem(
                    text = { Text("Remove from list") },
                    onClick = {
                        menu = false
                        vm.removeRecent(r.uri)
                    },
                )
            }
        }
    }
}

@Composable
private fun TemplatesModal(enabled: Boolean, onPick: (String) -> Unit, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = WordColors.CardSurface,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, WordColors.CardBorder, RoundedCornerShape(18.dp)),
        ) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("New from Template", color = WordColors.OnPill, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Box(
                        Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(LucideIcons.X, contentDescription = "Close", tint = WordColors.MutedText, modifier = Modifier.size(18.dp))
                    }
                }

                // 2-column grid of the 5 core templates
                val rows = CORE_TEMPLATES.chunked(2)
                for (pair in rows) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        for (tpl in pair) {
                            Row(
                                Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(WordColors.SurfaceElevated)
                                    .border(1.dp, WordColors.CardBorder, RoundedCornerShape(12.dp))
                                    .clickable(enabled = enabled) { onPick(tpl.id) }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(
                                    Modifier
                                        .size(34.dp, 40.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(tpl.accent.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        if (tpl.id == "blank") LucideIcons.FilePlus2 else LucideIcons.FileText,
                                        contentDescription = null,
                                        tint = tpl.accent,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                                Column(Modifier.weight(1f)) {
                                    Text(tpl.title, color = WordColors.OnPill, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                    Text(tpl.subtitle, color = WordColors.MutedText, fontSize = 11.sp, maxLines = 2, lineHeight = 14.sp)
                                }
                            }
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
