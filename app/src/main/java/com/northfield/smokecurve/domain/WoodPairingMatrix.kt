package com.northfield.smokecurve.domain

enum class WoodProtein(val labelKey: String) {
    BRISKET("brisket"),
    PORK("pork"),
    RIBS("ribs"),
    POULTRY("poultry"),
    FISH("fish"),
}

enum class PairingMatch {
    IDEAL,
    BALANCED,
    OVERPOWERING,
}

data class SmokeWoodProfile(
    val id: String,
    val name: String,
    // 1..5
    val intensityLevel: Int,
    val burnRateNote: String,
    val flavorProfile: String,
    val recommendedBlend: String,
    val pairings: Map<WoodProtein, PairingMatch>,
)

object WoodPairingMatrix {
    val profiles: List<SmokeWoodProfile> = listOf(
        SmokeWoodProfile(
            id = "post_oak",
            name = "Post Oak",
            intensityLevel = 4,
            burnRateNote = "Steady hot coal bed",
            flavorProfile = "Clean earthy smoke, classic Central Texas beef bark",
            recommendedBlend = "100% Post Oak or 70% Oak / 30% Pecan",
            pairings = mapOf(
                WoodProtein.BRISKET to PairingMatch.IDEAL,
                WoodProtein.PORK to PairingMatch.IDEAL,
                WoodProtein.RIBS to PairingMatch.BALANCED,
                WoodProtein.POULTRY to PairingMatch.BALANCED,
                WoodProtein.FISH to PairingMatch.OVERPOWERING,
            ),
        ),
        SmokeWoodProfile(
            id = "hickory",
            name = "Hickory",
            intensityLevel = 5,
            burnRateNote = "Dense slow burn",
            flavorProfile = "Bold savory bacon-forward smoke; avoid dirty white smoke",
            recommendedBlend = "50% Hickory / 50% Apple or Cherry",
            pairings = mapOf(
                WoodProtein.BRISKET to PairingMatch.BALANCED,
                WoodProtein.PORK to PairingMatch.IDEAL,
                WoodProtein.RIBS to PairingMatch.IDEAL,
                WoodProtein.POULTRY to PairingMatch.OVERPOWERING,
                WoodProtein.FISH to PairingMatch.OVERPOWERING,
            ),
        ),
        SmokeWoodProfile(
            id = "mesquite",
            name = "Mesquite",
            intensityLevel = 5,
            burnRateNote = "Fast high heat",
            flavorProfile = "Sharp resinous Southwest char; best for short cooks or thin splits",
            recommendedBlend = "25% Mesquite / 75% Post Oak",
            pairings = mapOf(
                WoodProtein.BRISKET to PairingMatch.BALANCED,
                WoodProtein.PORK to PairingMatch.OVERPOWERING,
                WoodProtein.RIBS to PairingMatch.OVERPOWERING,
                WoodProtein.POULTRY to PairingMatch.OVERPOWERING,
                WoodProtein.FISH to PairingMatch.OVERPOWERING,
            ),
        ),
        SmokeWoodProfile(
            id = "pecan",
            name = "Pecan",
            intensityLevel = 3,
            burnRateNote = "Medium even coals",
            flavorProfile = "Nutty, subtly sweet cousin to hickory without harshness",
            recommendedBlend = "60% Pecan / 40% Cherry",
            pairings = mapOf(
                WoodProtein.BRISKET to PairingMatch.IDEAL,
                WoodProtein.PORK to PairingMatch.IDEAL,
                WoodProtein.RIBS to PairingMatch.IDEAL,
                WoodProtein.POULTRY to PairingMatch.IDEAL,
                WoodProtein.FISH to PairingMatch.BALANCED,
            ),
        ),
        SmokeWoodProfile(
            id = "cherry",
            name = "Cherry",
            intensityLevel = 2,
            burnRateNote = "Mild moderate burn",
            flavorProfile = "Fruity warmth with deep mahogany bark color on ribs and poultry",
            recommendedBlend = "50% Cherry / 50% Oak or Pecan",
            pairings = mapOf(
                WoodProtein.BRISKET to PairingMatch.BALANCED,
                WoodProtein.PORK to PairingMatch.IDEAL,
                WoodProtein.RIBS to PairingMatch.IDEAL,
                WoodProtein.POULTRY to PairingMatch.IDEAL,
                WoodProtein.FISH to PairingMatch.IDEAL,
            ),
        ),
        SmokeWoodProfile(
            id = "apple",
            name = "Apple",
            intensityLevel = 2,
            burnRateNote = "Cool steady embers",
            flavorProfile = "Crisp orchard sweetness ideal for pork ribs, bacon cure, and poultry",
            recommendedBlend = "70% Apple / 30% Hickory",
            pairings = mapOf(
                WoodProtein.BRISKET to PairingMatch.BALANCED,
                WoodProtein.PORK to PairingMatch.IDEAL,
                WoodProtein.RIBS to PairingMatch.IDEAL,
                WoodProtein.POULTRY to PairingMatch.IDEAL,
                WoodProtein.FISH to PairingMatch.IDEAL,
            ),
        ),
        SmokeWoodProfile(
            id = "alder",
            name = "Alder",
            intensityLevel = 1,
            burnRateNote = "Light clean burn",
            flavorProfile = "Delicate Pacific Northwest sweetness built for cured salmon and fowl",
            recommendedBlend = "100% Alder",
            pairings = mapOf(
                WoodProtein.BRISKET to PairingMatch.OVERPOWERING,
                WoodProtein.PORK to PairingMatch.BALANCED,
                WoodProtein.RIBS to PairingMatch.BALANCED,
                WoodProtein.POULTRY to PairingMatch.IDEAL,
                WoodProtein.FISH to PairingMatch.IDEAL,
            ),
        ),
    )

    fun filterForProtein(protein: WoodProtein): List<SmokeWoodProfile> {
        return profiles.sortedBy {
            when (it.pairings[protein]) {
                PairingMatch.IDEAL -> 0
                PairingMatch.BALANCED -> 1
                PairingMatch.OVERPOWERING, null -> 2
            }
        }
    }
}
