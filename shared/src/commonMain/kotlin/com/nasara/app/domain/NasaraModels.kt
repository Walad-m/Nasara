package com.nasara.app.domain

import kotlinx.serialization.Serializable

/**
 * The four focused navigation destinations of Nasara — each screen owns ONE clear user job.
 */
enum class NasaraTab(val label: String) {
    HOME("Home"),
    TRACK("Track"),
    REWARDS("Rewards"),
    PROFILE("Profile"),
}

/**
 * Four focused recording modes inside the Track tab.
 */
@Serializable
enum class TrackMode(
    val title: String,
    val shortTitle: String,
    val subtitle: String,
) {
    WALK_BIKE(
        title = "Walk & Bike",
        shortTitle = "Walk / Bike",
        subtitle = "Live timer & step tracker for car-free movement",
    ),
    COMMUTE(
        title = "Public Transit",
        shortTitle = "Transit",
        subtitle = "Record bus, train, or BRT trips by distance",
    ),
    HOME_RECYCLE(
        title = "Home & Recycle",
        shortTitle = "Home",
        subtitle = "Log recycling, clean cooking, refill cups & solar",
    ),
    PHOTO_PROOF(
        title = "Photo Proof",
        shortTitle = "Photo",
        subtitle = "Upload a photo for +25% bonus verified points",
    ),
}

/**
 * Everyday low-carbon habits calibrated against peer-reviewed UK DEFRA 2025,
 * IPCC AR6, IEA grid intensity, and Gold Standard TPDDTEC factors.
 */
@Serializable
enum class HabitId(
    val title: String,
    val shortTitle: String,
    val subtitle: String,
    val unitLabel: String,
    val baseGramsCo2: Int,
    val pointsPerUnit: Int,
    val estimatedMoneySavedUsd: Double,
    val dailyCap: Int,
    val factorCode: String,
    val methodology: String,
    val climatiqActivityId: String,
) {
    WALK_OR_CYCLE(
        title = "Walk or Cycle",
        shortTitle = "Walk / Bike",
        subtitle = "Car-free movement (per km)",
        unitLabel = "km",
        baseGramsCo2 = 170,
        pointsPerUnit = 35,
        estimatedMoneySavedUsd = 0.22,
        dailyCap = 12,
        factorCode = "DEFRA-2025-CAR-KM",
        methodology = "UK DEFRA 2025 average petrol car avoided (0.170 kg CO2e/km)",
        climatiqActivityId = "passenger_vehicle-vehicle_type_car-fuel_source_petrol-distance_na-engine_size_na",
    ),
    PUBLIC_TRANSIT(
        title = "Public Transit",
        shortTitle = "Transit",
        subtitle = "Bus or rail instead of car (per km)",
        unitLabel = "km",
        baseGramsCo2 = 95,
        pointsPerUnit = 20,
        estimatedMoneySavedUsd = 0.18,
        dailyCap = 12,
        factorCode = "DEFRA-2025-BUS-DELTA-KM",
        methodology = "UK DEFRA 2025 petrol car minus local bus (0.095 kg CO2e/km)",
        climatiqActivityId = "passenger_vehicle-vehicle_type_local_bus-fuel_source_na-distance_na-engine_size_na",
    ),
    REUSABLE_BOTTLE(
        title = "Reusable Bottle",
        shortTitle = "Refill Cup",
        subtitle = "Skipped single-use plastic container",
        unitLabel = "refill",
        baseGramsCo2 = 180,
        pointsPerUnit = 35,
        estimatedMoneySavedUsd = 1.20,
        dailyCap = 8,
        factorCode = "EPA-PET-LIFECYCLE",
        methodology = "IPCC / EPA single-use PET container lifecycle avoidance",
        climatiqActivityId = "waste_type_pet-disposal_method_recycled",
    ),
    SORTED_RECYCLING(
        title = "Sorted Recycling",
        shortTitle = "Recycled",
        subtitle = "Sorted plastic, glass, or cans (per kg)",
        unitLabel = "kg",
        baseGramsCo2 = 1500,
        pointsPerUnit = 160,
        estimatedMoneySavedUsd = 0.35,
        dailyCap = 6,
        factorCode = "EPA-WARM-RECYCLE-KG",
        methodology = "EPA WARM v16 / DEFRA closed-loop recycling avoidance (1.50 kg CO2e/kg)",
        climatiqActivityId = "waste_type_mixed_plastics-disposal_method_recycled",
    ),
    CLEAN_COOKING(
        title = "Clean Cook Meal",
        shortTitle = "Clean Cook",
        subtitle = "Solar, LPG, or induction stove meal",
        unitLabel = "meal",
        baseGramsCo2 = 1400,
        pointsPerUnit = 150,
        estimatedMoneySavedUsd = 0.55,
        dailyCap = 5,
        factorCode = "GS-TPDDTEC-MEAL",
        methodology = "Gold Standard TPDDTEC clean stove vs traditional biomass baseline",
        climatiqActivityId = "fuel_type_lpg-fuel_use_stationary_combustion",
    ),
    SOLAR_OR_UNPLUG(
        title = "Solar & Unplug",
        shortTitle = "Clean Power",
        subtitle = "Clean solar charge or standby saved (kWh)",
        unitLabel = "kWh",
        baseGramsCo2 = 480,
        pointsPerUnit = 65,
        estimatedMoneySavedUsd = 0.35,
        dailyCap = 6,
        factorCode = "IEA-2025-GRID-KWH",
        methodology = "IEA 2025 regional grid carbon intensity (0.48 kg CO2e/kWh)",
        climatiqActivityId = "electricity-supply_grid-source_residual_mix",
    ),
    PLANT_RICH_MEAL(
        title = "Plant-Rich Meal",
        shortTitle = "Plant Meal",
        subtitle = "Low-carbon local plant-forward plate",
        unitLabel = "meal",
        baseGramsCo2 = 1650,
        pointsPerUnit = 170,
        estimatedMoneySavedUsd = 1.80,
        dailyCap = 5,
        factorCode = "IPCC-AR6-DIET",
        methodology = "Poore & Nemecek / IPCC AR6 plant-rich vs high-emission meal delta",
        climatiqActivityId = "consumer_goods-type_food_products_not_elsewhere_specified",
    ),
    AIR_DRY_LAUNDRY(
        title = "Sun-Dried Wash",
        shortTitle = "Sun-Dried",
        subtitle = "Air-dried laundry instead of electric dryer",
        unitLabel = "load",
        baseGramsCo2 = 1800,
        pointsPerUnit = 180,
        estimatedMoneySavedUsd = 0.85,
        dailyCap = 4,
        factorCode = "DEFRA-DRYER-LOAD",
        methodology = "DEFRA residential tumble-dryer cycle avoidance (~3.75 kWh)",
        climatiqActivityId = "electricity-supply_grid-source_residual_mix",
    ),
}

