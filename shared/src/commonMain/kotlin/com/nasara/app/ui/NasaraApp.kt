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
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.nasara.app.data.NasaraEngine
import com.nasara.app.domain.CelebrationBanner
import com.nasara.app.domain.HabitId
import com.nasara.app.domain.NasaraTab
import com.nasara.app.domain.NasaraUiState
import com.nasara.app.domain.ScientificCarbonEngine
import com.nasara.app.domain.TreeCertificate
import com.nasara.app.platform.currentIsoDate
import com.nasara.app.platform.pickProofImage
import kotlinx.coroutines.delay

@Composable
fun NasaraApp(engine: NasaraEngine) {
    val uiState by engine.uiState.collectAsState()
    val todayIso = currentIsoDate()

    LaunchedEffect(uiState.banner?.id) {
        if (uiState.banner != null) {
            delay(4400L)
            engine.dismissBanner()
        }
    }

    NasaraTheme {
        NasaraRootContent(
            uiState = uiState,
            todayIso = todayIso,
            onSelectTab = engine::selectTab,
            onCollectBubble = engine::collectBubble,
            onCollectAllBubbles = engine::collectAllBubbles,
            onWaterOwnTree = engine::waterOwnTree,
            onLogQuickHabit = engine::logQuickHabit,
            onPickPhotoProof = {
                pickProofImage { picked ->
                    if (picked != null) {
                        engine.onPhotoPicked(picked)
                    }
                }
            },
            onClaimQuest = engine::claimQuest,
            onWaterMember = engine::waterCommunityMember,
            onOpenCertificate = engine::openCertificate,
            onCloseCertificate = engine::closeCertificate,
            onSaveApiConfig = engine::updateApiConfiguration,
            onExportReceipt = engine::exportVerifiableReceipt,
            onResetDemo = engine::resetDemoProfile,
            onDismissBanner = engine::dismissBanner,
            onSelectPhotoHabit = engine::updateSuggestedPhotoHabit,
            onConfirmPhoto = engine::confirmPendingPhotoProof,
            onCancelPhoto = engine::cancelPendingPhoto,
        )
    }
}

/**
 * Stateless entry composable (also used directly by offscreen desktop snapshot tests!).
 */
