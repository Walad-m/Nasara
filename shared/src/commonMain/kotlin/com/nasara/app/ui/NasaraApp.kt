package com.nasara.app.ui

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.nasara.app.data.NasaraEngine
import com.nasara.app.domain.ApiConfiguration
import com.nasara.app.domain.CelebrationBanner
import com.nasara.app.domain.HabitId
import com.nasara.app.domain.NasaraTab
import com.nasara.app.domain.NasaraUiState
import com.nasara.app.domain.RedeemedReward
import com.nasara.app.domain.RewardCatalogId
import com.nasara.app.domain.ScientificCarbonEngine
import com.nasara.app.domain.TrackMode
import com.nasara.app.platform.pickProofImage
import kotlinx.coroutines.delay

@Composable
fun NasaraApp(engine: NasaraEngine) {
    val uiState by engine.uiState.collectAsState()

    LaunchedEffect(uiState.banner?.id) {
        if (uiState.banner != null) {
            delay(4200L)
            engine.dismissBanner()
        }
    }

    NasaraTheme {
        NasaraRootContent(
            uiState = uiState,
            onSelectTab = engine::selectTab,
            onOpenTrackMode = engine::openTrackInMode,
            onSelectTrackMode = engine::selectTrackMode,
            onSetWalkOrCycle = engine::setWalkOrCycleMode,
            onStartWalk = engine::startWalkSession,
            onPauseWalk = engine::pauseWalkSession,
            onAddManualSteps = engine::addManualSteps,
            onDiscardWalk = engine::discardWalkSession,
            onFinishWalk = engine::finishAndSaveWalkSession,
            onRecordTransit = engine::recordTransitTrip,
            onRecordHomeAction = engine::recordHomeAction,
            onPickPhoto = {
                pickProofImage { picked ->
                    if (picked != null) engine.onPhotoPicked(picked)
                }
            },
            onSelectPhotoHabit = engine::updateSuggestedPhotoHabit,
            onSubmitPhoto = engine::submitPendingPhotoProof,
            onClearPhoto = engine::clearPendingPhoto,
            onRedeemReward = engine::redeemReward,
            onOpenRewardDetail = engine::openRewardDetail,
            onCloseRewardDetail = engine::closeRewardDetail,
            onSaveApiConfig = engine::updateApiConfiguration,
            onExportReceipt = engine::exportVerifiableReceipt,
            onResetDemo = engine::resetDemoProfile,
            onDismissBanner = engine::dismissBanner,
        )
    }
}