/**
 * Botanical growth stages for the Home tree visualization.
 */
@Serializable
enum class TreeStage(
    val stageNumber: Int,
    val title: String,
    val minGrams: Int,
) {
    SEEDLING(1, "First Sprout", 0),
    YOUNG_ACACIA(2, "Rising Crown", 1000),
    FLOURISHING_GROVE(3, "Shaded Boughs", 2200),
    ROYAL_CANOPY(4, "Adwinasa Bloom", 3500),
    ANCIENT_BAOBAB(5, "Full Grove", 4600);

    companion object {
        const val TREE_MATURITY_GRAMS: Int = 5000

        fun fromEnergyGrams(grams: Int): TreeStage =
            entries.lastOrNull { grams >= it.minGrams } ?: SEEDLING
    }
}

/**
 * Real-world & community rewards redeemable with earned Nasara Points.
 */
@Serializable
enum class RewardCatalogId(
    val title: String,
    val subtitle: String,
    val category: String,
    val pointsCost: Int,
    val badgeTag: String,
    val partnerName: String,
) {
    PLANT_REAL_TREE(
        title = "Plant a Real Tree",
        subtitle = "Plants a native African Acacia, Shea, or Mangrove with GPS certificate",
        category = "Reforestation",
        pointsCost = 400,
        badgeTag = "TREE CERT",
        partnerName = "Nasara Grove / Tree-Nation",
    ),
    RETIRE_CARBON_10KG(
        title = "Retire 10 kg Verified Carbon",
        subtitle = "Contributes to a Gold Standard community carbon retirement receipt",
        category = "Carbon Credit",
        pointsCost = 650,
        badgeTag = "10 KG CO2",
        partnerName = "Community PoA Registry",
    ),
    TRANSIT_RIDE_PASS(
        title = "Green Transit Ride Voucher",
        subtitle = "Partner bus & BRT commuter credit redeemable at transit kiosks",
        category = "Mobility",
        pointsCost = 550,
        badgeTag = "TRANSIT",
        partnerName = "Metro Green Transit",
    ),
    AIRTIME_DATA_VOUCHER(
        title = "Mobile Data & Airtime ($2)",
        subtitle = "Instant eco-reward mobile top-up voucher code",
        category = "Everyday Reward",
        pointsCost = 850,
        badgeTag = "AIRTIME",
        partnerName = "Nasara Eco Partners",
    ),
    CLEAN_SOLAR_SHARE(
        title = "Community Solar Lamp Share",
        subtitle = "Co-funds clean off-grid solar lighting for a rural student household",
        category = "Clean Energy",
        pointsCost = 950,
        badgeTag = "SOLAR",
        partnerName = "Sahel Solar Cooperative",
    ),
}

/**
 * Issued reward voucher or tree certificate earned when the user redeems points.
 */
