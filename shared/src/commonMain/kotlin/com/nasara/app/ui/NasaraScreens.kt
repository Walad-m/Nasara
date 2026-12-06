package com.nasara.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nasara.app.domain.ApiConfiguration
import com.nasara.app.domain.BadgeId
import com.nasara.app.domain.CommunityMember
import com.nasara.app.domain.DailyQuest
import com.nasara.app.domain.HabitId
import com.nasara.app.domain.NasaraUiState
import com.nasara.app.domain.ScientificCarbonEngine
import com.nasara.app.domain.TreeCertificate
import com.nasara.app.domain.TreeSpeciesCatalog
import com.nasara.app.platform.PlatformVerticalScrollbar
import kotlin.math.roundToInt

// ============================================================================================
// TAB 1 — SANCTUARY (Living Tree + Floating Energy Bubbles + 1-Tap Everyday Habits)
// ============================================================================================

@Composable
fun SanctuaryScreen(
    uiState: NasaraUiState,
    todayIso: String,
    isCompact: Boolean,
    onCollectBubble: (String) -> Unit,
    onCollectAllBubbles: () -> Unit,
    onWaterOwnTree: () -> Unit,
    onLogQuickHabit: (HabitId) -> Unit,
    onPickPhotoProof: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val profile = uiState.profile
    val wateredToday = profile.wateredOwnTreeDateIso == todayIso

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val useSplitScreen = maxWidth >= 780.dp
        val pageScroll = rememberScrollState()

        if (useSplitScreen) {
            // Unified single-page scroll so mouse wheel / touchpad scrolls effortlessly anywhere on screen!
            Box(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(pageScroll)
                        .padding(start = 20.dp, end = 24.dp, top = 14.dp, bottom = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(
                        modifier = Modifier
                            .widthIn(max = 1120.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Column(
                            modifier = Modifier.weight(0.94f),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            LivingTreeSanctuaryCard(
                                profile = profile,
                                atmosphere = uiState.atmosphere,
                                lastPopEffect = uiState.lastPopEffect,
                                wateredToday = wateredToday,
                                stageHeight = 274.dp,
                                onCollectBubble = onCollectBubble,
                                onCollectAllBubbles = onCollectAllBubbles,
                                onWaterOwnTree = onWaterOwnTree,
                            )

                            QuickImpactSummaryStrip(
                                totalCo2Grams = profile.totalCo2Grams,
                                moneySavedUsd = profile.totalMoneySavedUsd,
                                treesPlanted = profile.certificates.size,
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1.06f),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            PhotoProofBannerCard(
                                hasGemini = profile.apiConfig.hasGemini,
                                onPickPhotoProof = onPickPhotoProof,
                            )

                            QuickHabitsSection(
                                todayHabitCounts = profile.todayHabitCounts,
                                columns = 2,
                                onLogQuickHabit = onLogQuickHabit,
                            )

                            RecentFlowCard(uiState = uiState)
                        }
                    }
                }

                PlatformVerticalScrollbar(
                    scrollState = pageScroll,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .fillMaxHeight()
                        .padding(end = 4.dp, top = 12.dp, bottom = 12.dp),
                )
            }
        } else {
            // MOBILE / COMPACT — Single silky scrollable column with real desktop scrollbar
            Box(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(pageScroll)
                        .padding(
                            start = 16.dp,
                            end = 16.dp,
                            top = 10.dp,
                            bottom = if (isCompact) 96.dp else 28.dp,
                        ),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    LivingTreeSanctuaryCard(
                        profile = profile,
                        atmosphere = uiState.atmosphere,
                        lastPopEffect = uiState.lastPopEffect,
                        wateredToday = wateredToday,
                        stageHeight = 264.dp,
                        onCollectBubble = onCollectBubble,
                        onCollectAllBubbles = onCollectAllBubbles,
                        onWaterOwnTree = onWaterOwnTree,
                    )

                    QuickImpactSummaryStrip(
                        totalCo2Grams = profile.totalCo2Grams,
                        moneySavedUsd = profile.totalMoneySavedUsd,
                        treesPlanted = profile.certificates.size,
                    )

                    PhotoProofBannerCard(
                        hasGemini = profile.apiConfig.hasGemini,
                        onPickPhotoProof = onPickPhotoProof,
                    )

                    QuickHabitsSection(
                        todayHabitCounts = profile.todayHabitCounts,
                        columns = 2,
                        onLogQuickHabit = onLogQuickHabit,
                    )

                    RecentFlowCard(uiState = uiState)
                }

                PlatformVerticalScrollbar(
                    scrollState = pageScroll,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .fillMaxHeight()
                        .padding(end = 3.dp, top = 10.dp, bottom = 10.dp),
                )
            }
        }
    }
}

