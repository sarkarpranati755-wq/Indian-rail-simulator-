package com.example.data

import com.example.R

object RailRoutesCatalog {

    private val wap7Intercity = LocomotiveSpec(
        id = "wap7_30540",
        name = "WAP-7 Electric",
        code = "30540 • KYN",
        type = LocoType.ELECTRIC_WAP7,
        powerKw = 4735f,         // ~6,350 HP
        maxTractiveKn = 323f,
        maxDynamicBrakeKn = 210f,
        maxServiceBrakeKn = 620f,
        maxSpeedKmh = 130f,
        locoMassTonnes = 123f,
        coachCount = 16,
        coachMassTonnes = 42f,   // LHB coach mass
        hasOhe = true,
    )

    private val vandeBharatEmu = LocomotiveSpec(
        id = "vb_22229",
        name = "Vande Bharat EMU",
        code = "SET-19 • CR",
        type = LocoType.VANDE_BHARAT_EMU,
        powerKw = 5800f,         // High distributed acceleration
        maxTractiveKn = 390f,
        maxDynamicBrakeKn = 280f,
        maxServiceBrakeKn = 720f,
        maxSpeedKmh = 160f,
        locoMassTonnes = 430f,   // Distributed 8-car trainset
        coachCount = 0,
        coachMassTonnes = 0f,
        hasOhe = true,
    )

    private val wap7Rajdhani = LocomotiveSpec(
        id = "wap7_37218",
        name = "WAP-7 Tejas",
        code = "37218 • BRC",
        type = LocoType.ELECTRIC_WAP7,
        powerKw = 4735f,
        maxTractiveKn = 323f,
        maxDynamicBrakeKn = 220f,
        maxServiceBrakeKn = 660f,
        maxSpeedKmh = 130f,
        locoMassTonnes = 123f,
        coachCount = 18,
        coachMassTonnes = 43f,
        hasOhe = true,
    )