@Composable
fun NasaraRootContent(
    uiState: NasaraUiState,
    onSelectTab: (NasaraTab) -> Unit,
    onOpenTrackMode: (TrackMode) -> Unit,
    onSelectTrackMode: (TrackMode) -> Unit,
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
    onRedeemReward: (RewardCatalogId) -> Unit,
    onOpenRewardDetail: (RedeemedReward) -> Unit,
    onCloseRewardDetail: () -> Unit,
    onSaveApiConfig: (ApiConfiguration) -> Unit,
    onExportReceipt: () -> Unit,
    onResetDemo: () -> Unit,
    onDismissBanner: () -> Unit,
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(NasaraPalette.CanvasFitaa)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        val isCompact = maxWidth < 720.dp

        Column(modifier = Modifier.fillMaxSize()) {
            KenteWeaveRibbon(height = 5.dp)

            NasaraTopHeader(
                uiState = uiState,
                isCompact = isCompact,
                onSelectTab = onSelectTab,
            )

            HorizontalDivider(color = NasaraPalette.BorderHairline, thickness = 1.dp)

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                when (uiState.activeTab) {
                    NasaraTab.HOME -> HomeScreen(
                        uiState = uiState,
                        isCompact = isCompact,
                        onStartActivity = { onSelectTab(NasaraTab.TRACK) },
                        onOpenRewards = { onSelectTab(NasaraTab.REWARDS) },
                        onOpenTrackMode = onOpenTrackMode,
                        onViewAllHistory = { onSelectTab(NasaraTab.PROFILE) },
                    )

                    NasaraTab.TRACK -> TrackScreen(
                        uiState = uiState,
                        isCompact = isCompact,
                        onSelectMode = onSelectTrackMode,
                        onSetWalkOrCycle = onSetWalkOrCycle,
                        onStartWalk = onStartWalk,
                        onPauseWalk = onPauseWalk,
                        onAddManualSteps = onAddManualSteps,
                        onDiscardWalk = onDiscardWalk,
                        onFinishWalk = onFinishWalk,
                        onRecordTransit = onRecordTransit,
                        onRecordHomeAction = onRecordHomeAction,
                        onPickPhoto = onPickPhoto,
                        onSelectPhotoHabit = onSelectPhotoHabit,
                        onSubmitPhoto = onSubmitPhoto,
                        onClearPhoto = onClearPhoto,
                    )

                    NasaraTab.REWARDS -> RewardsScreen(
                        uiState = uiState,
                        isCompact = isCompact,
                        onRedeemReward = onRedeemReward,
                        onOpenRewardDetail = onOpenRewardDetail,
                    )

                    NasaraTab.PROFILE -> ProfileScreen(
                        uiState = uiState,
                        isCompact = isCompact,
                        onSaveApiConfig = onSaveApiConfig,
                        onExportReceipt = onExportReceipt,
                        onResetDemo = onResetDemo,
                    )
                }

                // Floating Solid Bottom Navigation Pill on Mobile / Compact Widths
                if (isCompact) {
                    FloatingNavPill(
                        activeTab = uiState.activeTab,
                        onSelectTab = onSelectTab,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 14.dp),
                    )
                }

                // Non-intrusive Celebration Toast Banner
                androidx.compose.animation.AnimatedVisibility(
                    visible = uiState.banner != null,
                    enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
                    exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 2 }),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(
                            start = 16.dp,
                            end = 16.dp,
                            bottom = if (isCompact) 78.dp else 18.dp,
                        ),
                ) {
                    uiState.banner?.let { banner ->
                        CelebrationToast(banner = banner, onDismiss = onDismissBanner)
                    }
                }
            }
        }

        // Scrollable Redeemed Reward Voucher / Tree Certificate Modal
        uiState.selectedReward?.let { reward ->
            RewardVoucherDialog(
                reward = reward,
                onDismiss = onCloseRewardDetail,
            )
        }
    }
}

