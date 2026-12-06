package com.nasara.app.data

import com.nasara.app.domain.ApiConfiguration
import com.nasara.app.domain.BadgeId
import com.nasara.app.domain.BubblePopEffect
import com.nasara.app.domain.CelebrationBanner
import com.nasara.app.domain.CommunityMember
import com.nasara.app.domain.DailyQuest
import com.nasara.app.domain.EcoReceipt
import com.nasara.app.domain.EnergyBubble
import com.nasara.app.domain.HabitId
import com.nasara.app.domain.NasaraProfileState
import com.nasara.app.domain.NasaraTab
import com.nasara.app.domain.NasaraUiState
import com.nasara.app.domain.PacingCheckResult
import com.nasara.app.domain.PhotoProofAnalyzer
import com.nasara.app.domain.PickedPhoto
import com.nasara.app.domain.ScientificCarbonEngine
import com.nasara.app.domain.Sha256Engine
import com.nasara.app.domain.TreeCertificate
import com.nasara.app.domain.TreeSpeciesCatalog
import com.nasara.app.domain.TreeStage
import com.nasara.app.platform.currentEpochMillis
import com.nasara.app.platform.currentIsoDate
import com.nasara.app.platform.currentIsoTimestamp
import com.nasara.app.platform.exportTextReport
import com.nasara.app.platform.loadSavedProfileJson
import com.nasara.app.platform.saveProfileJson
import io.ktor.client.HttpClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

/**
 * Core unidirectional state engine powering Nasara across Desktop JVM and Android.
 * Handles gamified floating energy bubbles, tree growth & certificate graduation,
 * scientific emission calculations, persistent storage, community pooling, and silent SHA-256 receipts.
 */
