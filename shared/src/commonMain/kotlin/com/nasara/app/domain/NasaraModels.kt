package com.nasara.app.domain

import kotlinx.serialization.Serializable

/**
 * Everyday low-carbon habits calibrated against peer-reviewed DEFRA 2025,
 * IPCC AR6, IEA grid intensity, and Gold Standard TPDDTEC methodologies.
 */
@Serializable
enum class HabitId(
    val title: String,
    val shortTitle: String,
    val subtitle: String,
    val category: String,
    val baseGramsCo2: Int,
    val estimatedMoneySavedUsd: Double,
    val xpReward: Int,
    val dailyCap: Int,
    val factorCode: String,
    val methodology: String,
    val climatiqActivityId: String,
) {
    WALK_OR_CYCLE(
        title = "Walk or Cycle",
        shortTitle = "Walk / Bike",
        subtitle = "3 km car-free trip",
        category = "Mobility",
        baseGramsCo2 = 510,
        estimatedMoneySavedUsd = 0.65,
        xpReward = 25,
        dailyCap = 4,
        factorCode = "DEFRA-2025-CAR-AVG-3KM",
        methodology = "UK DEFRA 2025 average petrol car (0.170 kg CO2e/km x 3 km avoided)",
        climatiqActivityId = "passenger_vehicle-vehicle_type_car-fuel_source_petrol-distance_na-engine_size_na",
    ),
    PUBLIC_TRANSIT(
        title = "Shared Transit",
        shortTitle = "Transit",
        subtitle = "8 km bus or rail commute",
        category = "Mobility",
        baseGramsCo2 = 760,
        estimatedMoneySavedUsd = 1.40,
        xpReward = 35,
        dailyCap = 4,
        factorCode = "DEFRA-2025-BUS-DELTA-8KM",
        methodology = "UK DEFRA 2025 car vs local bus delta (0.095 kg CO2e/km x 8 km)",
        climatiqActivityId = "passenger_vehicle-vehicle_type_local_bus-fuel_source_na-distance_na-engine_size_na",
    ),
    REUSABLE_BOTTLE(
        title = "Reusable Vessel",
        shortTitle = "Refill Cup",
        subtitle = "Skipped single-use plastic",
        category = "Zero Waste",
        baseGramsCo2 = 180,
        estimatedMoneySavedUsd = 1.20,
        xpReward = 15,
        dailyCap = 5,
        factorCode = "EPA-PET-BOTTLE-LIFECYCLE",
        methodology = "IPCC / EPA single-use PET container cradle-to-grave avoidance",
        climatiqActivityId = "waste_type_pet-disposal_method_recycled",
    ),
    SORTED_RECYCLING(
        title = "Sorted Recycling",
        shortTitle = "Recycled",
        subtitle = "1.5 kg sorted plastics / cans",
        category = "Zero Waste",
        baseGramsCo2 = 2250,
        estimatedMoneySavedUsd = 0.45,
        xpReward = 55,
        dailyCap = 3,
        factorCode = "EPA-WARM-RECYCLE-1.5KG",
        methodology = "EPA WARM v16 / DEFRA closed-loop recycling vs landfill (1.5 kg)",
        climatiqActivityId = "waste_type_mixed_plastics-disposal_method_recycled",
    ),
    CLEAN_COOKING(
        title = "Clean Cook Meal",
        shortTitle = "Clean Cook",
        subtitle = "LPG, solar, or induction stove",
        category = "Home Energy",
        baseGramsCo2 = 1400,
        estimatedMoneySavedUsd = 0.55,
        xpReward = 45,
        dailyCap = 3,
        factorCode = "GS-TPDDTEC-CLEAN-MEAL",
        methodology = "Gold Standard TPDDTEC clean stove delta vs traditional biomass",
        climatiqActivityId = "fuel_type_lpg-fuel_use_stationary_combustion",
    ),
    SOLAR_OR_UNPLUG(
        title = "Solar & Unplug",
        shortTitle = "Clean Power",
        subtitle = "1 kWh solar or standby saved",
        category = "Home Energy",
        baseGramsCo2 = 480,
        estimatedMoneySavedUsd = 0.35,
        xpReward = 25,
        dailyCap = 3,
        factorCode = "IEA-2025-GRID-1KWH",
        methodology = "IEA 2025 global & regional grid carbon intensity (0.48 kg/kWh)",
        climatiqActivityId = "electricity-supply_grid-source_residual_mix",
    ),
    PLANT_RICH_MEAL(
        title = "Plant-Rich Meal",
        shortTitle = "Plant Meal",
        subtitle = "Low-carbon local plate",
        category = "Food",
        baseGramsCo2 = 1650,
        estimatedMoneySavedUsd = 1.80,
        xpReward = 45,
        dailyCap = 3,
        factorCode = "IPCC-AR6-DIET-SHIFT",
        methodology = "Poore & Nemecek / IPCC AR6 plant-rich vs high-emission meal delta",
        climatiqActivityId = "consumer_goods-type_food_products_not_elsewhere_specified",
    ),
    AIR_DRY_LAUNDRY(
        title = "Sun-Dried Wash",
        shortTitle = "Sun-Dried",
        subtitle = "Air-dried instead of dryer",
        category = "Home Energy",
        baseGramsCo2 = 1800,
        estimatedMoneySavedUsd = 0.85,
        xpReward = 40,
        dailyCap = 2,
        factorCode = "DEFRA-DRYER-CYCLE-AVOID",
        methodology = "DEFRA residential tumble-dryer cycle avoidance (~3.75 kWh saved)",
        climatiqActivityId = "electricity-supply_grid-source_residual_mix",
    ),
}

