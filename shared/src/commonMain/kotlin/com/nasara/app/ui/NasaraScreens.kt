package com.nasara.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nasara.app.domain.ActiveWalkSession
import com.nasara.app.domain.ActivityRecord
import com.nasara.app.domain.ApiConfiguration
import com.nasara.app.domain.HabitId
import com.nasara.app.domain.NasaraUiState
import com.nasara.app.domain.RedeemedReward
import com.nasara.app.domain.RewardCatalogId
import com.nasara.app.domain.ScientificCarbonEngine
import com.nasara.app.domain.TrackMode
import com.nasara.app.platform.PlatformVerticalScrollbar
import kotlin.math.roundToInt

// ============================================================================================
// TAB 1 — HOME (Calm Score Hero + Today's Progress + Clear Next Actions)
// ============================================================================================

@Composable
fun HomeScreen(
    uiState: NasaraUiState,
    isCompact: Boolean,
    onStartActivity: () -> Unit,
    onOpenRewards: () -> Unit,
    onOpenTrackMode: (TrackMode) -> Unit,
    onViewAllHistory: () -> Unit,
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
                    top = 16.dp,
                    bottom = if (isCompact) 96.dp else 32.dp,
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 780.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                // 1. Clean Hero Balance + Calm Living Tree Card (Zero clutter!)
                EditorialCard(showKenteCap = true, contentPadding = 22.dp) {
                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val wideHero = maxWidth >= 560.dp
                        if (wideHero) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(24.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                HomeScoreHeroLeft(
                                    availablePoints = profile.availablePoints,
                                    lifetimePoints = profile.lifetimePoints,
                                    streakDays = profile.streakDays,
                                    treeStageTitle = profile.currentTreeStage.title,
                                    onStartActivity = onStartActivity,
                                    onOpenRewards = onOpenRewards,
                                    modifier = Modifier.weight(1.15f),
                                )
                                LivingTreeArtwork(
                                    stage = profile.currentTreeStage,
                                    growthFraction = profile.treeGrowthFraction,
                                    modifier = Modifier
                                        .weight(0.85f)
                                        .height(210.dp),
                                )
                            }
                        } else {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(16.dp),
                            ) {
                                LivingTreeArtwork(
                                    stage = profile.currentTreeStage,
                                    growthFraction = profile.treeGrowthFraction,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(185.dp),
                                )
                                HomeScoreHeroLeft(
                                    availablePoints = profile.availablePoints,
                                    lifetimePoints = profile.lifetimePoints,
                                    streakDays = profile.streakDays,
                                    treeStageTitle = profile.currentTreeStage.title,
                                    onStartActivity = onStartActivity,
                                    onOpenRewards = onOpenRewards,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }
                }

                // 2. Today's Summary — 3 Spacious Equal-Height Clean Cards
                val treeLabel = if (profile.treesPlantedCount == 1) "1 tree planted" else "${profile.treesPlantedCount} trees planted"
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    TodayMetricTile(
                        label = "STEPS",
                        value = ScientificCarbonEngine.formatPoints(profile.todaySteps),
                        subtitle = "Goal ${ScientificCarbonEngine.formatPoints(profile.dailyStepGoal)}",
                        progress = profile.dailyStepProgress,
                        accent = NasaraPalette.EmeraldAhaban,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                    TodayMetricTile(
                        label = "CO2 TODAY",
                        value = ScientificCarbonEngine.formatGramsCompact(profile.todayCo2Grams),
                        subtitle = "Total ${ScientificCarbonEngine.formatGramsCompact(profile.totalCo2Grams)}",
                        progress = null,
                        accent = NasaraPalette.InkTuntum,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                    TodayMetricTile(
                        label = "SCORE",
                        value = "+${profile.todayPoints} pts",
                        subtitle = treeLabel,
                        progress = null,
                        accent = NasaraPalette.GoldSika,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                }

                // 3. Clean Quick Shortcuts Into Focused Recording Flows
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        KenteDiamond(color = NasaraPalette.GoldSika, size = 6.dp)
                        Spacer(Modifier.width(7.dp))
                        Text(
                            text = "START A RECORDING",
                            style = MaterialTheme.typography.labelSmall,
                            color = NasaraPalette.InkSecondary,
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        QuickTrackShortcut(
                            title = "Walk / Bike",
                            icon = NasaraIconKind.WALK,
                            onClick = { onOpenTrackMode(TrackMode.WALK_BIKE) },
                            modifier = Modifier.weight(1f),
                        )
                        QuickTrackShortcut(
                            title = "Transit",
                            icon = NasaraIconKind.TRANSIT,
                            onClick = { onOpenTrackMode(TrackMode.COMMUTE) },
                            modifier = Modifier.weight(1f),
                        )
                        QuickTrackShortcut(
                            title = "Home",
                            icon = NasaraIconKind.RECYCLE,
                            onClick = { onOpenTrackMode(TrackMode.HOME_RECYCLE) },
                            modifier = Modifier.weight(1f),
                        )
                        QuickTrackShortcut(
                            title = "Photo",
                            icon = NasaraIconKind.CAMERA,
                            onClick = { onOpenTrackMode(TrackMode.PHOTO_PROOF) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                // 4. Clean Recent Recorded Activities
                EditorialCard(contentPadding = 18.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "RECENT ACTIVITIES",
                            style = MaterialTheme.typography.labelSmall,
                            color = NasaraPalette.InkSecondary,
                        )
                        Text(
                            text = "View All",
                            style = MaterialTheme.typography.labelMedium.copy(color = NasaraPalette.EmeraldAhaban),
                            modifier = Modifier.clickable(onClick = onViewAllHistory),
                        )
                    }
                    Spacer(Modifier.height(10.dp))

                    val recent = profile.activities.take(3)
                    if (recent.isEmpty()) {
                        Text(
                            text = "No recorded activities yet. Tap Record Activity above to start earning points.",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    } else {
                        recent.forEachIndexed { idx, record ->
                            ActivityTimelineRow(record = record)
                            if (idx < recent.lastIndex) {
                                HorizontalDivider(color = NasaraPalette.SurfaceLinen, thickness = 1.dp)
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
private fun HomeScoreHeroLeft(
    availablePoints: Int,
    lifetimePoints: Int,
    streakDays: Int,
    treeStageTitle: String,
    onStartActivity: () -> Unit,
    onOpenRewards: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            KenteDiamond(color = NasaraPalette.GoldSika, size = 7.dp)
            Spacer(Modifier.width(7.dp))
            Text(
                text = "AVAILABLE SCORE",
                style = MaterialTheme.typography.labelSmall,
                color = NasaraPalette.GoldSika,
            )
        }

        Text(
            text = "${ScientificCarbonEngine.formatPoints(availablePoints)} pts",
            style = MaterialTheme.typography.displaySmall.copy(
                fontSize = 36.sp,
                lineHeight = 42.sp,
                color = NasaraPalette.InkTuntum,
            ),
            maxLines = 1,
            softWrap = false,
        )

        Text(
            text = "${ScientificCarbonEngine.formatPoints(lifetimePoints)} lifetime pts · $streakDays-day streak · $treeStageTitle",
            style = MaterialTheme.typography.bodySmall,
            color = NasaraPalette.InkSecondary,
            maxLines = 2,
        )

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Button(
                onClick = onStartActivity,
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp),
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NasaraPalette.EmeraldAhaban,
                    contentColor = Color.White,
                ),
                contentPadding = PaddingValues(horizontal = 14.dp),
            ) {
                Text(
                    text = "Record Activity",
                    style = MaterialTheme.typography.titleSmall.copy(color = Color.White),
                    maxLines = 1,
                    softWrap = false,
                )
            }

            OutlinedButton(
                onClick = onOpenRewards,
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp),
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(1.dp, NasaraPalette.BorderStrong),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = NasaraPalette.CanvasFitaa,
                    contentColor = NasaraPalette.InkTuntum,
                ),
                contentPadding = PaddingValues(horizontal = 14.dp),
            ) {
                Text(
                    text = "Redeem Points",
                    style = MaterialTheme.typography.titleSmall.copy(color = NasaraPalette.InkTuntum),
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}

@Composable
private fun TodayMetricTile(
    label: String,
    value: String,
    subtitle: String,
    progress: Float?,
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
            style = MaterialTheme.typography.headlineSmall.copy(fontSize = 21.sp, color = accent),
            maxLines = 1,
            softWrap = false,
        )
        Spacer(Modifier.height(4.dp))
        if (progress != null) {
            KenteLoomProgressBar(progress = progress, segments = 10, height = 6.dp)
            Spacer(Modifier.height(4.dp))
        }
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
            color = NasaraPalette.InkSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun QuickTrackShortcut(
    title: String,
    icon: NasaraIconKind,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(16.dp)
    Surface(
        modifier = modifier
            .clip(shape)
            .border(BorderStroke(1.dp, NasaraPalette.BorderHairline), shape)
            .clickable(onClick = onClick),
        color = NasaraPalette.SurfacePure,
        shape = shape,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(NasaraPalette.EmeraldSoft),
                contentAlignment = Alignment.Center,
            ) {
                NasaraIcon(kind = icon, tint = NasaraPalette.EmeraldAhaban, size = 18.dp)
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontSize = 12.5.sp),
                color = NasaraPalette.InkTuntum,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

// ============================================================================================
// TAB 2 — TRACK (Dedicated Focused Activity Recorder — One Clear Flow Per Mode!)
// ============================================================================================

@Composable
fun TrackScreen(
    uiState: NasaraUiState,
    isCompact: Boolean,
    onSelectMode: (TrackMode) -> Unit,
    onSetWalkOrCycle: (Boolean) -> Unit,
    onStartWalk: () -> Unit,
    onPauseWalk: () -> Unit,
    onAddManualSteps: (Int) -> Unit,
    onDiscardWalk: () -> Unit,
    onFinishWalk: () -> Unit,
    onRecordTransit: (Int, String) -> Unit,
    onRecordHomeAction: (HabitId, Int) -> Unit,
    onPickPhoto: () -> Unit,
    onSelectPhotoHabit: (HabitId) -> Unit,
    onSubmitPhoto: () -> Unit,
    onClearPhoto: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scroll = rememberScrollState()

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scroll)
                .padding(
                    start = 18.dp,
                    end = 22.dp,
                    top = 16.dp,
                    bottom = if (isCompact) 96.dp else 32.dp,
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Clean Mode Selector Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(NasaraPalette.SurfaceLinen)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    TrackMode.entries.forEach { mode ->
                        val selected = mode == uiState.activeTrackMode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) NasaraPalette.SurfacePure else Color.Transparent)
                                .border(
                                    BorderStroke(1.dp, if (selected) NasaraPalette.BorderHairline else Color.Transparent),
                                    RoundedCornerShape(12.dp),
                                )
                                .clickable { onSelectMode(mode) }
                                .padding(vertical = 10.dp, horizontal = 6.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = mode.shortTitle,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontSize = 12.5.sp,
                                    color = if (selected) NasaraPalette.InkTuntum else NasaraPalette.InkSecondary,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                ),
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }

                // ONE focused recording flow card for the selected mode
                when (uiState.activeTrackMode) {
                    TrackMode.WALK_BIKE -> WalkBikeRecorderCard(
                        session = uiState.walkSession,
                        onSetCycling = onSetWalkOrCycle,
                        onStart = onStartWalk,
                        onPause = onPauseWalk,
                        onAddSteps = onAddManualSteps,
                        onDiscard = onDiscardWalk,
                        onFinish = onFinishWalk,
                    )

                    TrackMode.COMMUTE -> TransitRecorderCard(
                        onRecordTransit = onRecordTransit,
                    )

                    TrackMode.HOME_RECYCLE -> HomeActionRecorderCard(
                        onRecordHomeAction = onRecordHomeAction,
                    )

                    TrackMode.PHOTO_PROOF -> PhotoProofRecorderCard(
                        uiState = uiState,
                        onPickPhoto = onPickPhoto,
                        onSelectHabit = onSelectPhotoHabit,
                        onSubmitPhoto = onSubmitPhoto,
                        onClearPhoto = onClearPhoto,
                    )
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
private fun WalkBikeRecorderCard(
    session: ActiveWalkSession,
    onSetCycling: (Boolean) -> Unit,
    onStart: () -> Unit,
    onPause: () -> Unit,
    onAddSteps: (Int) -> Unit,
    onDiscard: () -> Unit,
    onFinish: () -> Unit,
) {
    EditorialCard(showKenteCap = true, contentPadding = 24.dp) {
        // Walk vs Cycle Clean Toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = if (session.isCycling) "CYCLING SESSION" else "WALKING SESSION",
                    style = MaterialTheme.typography.labelSmall,
                    color = NasaraPalette.GoldSika,
                )
                Text(
                    text = if (session.isRunning) "Recording live..." else "Ready to record",
                    style = MaterialTheme.typography.titleLarge,
                )
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(NasaraPalette.SurfaceLinen)
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                ToggleChip("Walk", !session.isCycling) { onSetCycling(false) }
                ToggleChip("Cycle", session.isCycling) { onSetCycling(true) }
            }
        }

        Spacer(Modifier.height(22.dp))

        // Clean Circular Live Activity Dial (Apple Fitness / Strava feel)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp),
            contentAlignment = Alignment.Center,
        ) {
            val dialProgress = (session.steps / 4000f).coerceIn(0f, 1f)
            Canvas(modifier = Modifier.size(196.dp)) {
                val strokeW = 12.dp.toPx()
                val arcSize = Size(size.width - strokeW, size.height - strokeW)
                val topLeft = Offset(strokeW / 2f, strokeW / 2f)

                drawArc(
                    color = NasaraPalette.SurfaceLinen,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeW, cap = StrokeCap.Round),
                )
                drawArc(
                    color = if (session.isRunning) NasaraPalette.EmeraldVibrant else NasaraPalette.EmeraldAhaban,
                    startAngle = -90f,
                    sweepAngle = (dialProgress * 360f).coerceAtLeast(if (session.steps > 0) 8f else 0f),
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeW, cap = StrokeCap.Round),
                )
                // Inner delicate gold ring
                drawCircle(
                    color = NasaraPalette.GoldBorder.copy(alpha = 0.7f),
                    radius = (size.minDimension / 2f) - 18.dp.toPx(),
                    style = Stroke(width = 1.dp.toPx()),
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = ScientificCarbonEngine.formatPoints(session.steps),
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontSize = 36.sp,
                        color = NasaraPalette.InkTuntum,
                    ),
                    maxLines = 1,
                    softWrap = false,
                )
                Text(
                    text = if (session.isCycling) "PEDAL STROKES" else "STEPS RECORDED",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                    color = NasaraPalette.InkMuted,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = session.formattedDuration,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = if (session.isRunning) NasaraPalette.EmeraldAhaban else NasaraPalette.InkSecondary,
                    ),
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // Live Distance / CO2 / Points Readout Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(NasaraPalette.CanvasFitaa)
                .border(1.dp, NasaraPalette.BorderHairline, RoundedCornerShape(14.dp))
                .padding(vertical = 12.dp, horizontal = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            LiveTelemetryCell("DISTANCE", "${ScientificCarbonEngine.formatOneDecimal(session.distanceKm)} km", NasaraPalette.InkTuntum)
            LiveTelemetryCell("CO2 SAVED", ScientificCarbonEngine.formatGramsCompact(session.estimatedGramsCo2), NasaraPalette.EmeraldAhaban)
            LiveTelemetryCell("SCORE", "+${session.estimatedPoints} pts", NasaraPalette.GoldSika)
        }

        Spacer(Modifier.height(18.dp))

        // Primary Start / Pause / Finish Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (!session.isRunning) {
                Button(
                    onClick = onStart,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NasaraPalette.EmeraldAhaban,
                        contentColor = Color.White,
                    ),
                ) {
                    Text(
                        text = if (session.steps > 0) "Resume Session" else "Start Live Tracking",
                        style = MaterialTheme.typography.titleMedium.copy(color = Color.White),
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            } else {
                OutlinedButton(
                    onClick = onPause,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.2.dp, NasaraPalette.BorderStrong),
                ) {
                    Text("Pause", style = MaterialTheme.typography.titleMedium, color = NasaraPalette.InkTuntum)
                }
            }

            if (session.steps > 0) {
                Button(
                    onClick = onFinish,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NasaraPalette.InkTuntum,
                        contentColor = Color.White,
                    ),
                ) {
                    Text(
                        text = "Finish & Save",
                        style = MaterialTheme.typography.titleMedium.copy(color = Color.White),
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        HorizontalDivider(color = NasaraPalette.SurfaceLinen)
        Spacer(Modifier.height(12.dp))

        // Practical manual step entry for desktop or already-completed walks
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Already walked? Add steps:",
                style = MaterialTheme.typography.bodySmall,
                color = NasaraPalette.InkMuted,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SmallActionChip("+500 steps") { onAddSteps(500) }
                SmallActionChip("+2,000 steps") { onAddSteps(2000) }
                if (session.steps > 0) {
                    SmallActionChip("Clear", isMuted = true) { onDiscard() }
                }
            }
        }
    }
}

@Composable
private fun TransitRecorderCard(
    onRecordTransit: (Int, String) -> Unit,
) {
    var transitType by remember { mutableStateOf("Bus") }
    var distanceSlider by remember { mutableFloatStateOf(8f) }
    val km = distanceSlider.roundToInt().coerceIn(1, 40)
    val preview = ScientificCarbonEngine.estimateLocal(HabitId.PUBLIC_TRANSIT, quantity = km.toDouble())

    EditorialCard(showKenteCap = true, contentPadding = 24.dp) {
        Text(
            text = "SHARED TRANSIT RECORDER",
            style = MaterialTheme.typography.labelSmall,
            color = NasaraPalette.GoldSika,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "How far did you commute?",
            style = MaterialTheme.typography.headlineSmall,
        )
        Spacer(Modifier.height(14.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Bus", "Train / Rail", "BRT").forEach { kind ->
                ToggleChip(kind, transitType == kind) { transitType = kind }
            }
        }

        Spacer(Modifier.height(22.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Text(
                text = "$km km",
                style = MaterialTheme.typography.displaySmall.copy(
                    fontSize = 36.sp,
                    color = NasaraPalette.EmeraldAhaban,
                ),
            )
            Text(
                text = "$transitType instead of solo car",
                style = MaterialTheme.typography.bodySmall,
                color = NasaraPalette.InkSecondary,
            )
        }

        Spacer(Modifier.height(8.dp))

        Slider(
            value = distanceSlider,
            onValueChange = { distanceSlider = it },
            valueRange = 1f..40f,
            steps = 38,
            colors = SliderDefaults.colors(
                thumbColor = NasaraPalette.EmeraldAhaban,
                activeTrackColor = NasaraPalette.EmeraldAhaban,
                inactiveTrackColor = NasaraPalette.SurfaceLinen,
            ),
        )

        Spacer(Modifier.height(14.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(NasaraPalette.CanvasFitaa)
                .border(1.dp, NasaraPalette.BorderHairline, RoundedCornerShape(14.dp))
                .padding(vertical = 12.dp, horizontal = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            LiveTelemetryCell("CO2 SAVED", ScientificCarbonEngine.formatGramsCompact(preview.gramsCo2), NasaraPalette.EmeraldAhaban)
            LiveTelemetryCell("SCORE EARNED", "+${preview.pointsEarned} pts", NasaraPalette.GoldSika)
            LiveTelemetryCell("EST. SAVED", ScientificCarbonEngine.formatUsd(preview.moneySavedUsd), NasaraPalette.InkTuntum)
        }

        Spacer(Modifier.height(18.dp))

        Button(
            onClick = { onRecordTransit(km, transitType) },
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(999.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = NasaraPalette.EmeraldAhaban,
                contentColor = Color.White,
            ),
        ) {
            Text(
                text = "Record $km km $transitType Trip (+${preview.pointsEarned} pts)",
                style = MaterialTheme.typography.titleMedium.copy(color = Color.White),
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

@Composable
private fun HomeActionRecorderCard(
    onRecordHomeAction: (HabitId, Int) -> Unit,
) {
    val homeHabits = listOf(
        HabitId.SORTED_RECYCLING,
        HabitId.CLEAN_COOKING,
        HabitId.REUSABLE_BOTTLE,
        HabitId.PLANT_RICH_MEAL,
        HabitId.SOLAR_OR_UNPLUG,
        HabitId.AIR_DRY_LAUNDRY,
    )
    var selectedHabit by remember { mutableStateOf(HabitId.SORTED_RECYCLING) }
    var quantity by remember { mutableIntStateOf(1) }
    val preview = ScientificCarbonEngine.estimateLocal(selectedHabit, quantity = quantity.toDouble())

    EditorialCard(showKenteCap = true, contentPadding = 24.dp) {
        Text(
            text = "HOME & RECYCLING RECORDER",
            style = MaterialTheme.typography.labelSmall,
            color = NasaraPalette.GoldSika,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Select an everyday action",
            style = MaterialTheme.typography.headlineSmall,
        )
        Spacer(Modifier.height(14.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            homeHabits.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    pair.forEach { habit ->
                        val active = habit == selectedHabit
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .border(
                                    BorderStroke(
                                        width = if (active) 1.5.dp else 1.dp,
                                        color = if (active) NasaraPalette.EmeraldAhaban else NasaraPalette.BorderHairline,
                                    ),
                                    RoundedCornerShape(14.dp),
                                )
                                .clickable {
                                    selectedHabit = habit
                                    quantity = 1
                                },
                            color = if (active) NasaraPalette.EmeraldSoft else NasaraPalette.CanvasFitaa,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                NasaraIcon(
                                    kind = habit.toIconKind(),
                                    tint = if (active) NasaraPalette.EmeraldAhaban else NasaraPalette.InkSecondary,
                                    size = 17.dp,
                                )
                                Text(
                                    text = habit.shortTitle,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = if (active) NasaraPalette.EmeraldAhaban else NasaraPalette.InkTuntum,
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        // Clean Quantity Stepper
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(NasaraPalette.CanvasFitaa)
                .border(1.dp, NasaraPalette.BorderHairline, RoundedCornerShape(14.dp))
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(selectedHabit.title, style = MaterialTheme.typography.titleMedium)
                Text(selectedHabit.subtitle, style = MaterialTheme.typography.bodySmall)
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                StepperButton("−") { if (quantity > 1) quantity-- }
                Text(
                    text = "$quantity ${selectedHabit.unitLabel}",
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    softWrap = false,
                )
                StepperButton("+") { if (quantity < 10) quantity++ }
            }
        }

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            LiveTelemetryCell("CO2 SAVED", ScientificCarbonEngine.formatGramsCompact(preview.gramsCo2), NasaraPalette.EmeraldAhaban)
            LiveTelemetryCell("SCORE EARNED", "+${preview.pointsEarned} pts", NasaraPalette.GoldSika)
            LiveTelemetryCell("EST. SAVED", ScientificCarbonEngine.formatUsd(preview.moneySavedUsd), NasaraPalette.InkTuntum)
        }

        Spacer(Modifier.height(18.dp))

        Button(
            onClick = { onRecordHomeAction(selectedHabit, quantity) },
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(999.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = NasaraPalette.EmeraldAhaban,
                contentColor = Color.White,
            ),
        ) {
            Text(
                text = "Record ${selectedHabit.shortTitle} (+${preview.pointsEarned} pts)",
                style = MaterialTheme.typography.titleMedium.copy(color = Color.White),
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

@Composable
private fun PhotoProofRecorderCard(
    uiState: NasaraUiState,
    onPickPhoto: () -> Unit,
    onSelectHabit: (HabitId) -> Unit,
    onSubmitPhoto: () -> Unit,
    onClearPhoto: () -> Unit,
) {
    EditorialCard(showKenteCap = true, contentPadding = 24.dp) {
        Text(
            text = "PHOTO PROOF · +25% BONUS POINTS",
            style = MaterialTheme.typography.labelSmall,
            color = NasaraPalette.GoldSika,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Verify an Eco-Action with a Photo",
            style = MaterialTheme.typography.headlineSmall,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = if (uiState.profile.apiConfig.hasGemini) {
                "Gemini Vision identifies your habit automatically and awards a +25% verified bonus."
            } else {
                "Upload any photo of your walk, bicycle, refillable bottle, or recycling for a +25% verified score bonus."
            },
            style = MaterialTheme.typography.bodyMedium,
        )

        Spacer(Modifier.height(18.dp))

        val pending = uiState.pendingPhoto
        if (pending == null) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(156.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .border(BorderStroke(1.2.dp, NasaraPalette.GoldBorder), RoundedCornerShape(18.dp))
                    .clickable(onClick = onPickPhoto),
                color = NasaraPalette.GoldSoft,
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .border(1.dp, NasaraPalette.GoldBorder, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        NasaraIcon(kind = NasaraIconKind.CAMERA, tint = NasaraPalette.GoldSika, size = 22.dp)
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Choose Photo From Device",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = "Supports JPG, PNG, or WEBP · Fingerprinted with SHA-256",
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        } else {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = NasaraPalette.EmeraldSoft,
                border = BorderStroke(1.dp, NasaraPalette.EmeraldBorder),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(pending.fileName, style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = if (uiState.isBusy) "Analyzing with Gemini Vision..." else uiState.photoPreviewSummary.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = NasaraPalette.EmeraldAhaban,
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Text("Confirm habit category:", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(8.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                HabitId.entries.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        pair.forEach { habit ->
                            val selected = habit == uiState.suggestedPhotoHabit
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(
                                        BorderStroke(
                                            if (selected) 1.5.dp else 1.dp,
                                            if (selected) NasaraPalette.EmeraldAhaban else NasaraPalette.BorderHairline,
                                        ),
                                        RoundedCornerShape(12.dp),
                                    )
                                    .clickable { onSelectHabit(habit) },
                                color = if (selected) NasaraPalette.EmeraldSoft else NasaraPalette.CanvasFitaa,
                            ) {
                                Text(
                                    text = habit.shortTitle,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = if (selected) NasaraPalette.EmeraldAhaban else NasaraPalette.InkTuntum,
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onClearPhoto,
                    modifier = Modifier.weight(0.8f).height(46.dp),
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Text("Change Photo", color = NasaraPalette.InkSecondary, maxLines = 1, softWrap = false)
                }
                Button(
                    onClick = onSubmitPhoto,
                    enabled = !uiState.isBusy,
                    modifier = Modifier.weight(1.3f).height(46.dp),
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NasaraPalette.EmeraldAhaban,
                        contentColor = Color.White,
                    ),
                ) {
                    Text("Submit & Earn +25%", color = Color.White, maxLines = 1, softWrap = false)
                }
            }
        }
    }
}

// ============================================================================================
// TAB 3 — REWARDS (Spend Your Score End-to-End & View Claim Codes / Certificates!)
// ============================================================================================

@Composable
fun RewardsScreen(
    uiState: NasaraUiState,
    isCompact: Boolean,
    onRedeemReward: (RewardCatalogId) -> Unit,
    onOpenRewardDetail: (RedeemedReward) -> Unit,
    modifier: Modifier = Modifier,
) {
    val profile = uiState.profile
    val scroll = rememberScrollState()
    var showMyRewards by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scroll)
                .padding(
                    start = 18.dp,
                    end = 22.dp,
                    top = 16.dp,
                    bottom = if (isCompact) 96.dp else 32.dp,
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 780.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Balance Header Card + Clean Store / My Rewards Switcher
                EditorialCard(showKenteCap = true, contentPadding = 20.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "REDEEMABLE BALANCE",
                                style = MaterialTheme.typography.labelSmall,
                                color = NasaraPalette.GoldSika,
                            )
                            Text(
                                text = "${ScientificCarbonEngine.formatPoints(profile.availablePoints)} pts",
                                style = MaterialTheme.typography.displaySmall.copy(
                                    fontSize = 30.sp,
                                    color = NasaraPalette.EmeraldAhaban,
                                ),
                                maxLines = 1,
                                softWrap = false,
                            )
                        }

                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(NasaraPalette.SurfaceLinen)
                                .padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            ToggleChip("Store", !showMyRewards) { showMyRewards = false }
                            ToggleChip("My Rewards (${profile.redeemedRewards.size})", showMyRewards) {
                                showMyRewards = true
                            }
                        }
                    }
                }

                if (!showMyRewards) {
                    // Clean Uncluttered Rewards Store
                    RewardCatalogId.entries.forEach { item ->
                        val affordable = profile.availablePoints >= item.pointsCost
                        RewardCatalogRowCard(
                            item = item,
                            affordable = affordable,
                            missingPoints = (item.pointsCost - profile.availablePoints).coerceAtLeast(0),
                            isBusy = uiState.isBusy,
                            onRedeem = { onRedeemReward(item) },
                        )
                    }
                } else {
                    // My Redeemed Vouchers & Planted Tree Certificates
                    if (profile.redeemedRewards.isEmpty()) {
                        EditorialCard(contentPadding = 24.dp) {
                            Text(
                                text = "No redeemed rewards yet",
                                style = MaterialTheme.typography.titleLarge,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Switch to Store above to plant a tree or claim a voucher with your points.",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    } else {
                        profile.redeemedRewards.forEach { reward ->
                            RedeemedRewardRowCard(
                                reward = reward,
                                onClick = { onOpenRewardDetail(reward) },
                            )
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
private fun RewardCatalogRowCard(
    item: RewardCatalogId,
    affordable: Boolean,
    missingPoints: Int,
    isBusy: Boolean,
    onRedeem: () -> Unit,
) {
    EditorialCard(
        borderColor = if (affordable) NasaraPalette.EmeraldBorder else NasaraPalette.BorderHairline,
        contentPadding = 18.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (affordable) NasaraPalette.EmeraldSoft else NasaraPalette.SurfaceLinen),
                contentAlignment = Alignment.Center,
            ) {
                val iconKind = when (item) {
                    RewardCatalogId.PLANT_REAL_TREE -> NasaraIconKind.TREE
                    RewardCatalogId.RETIRE_CARBON_10KG -> NasaraIconKind.SHIELD
                    RewardCatalogId.TRANSIT_RIDE_PASS -> NasaraIconKind.TRANSIT
                    RewardCatalogId.AIRTIME_DATA_VOUCHER -> NasaraIconKind.SPARKLE
                    RewardCatalogId.CLEAN_SOLAR_SHARE -> NasaraIconKind.SOLAR
                }
                NasaraIcon(
                    kind = iconKind,
                    tint = if (affordable) NasaraPalette.EmeraldAhaban else NasaraPalette.InkMuted,
                    size = 21.dp,
                )
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = item.badgeTag,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            color = NasaraPalette.GoldSika,
                        ),
                    )
                    Text(
                        text = "· ${item.partnerName}",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = NasaraPalette.InkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = NasaraPalette.InkSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Button(
                onClick = onRedeem,
                enabled = !isBusy,
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (affordable) NasaraPalette.EmeraldAhaban else NasaraPalette.SurfaceLinen,
                    contentColor = if (affordable) Color.White else NasaraPalette.InkMuted,
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            ) {
                Text(
                    text = if (affordable) "Redeem · ${item.pointsCost} pts" else "+$missingPoints pts needed",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 12.sp,
                        color = if (affordable) Color.White else NasaraPalette.InkMuted,
                    ),
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}

@Composable
private fun RedeemedRewardRowCard(
    reward: RedeemedReward,
    onClick: () -> Unit,
) {
    EditorialCard(
        modifier = Modifier.clickable(onClick = onClick),
        showKenteCap = true,
        borderColor = NasaraPalette.GoldBorder,
        contentPadding = 18.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = reward.claimCode,
                    style = MaterialTheme.typography.labelSmall.copy(color = NasaraPalette.GoldSika),
                )
                Text(
                    text = reward.title,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = reward.detailLine,
                    style = MaterialTheme.typography.bodySmall,
                    color = NasaraPalette.InkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(10.dp))
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = NasaraPalette.EmeraldSoft,
            ) {
                Text(
                    text = "View Receipt",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelMedium.copy(color = NasaraPalette.EmeraldAhaban),
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}

// ============================================================================================
// TAB 4 — PROFILE (Full Score History, Community Ranking & Quiet Settings)
// ============================================================================================

@Composable
fun ProfileScreen(
    uiState: NasaraUiState,
    isCompact: Boolean,
    onSaveApiConfig: (ApiConfiguration) -> Unit,
    onExportReceipt: () -> Unit,
    onResetDemo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val profile = uiState.profile
    val scroll = rememberScrollState()
    var showSettings by remember { mutableStateOf(false) }

    var climatiqInput by remember(profile.apiConfig.climatiqApiKey) { mutableStateOf(profile.apiConfig.climatiqApiKey) }
    var treeNationInput by remember(profile.apiConfig.treeNationToken) { mutableStateOf(profile.apiConfig.treeNationToken) }
    var geminiInput by remember(profile.apiConfig.geminiApiKey) { mutableStateOf(profile.apiConfig.geminiApiKey) }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scroll)
                .padding(
                    start = 18.dp,
                    end = 22.dp,
                    top = 16.dp,
                    bottom = if (isCompact) 96.dp else 32.dp,
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 780.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Lifetime Summary + Community 1-Tonne Pool
                EditorialCard(showKenteCap = true, contentPadding = 20.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        LiveTelemetryCell("LIFETIME SCORE", "${ScientificCarbonEngine.formatPoints(profile.lifetimePoints)} pts", NasaraPalette.GoldSika)
                        LiveTelemetryCell("TOTAL CO2 SAVED", ScientificCarbonEngine.formatGramsCompact(profile.totalCo2Grams), NasaraPalette.EmeraldAhaban)
                        LiveTelemetryCell("EST. MONEY SAVED", ScientificCarbonEngine.formatUsd(profile.totalMoneySavedUsd), NasaraPalette.InkTuntum)
                    }

                    Spacer(Modifier.height(16.dp))
                    HorizontalDivider(color = NasaraPalette.SurfaceLinen)
                    Spacer(Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "COMMUNITY 1-TONNE CARBON POOL",
                            style = MaterialTheme.typography.labelSmall,
                            color = NasaraPalette.InkSecondary,
                        )
                        Text(
                            text = "${ScientificCarbonEngine.formatGramsCompact(profile.communityPoolGrams)} / 1,000 kg",
                            style = MaterialTheme.typography.titleSmall.copy(color = NasaraPalette.EmeraldAhaban),
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    KenteLoomProgressBar(progress = profile.communityPoolFraction, segments = 22, height = 9.dp)
                }

                // Complete Activity History
                EditorialCard(contentPadding = 18.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "ACTIVITY HISTORY (${profile.activities.size})",
                            style = MaterialTheme.typography.labelSmall,
                            color = NasaraPalette.InkSecondary,
                        )
                        Text(
                            text = if (uiState.chainIntegrityValid) "Verified · SHA-256" else "Check log",
                            style = MaterialTheme.typography.bodySmall.copy(color = NasaraPalette.EmeraldAhaban),
                        )
                    }
                    Spacer(Modifier.height(10.dp))

                    profile.activities.take(12).forEachIndexed { idx, record ->
                        ActivityTimelineRow(record = record)
                        if (idx < profile.activities.take(12).lastIndex) {
                            HorizontalDivider(color = NasaraPalette.SurfaceLinen, thickness = 1.dp)
                        }
                    }
                }

                // Clean Weekly Community Ranking
                EditorialCard(contentPadding = 18.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "WEEKLY COMMUNITY RANKING",
                            style = MaterialTheme.typography.labelSmall,
                            color = NasaraPalette.GoldSika,
                        )
                        NasaraIcon(kind = NasaraIconKind.TROPHY, tint = NasaraPalette.GoldSika, size = 18.dp)
                    }
                    Spacer(Modifier.height(10.dp))

                    profile.communityMembers.forEachIndexed { idx, m ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (m.isCurrentUser) NasaraPalette.EmeraldSoft.copy(alpha = 0.6f) else Color.Transparent)
                                .padding(horizontal = 8.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Text(
                                    text = "#${idx + 1}",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = if (idx < 3) NasaraPalette.GoldSika else NasaraPalette.InkMuted,
                                    ),
                                )
                                Text(
                                    text = m.displayName,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = if (m.isCurrentUser) FontWeight.Bold else FontWeight.SemiBold,
                                    ),
                                )
                                Text(
                                    text = "· ${m.city}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NasaraPalette.InkMuted,
                                )
                            }
                            Text(
                                text = "${ScientificCarbonEngine.formatPoints(m.weeklyPoints)} pts",
                                style = MaterialTheme.typography.titleSmall.copy(color = NasaraPalette.EmeraldAhaban),
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                        if (idx < profile.communityMembers.lastIndex) {
                            HorizontalDivider(color = NasaraPalette.SurfaceLinen, thickness = 1.dp)
                        }
                    }
                }

                // Quiet Collapsible Settings & Optional Live APIs Drawer
                EditorialCard(contentPadding = 16.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showSettings = !showSettings },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            NasaraIcon(kind = NasaraIconKind.SHIELD, tint = NasaraPalette.EmeraldAhaban, size = 18.dp)
                            Column {
                                Text("Engine Settings & Optional Live APIs", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Works offline out of the box · DEFRA 2025 / IPCC AR6",
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                        }
                        Text(
                            text = if (showSettings) "Hide" else "Open",
                            style = MaterialTheme.typography.labelMedium.copy(color = NasaraPalette.EmeraldAhaban),
                        )
                    }

                    AnimatedVisibility(visible = showSettings) {
                        Column(
                            modifier = Modifier.padding(top = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            HorizontalDivider(color = NasaraPalette.BorderHairline)
                            ApiInput("Climatiq API Key (Optional · Live emission factors)", climatiqInput) { climatiqInput = it }
                            ApiInput("Tree-Nation Token (Optional · Live tree certificates)", treeNationInput) { treeNationInput = it }
                            ApiInput("Gemini API Key (Optional · AI photo recognition)", geminiInput) { geminiInput = it }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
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
                                    colors = ButtonDefaults.buttonColors(containerColor = NasaraPalette.EmeraldAhaban),
                                ) {
                                    Text("Save Keys", color = Color.White, maxLines = 1, softWrap = false)
                                }
                                OutlinedButton(
                                    onClick = onExportReceipt,
                                    shape = RoundedCornerShape(999.dp),
                                ) {
                                    Text("Export Receipt", color = NasaraPalette.InkTuntum, maxLines = 1, softWrap = false)
                                }
                                Spacer(Modifier.weight(1f))
                                TextButton(onClick = onResetDemo) {
                                    Text("Reset Demo", color = NasaraPalette.TerracottaKokoo, maxLines = 1, softWrap = false)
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

// ============================================================================================
// Shared Small Editorial UI Atoms
// ============================================================================================

@Composable
private fun ActivityTimelineRow(record: ActivityRecord) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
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
                    .clip(CircleShape)
                    .background(if (record.photoProofHash != null) NasaraPalette.GoldSoft else NasaraPalette.EmeraldSoft),
                contentAlignment = Alignment.Center,
            ) {
                NasaraIcon(
                    kind = record.habitId.toIconKind(),
                    tint = if (record.photoProofHash != null) NasaraPalette.GoldSika else NasaraPalette.EmeraldAhaban,
                    size = 16.dp,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = record.title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${record.detailSummary} · ${ScientificCarbonEngine.formatGramsCompact(record.gramsCo2)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = NasaraPalette.InkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = "+${record.pointsEarned} pts",
            style = MaterialTheme.typography.titleSmall.copy(
                color = NasaraPalette.EmeraldAhaban,
                fontWeight = FontWeight.Bold,
            ),
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Composable
private fun LiveTelemetryCell(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
            color = NasaraPalette.InkMuted,
            maxLines = 1,
            softWrap = false,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = FontFamily.Serif,
                fontSize = 17.sp,
                color = color,
            ),
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Composable
private fun ToggleChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(999.dp),
        color = if (selected) NasaraPalette.InkTuntum else Color.Transparent,
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelMedium.copy(
                color = if (selected) Color.White else NasaraPalette.InkSecondary,
            ),
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Composable
private fun SmallActionChip(
    label: String,
    isMuted: Boolean = false,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .border(BorderStroke(1.dp, NasaraPalette.BorderHairline), RoundedCornerShape(999.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(999.dp),
        color = NasaraPalette.CanvasFitaa,
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                letterSpacing = 0.2.sp,
                color = if (isMuted) NasaraPalette.InkMuted else NasaraPalette.EmeraldAhaban,
            ),
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Composable
private fun StepperButton(symbol: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(Color.White)
            .border(1.dp, NasaraPalette.BorderStrong, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = symbol,
            style = MaterialTheme.typography.titleMedium.copy(color = NasaraPalette.InkTuntum),
        )
    }
}

@Composable
private fun ApiInput(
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