@Serializable
data class RedeemedReward(
    val id: String,
    val catalogId: RewardCatalogId,
    val title: String,
    val claimCode: String,
    val pointsSpent: Int,
    val redeemedDateIso: String,
    val partnerName: String,
    val detailLine: String,
    val coordinatesOrMeta: String,
    val proofHash: String,
)

/**
 * Live active walking/cycling session running inside the Track screen.
 */
data class ActiveWalkSession(
    val isRunning: Boolean = false,
    val elapsedSeconds: Int = 0,
    val steps: Int = 0,
    val isCycling: Boolean = false,
) {
    /** Average stride 0.76 m for walking; 2.2 m equivalent stroke for cycling. */
    val distanceKm: Double
        get() = if (isCycling) {
            (steps * 2.15) / 1000.0
        } else {
            (steps * 0.76) / 1000.0
        }

    val estimatedGramsCo2: Int
        get() = (distanceKm * HabitId.WALK_OR_CYCLE.baseGramsCo2).toInt().coerceAtLeast(if (steps > 0) 25 else 0)

    val estimatedPoints: Int
        get() = (distanceKm * HabitId.WALK_OR_CYCLE.pointsPerUnit).toInt().coerceAtLeast(if (steps > 0) 10 else 0)

    val formattedDuration: String
        get() {
            val mins = elapsedSeconds / 60
            val secs = elapsedSeconds % 60
            val mStr = if (mins < 10) "0$mins" else "$mins"
            val sStr = if (secs < 10) "0$secs" else "$secs"
            return "$mStr:$sStr"
        }
}

@Serializable
data class ActivityRecord(
    val id: String,
    val title: String,
    val detailSummary: String,
    val habitId: HabitId,
    val gramsCo2: Int,
    val pointsEarned: Int,
    val moneySavedUsd: Double,
    val timestampIso: String,
    val dateIso: String,
    val factorSource: String,
    val factorMethodology: String,
    val photoProofHash: String? = null,
    val prevChainHash: String,
    val chainHash: String,
)

@Serializable
data class CommunityMember(
    val id: String,
    val displayName: String,
    val city: String,
    val weeklyPoints: Int,
    val treesPlanted: Int,
    val streakDays: Int,
    val isCurrentUser: Boolean = false,
)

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
    val conditionLabel: String = "Warm Sunlight",
    val temperatureC: Double = 28.0,
    val globalTreesCount: Long = 86_420_000L,
    val isLiveData: Boolean = false,
)

@Serializable
data class NasaraProfileState(
    val userName: String = "You",
    val availablePoints: Int = 620,
    val lifetimePoints: Int = 1_020,
    val totalCo2Grams: Int = 4_820,
    val todaySteps: Int = 2_450,
    val todayCo2Grams: Int = 1_190,
    val todayPoints: Int = 240,
    val totalMoneySavedUsd: Double = 6.95,
    val streakDays: Int = 4,
    val todayDateIso: String = "",
    val lastActiveDateIso: String = "",
    val todayHabitCounts: Map<String, Int> = emptyMap(),
    val activities: List<ActivityRecord> = emptyList(),
    val redeemedRewards: List<RedeemedReward> = emptyList(),
    val communityMembers: List<CommunityMember> = emptyList(),
    val communityPoolGrams: Int = 642_850,
    val apiConfig: ApiConfiguration = ApiConfiguration(),
) {
    val currentTreeGrams: Int
        get() = totalCo2Grams % TreeStage.TREE_MATURITY_GRAMS

    val currentTreeStage: TreeStage
        get() = TreeStage.fromEnergyGrams(currentTreeGrams)

    val treeGrowthFraction: Float
        get() = (currentTreeGrams.toFloat() / TreeStage.TREE_MATURITY_GRAMS).coerceIn(0f, 1f)

    val treesPlantedCount: Int
        get() = redeemedRewards.count { it.catalogId == RewardCatalogId.PLANT_REAL_TREE }

    val dailyStepGoal: Int
        get() = 6_000

    val dailyStepProgress: Float
        get() = (todaySteps.toFloat() / dailyStepGoal).coerceIn(0f, 1f)

    val communityPoolFraction: Float
        get() = ((communityPoolGrams % 1_000_000).toFloat() / 1_000_000f).coerceIn(0f, 1f)
}

data class CelebrationBanner(
    val id: Long,
    val title: String,
    val subtitle: String,
    val isGold: Boolean = false,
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
    val activeTab: NasaraTab = NasaraTab.HOME,
    val activeTrackMode: TrackMode = TrackMode.WALK_BIKE,
    val walkSession: ActiveWalkSession = ActiveWalkSession(),
    val banner: CelebrationBanner? = null,
    val isBusy: Boolean = false,
    val chainIntegrityValid: Boolean = true,
    val selectedReward: RedeemedReward? = null,
    val pendingPhoto: PickedPhoto? = null,
    val photoPreviewSummary: String? = null,
    val suggestedPhotoHabit: HabitId = HabitId.WALK_OR_CYCLE,
    val exportedReportMessage: String? = null,
)