@Composable
fun NasaraRootContent(
    uiState: NasaraUiState,
    todayIso: String,
    onSelectTab: (NasaraTab) -> Unit,
    onCollectBubble: (String) -> Unit,
    onCollectAllBubbles: () -> Unit,
    onWaterOwnTree: () -> Unit,
    onLogQuickHabit: (HabitId) -> Unit,
    onPickPhotoProof: () -> Unit,
    onClaimQuest: (String) -> Unit,
    onWaterMember: (String) -> Unit,
    onOpenCertificate: (TreeCertificate) -> Unit,
    onCloseCertificate: () -> Unit,
    onSaveApiConfig: (com.nasara.app.domain.ApiConfiguration) -> Unit,
    onExportReceipt: () -> Unit,
    onResetDemo: () -> Unit,
    onDismissBanner: () -> Unit,
    onSelectPhotoHabit: (HabitId) -> Unit,
    onConfirmPhoto: () -> Unit,
    onCancelPhoto: () -> Unit,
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
            // Signature 5dp Kente Strip-Loom Ribbon across top edge
            KenteWeaveRibbon(height = 5.dp)

            // Editorial Header Bar
            NasaraTopHeader(
                uiState = uiState,
                isCompact = isCompact,
                onSelectTab = onSelectTab,
            )

            HorizontalDivider(color = NasaraPalette.BorderHairline, thickness = 1.dp)

            // Main Content Viewport
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                when (uiState.activeTab) {
                    NasaraTab.SANCTUARY -> SanctuaryScreen(
                        uiState = uiState,
                        todayIso = todayIso,
                        isCompact = isCompact,
                        onCollectBubble = onCollectBubble,
                        onCollectAllBubbles = onCollectAllBubbles,
                        onWaterOwnTree = onWaterOwnTree,
                        onLogQuickHabit = onLogQuickHabit,
                        onPickPhotoProof = onPickPhotoProof,
                    )

                    NasaraTab.FOREST -> ForestScreen(
                        uiState = uiState,
                        isCompact = isCompact,
                        onClaimQuest = onClaimQuest,
                        onWaterMember = onWaterMember,
                    )

                    NasaraTab.VAULT -> VaultScreen(
                        uiState = uiState,
                        isCompact = isCompact,
                        onOpenCertificate = onOpenCertificate,
                        onSaveApiConfig = onSaveApiConfig,
                        onExportReceipt = onExportReceipt,
                        onResetDemo = onResetDemo,
                    )
                }

                // Floating Frosted Bottom Pill Navigation on Compact/Mobile widths
                if (isCompact) {
                    FloatingNavPill(
                        activeTab = uiState.activeTab,
                        floatingBubbleCount = uiState.profile.floatingBubbles.size,
                        onSelectTab = onSelectTab,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 14.dp),
                    )
                }

                // Non-intrusive Celebratory Floating Banner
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
                        CelebrationBannerCard(
                            banner = banner,
                            onDismiss = onDismissBanner,
                        )
                    }
                }
            }
        }

        // Scrollable Certificate Inspection Modal
        uiState.selectedCertificate?.let { cert ->
            CertificateDetailDialog(
                certificate = cert,
                onDismiss = onCloseCertificate,
            )
        }

        // Scrollable Photo Proof Confirmation Modal
        uiState.pendingPhoto?.let { photo ->
            PhotoProofConfirmDialog(
                fileName = photo.fileName,
                summary = uiState.photoPreviewSummary ?: "Photo ready for verification",
                selectedHabit = uiState.suggestedPhotoHabit,
                isBusy = uiState.isBusy,
                onSelectHabit = onSelectPhotoHabit,
                onConfirm = onConfirmPhoto,
                onCancel = onCancelPhoto,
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
        // Brand Editorial Wordmark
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
            Column {
                Text(
                    text = "Nasara",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = FontFamily.Serif,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = NasaraPalette.InkTuntum,
                    ),
                    maxLines = 1,
                    softWrap = false,
                )
                if (!isCompact) {
                    Text(
                        text = "EVERYDAY CLIMATE SANCTUARY",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 8.5.sp,
                            letterSpacing = 1.4.sp,
                            color = NasaraPalette.InkMuted,
                        ),
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }

        // Centered Floating Pill Navigation on Desktop / Tablet
        if (!isCompact) {
            FloatingNavPill(
                activeTab = uiState.activeTab,
                floatingBubbleCount = profile.floatingBubbles.size,
                onSelectTab = onSelectTab,
            )
        }

        // Compact Streak Flame + Level Pills (strictly single-line!)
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
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = NasaraPalette.InkTuntum,
                            fontWeight = FontWeight.Bold,
                        ),
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(999.dp),
                color = NasaraPalette.CanvasFitaa,
                border = BorderStroke(1.dp, NasaraPalette.BorderHairline),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    KenteDiamond(color = NasaraPalette.EmeraldAhaban, size = 6.dp)
                    Text(
                        text = "Lv. ${profile.level}",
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
}

@Composable
private fun FloatingNavPill(
    activeTab: NasaraTab,
    floatingBubbleCount: Int,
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
            horizontalArrangement = Arrangement.spacedBy(4.dp),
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
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (selected) {
                        KenteDiamond(color = NasaraPalette.GoldLuminous, size = 6.dp)
                    }
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = if (selected) Color.White else NasaraPalette.InkSecondary,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        ),
                        maxLines = 1,
                        softWrap = false,
                    )
                    if (tab == NasaraTab.SANCTUARY && floatingBubbleCount > 0 && !selected) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(NasaraPalette.EmeraldVibrant),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CelebrationBannerCard(
    banner: CelebrationBanner,
    onDismiss: () -> Unit,
) {
    val bg = if (banner.isGoldMilestone) NasaraPalette.InkTuntum else NasaraPalette.SurfacePure
    val border = if (banner.isGoldMilestone) NasaraPalette.GoldSika else NasaraPalette.EmeraldBorder
    val titleColor = if (banner.isGoldMilestone) NasaraPalette.GoldLuminous else NasaraPalette.EmeraldAhaban
    val subtitleColor = if (banner.isGoldMilestone) Color(0xFFE7E4DC) else NasaraPalette.InkSecondary

    Surface(
        modifier = Modifier
            .widthIn(max = 520.dp)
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
                color = if (banner.isGoldMilestone) NasaraPalette.GoldLuminous else NasaraPalette.EmeraldVibrant,
                size = 9.dp,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = banner.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = titleColor,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = banner.subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(color = subtitleColor),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun CertificateDetailDialog(
    certificate: TreeCertificate,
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
            contentPadding = 20.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(scroll),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "NASARA TREE CERTIFICATE",
                        style = MaterialTheme.typography.labelSmall.copy(color = NasaraPalette.GoldSika),
                    )
                    Text(
                        text = certificate.serialId,
                        style = MaterialTheme.typography.labelMedium.copy(color = NasaraPalette.InkTuntum),
                    )
                }

                Text(
                    text = certificate.commonName,
                    style = MaterialTheme.typography.displaySmall.copy(fontSize = 24.sp),
                )
                Text(
                    text = certificate.speciesName,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = FontFamily.Serif,
                        fontStyle = FontStyle.Italic,
                    ),
                )

                HorizontalDivider(color = NasaraPalette.BorderHairline)

                CertificateMetaRow("Restoration Region", certificate.regionName)
                CertificateMetaRow("Coordinates", certificate.coordinates)
                CertificateMetaRow("Planted Date", certificate.plantedDateIso)
                CertificateMetaRow("Estimated Annual Capture", "${certificate.annualCaptureKg} kg CO2 / year")
                CertificateMetaRow("Energy Grown", ScientificCarbonEngine.formatGramsCompact(certificate.energyInvestedGrams))
                CertificateMetaRow("Kente Craft Seal", certificate.kenteMotifName)
                CertificateMetaRow("Fulfillment Partner", certificate.fulfillmentProvider)
                CertificateMetaRow("SHA-256 Proof Seal", "${certificate.proofHash.take(28)}…")

                Spacer(Modifier.height(6.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().height(42.dp),
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NasaraPalette.InkTuntum,
                        contentColor = Color.White,
                    ),
                ) {
                    Text("Close Certificate")
                }
            }
        }
    }
}