@Composable
private fun QuickImpactSummaryStrip(
    totalCo2Grams: Int,
    moneySavedUsd: Double,
    treesPlanted: Int,
) {
    EditorialCard(contentPadding = 14.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            MiniStatCell(
                label = "CO2 SAVED",
                value = ScientificCarbonEngine.formatGramsCompact(totalCo2Grams),
                accent = NasaraPalette.EmeraldAhaban,
                modifier = Modifier.weight(1f),
            )
            MiniStatCell(
                label = "EST. SAVED",
                value = ScientificCarbonEngine.formatUsd(moneySavedUsd),
                accent = NasaraPalette.GoldSika,
                modifier = Modifier.weight(1f),
            )
            MiniStatCell(
                label = "TREES GROWN",
                value = treesPlanted.toString(),
                accent = NasaraPalette.InkTuntum,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun MiniStatCell(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(NasaraPalette.CanvasFitaa)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.Start,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
            color = NasaraPalette.InkMuted,
            maxLines = 1,
            softWrap = false,
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = FontFamily.Serif,
                fontSize = 18.sp,
                color = accent,
            ),
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Composable
private fun PhotoProofBannerCard(
    hasGemini: Boolean,
    onPickPhotoProof: () -> Unit,
) {
    val shape = RoundedCornerShape(20.dp)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .border(BorderStroke(1.dp, NasaraPalette.GoldBorder), shape)
            .clickable(onClick = onPickPhotoProof),
        color = NasaraPalette.GoldSoft,
        shape = shape,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(1.dp, NasaraPalette.GoldBorder, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                NasaraIcon(kind = NasaraIconKind.CAMERA, tint = NasaraPalette.GoldSika, size = 20.dp)
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Snap or Upload Proof · +25% Bonus",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = NasaraPalette.InkTuntum,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (hasGemini) {
                        "Gemini Vision auto-detects your eco-habit and drops a golden energy bubble."
                    } else {
                        "Pick a photo of your walk, bottle, or stove for an instant golden energy bonus."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = NasaraPalette.InkSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Surface(
                shape = RoundedCornerShape(999.dp),
                color = NasaraPalette.InkTuntum,
            ) {
                Text(
                    text = "Verify",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelMedium.copy(color = Color.White),
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}

@Composable
private fun QuickHabitsSection(
    todayHabitCounts: Map<String, Int>,
    columns: Int,
    onLogQuickHabit: (HabitId) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                KenteDiamond(color = NasaraPalette.EmeraldAhaban, size = 6.dp)
                Spacer(Modifier.width(7.dp))
                Text(
                    text = "ONE-TAP DAILY HABITS",
                    style = MaterialTheme.typography.labelSmall,
                    color = NasaraPalette.InkSecondary,
                )
            }
            Text(
                text = "Tap any tile to grow energy",
                style = MaterialTheme.typography.bodySmall,
                color = NasaraPalette.InkMuted,
                maxLines = 1,
                softWrap = false,
            )
        }

        val rows = HabitId.entries.chunked(columns)
        rows.forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                pair.forEach { habit ->
                    HabitActionTile(
                        habit = habit,
                        loggedToday = todayHabitCounts[habit.name] ?: 0,
                        onClick = { onLogQuickHabit(habit) },
                        modifier = Modifier.weight(1f),
                    )
                }
                if (pair.size < columns) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun HabitActionTile(
    habit: HabitId,
    loggedToday: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val capped = loggedToday >= habit.dailyCap
    val shape = RoundedCornerShape(18.dp)
    Surface(
        modifier = modifier
            .clip(shape)
            .border(
                BorderStroke(
                    width = 1.dp,
                    color = if (loggedToday > 0) NasaraPalette.EmeraldBorder else NasaraPalette.BorderHairline,
                ),
                shape,
            )
            .clickable(onClick = onClick),
        color = if (capped) NasaraPalette.SurfaceLinen else NasaraPalette.SurfacePure,
        shape = shape,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (capped) Color.White else NasaraPalette.EmeraldSoft),
                    contentAlignment = Alignment.Center,
                ) {
                    NasaraIcon(
                        kind = habit.toIconKind(),
                        tint = if (capped) NasaraPalette.InkMuted else NasaraPalette.EmeraldAhaban,
                        size = 18.dp,
                    )
                }

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (capped) NasaraPalette.BorderHairline else NasaraPalette.CanvasFitaa,
                ) {
                    Text(
                        text = "$loggedToday/${habit.dailyCap}",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.5.sp,
                            letterSpacing = 0.2.sp,
                            color = if (capped) NasaraPalette.InkMuted else NasaraPalette.InkSecondary,
                        ),
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = habit.shortTitle,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.5.sp),
                    color = if (capped) NasaraPalette.InkMuted else NasaraPalette.InkTuntum,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = habit.subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                    color = NasaraPalette.InkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "+${ScientificCarbonEngine.formatGramsCompact(habit.baseGramsCo2)}",
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = if (capped) NasaraPalette.InkMuted else NasaraPalette.EmeraldAhaban,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                    softWrap = false,
                )
                Text(
                    text = "${ScientificCarbonEngine.formatUsd(habit.estimatedMoneySavedUsd)} saved",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 11.sp,
                        color = NasaraPalette.GoldSika,
                        fontWeight = FontWeight.Medium,
                    ),
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}

@Composable
private fun RecentFlowCard(uiState: NasaraUiState) {
    val recent = uiState.profile.receipts.take(4)
    if (recent.isEmpty()) return

    EditorialCard(contentPadding = 16.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "RECENT GREEN FLOW",
                style = MaterialTheme.typography.labelSmall,
                color = NasaraPalette.InkSecondary,
            )
            Text(
                text = "${uiState.profile.receipts.size} logged",
                style = MaterialTheme.typography.bodySmall,
                color = NasaraPalette.InkMuted,
            )
        }
        Spacer(Modifier.height(10.dp))

        recent.forEachIndexed { idx, item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(if (item.photoProofHash != null) NasaraPalette.GoldSoft else NasaraPalette.EmeraldSoft),
                        contentAlignment = Alignment.Center,
                    ) {
                        NasaraIcon(
                            kind = item.habitId?.toIconKind() ?: NasaraIconKind.LEAF,
                            tint = if (item.photoProofHash != null) NasaraPalette.GoldSika else NasaraPalette.EmeraldAhaban,
                            size = 14.dp,
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = if (item.photoProofHash != null) "Photo verified · Sealed" else "Everyday action · Sealed",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = NasaraPalette.InkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Text(
                    text = "+${ScientificCarbonEngine.formatGramsCompact(item.gramsCo2)}",
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = NasaraPalette.EmeraldAhaban,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                    softWrap = false,
                )
            }
            if (idx < recent.lastIndex) {
                HorizontalDivider(color = NasaraPalette.SurfaceLinen, thickness = 1.dp)
            }
        }
    }
}

