package com.nasara.app.domain

data class SpeciesSpec(
    val speciesName: String,
    val commonName: String,
    val regionName: String,
    val coordinates: String,
    val annualCaptureKg: Int,
    val kenteMotifName: String,
)

/**
 * Curated reforestation species grounded in real African & coastal restoration corridors.
 * Used when graduating a 5,000 g living tree in local mode or as metadata enrichment.
 */
object TreeSpeciesCatalog {
    val species: List<SpeciesSpec> = listOf(
        SpeciesSpec(
            speciesName = "Faidherbia albida",
            commonName = "Sahel Acacia",
            regionName = "Kano & Sahel Green Belt, Nigeria",
            coordinates = "12.0022° N, 8.5920° E",
            annualCaptureKg = 34,
            kenteMotifName = "Adwinasa",
        ),
        SpeciesSpec(
            speciesName = "Vitellaria paradoxa",
            commonName = "West African Shea",
            regionName = "Northern Savanna Corridor, Ghana",
            coordinates = "9.4034° N, 0.8424° W",
            annualCaptureKg = 28,
            kenteMotifName = "Sika Futuro",
        ),
        SpeciesSpec(
            speciesName = "Rhizophora racemosa",
            commonName = "Coastal Mangrove",
            regionName = "Cross River & Niger Delta Estuary",
            coordinates = "4.9517° N, 8.3220° E",
            annualCaptureKg = 46,
            kenteMotifName = "Bibrise",
        ),
        SpeciesSpec(
            speciesName = "Acacia senegal",
            commonName = "Gum Arabic Acacia",
            regionName = "Rift Valley Watershed, Kenya",
            coordinates = "0.2827° S, 36.0667° E",
            annualCaptureKg = 26,
            kenteMotifName = "Nkyinkyim",
        ),
        SpeciesSpec(
            speciesName = "Khaya senegalensis",
            commonName = "African Mahogany",
            regionName = "Kigali Hills Agroforestry, Rwanda",
            coordinates = "1.9441° S, 30.0619° E",
            annualCaptureKg = 40,
            kenteMotifName = "Ahaban",
        ),
        SpeciesSpec(
            speciesName = "Adansonia digitata",
            commonName = "Heritage Baobab",
            regionName = "Senegal Great Green Wall",
            coordinates = "15.3982° N, 15.1060° W",
            annualCaptureKg = 52,
            kenteMotifName = "Fitaa",
        ),
    )

    fun nextSpeciesForIndex(treeIndex: Int): SpeciesSpec =
        species[treeIndex.mod(species.size)]
}