class NasaraEngine(
    httpClient: HttpClient,
    private val persistEnabled: Boolean = true,
    private val fetchRemoteOnStart: Boolean = true,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val apiGateway = NasaraApiGateway(httpClient)
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val _uiState = MutableStateFlow(buildInitialUiState())
    val uiState: StateFlow<NasaraUiState> = _uiState.asStateFlow()

    init {
        if (fetchRemoteOnStart) {
            refreshLiveAtmosphere()
        }
    }

    fun selectTab(tab: NasaraTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun dismissBanner() {
        _uiState.update { it.copy(banner = null) }
    }

    fun openCertificate(certificate: TreeCertificate) {
        _uiState.update { it.copy(selectedCertificate = certificate) }
    }

    fun closeCertificate() {
        _uiState.update { it.copy(selectedCertificate = null) }
    }

    fun clearExportMessage() {
        _uiState.update { it.copy(exportedReportMessage = null) }
    }

    fun cancelPendingPhoto() {
        _uiState.update {
            it.copy(
                pendingPhoto = null,
                photoPreviewSummary = null,
            )
        }
    }

    fun updateSuggestedPhotoHabit(habitId: HabitId) {
        _uiState.update { it.copy(suggestedPhotoHabit = habitId) }
    }

    /**
     * Step 1 of Photo Proof: inspects real photo bytes immediately and optionally calls Gemini Vision.
     */
    fun onPhotoPicked(photo: PickedPhoto) {
        val localCheck = PhotoProofAnalyzer.inspect(photo.fileName, photo.bytes)
        _uiState.update {
            it.copy(
                pendingPhoto = photo,
                photoPreviewSummary = localCheck.summary,
                suggestedPhotoHabit = localCheck.suggestedHabit,
                isBusy = it.profile.apiConfig.hasGemini,
            )
        }

        val geminiKey = _uiState.value.profile.apiConfig.geminiApiKey
        if (geminiKey.isNotBlank()) {
            scope.launch {
                val mime = when (localCheck.formatLabel) {
                    "PNG" -> "image/png"
                    "WEBP" -> "image/webp"
                    else -> "image/jpeg"
                }
                val classification = apiGateway.classifyPhotoWithGemini(
                    imageBytes = photo.bytes,
                    mimeType = mime,
                    geminiApiKey = geminiKey,
                )
                _uiState.update { state ->
                    if (classification != null) {
                        state.copy(
                            suggestedPhotoHabit = classification.habitId,
                            photoPreviewSummary = "Gemini Vision: ${classification.summary}",
                            isBusy = false,
                        )
                    } else {
                        state.copy(isBusy = false)
                    }
                }
            }
        }
    }

    /**
     * Step 2 of Photo Proof: seals the photo fingerprint into a +25% verified Green Energy bubble.
     */
    fun confirmPendingPhotoProof() {
        val state = _uiState.value
        val photo = state.pendingPhoto ?: return
        val habit = state.suggestedPhotoHabit
        val inspection = PhotoProofAnalyzer.inspect(photo.fileName, photo.bytes)
        _uiState.update { it.copy(pendingPhoto = null, photoPreviewSummary = null) }
        logHabitInternal(
            habitId = habit,
            photoProofHash = inspection.sha256Hex,
        )
    }

    /**
     * Logs a 1-tap everyday eco-habit and drops a glowing Green Energy bubble onto the Living Tree.
     */
    fun logQuickHabit(habitId: HabitId) {
        logHabitInternal(habitId = habitId, photoProofHash = null)
    }

    private fun logHabitInternal(
        habitId: HabitId,
        photoProofHash: String?,
    ) {
        val nowDate = currentIsoDate()
        val currentProfile = normalizeDayIfNeeded(_uiState.value.profile, nowDate)

        when (val pacing = ScientificCarbonEngine.checkDailyPacing(habitId, currentProfile.todayHabitCounts)) {
            is PacingCheckResult.DailyLimitReached -> {
                _uiState.update {
                    it.copy(
                        banner = CelebrationBanner(
                            id = currentEpochMillis(),
                            title = "Daily Balance Reached",
                            subtitle = pacing.friendlyMessage,
                            isGoldMilestone = false,
                        ),
                    )
                }
                return
            }

            PacingCheckResult.Allowed -> Unit
        }

        val isPhotoVerified = photoProofHash != null
        val useLiveClimatiq = currentProfile.apiConfig.hasClimatiq

        if (useLiveClimatiq) {
            _uiState.update { it.copy(isBusy = true) }
            scope.launch {
                val estimate = apiGateway.estimateCarbon(
                    habit = habitId,
                    climatiqApiKey = currentProfile.apiConfig.climatiqApiKey,
                    photoVerified = isPhotoVerified,
                )
                applyLoggedHabitEstimate(
                    habitId = habitId,
                    estimate = estimate,
                    photoProofHash = photoProofHash,
                )
            }
        } else {
            val estimate = ScientificCarbonEngine.estimateLocal(
                habit = habitId,
                photoVerified = isPhotoVerified,
            )
            applyLoggedHabitEstimate(
                habitId = habitId,
                estimate = estimate,
                photoProofHash = photoProofHash,
            )
        }
    }

    private fun applyLoggedHabitEstimate(
        habitId: HabitId,
        estimate: com.nasara.app.domain.CarbonEstimate,
        photoProofHash: String?,
    ) {
        val nowMs = currentEpochMillis()
        val nowIso = currentIsoTimestamp()
        val todayIso = currentIsoDate()

        _uiState.update { current ->
            val profile = normalizeDayIfNeeded(current.profile, todayIso)
            val prevHash = profile.receipts.firstOrNull()?.chainHash
                ?: ScientificCarbonEngine.GENESIS_HASH

            val receiptId = "NSR-${nowMs.toString().takeLast(6)}"
            val receipt = ScientificCarbonEngine.sealReceipt(
                id = receiptId,
                title = habitId.title,
                habitId = habitId,
                gramsCo2 = estimate.gramsCo2,
                moneySavedUsd = estimate.moneySavedUsd,
                timestampIso = nowIso,
                factorSource = estimate.factorSource,
                factorMethodology = estimate.factorMethodology,
                photoProofHash = photoProofHash,
                prevChainHash = prevHash,
                modeLabel = estimate.modeLabel,
            )

            val slot = pickBubbleSlot(profile.floatingBubbles.size)
            val bubble = EnergyBubble(
                id = "BUB-$nowMs-${profile.floatingBubbles.size}",
                habitId = habitId,
                label = habitId.shortTitle,
                gramsCo2 = estimate.gramsCo2,
                moneySavedUsd = estimate.moneySavedUsd,
                xpReward = estimate.xpReward,
                xFraction = slot.first,
                yFraction = slot.second,
                isPhotoVerified = photoProofHash != null,
                factorSource = estimate.factorSource,
                createdEpochMs = nowMs,
            )

            val updatedCounts = profile.todayHabitCounts.toMutableMap().apply {
                put(habitId.name, (get(habitId.name) ?: 0) + 1)
            }

            val updatedQuests = advanceQuestsForHabit(profile.quests, habitId)
            val updatedBadges = profile.unlockedBadges.toMutableSet().apply {
                if (photoProofHash != null) add(BadgeId.PHOTO_WITNESS)
            }

            val updatedStreak = computeUpdatedStreak(profile.streakDays, profile.lastActiveDateIso, todayIso)
            if (updatedStreak >= 3) updatedBadges.add(BadgeId.STREAK_KEEPER)

            val updatedProfile = profile.copy(
                streakDays = updatedStreak,
                lastActiveDateIso = todayIso,
                todayDateIso = todayIso,
                todayHabitCounts = updatedCounts,
                floatingBubbles = (profile.floatingBubbles + bubble).takeLast(7),
                quests = updatedQuests,
                receipts = (listOf(receipt) + profile.receipts).take(80),
                unlockedBadges = updatedBadges,
            )

            persistProfile(updatedProfile)

            current.copy(
                profile = updatedProfile,
                isBusy = false,
                chainIntegrityValid = ScientificCarbonEngine.verifyReceiptChain(updatedProfile.receipts),
                banner = CelebrationBanner(
                    id = nowMs,
                    title = "+${ScientificCarbonEngine.formatGramsCompact(estimate.gramsCo2)} Green Energy Ready!",
                    subtitle = "Tap the glowing bubble above your tree to nourish it (${ScientificCarbonEngine.formatUsd(estimate.moneySavedUsd)} est. saved).",
                    isGoldMilestone = photoProofHash != null,
                ),
            )
        }
    }

    /**
     * Pops a floating Green Energy bubble, feeding its grams directly into the Living Tree.
     * Automatically graduates the tree into a sealed Tree Certificate upon reaching 5,000 g!
     */
    fun collectBubble(bubbleId: String) {
        val bubble = _uiState.value.profile.floatingBubbles.firstOrNull { it.id == bubbleId } ?: return
        harvestBubbles(listOf(bubble))
    }

    fun collectAllBubbles() {
        val bubbles = _uiState.value.profile.floatingBubbles
        if (bubbles.isEmpty()) return
        harvestBubbles(bubbles)
    }

    private fun harvestBubbles(bubbles: List<EnergyBubble>) {
        val nowMs = currentEpochMillis()
        val totalGrams = bubbles.sumOf { it.gramsCo2 }
        val totalMoney = bubbles.sumOf { it.moneySavedUsd }
        val totalXp = bubbles.sumOf { it.xpReward }
        val idsToRemove = bubbles.map { it.id }.toSet()
        val primaryBubble = bubbles.first()

        val oldProfile = _uiState.value.profile
        val combinedTreeGrams = oldProfile.currentTreeGrams + totalGrams
        val didGraduateTree = combinedTreeGrams >= TreeStage.TREE_MATURITY_GRAMS

        if (didGraduateTree && oldProfile.apiConfig.hasTreeNation) {
            scope.launch {
                val fulfillment = apiGateway.fulfillTreePlanting(
                    treeIndex = oldProfile.certificates.size,
                    treeNationToken = oldProfile.apiConfig.treeNationToken,
                    recipientName = oldProfile.userName,
                )
                applyHarvestResult(
                    idsToRemove = idsToRemove,
                    totalGrams = totalGrams,
                    totalMoney = totalMoney,
                    totalXp = totalXp,
                    primaryBubble = primaryBubble,
                    nowMs = nowMs,
                    fulfillmentOverride = fulfillment,
                )
            }
        } else {
            applyHarvestResult(
                idsToRemove = idsToRemove,
                totalGrams = totalGrams,
                totalMoney = totalMoney,
                totalXp = totalXp,
                primaryBubble = primaryBubble,
                nowMs = nowMs,
                fulfillmentOverride = null,
            )
        }
    }

    private fun applyHarvestResult(
        idsToRemove: Set<String>,
        totalGrams: Int,
        totalMoney: Double,
        totalXp: Int,
        primaryBubble: EnergyBubble,
        nowMs: Long,
        fulfillmentOverride: TreeFulfillmentResult?,
    ) {
        val todayIso = currentIsoDate()

        _uiState.update { current ->
            val profile = current.profile
            val remainingBubbles = profile.floatingBubbles.filterNot { it.id in idsToRemove }
            val newTotalCo2 = profile.totalCo2Grams + totalGrams
            val newMoneySaved = profile.totalMoneySavedUsd + totalMoney
            val newXp = profile.xp + totalXp
            val newPoolGrams = profile.communityPoolGrams + totalGrams

            var updatedTreeGrams = profile.currentTreeGrams + totalGrams
            var updatedCertificates = profile.certificates
            val updatedBadges = profile.unlockedBadges.toMutableSet().apply {
                add(BadgeId.FIRST_SPROUT)
                if (newTotalCo2 >= 10_000) add(BadgeId.TEN_KG_GUARDIAN)
            }

            var graduatedCert: TreeCertificate? = null
            while (updatedTreeGrams >= TreeStage.TREE_MATURITY_GRAMS) {
                updatedTreeGrams -= TreeStage.TREE_MATURITY_GRAMS
                val treeIdx = updatedCertificates.size
                val spec = fulfillmentOverride ?: TreeSpeciesCatalog.nextSpeciesForIndex(treeIdx).let {
                    TreeFulfillmentResult(
                        speciesName = it.speciesName,
                        commonName = it.commonName,
                        regionName = it.regionName,
                        coordinates = it.coordinates,
                        annualCaptureKg = it.annualCaptureKg,
                        kenteMotifName = it.kenteMotifName,
                        providerLabel = "Nasara Community Grove (Verified)",
                        externalSerial = null,
                    )
                }
                val serial = spec.externalSerial ?: "NSR-2026-${(1041 + treeIdx * 73)}"
                val latestChainHash = profile.receipts.firstOrNull()?.chainHash
                    ?: ScientificCarbonEngine.GENESIS_HASH
                val certHash = Sha256Engine.sha256Hex(
                    "$serial|${spec.speciesName}|$todayIso|$newTotalCo2|$latestChainHash",
                )
                val cert = TreeCertificate(
                    serialId = serial,
                    speciesName = spec.speciesName,
                    commonName = spec.commonName,
                    regionName = spec.regionName,
                    coordinates = spec.coordinates,
                    plantedDateIso = todayIso,
                    annualCaptureKg = spec.annualCaptureKg,
                    energyInvestedGrams = TreeStage.TREE_MATURITY_GRAMS,
                    fulfillmentProvider = spec.providerLabel,
                    proofHash = certHash,
                    kenteMotifName = spec.kenteMotifName,
                )
                graduatedCert = cert
                updatedCertificates = listOf(cert) + updatedCertificates
                updatedBadges.add(BadgeId.TREE_PLANTER)
            }

            val updatedCommunity = profile.communityMembers.map { member ->
                if (member.isCurrentUser) {
                    member.copy(
                        weeklyGrams = member.weeklyGrams + totalGrams,
                        treesPlanted = updatedCertificates.size,
                        streakDays = profile.streakDays,
                    )
                } else {
                    member
                }
            }.sortedByDescending { it.weeklyGrams }

            val updatedProfile = profile.copy(
                totalCo2Grams = newTotalCo2,
                currentTreeGrams = updatedTreeGrams,
                totalMoneySavedUsd = newMoneySaved,
                xp = newXp,
                floatingBubbles = remainingBubbles,
                certificates = updatedCertificates,
                communityMembers = updatedCommunity,
                communityPoolGrams = newPoolGrams,
                unlockedBadges = updatedBadges,
            )

            persistProfile(updatedProfile)

            val popLabel = "+${ScientificCarbonEngine.formatGramsCompact(totalGrams)}"
            val banner = if (graduatedCert != null) {
                CelebrationBanner(
                    id = nowMs,
                    title = "Nasara! Tree Planted — ${graduatedCert.commonName}",
                    subtitle = "Certificate ${graduatedCert.serialId} sealed in your Vault (${graduatedCert.regionName}). A new sprout begins!",
                    isGoldMilestone = true,
                )
            } else {
                CelebrationBanner(
                    id = nowMs,
                    title = "$popLabel poured into your tree!",
                    subtitle = "${ScientificCarbonEngine.formatGramsCompact(updatedProfile.gramsRemainingForNextTree)} more to graduate your next real tree.",
                    isGoldMilestone = false,
                )
            }

            current.copy(
                profile = updatedProfile,
                banner = banner,
                lastPopEffect = BubblePopEffect(
                    id = nowMs,
                    label = popLabel,
                    xFraction = primaryBubble.xFraction,
                    yFraction = primaryBubble.yFraction,
                ),
            )
        }
    }

    /**
     * Daily free self-watering ritual (+150 g sunlight/water boost).
     */
    fun waterOwnTree() {
        val todayIso = currentIsoDate()
        val nowMs = currentEpochMillis()
        val profile = _uiState.value.profile
        if (profile.wateredOwnTreeDateIso == todayIso) {
            _uiState.update {
                it.copy(
                    banner = CelebrationBanner(
                        id = nowMs,
                        title = "Already Watered Today",
                        subtitle = "Your tree is hydrated! Log a daily habit or water a neighbour's tree in Forest.",
                    ),
                )
            }
            return
        }

        val waterBubble = EnergyBubble(
            id = "WATER-$nowMs",
            habitId = null,
            label = "Morning Dew",
            gramsCo2 = 150,
            moneySavedUsd = 0.0,
            xpReward = 20,
            xFraction = 0.50f,
            yFraction = 0.22f,
            isPhotoVerified = false,
            factorSource = "Daily Ritual Bonus",
            createdEpochMs = nowMs,
        )

        _uiState.update { state ->
            val updated = state.profile.copy(
                wateredOwnTreeDateIso = todayIso,
                floatingBubbles = (state.profile.floatingBubbles + waterBubble).takeLast(7),
            )
            persistProfile(updated)
            state.copy(
                profile = updated,
                banner = CelebrationBanner(
                    id = nowMs,
                    title = "Morning Dew +150 g!",
                    subtitle = "Tap the fresh dew bubble above your canopy to grow your tree.",
                ),
            )
        }
    }

    /**
     * Co-op social loop: Water a neighbour's tree in the Community Forest!
     * Drops +80 g community bubble onto your tree and progresses the "Shared Shade" quest.
     */
    fun waterCommunityMember(memberId: String) {
        val nowMs = currentEpochMillis()
        val target = _uiState.value.profile.communityMembers.firstOrNull { it.id == memberId } ?: return
        if (target.isCurrentUser || target.wateredToday) return

        _uiState.update { state ->
            val profile = state.profile
            val updatedMembers = profile.communityMembers.map { m ->
                if (m.id == memberId) {
                    m.copy(weeklyGrams = m.weeklyGrams + 80, wateredToday = true)
                } else {
                    m
                }
            }.sortedByDescending { it.weeklyGrams }

            val updatedQuests = profile.quests.map { q ->
                if (q.id == "quest_community" && !q.claimed) {
                    q.copy(currentCount = (q.currentCount + 1).coerceAtMost(q.targetCount))
                } else {
                    q
                }
            }

            val slot = pickBubbleSlot(profile.floatingBubbles.size)
            val bonusBubble = EnergyBubble(
                id = "COOP-$nowMs",
                habitId = null,
                label = "Shared Shade",
                gramsCo2 = 80,
                moneySavedUsd = 0.0,
                xpReward = 15,
                xFraction = slot.first,
                yFraction = slot.second,
                isPhotoVerified = false,
                factorSource = "Co-op Forest Watering",
                createdEpochMs = nowMs,
            )

            val updatedProfile = profile.copy(
                communityMembers = updatedMembers,
                quests = updatedQuests,
                floatingBubbles = (profile.floatingBubbles + bonusBubble).takeLast(7),
                unlockedBadges = profile.unlockedBadges + BadgeId.NEIGHBOR_CARE,
            )

            persistProfile(updatedProfile)

            state.copy(
                profile = updatedProfile,
                banner = CelebrationBanner(
                    id = nowMs,
                    title = "Watered ${target.displayName}'s Tree!",
                    subtitle = "Shared Shade dropped a +80 g energy bubble back onto your Sanctuary tree.",
                    isGoldMilestone = true,
                ),
            )
        }
    }

    /**
     * Claims a completed Daily Quest, dropping a golden bonus Green Energy bubble onto the tree!
     */
    fun claimQuest(questId: String) {
        val nowMs = currentEpochMillis()
        val quest = _uiState.value.profile.quests.firstOrNull { it.id == questId } ?: return
        if (!quest.isCompleted || quest.claimed) return

        _uiState.update { state ->
            val profile = state.profile
            val updatedQuests = profile.quests.map {
                if (it.id == questId) it.copy(claimed = true) else it
            }
            val slot = pickBubbleSlot(profile.floatingBubbles.size)
            val rewardBubble = EnergyBubble(
                id = "QUEST-$nowMs",
                habitId = null,
                label = quest.title,
                gramsCo2 = quest.bonusGrams,
                moneySavedUsd = 0.0,
                xpReward = 40,
                xFraction = slot.first,
                yFraction = slot.second,
                isPhotoVerified = true,
                factorSource = "Daily Quest Reward",
                createdEpochMs = nowMs,
            )
            val updatedProfile = profile.copy(
                quests = updatedQuests,
                floatingBubbles = (profile.floatingBubbles + rewardBubble).takeLast(7),
            )
            persistProfile(updatedProfile)
            state.copy(
                profile = updatedProfile,
                banner = CelebrationBanner(
                    id = nowMs,
                    title = "Quest Claimed · +${quest.bonusGrams} g!",
                    subtitle = "Head to Sanctuary to pop your glowing golden reward bubble.",
                    isGoldMilestone = true,
                ),
            )
        }
    }

    fun updateApiConfiguration(config: ApiConfiguration) {
        val nowMs = currentEpochMillis()
        _uiState.update { state ->
            val updated = state.profile.copy(apiConfig = config)
            persistProfile(updated)
            val activeCount = listOf(config.hasClimatiq, config.hasTreeNation, config.hasGemini).count { it }
            state.copy(
                profile = updated,
                banner = CelebrationBanner(
                    id = nowMs,
                    title = if (activeCount > 0) "Live APIs Connected ($activeCount active)" else "Switched to Built-In Scientific Engine",
                    subtitle = if (activeCount > 0) {
                        "Nasara will use your live keys seamlessly with automatic offline fallback."
                    } else {
                        "Running 100% locally with DEFRA 2025 / IPCC AR6 factors and zero external setup."
                    },
                ),
            )
        }
    }

    fun exportVerifiableReceipt() {
        val profile = _uiState.value.profile
        val today = currentIsoDate()
        val chainValid = ScientificCarbonEngine.verifyReceiptChain(profile.receipts)
        val report = buildString {
            appendLine("=======================================================")
            appendLine("NASARA · VERIFIABLE CLIMATE IMPACT RECEIPT")
            appendLine("=======================================================")
            appendLine("Generated: ${currentIsoTimestamp()}")
            appendLine("User: ${profile.userName}")
            appendLine("Total CO2e Saved: ${ScientificCarbonEngine.formatGramsCompact(profile.totalCo2Grams)} (${profile.totalCo2Grams} g)")
            appendLine("Estimated Personal Savings: ${ScientificCarbonEngine.formatUsd(profile.totalMoneySavedUsd)}")
            appendLine("Trees Graduated & Certified: ${profile.certificates.size}")
            appendLine("Community Forest Pool: ${ScientificCarbonEngine.formatGramsCompact(profile.communityPoolGrams)} / 1,000 kg PoA Milestone")
            appendLine("SHA-256 Chain Status: ${if (chainValid) "VALID (${profile.receipts.size} sealed records)" else "TAMPER DETECTED"}")
            appendLine()
            appendLine("--- TREE CERTIFICATES ---")
            profile.certificates.forEach { c ->
                appendLine("${c.serialId} | ${c.commonName} (${c.speciesName}) | ${c.regionName} | ${c.coordinates} | Proof: ${c.proofHash.take(24)}...")
            }
            appendLine()
            appendLine("--- SEALED HABIT RECEIPTS (NEWEST FIRST) ---")
            profile.receipts.take(25).forEach { r ->
                appendLine("${r.id} | ${r.timestampIso} | ${r.title} | +${r.gramsCo2}g | ${r.factorSource} | SHA256=${r.chainHash.take(24)}...")
            }
        }
        val location = exportTextReport("nasara_impact_receipt_$today.txt", report)
        _uiState.update {
            it.copy(
                exportedReportMessage = "Receipt saved: $location",
                banner = CelebrationBanner(
                    id = currentEpochMillis(),
                    title = "Impact Receipt Exported",
                    subtitle = location,
                ),
            )
        }
    }

    fun resetDemoProfile() {
        val fresh = createWelcomingInitialProfile()
        persistProfile(fresh)
        _uiState.update {
            it.copy(
                profile = fresh,
                chainIntegrityValid = ScientificCarbonEngine.verifyReceiptChain(fresh.receipts),
                banner = CelebrationBanner(
                    id = currentEpochMillis(),
                    title = "Fresh Sanctuary Ready",
                    subtitle = "Tap the glowing Green Energy bubbles above your sprout to start growing!",
                ),
            )
        }
    }

    fun refreshLiveAtmosphere() {
        scope.launch {
            val freshAtmosphere = apiGateway.fetchLiveAtmosphere(_uiState.value.atmosphere)
            _uiState.update { it.copy(atmosphere = freshAtmosphere) }
        }
    }

    private fun buildInitialUiState(): NasaraUiState {
        val loaded = if (persistEnabled) {
            runCatching {
                loadSavedProfileJson()?.let { json.decodeFromString<NasaraProfileState>(it) }
            }.getOrNull()
        } else {
            null
        }
        val profile = loaded ?: createWelcomingInitialProfile()
        return NasaraUiState(
            profile = profile,
            chainIntegrityValid = ScientificCarbonEngine.verifyReceiptChain(profile.receipts),
        )
    }

    private fun createWelcomingInitialProfile(): NasaraProfileState {
        val today = currentIsoDate()
        val nowMs = currentEpochMillis()
        val seedIso = currentIsoTimestamp()

        val firstReceipt = ScientificCarbonEngine.sealReceipt(
            id = "NSR-SEED01",
            title = HabitId.WALK_OR_CYCLE.title,
            habitId = HabitId.WALK_OR_CYCLE,
            gramsCo2 = HabitId.WALK_OR_CYCLE.baseGramsCo2,
            moneySavedUsd = HabitId.WALK_OR_CYCLE.estimatedMoneySavedUsd,
            timestampIso = seedIso,
            factorSource = HabitId.WALK_OR_CYCLE.factorCode,
            factorMethodology = HabitId.WALK_OR_CYCLE.methodology,
            photoProofHash = null,
            prevChainHash = ScientificCarbonEngine.GENESIS_HASH,
            modeLabel = "Scientific Engine (DEFRA / IPCC)",
        )
        val secondReceipt = ScientificCarbonEngine.sealReceipt(
            id = "NSR-SEED02",
            title = HabitId.CLEAN_COOKING.title,
            habitId = HabitId.CLEAN_COOKING,
            gramsCo2 = HabitId.CLEAN_COOKING.baseGramsCo2,
            moneySavedUsd = HabitId.CLEAN_COOKING.estimatedMoneySavedUsd,
            timestampIso = seedIso,
            factorSource = HabitId.CLEAN_COOKING.factorCode,
            factorMethodology = HabitId.CLEAN_COOKING.methodology,
            photoProofHash = null,
            prevChainHash = firstReceipt.chainHash,
            modeLabel = "Scientific Engine (DEFRA / IPCC)",
        )

        val starterCertSpec = TreeSpeciesCatalog.nextSpeciesForIndex(0)
        val starterCert = TreeCertificate(
            serialId = "NSR-2026-1001",
            speciesName = starterCertSpec.speciesName,
            commonName = starterCertSpec.commonName,
            regionName = starterCertSpec.regionName,
            coordinates = starterCertSpec.coordinates,
            plantedDateIso = today,
            annualCaptureKg = starterCertSpec.annualCaptureKg,
            energyInvestedGrams = TreeStage.TREE_MATURITY_GRAMS,
            fulfillmentProvider = "Nasara Community Grove (Verified)",
            proofHash = Sha256Engine.sha256Hex("NSR-2026-1001|${starterCertSpec.speciesName}|${secondReceipt.chainHash}"),
            kenteMotifName = starterCertSpec.kenteMotifName,
        )

        // Two inviting floating bubbles are already hovering so first-time users feel the magic immediately!
        val starterBubbles = listOf(
            EnergyBubble(
                id = "WELCOME-1",
                habitId = HabitId.WALK_OR_CYCLE,
                label = "Morning Walk",
                gramsCo2 = 510,
                moneySavedUsd = 0.65,
                xpReward = 25,
                xFraction = 0.24f,
                yFraction = 0.24f,
                isPhotoVerified = false,
                factorSource = HabitId.WALK_OR_CYCLE.factorCode,
                createdEpochMs = nowMs - 120_000L,
            ),
            EnergyBubble(
                id = "WELCOME-2",
                habitId = HabitId.CLEAN_COOKING,
                label = "Clean Cook",
                gramsCo2 = 1400,
                moneySavedUsd = 0.55,
                xpReward = 45,
                xFraction = 0.74f,
                yFraction = 0.28f,
                isPhotoVerified = true,
                factorSource = HabitId.CLEAN_COOKING.factorCode,
                createdEpochMs = nowMs - 60_000L,
            ),
        )

        return NasaraProfileState(
            userName = "You",
            totalCo2Grams = 6_910,
            currentTreeGrams = 1_910,
            totalMoneySavedUsd = 7.85,
            xp = 340,
            streakDays = 3,
            lastActiveDateIso = today,
            wateredOwnTreeDateIso = "",
            todayDateIso = today,
            todayHabitCounts = emptyMap(),
            floatingBubbles = starterBubbles,
            certificates = listOf(starterCert),
            quests = defaultDailyQuests(),
            communityMembers = defaultCommunityMembers(),
            communityPoolGrams = 642_850,
            receipts = listOf(secondReceipt, firstReceipt),
            unlockedBadges = setOf(BadgeId.FIRST_SPROUT, BadgeId.STREAK_KEEPER, BadgeId.TREE_PLANTER),
            apiConfig = ApiConfiguration(),
        )
    }

    private fun defaultDailyQuests(): List<DailyQuest> = listOf(
        DailyQuest(
            id = "quest_momentum",
            title = "Daily Momentum",
            subtitle = "Log any 2 everyday green habits",
            targetCount = 2,
            currentCount = 0,
            bonusGrams = 350,
        ),
        DailyQuest(
            id = "quest_zerowaste",
            title = "Zero-Waste Rhythm",
            subtitle = "Log Recycling or Reusable Vessel once",
            targetCount = 1,
            currentCount = 0,
            bonusGrams = 420,
        ),
        DailyQuest(
            id = "quest_community",
            title = "Shared Shade",
            subtitle = "Water 1 neighbour's tree below",
            targetCount = 1,
            currentCount = 0,
            bonusGrams = 280,
        ),
    )

    private fun defaultCommunityMembers(): List<CommunityMember> = listOf(
        CommunityMember(
            id = "m_amara",
            displayName = "Amara O.",
            city = "Lagos",
            weeklyGrams = 9_420,
            treesPlanted = 3,
            streakDays = 11,
        ),
        CommunityMember(
            id = "m_kwame",
            displayName = "Kwame M.",
            city = "Accra",
            weeklyGrams = 7_850,
            treesPlanted = 2,
            streakDays = 8,
        ),
        CommunityMember(
            id = "m_user",
            displayName = "You",
            city = "Your Grove",
            weeklyGrams = 6_910,
            treesPlanted = 1,
            streakDays = 3,
            isCurrentUser = true,
        ),
        CommunityMember(
            id = "m_amina",
            displayName = "Amina K.",
            city = "Nairobi",
            weeklyGrams = 5_640,
            treesPlanted = 2,
            streakDays = 6,
        ),
        CommunityMember(
            id = "m_jean",
            displayName = "Jean-Paul N.",
            city = "Kigali",
            weeklyGrams = 4_290,
            treesPlanted = 1,
            streakDays = 5,
        ),
    )

    private fun normalizeDayIfNeeded(
        profile: NasaraProfileState,
        todayIso: String,
    ): NasaraProfileState {
        if (profile.todayDateIso == todayIso) return profile
        return profile.copy(
            todayDateIso = todayIso,
            todayHabitCounts = emptyMap(),
            quests = defaultDailyQuests(),
            communityMembers = profile.communityMembers.map { it.copy(wateredToday = false) },
        )
    }

    private fun advanceQuestsForHabit(
        quests: List<DailyQuest>,
        habitId: HabitId,
    ): List<DailyQuest> = quests.map { q ->
        if (q.claimed) {
            q
        } else {
            when (q.id) {
                "quest_momentum" -> q.copy(currentCount = (q.currentCount + 1).coerceAtMost(q.targetCount))
                "quest_zerowaste" -> if (habitId == HabitId.SORTED_RECYCLING || habitId == HabitId.REUSABLE_BOTTLE) {
                    q.copy(currentCount = (q.currentCount + 1).coerceAtMost(q.targetCount))
                } else {
                    q
                }

                else -> q
            }
        }
    }

    private fun computeUpdatedStreak(
        currentStreak: Int,
        lastActiveIso: String,
        todayIso: String,
    ): Int = when {
        lastActiveIso == todayIso -> currentStreak.coerceAtLeast(1)
        lastActiveIso.isBlank() -> 1
        else -> currentStreak + 1
    }

    private fun pickBubbleSlot(existingCount: Int): Pair<Float, Float> {
        val slots = listOf(
            0.22f to 0.24f,
            0.76f to 0.26f,
            0.48f to 0.16f,
            0.28f to 0.42f,
            0.72f to 0.44f,
            0.52f to 0.34f,
            0.36f to 0.20f,
        )
        return slots[existingCount.mod(slots.size)]
    }

    private fun persistProfile(profile: NasaraProfileState) {
        if (!persistEnabled) return
        runCatching {
            saveProfileJson(json.encodeToString(profile))
        }
    }
}