// ============================================================================================
// TAB 2 — FOREST (Community 1-Tonne Pool + Daily Quests + Weekly League & Co-op Watering)
// ============================================================================================

@Composable
fun ForestScreen(
    uiState: NasaraUiState,
    isCompact: Boolean,
    onClaimQuest: (String) -> Unit,
    onWaterMember: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val profile = uiState.profile
    val scroll = rememberScrollState()

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scroll)
                .padding(
                    start = 18.dp,
                    end = 22.dp,
                    top = 12.dp,
                    bottom = if (isCompact) 96.dp else 28.dp,
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier.widthIn(max = 900.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Collective 1,000 kg (1.000 tCO2e) Community Forest Pool Card
                EditorialCard(showKenteCap = true, contentPadding = 20.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            KenteDiamond(color = NasaraPalette.GoldSika, size = 7.dp)
                            Spacer(Modifier.width(7.dp))
                            Text(
                                text = "COLLECTIVE COMMUNITY POOL",
                                style = MaterialTheme.typography.labelSmall,
                                color = NasaraPalette.GoldSika,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = NasaraPalette.EmeraldSoft,
                        ) {
                            Text(
                                text = "${(uiState.atmosphere.globalTreesCount / 1_000_000L)}M+ Global Trees",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = NasaraPalette.EmeraldAhaban,
                                    letterSpacing = 0.3.sp,
                                ),
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = "Together Toward 1 Full Tonne",
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Individual daily actions automatically pool under the Community Programme of Activities model. Every 1,000 kg milestone unlocks a verified community carbon credit.",
                        style = MaterialTheme.typography.bodyMedium,
                    )

                    Spacer(Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "${ScientificCarbonEngine.formatGramsCompact(profile.communityPoolGrams)} / 1,000 kg",
                            style = MaterialTheme.typography.titleLarge.copy(color = NasaraPalette.EmeraldAhaban),
                        )
                        Text(
                            text = "${(profile.communityPoolFraction * 100f).roundToInt()}% woven",
                            style = MaterialTheme.typography.titleSmall.copy(color = NasaraPalette.GoldSika),
                        )
                    }

                    Spacer(Modifier.height(10.dp))
                    KenteLoomProgressBar(
                        progress = profile.communityPoolFraction,
                        segments = 24,
                        height = 12.dp,
                    )
                }

                // Daily Quests Section
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        KenteDiamond(color = NasaraPalette.EmeraldAhaban, size = 6.dp)
                        Spacer(Modifier.width(7.dp))
                        Text(
                            text = "DAILY QUESTS",
                            style = MaterialTheme.typography.labelSmall,
                            color = NasaraPalette.InkSecondary,
                        )
                    }

                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        if (maxWidth >= 680.dp) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                profile.quests.forEach { quest ->
                                    DailyQuestCard(
                                        quest = quest,
                                        onClaim = { onClaimQuest(quest.id) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                profile.quests.forEach { quest ->
                                    DailyQuestCard(
                                        quest = quest,
                                        onClaim = { onClaimQuest(quest.id) },
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                            }
                        }
                    }
                }

                // Weekly Kente League & Co-op Neighbour Watering
                EditorialCard(contentPadding = 18.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "WEEKLY KENTE LEAGUE · GOLD TIER",
                                style = MaterialTheme.typography.labelSmall,
                                color = NasaraPalette.GoldSika,
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "Water a Neighbour's Tree",
                                style = MaterialTheme.typography.titleLarge,
                            )
                        }
                        NasaraIcon(kind = NasaraIconKind.TROPHY, tint = NasaraPalette.GoldSika, size = 22.dp)
                    }

                    Spacer(Modifier.height(12.dp))

                    profile.communityMembers.forEachIndexed { idx, member ->
                        CommunityMemberRow(
                            rank = idx + 1,
                            member = member,
                            onWater = { onWaterMember(member.id) },
                        )
                        if (idx < profile.communityMembers.lastIndex) {
                            HorizontalDivider(color = NasaraPalette.SurfaceLinen, thickness = 1.dp)
                        }
                    }
                }
            }
        }

        PlatformVerticalScrollbar(
            scrollState = scroll,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight()
                .padding(end = 4.dp, top = 12.dp, bottom = 12.dp),
        )
    }
}