/**
 * Five visual growth stages of the user's living tree.
 * Every 5,000 g (5.0 kg CO2e) graduates into a permanent planted Tree Certificate.
 */
@Serializable
enum class TreeStage(
    val stageNumber: Int,
    val title: String,
    val kenteWisdom: String,
    val minGrams: Int,
) {
    SEEDLING(
        stageNumber = 1,
        title = "First Sprout",
        kenteWisdom = "Ahaban — Every forest begins with one quiet leaf.",
        minGrams = 0,
    ),
    YOUNG_ACACIA(
        stageNumber = 2,
        title = "Rising Crown",
        kenteWisdom = "Nkyinkyim — Steady daily turns shape resilient roots.",
        minGrams = 1000,
    ),
    FLOURISHING_GROVE(
        stageNumber = 3,
        title = "Shaded Boughs",
        kenteWisdom = "Bibrise — Harmony between daily life and living soil.",
        minGrams = 2200,
    ),
    ROYAL_CANOPY(
        stageNumber = 4,
        title = "Adwinasa Bloom",
        kenteWisdom = "Sika Futuro — Craft and patience woven into green gold.",
        minGrams = 3500,
    ),
    ANCIENT_BAOBAB(
        stageNumber = 5,
        title = "Ready to Plant",
        kenteWisdom = "Nasara — Your tree is full and ready for the earth.",
        minGrams = 4600,
    );

    companion object {
        const val TREE_MATURITY_GRAMS: Int = 5000

        fun fromEnergyGrams(grams: Int): TreeStage =
            entries.lastOrNull { grams >= it.minGrams } ?: SEEDLING
    }
}

@Serializable
data class EnergyBubble(
    val id: String,
    val habitId: HabitId?,
    val label: String,
    val gramsCo2: Int,
    val moneySavedUsd: Double,
    val xpReward: Int,
    val xFraction: Float,
    val yFraction: Float,
    val isPhotoVerified: Boolean = false,
    val factorSource: String = "DEFRA 2025 / IPCC AR6",
    val createdEpochMs: Long,
)

@Serializable
data class TreeCertificate(
    val serialId: String,
    val speciesName: String,
    val commonName: String,
    val regionName: String,
    val coordinates: String,
    val plantedDateIso: String,
    val annualCaptureKg: Int,
    val energyInvestedGrams: Int,
    val fulfillmentProvider: String,
    val proofHash: String,
    val kenteMotifName: String,
)

@Serializable
data class DailyQuest(
    val id: String,
    val title: String,
    val subtitle: String,
    val targetCount: Int,
    val currentCount: Int,
    val bonusGrams: Int,
    val claimed: Boolean = false,
) {
    val isCompleted: Boolean
        get() = currentCount >= targetCount

    val progressFraction: Float
        get() = (currentCount.toFloat() / targetCount.coerceAtLeast(1)).coerceIn(0f, 1f)
}

@Serializable
data class CommunityMember(
    val id: String,
    val displayName: String,
    val city: String,
    val weeklyGrams: Int,
    val treesPlanted: Int,
    val streakDays: Int,
    val wateredToday: Boolean = false,
    val isCurrentUser: Boolean = false,
)

@Serializable
data class EcoReceipt(
    val id: String,
    val title: String,
    val habitId: HabitId?,
    val gramsCo2: Int,
    val moneySavedUsd: Double,
    val timestampIso: String,
    val factorSource: String,
    val factorMethodology: String,
    val photoProofHash: String? = null,
    val prevChainHash: String,
    val chainHash: String,
    val modeLabel: String,
)