@Composable
private fun CertificateMetaRow(label: String, value: String) {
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

@Composable
private fun PhotoProofConfirmDialog(
    fileName: String,
    summary: String,
    selectedHabit: HabitId,
    isBusy: Boolean,
    onSelectHabit: (HabitId) -> Unit,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
) {
    Dialog(onDismissRequest = onCancel) {
        val scroll = rememberScrollState()
        EditorialCard(
            modifier = Modifier
                .widthIn(max = 480.dp)
                .fillMaxWidth()
                .heightIn(max = 520.dp),
            showKenteCap = true,
            borderColor = NasaraPalette.GoldBorder,
            contentPadding = 18.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(scroll),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "PHOTO PROOF · +25% GOLDEN ENERGY",
                    style = MaterialTheme.typography.labelSmall.copy(color = NasaraPalette.GoldSika),
                )
                Text(
                    text = fileName,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = NasaraPalette.GoldSoft,
                    border = BorderStroke(1.dp, NasaraPalette.GoldBorder),
                ) {
                    Text(
                        text = if (isBusy) "Analyzing photo with Gemini Vision…" else summary,
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodySmall.copy(color = NasaraPalette.InkTuntum),
                    )
                }

                Text(
                    text = "Confirm which habit this photo shows:",
                    style = MaterialTheme.typography.titleSmall,
                )

                HabitId.entries.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        pair.forEach { habit ->
                            val isSelected = habit == selectedHabit
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(
                                        BorderStroke(
                                            width = if (isSelected) 1.5.dp else 1.dp,
                                            color = if (isSelected) NasaraPalette.EmeraldAhaban else NasaraPalette.BorderHairline,
                                        ),
                                        RoundedCornerShape(12.dp),
                                    )
                                    .clickable { onSelectHabit(habit) },
                                color = if (isSelected) NasaraPalette.EmeraldSoft else NasaraPalette.CanvasFitaa,
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    NasaraIcon(
                                        kind = habit.toIconKind(),
                                        tint = if (isSelected) NasaraPalette.EmeraldAhaban else NasaraPalette.InkSecondary,
                                        size = 15.dp,
                                    )
                                    Text(
                                        text = habit.shortTitle,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontSize = 12.sp,
                                            color = if (isSelected) NasaraPalette.EmeraldAhaban else NasaraPalette.InkTuntum,
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = onCancel,
                        modifier = Modifier.weight(0.9f).height(42.dp),
                        shape = RoundedCornerShape(999.dp),
                    ) {
                        Text("Cancel", color = NasaraPalette.InkSecondary)
                    }
                    Button(
                        onClick = onConfirm,
                        enabled = !isBusy,
                        modifier = Modifier.weight(1.3f).height(42.dp),
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NasaraPalette.EmeraldAhaban,
                            contentColor = Color.White,
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                    ) {
                        Text("Drop Golden Bubble", maxLines = 1, softWrap = false)
                    }
                }
            }
        }
    }
}