@Composable
private fun DailyQuestCard(
    quest: DailyQuest,
    onClaim: () -> Unit,
    modifier: Modifier = Modifier,
) {
    EditorialCard(
        modifier = modifier,
        borderColor = if (quest.isCompleted && !quest.claimed) NasaraPalette.GoldBorder else NasaraPalette.BorderHairline,
        backgroundColor = if (quest.isCompleted && !quest.claimed) NasaraPalette.GoldSoft else NasaraPalette.SurfacePure,
        contentPadding = 15.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = quest.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "+${quest.bonusGrams} g",
                style = MaterialTheme.typography.titleSmall.copy(
                    color = NasaraPalette.GoldSika,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
                softWrap = false,
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = quest.subtitle,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(10.dp))
        KenteLoomProgressBar(
            progress = quest.progressFraction,
            segments = 10,
            height = 7.dp,
        )
        Spacer(Modifier.height(10.dp))

        when {
            quest.claimed -> {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    NasaraIcon(kind = NasaraIconKind.CHECK, tint = NasaraPalette.EmeraldAhaban, size = 14.dp)
                    Text(
                        text = "Reward collected",
                        style = MaterialTheme.typography.labelMedium.copy(color = NasaraPalette.EmeraldAhaban),
                    )
                }
            }

            quest.isCompleted -> {
                Button(
                    onClick = onClaim,
                    modifier = Modifier.fillMaxWidth().height(36.dp),
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NasaraPalette.GoldSika,
                        contentColor = Color.White,
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                ) {
                    Text(
                        text = "Claim +${quest.bonusGrams} g Bubble",
                        style = MaterialTheme.typography.titleSmall.copy(color = Color.White),
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }

            else -> {
                Text(
                    text = "${quest.currentCount} of ${quest.targetCount} complete",
                    style = MaterialTheme.typography.bodySmall,
                    color = NasaraPalette.InkMuted,
                )
            }
        }
    }
}

@Composable
private fun CommunityMemberRow(
    rank: Int,
    member: CommunityMember,
    onWater: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (member.isCurrentUser) NasaraPalette.EmeraldSoft.copy(alpha = 0.55f) else Color.Transparent)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(if (rank <= 3) NasaraPalette.GoldSoft else NasaraPalette.SurfaceLinen)
                .border(1.dp, if (rank <= 3) NasaraPalette.GoldBorder else NasaraPalette.BorderHairline, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = rank.toString(),
                style = MaterialTheme.typography.titleSmall.copy(
                    color = if (rank <= 3) NasaraPalette.GoldSika else NasaraPalette.InkSecondary,
                ),
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = member.displayName,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = if (member.isCurrentUser) FontWeight.Bold else FontWeight.SemiBold,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "· ${member.city}",
                    style = MaterialTheme.typography.bodySmall,
                    color = NasaraPalette.InkMuted,
                    maxLines = 1,
                )
            }
            Text(
                text = "${ScientificCarbonEngine.formatGramsCompact(member.weeklyGrams)} this week · ${member.treesPlanted} trees · ${member.streakDays}d streak",
                style = MaterialTheme.typography.bodySmall,
                color = NasaraPalette.InkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        if (member.isCurrentUser) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = NasaraPalette.EmeraldAhaban,
            ) {
                Text(
                    text = "You",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    style = MaterialTheme.typography.labelMedium.copy(color = Color.White),
                    maxLines = 1,
                    softWrap = false,
                )
            }
        } else {
            OutlinedButton(
                onClick = onWater,
                enabled = !member.wateredToday,
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (member.wateredToday) NasaraPalette.BorderHairline else NasaraPalette.EmeraldBorder,
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (member.wateredToday) NasaraPalette.CanvasFitaa else NasaraPalette.EmeraldSoft,
                    contentColor = if (member.wateredToday) NasaraPalette.InkMuted else NasaraPalette.EmeraldAhaban,
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                modifier = Modifier.height(34.dp),
            ) {
                NasaraIcon(
                    kind = if (member.wateredToday) NasaraIconKind.CHECK else NasaraIconKind.DROPLET,
                    tint = if (member.wateredToday) NasaraPalette.InkMuted else NasaraPalette.EmeraldAhaban,
                    size = 13.dp,
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = if (member.wateredToday) "Watered" else "Water +80g",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = if (member.wateredToday) NasaraPalette.InkMuted else NasaraPalette.EmeraldAhaban,
                    ),
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}

// ============================================================================================
// TAB 3 — VAULT (Tree Certificates + Kente Medallions + Quiet Collapsible API & Proof Drawer)
// ============================================================================================

@Composable
fun VaultScreen(
    uiState: NasaraUiState,
    isCompact: Boolean,
    onOpenCertificate: (TreeCertificate) -> Unit,
    onSaveApiConfig: (ApiConfiguration) -> Unit,
    onExportReceipt: () -> Unit,
    onResetDemo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val profile = uiState.profile
    val scroll = rememberScrollState()
    var showEngineDrawer by remember { mutableStateOf(false) }

    var climatiqInput by remember(profile.apiConfig.climatiqApiKey) {
        mutableStateOf(profile.apiConfig.climatiqApiKey)
    }
    var treeNationInput by remember(profile.apiConfig.treeNationToken) {
        mutableStateOf(profile.apiConfig.treeNationToken)
    }
    var geminiInput by remember(profile.apiConfig.geminiApiKey) {
        mutableStateOf(profile.apiConfig.geminiApiKey)
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scroll)
                .padding(
                    start = 18.dp,
                    end = 22.dp,
                    top = 12.dp,
                    bottom = if (isCompact) 96.dp else 28.dp,
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier.widthIn(max = 900.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Editorial Impact Headline Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    VaultMetricCard(
                        label = "LIFETIME CO2 SAVED",
                        value = ScientificCarbonEngine.formatGramsCompact(profile.totalCo2Grams),
                        footnote = "Peer-reviewed factors",
                        accent = NasaraPalette.EmeraldAhaban,
                        modifier = Modifier.weight(1f),
                    )
                    VaultMetricCard(
                        label = "EST. MONEY SAVED",
                        value = ScientificCarbonEngine.formatUsd(profile.totalMoneySavedUsd),
                        footnote = "Fuel, utility & plastic",
                        accent = NasaraPalette.GoldSika,
                        modifier = Modifier.weight(1f),
                    )
                    VaultMetricCard(
                        label = "TREES PLANTED",
                        value = profile.certificates.size.toString(),
                        footnote = "${profile.certificates.sumOf { it.annualCaptureKg }} kg/yr capture",
                        accent = NasaraPalette.InkTuntum,
                        modifier = Modifier.weight(1f),
                    )
                }

                // Planted Tree Certificates Gallery
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            KenteDiamond(color = NasaraPalette.GoldSika, size = 6.dp)
                            Spacer(Modifier.width(7.dp))
                            Text(
                                text = "PLANTED TREE CERTIFICATES",
                                style = MaterialTheme.typography.labelSmall,
                                color = NasaraPalette.InkSecondary,
                            )
                        }
                        Text(
                            text = "Tap any certificate to inspect",
                            style = MaterialTheme.typography.bodySmall,
                            color = NasaraPalette.InkMuted,
                        )
                    }

                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val cols = if (maxWidth >= 660.dp) 2 else 1
                        val rows = profile.certificates.chunked(cols)
                        val nextSpec = TreeSpeciesCatalog.nextSpeciesForIndex(profile.certificates.size)
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            rows.forEachIndexed { rowIdx, rowCerts ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    rowCerts.forEach { cert ->
                                        TreeCertificateCard(
                                            certificate = cert,
                                            onClick = { onOpenCertificate(cert) },
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                    if (rowCerts.size < cols && rowIdx == rows.lastIndex) {
                                        UpcomingTreePreviewCard(
                                            commonName = nextSpec.commonName,
                                            speciesName = nextSpec.speciesName,
                                            regionName = nextSpec.regionName,
                                            progress = profile.treeGrowthFraction,
                                            currentGrams = profile.currentTreeGrams,
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Collectible Kente Medallions (Badges)
                EditorialCard(contentPadding = 18.dp) {
                    Text(
                        text = "KENTE MEDALLIONS (${profile.unlockedBadges.size}/${BadgeId.entries.size})",
                        style = MaterialTheme.typography.labelSmall,
                        color = NasaraPalette.InkSecondary,
                    )
                    Spacer(Modifier.height(12.dp))

                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val cols = if (maxWidth >= 640.dp) 3 else 2
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            BadgeId.entries.chunked(cols).forEach { badgeRow ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    badgeRow.forEach { badge ->
                                        val unlocked = badge in profile.unlockedBadges
                                        BadgeMedallionCell(
                                            badge = badge,
                                            unlocked = unlocked,
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                    repeat(cols - badgeRow.size) {
                                        Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }

                // Quiet Collapsible "Engine, Live APIs & Verifiable Proof" Drawer
                // Stays completely out of normal users' way while giving judges full transparency!
                EditorialCard(contentPadding = 16.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showEngineDrawer = !showEngineDrawer },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(NasaraPalette.CanvasFitaa)
                                    .border(1.dp, NasaraPalette.BorderHairline, RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                NasaraIcon(kind = NasaraIconKind.SHIELD, tint = NasaraPalette.EmeraldAhaban, size = 18.dp)
                            }
                            Column {
                                Text(
                                    text = "Verification Proof & Optional Live APIs",
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                Text(
                                    text = if (uiState.chainIntegrityValid) {
                                        "Engine healthy · ${profile.receipts.size} SHA-256 sealed entries · Works offline out of the box"
                                    } else {
                                        "Verification check warning"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                        }

                        Text(
                            text = if (showEngineDrawer) "Hide" else "Open",
                            style = MaterialTheme.typography.labelMedium.copy(color = NasaraPalette.EmeraldAhaban),
                            maxLines = 1,
                            softWrap = false,
                        )
                    }

                    AnimatedVisibility(visible = showEngineDrawer) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            HorizontalDivider(color = NasaraPalette.BorderHairline)

                            Text(
                                text = "Nasara runs 100% locally with embedded UK DEFRA 2025, IPCC AR6, IEA grid, and Gold Standard TPDDTEC factors. Optionally connect your own free-tier API keys below:",
                                style = MaterialTheme.typography.bodySmall,
                                color = NasaraPalette.InkSecondary,
                            )

                            ApiKeyTextField(
                                label = "Climatiq API Key (Optional · Live CO2 factors)",
                                value = climatiqInput,
                                onValueChange = { climatiqInput = it },
                            )
                            ApiKeyTextField(
                                label = "Tree-Nation Token (Optional · Live tree planting)",
                                value = treeNationInput,
                                onValueChange = { treeNationInput = it },
                            )
                            ApiKeyTextField(
                                label = "Gemini API Key (Optional · AI photo recognition)",
                                value = geminiInput,
                                onValueChange = { geminiInput = it },
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Button(
                                    onClick = {
                                        onSaveApiConfig(
                                            ApiConfiguration(
                                                climatiqApiKey = climatiqInput.trim(),
                                                treeNationToken = treeNationInput.trim(),
                                                geminiApiKey = geminiInput.trim(),
                                            ),
                                        )
                                    },
                                    shape = RoundedCornerShape(999.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = NasaraPalette.EmeraldAhaban,
                                        contentColor = Color.White,
                                    ),
                                ) {
                                    Text("Save API Keys", maxLines = 1, softWrap = false)
                                }

                                OutlinedButton(
                                    onClick = onExportReceipt,
                                    shape = RoundedCornerShape(999.dp),
                                    border = BorderStroke(1.dp, NasaraPalette.BorderStrong),
                                ) {
                                    NasaraIcon(kind = NasaraIconKind.EXPORT, tint = NasaraPalette.InkTuntum, size = 15.dp)
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "Export Receipt",
                                        color = NasaraPalette.InkTuntum,
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                }

                                Spacer(Modifier.weight(1f))

                                TextButton(onClick = onResetDemo) {
                                    Text(
                                        text = "Reset Demo",
                                        color = NasaraPalette.TerracottaKokoo,
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                }
                            }

                            if (!uiState.exportedReportMessage.isNullOrBlank()) {
                                Text(
                                    text = uiState.exportedReportMessage,
                                    style = MaterialTheme.typography.bodySmall.copy(color = NasaraPalette.EmeraldAhaban),
                                )
                            }
                        }
                    }
                }
            }
        }

        PlatformVerticalScrollbar(
            scrollState = scroll,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight()
                .padding(end = 4.dp, top = 12.dp, bottom = 12.dp),
        )
    }
}

@Composable
private fun VaultMetricCard(
    label: String,
    value: String,
    footnote: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    EditorialCard(modifier = modifier, contentPadding = 16.dp) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
            color = NasaraPalette.InkMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.displaySmall.copy(fontSize = 24.sp, color = accent),
            maxLines = 1,
            softWrap = false,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = footnote,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
            color = NasaraPalette.InkSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun TreeCertificateCard(
    certificate: TreeCertificate,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    EditorialCard(
        modifier = modifier.clickable(onClick = onClick),
        showKenteCap = true,
        borderColor = NasaraPalette.GoldBorder,
        contentPadding = 16.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = certificate.serialId,
                style = MaterialTheme.typography.labelSmall.copy(color = NasaraPalette.GoldSika),
                maxLines = 1,
                softWrap = false,
            )
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = NasaraPalette.EmeraldSoft,
            ) {
                Text(
                    text = "${certificate.annualCaptureKg} kg CO2/yr",
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 9.5.sp,
                        letterSpacing = 0.2.sp,
                        color = NasaraPalette.EmeraldAhaban,
                    ),
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = certificate.commonName,
            style = MaterialTheme.typography.titleLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = certificate.speciesName,
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = FontFamily.Serif,
                fontStyle = FontStyle.Italic,
                color = NasaraPalette.InkSecondary,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = certificate.regionName,
            style = MaterialTheme.typography.bodySmall,
            color = NasaraPalette.InkTuntum,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = "Kente Seal: ${certificate.kenteMotifName} · Planted ${certificate.plantedDateIso}",
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
            color = NasaraPalette.InkMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun UpcomingTreePreviewCard(
    commonName: String,
    speciesName: String,
    regionName: String,
    progress: Float,
    currentGrams: Int,
    modifier: Modifier = Modifier,
) {
    EditorialCard(
        modifier = modifier,
        showKenteCap = false,
        backgroundColor = NasaraPalette.CanvasFitaa,
        borderColor = NasaraPalette.BorderStrong,
        contentPadding = 16.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "GROWING IN SANCTUARY",
                style = MaterialTheme.typography.labelSmall.copy(color = NasaraPalette.EmeraldAhaban),
                maxLines = 1,
                softWrap = false,
            )
            Text(
                text = "${(progress * 100f).roundToInt()}%",
                style = MaterialTheme.typography.titleSmall.copy(color = NasaraPalette.GoldSika),
                maxLines = 1,
                softWrap = false,
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Next: $commonName",
            style = MaterialTheme.typography.titleLarge.copy(color = NasaraPalette.InkSecondary),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = speciesName,
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = FontFamily.Serif,
                fontStyle = FontStyle.Italic,
                color = NasaraPalette.InkMuted,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(10.dp))
        KenteLoomProgressBar(progress = progress, segments = 12, height = 8.dp)
        Spacer(Modifier.height(6.dp))
        Text(
            text = "${ScientificCarbonEngine.formatGramsCompact(currentGrams)} / 5.00 kg · $regionName",
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
            color = NasaraPalette.InkMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun BadgeMedallionCell(
    badge: BadgeId,
    unlocked: Boolean,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(if (unlocked) NasaraPalette.GoldSoft else NasaraPalette.CanvasFitaa)
            .border(
                1.dp,
                if (unlocked) NasaraPalette.GoldBorder else NasaraPalette.BorderHairline,
                shape,
            )
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            KenteDiamond(
                color = if (unlocked) NasaraPalette.GoldSika else NasaraPalette.BorderStrong,
                size = 8.dp,
            )
            Text(
                text = badge.motifCode,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.sp,
                    color = if (unlocked) NasaraPalette.GoldSika else NasaraPalette.InkMuted,
                ),
                maxLines = 1,
                softWrap = false,
            )
        }
        Text(
            text = badge.title,
            style = MaterialTheme.typography.titleSmall.copy(
                color = if (unlocked) NasaraPalette.InkTuntum else NasaraPalette.InkMuted,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = badge.subtitle,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
            color = NasaraPalette.InkMuted,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ApiKeyTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, style = MaterialTheme.typography.bodySmall) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = NasaraPalette.EmeraldAhaban,
            unfocusedBorderColor = NasaraPalette.BorderHairline,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = NasaraPalette.CanvasFitaa,
        ),
    )
}