@Composable
private fun NasaraTopHeader(
    uiState: NasaraUiState,
    isCompact: Boolean,
    onSelectTab: (NasaraTab) -> Unit,
) {
    val profile = uiState.profile
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(NasaraPalette.SurfacePure)
            .padding(horizontal = if (isCompact) 14.dp else 22.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = if (isCompact) Modifier.weight(1f) else Modifier,
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(NasaraPalette.EmeraldAhaban),
                contentAlignment = Alignment.Center,
            ) {
                KenteDiamond(color = NasaraPalette.GoldLuminous, size = 11.dp)
            }
            Spacer(Modifier.width(10.dp))
            Text(
                text = "Nasara",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = FontFamily.Serif,
                    fontSize = 21.sp,
                    color = NasaraPalette.InkTuntum,
                ),
                maxLines = 1,
                softWrap = false,
            )
        }

        if (!isCompact) {
            FloatingNavPill(
                activeTab = uiState.activeTab,
                onSelectTab = onSelectTab,
            )
        }

        // Compact single-line Score & Streak badges
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = NasaraPalette.GoldSoft,
                border = BorderStroke(1.dp, NasaraPalette.GoldBorder),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    NasaraIcon(kind = NasaraIconKind.FLAME, tint = NasaraPalette.GoldSika, size = 13.dp)
                    Text(
                        text = "${profile.streakDays}d",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }

            Surface(
                modifier = Modifier.clickable { onSelectTab(NasaraTab.REWARDS) },
                shape = RoundedCornerShape(999.dp),
                color = NasaraPalette.EmeraldSoft,
                border = BorderStroke(1.dp, NasaraPalette.EmeraldBorder),
            ) {
                Text(
                    text = "${ScientificCarbonEngine.formatPoints(profile.availablePoints)} pts",
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = NasaraPalette.EmeraldAhaban,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}

@Composable
private fun FloatingNavPill(
    activeTab: NasaraTab,
    onSelectTab: (NasaraTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val pillShape = RoundedCornerShape(999.dp)
    Surface(
        modifier = modifier
            .clip(pillShape)
            .border(BorderStroke(1.dp, NasaraPalette.BorderStrong), pillShape),
        color = Color.White,
        shape = pillShape,
        shadowElevation = 6.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NasaraTab.entries.forEach { tab ->
                val selected = tab == activeTab
                val tabShape = RoundedCornerShape(999.dp)
                Row(
                    modifier = Modifier
                        .clip(tabShape)
                        .background(if (selected) NasaraPalette.InkTuntum else Color.Transparent)
                        .clickable { onSelectTab(tab) }
                        .padding(horizontal = 13.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    if (selected) {
                        KenteDiamond(color = NasaraPalette.GoldLuminous, size = 6.dp)
                    }
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = 12.5.sp,
                            color = if (selected) Color.White else NasaraPalette.InkSecondary,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        ),
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }
    }
}

@Composable
private fun CelebrationToast(
    banner: CelebrationBanner,
    onDismiss: () -> Unit,
) {
    val bg = if (banner.isGold) NasaraPalette.InkTuntum else NasaraPalette.SurfacePure
    val border = if (banner.isGold) NasaraPalette.GoldSika else NasaraPalette.EmeraldBorder
    val titleColor = if (banner.isGold) NasaraPalette.GoldLuminous else NasaraPalette.EmeraldAhaban
    val subColor = if (banner.isGold) Color(0xFFE7E4DC) else NasaraPalette.InkSecondary

    Surface(
        modifier = Modifier
            .widthIn(max = 500.dp)
            .fillMaxWidth()
            .clickable(onClick = onDismiss),
        shape = RoundedCornerShape(18.dp),
        color = bg,
        border = BorderStroke(1.2.dp, border),
        shadowElevation = 6.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            KenteDiamond(
                color = if (banner.isGold) NasaraPalette.GoldLuminous else NasaraPalette.EmeraldVibrant,
                size = 9.dp,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = banner.title,
                    style = MaterialTheme.typography.titleSmall.copy(color = titleColor, fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = banner.subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(color = subColor),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun RewardVoucherDialog(
    reward: RedeemedReward,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        val scroll = rememberScrollState()
        EditorialCard(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .heightIn(max = 520.dp),
            showKenteCap = true,
            borderColor = NasaraPalette.GoldBorder,
            contentPadding = 22.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(scroll),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "NASARA REWARD RECEIPT",
                    style = MaterialTheme.typography.labelSmall.copy(color = NasaraPalette.GoldSika),
                )
                Text(
                    text = reward.title,
                    style = MaterialTheme.typography.headlineSmall,
                )

                // Prominent Claim Code Box
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = NasaraPalette.GoldSoft,
                    border = BorderStroke(1.dp, NasaraPalette.GoldBorder),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "CLAIM / CERTIFICATE CODE",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, color = NasaraPalette.GoldSika),
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = reward.claimCode,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = FontFamily.Serif,
                                fontSize = 22.sp,
                                color = NasaraPalette.InkTuntum,
                            ),
                        )
                    }
                }

                HorizontalDivider(color = NasaraPalette.BorderHairline)

                VoucherMeta("Fulfillment Partner", reward.partnerName)
                VoucherMeta("Details", reward.detailLine)
                VoucherMeta("Location / Redemption Info", reward.coordinatesOrMeta)
                VoucherMeta("Points Redeemed", "${reward.pointsSpent} pts · ${reward.redeemedDateIso}")
                VoucherMeta("SHA-256 Proof Seal", "${reward.proofHash.take(28)}...")

                Spacer(Modifier.height(6.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().height(42.dp),
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NasaraPalette.InkTuntum),
                ) {
                    Text("Done", color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun VoucherMeta(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, color = NasaraPalette.InkMuted),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(color = NasaraPalette.InkTuntum),
        )
    }
}