    val routes: List<RouteDefinition> = listOf(
        RouteDefinition(
            id = "bhor_ghat",
            trainNumber = "12127",
            trainName = "Mumbai - Pune Intercity Express",
            trainHindiName = "मुंबई - पुणे इंटरसिटी एक्सप्रेस",
            title = "Mumbai → Pune",
            subtitle = "Bhor Ghat 1:37 climb through misty Sahyadris",
            zone = "Central Railway",
            difficulty = "Ghat Challenge",
            defaultWeather = WeatherCondition.MONSOON,
            thumbnailRes = R.drawable.img_route_bhor_ghat,
            loco = wap7Intercity,
            totalDistanceM = 5800f,
            displayTotalKm = 192,
            stations = listOf(
                StationStop(0, "Mumbai CSMT", "छत्रपति शिवाजी महाराज टर्मिनस", "CSMT", 9, 0f, 0, 0),
                StationStop(1, "Kalyan Jn", "कल्याण जंक्शन", "KYN", 4, 1500f, 95, 10),
                StationStop(2, "Karjat Jn", "कर्जत जंक्शन", "KJT", 2, 2900f, 180, 12),
                StationStop(3, "Lonavala", "लोनावला", "LNL", 1, 4450f, 295, 12),
                StationStop(4, "Pune Jn", "पुणे जंक्शन", "PUNE", 3, 5800f, 385, 0, isTerminus = true),
            ),
            gradients = listOf(
                GradientSegment(0f, 2900f, 0.0f, "LEVEL"),
                GradientSegment(2900f, 3600f, 2.7f, "1:37 ▲"),
                GradientSegment(3600f, 4300f, 2.0f, "1:50 ▲"),
                GradientSegment(4300f, 4700f, 0.0f, "LEVEL"),
                GradientSegment(4700f, 5800f, -1.1f, "1:90 ▼"),
            ),
            speedLimits = listOf(
                SpeedLimitSegment(0f, 450f, 65f, "C/65"),
                SpeedLimitSegment(450f, 2700f, 110f),
                SpeedLimitSegment(2700f, 4400f, 65f, "GHAT 65"),
                SpeedLimitSegment(4400f, 5800f, 100f),
            ),
            terrain = listOf(
                TerrainSegment(0f, 2600f, TerrainFeature.PLAINS),
                TerrainSegment(2600f, 3300f, TerrainFeature.GHAT_CLIFF),
                TerrainSegment(3300f, 3580f, TerrainFeature.TUNNEL),
                TerrainSegment(3580f, 4050f, TerrainFeature.VIADUCT),
                TerrainSegment(4050f, 4320f, TerrainFeature.TUNNEL),
                TerrainSegment(4320f, 5800f, TerrainFeature.GHAT_CLIFF),
            ),
        ),
        RouteDefinition(
            id = "konkan_vb",
            trainNumber = "22229",
            trainName = "Konkan Vande Bharat Express",
            trainHindiName = "कोंकण वंदे भारत एक्सप्रेस",
            title = "Ratnagiri → Madgaon",
            subtitle = "Coastal river viaducts and long tunnels at dawn",
            zone = "Konkan Railway",
            difficulty = "High Grip",
            defaultWeather = WeatherCondition.CLEAR,
            thumbnailRes = R.drawable.img_route_konkan,
            loco = vandeBharatEmu,
            totalDistanceM = 5400f,
            displayTotalKm = 236,
            stations = listOf(
                StationStop(0, "Ratnagiri", "रत्नागिरी", "RN", 1, 0f, 0, 0),
                StationStop(1, "Kankavli", "कणकवली", "KKW", 2, 1850f, 95, 10),
                StationStop(2, "Kudal", "कुडाल", "KUDL", 1, 3650f, 190, 10),
                StationStop(3, "Madgaon Jn", "मडगांव जंक्शन", "MAO", 3, 5400f, 290, 0, isTerminus = true),
            ),
            gradients = listOf(
                GradientSegment(0f, 1100f, 0.3f, "1:330 ▲"),
                GradientSegment(1100f, 2000f, -0.5f, "1:200 ▼"),
                GradientSegment(2000f, 3200f, 0.8f, "1:125 ▲"),
                GradientSegment(3200f, 4300f, -0.6f, "1:165 ▼"),
                GradientSegment(4300f, 5400f, 0.0f, "LEVEL"),
            ),
            speedLimits = listOf(
                SpeedLimitSegment(0f, 300f, 75f),
                SpeedLimitSegment(300f, 2400f, 120f),
                SpeedLimitSegment(2400f, 2850f, 80f, "TUNNEL 80"),
                SpeedLimitSegment(2850f, 5400f, 120f),
            ),
            terrain = listOf(
                TerrainSegment(0f, 700f, TerrainFeature.PLAINS),
                TerrainSegment(700f, 1200f, TerrainFeature.VIADUCT),
                TerrainSegment(1200f, 1600f, TerrainFeature.GHAT_CLIFF),
                TerrainSegment(1600f, 2400f, TerrainFeature.PLAINS),
                TerrainSegment(2400f, 2780f, TerrainFeature.TUNNEL),
                TerrainSegment(2780f, 3350f, TerrainFeature.VIADUCT),
                TerrainSegment(3350f, 5400f, TerrainFeature.PLAINS),
            ),
        ),
        RouteDefinition(
            id = "western_rajdhani",
            trainNumber = "12951",
            trainName = "Tejas Rajdhani Express",
            trainHindiName = "तेजस राजधानी एक्सप्रेस",
            title = "Surat → Vadodara",
            subtitle = "Iconic 130 km/h high-speed electrified mainline",
            zone = "Western Railway",
            difficulty = "Express Pace",
            defaultWeather = WeatherCondition.DUSK,
            thumbnailRes = R.drawable.img_route_mainline,
            loco = wap7Rajdhani,
            totalDistanceM = 5600f,
            displayTotalKm = 129,
            stations = listOf(
                StationStop(0, "Surat", "सूरत", "ST", 1, 0f, 0, 0),
                StationStop(1, "Bharuch Jn", "भरूच जंक्शन", "BH", 3, 1950f, 95, 10),
                StationStop(2, "Miyagam Karjan", "मियागाम कर्जन", "MYG", 2, 3750f, 185, 10),
                StationStop(3, "Vadodara Jn", "वडोदरा जंक्शन", "BRC", 1, 5600f, 280, 0, isTerminus = true),
            ),
            gradients = listOf(
                GradientSegment(0f, 5600f, 0.0f, "LEVEL"),
            ),
            speedLimits = listOf(
                SpeedLimitSegment(0f, 350f, 75f),
                SpeedLimitSegment(350f, 1750f, 130f),
                SpeedLimitSegment(1750f, 2150f, 95f, "BRIDGE 95"),
                SpeedLimitSegment(2150f, 5600f, 130f),
            ),
            terrain = listOf(
                TerrainSegment(0f, 1700f, TerrainFeature.PLAINS),
                TerrainSegment(1700f, 2150f, TerrainFeature.VIADUCT),
                TerrainSegment(2150f, 5600f, TerrainFeature.PLAINS),
            ),
        ),
    )

    fun getRoute(id: String): RouteDefinition = routes.firstOrNull { it.id == id } ?: routes.first()
}