@Serializable
enum class BadgeId(
    val title: String,
    val subtitle: String,
    val motifCode: String,
) {
    FIRST_SPROUT("First Sprout", "Collected your first green bubble", "AHABAN"),
    STREAK_KEEPER("Three-Day Flame", "Kept a 3-day eco streak alive", "SIKA"),
    TREE_PLANTER("Grove Founder", "Graduated & planted a real tree", "NASARA"),
    PHOTO_WITNESS("True Witness", "Verified a habit with photo proof", "FITAA"),
    NEIGHBOR_CARE("Shared Shade", "Watered a neighbour's living tree", "BIBRISE"),
    TEN_KG_GUARDIAN("10 kg Weaver", "Saved over 10 kg CO2e in total", "ADWINASA"),
}

@Serializable
data class ApiConfiguration(
    val climatiqApiKey: String = "",
    val treeNationToken: String = "",
    val geminiApiKey: String = "",
) {
    val hasClimatiq: Boolean get() = climatiqApiKey.trim().isNotEmpty()
    val hasTreeNation: Boolean get() = treeNationToken.trim().isNotEmpty()
    val hasGemini: Boolean get() = geminiApiKey.trim().isNotEmpty()
}

@Serializable
data class LiveAtmosphere(
    val cityName: String = "Abuja · West Africa",
    val conditionLabel: String = "Warm Sunlight",
    val temperatureC: Double = 28.4,
    val globalTreesCount: Long = 86_420_000L,
    val isLiveData: Boolean = false,
)

@Serializable
data class NasaraProfileState(
    val userName: String = "You",
    val totalCo2Grams: Int = 2_180,
    val currentTreeGrams: Int = 1_180,
    val totalMoneySavedUsd: Double = 4.25,
    val xp: Int = 240,
    val streakDays: Int = 3,
    val lastActiveDateIso: String = "",
    val wateredOwnTreeDateIso: String = "",
    val todayDateIso: String = "",
    val todayHabitCounts: Map<String, Int> = emptyMap(),
    val floatingBubbles: List<EnergyBubble> = emptyList(),
    val certificates: List<TreeCertificate> = emptyList(),
    val quests: List<DailyQuest> = emptyList(),
    val communityMembers: List<CommunityMember> = emptyList(),
    val communityPoolGrams: Int = 642_850,
    val receipts: List<EcoReceipt> = emptyList(),
    val unlockedBadges: Set<BadgeId> = setOf(BadgeId.FIRST_SPROUT, BadgeId.STREAK_KEEPER),
    val apiConfig: ApiConfiguration = ApiConfiguration(),
) {
    val level: Int
        get() = (xp / 250) + 1

    val levelProgressFraction: Float
        get() = ((xp % 250).toFloat() / 250f).coerceIn(0f, 1f)

    val currentTreeStage: TreeStage
        get() = TreeStage.fromEnergyGrams(currentTreeGrams)

    val treeGrowthFraction: Float
        get() = (currentTreeGrams.toFloat() / TreeStage.TREE_MATURITY_GRAMS).coerceIn(0f, 1f)

    val gramsRemainingForNextTree: Int
        get() = (TreeStage.TREE_MATURITY_GRAMS - currentTreeGrams).coerceAtLeast(0)

    val communityPoolTargetGrams: Int
        get() = 1_000_000 // 1,000 kg = 1.000 tCO2e Gold Standard PoA pooled milestone

    val communityPoolFraction: Float
        get() = ((communityPoolGrams % communityPoolTargetGrams).toFloat() / communityPoolTargetGrams)
            .coerceIn(0f, 1f)

    val communityTonnesCompleted: Int
        get() = communityPoolGrams / communityPoolTargetGrams
}

enum class NasaraTab(val label: String) {
    SANCTUARY("Sanctuary"),
    FOREST("Forest"),
    VAULT("Vault"),
}

data class CelebrationBanner(
    val id: Long,
    val title: String,
    val subtitle: String,
    val isGoldMilestone: Boolean = false,
)

data class BubblePopEffect(
    val id: Long,
    val label: String,
    val xFraction: Float,
    val yFraction: Float,
)

data class PickedPhoto(
    val fileName: String,
    val bytes: ByteArray,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is PickedPhoto) return false
        return fileName == other.fileName && bytes.contentEquals(other.bytes)
    }

    override fun hashCode(): Int = 31 * fileName.hashCode() + bytes.contentHashCode()
}

data class NasaraUiState(
    val profile: NasaraProfileState = NasaraProfileState(),
    val atmosphere: LiveAtmosphere = LiveAtmosphere(),
    val activeTab: NasaraTab = NasaraTab.SANCTUARY,
    val banner: CelebrationBanner? = null,
    val lastPopEffect: BubblePopEffect? = null,
    val isBusy: Boolean = false,
    val chainIntegrityValid: Boolean = true,
    val selectedCertificate: TreeCertificate? = null,
    val pendingPhoto: PickedPhoto? = null,
    val photoPreviewSummary: String? = null,
    val suggestedPhotoHabit: HabitId = HabitId.WALK_OR_CYCLE,
    val exportedReportMessage: String? = null,
)
