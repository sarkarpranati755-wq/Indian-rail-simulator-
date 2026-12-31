package com.example.audio

import com.example.data.AnnouncementEvent
import com.example.data.AnnouncementKind
import com.example.data.RouteDefinition
import com.example.data.StationStop
import java.util.concurrent.atomic.AtomicLong

object AnnouncementScripts {
    private val seq = AtomicLong(1L)

    private fun spacedTrainNumber(number: String): String =
        number.toCharArray().joinToString(" ")

    fun welcome(route: RouteDefinition): AnnouncementEvent {
        val origin = route.stations.first()
        val dest = route.stations.last()
        val spokenNum = spacedTrainNumber(route.trainNumber)
        return AnnouncementEvent(
            id = seq.getAndIncrement(),
            headline = "${route.trainNumber} ${origin.code} → ${dest.code} • PF ${origin.platformNumber}",
            tickerText = "★ ${route.trainNumber} ${route.trainName.uppercase()} READY TO DEPART FROM PLATFORM ${origin.platformNumber} • RELEASE BRAKES & ADVANCE THROTTLE ★",
            englishScript = "May I have your attention please. Train number $spokenNum, ${route.trainName}, from ${origin.name} to ${dest.name}, is ready for departure from platform number ${origin.platformNumber}.",
            hindiScript = "यात्री कृपया ध्यान दें। गाड़ी संख्या $spokenNum, ${route.trainHindiName}, ${origin.hindiName} से ${dest.hindiName} जाने के लिए प्लेटफॉर्म संख्या ${origin.platformNumber} पर खड़ी है।",
            stationCode = origin.code,
            kind = AnnouncementKind.WELCOME,
        )
    }

    fun departure(route: RouteDefinition, station: StationStop): AnnouncementEvent {
        val next = route.stations.getOrNull(station.index + 1)
        val spokenNum = spacedTrainNumber(route.trainNumber)
        val nextEn = next?.let { " Next scheduled halt is ${it.name}." } ?: ""
        val nextHi = next?.let { " अगला ठहराव ${it.hindiName} है।" } ?: ""
        return AnnouncementEvent(
            id = seq.getAndIncrement(),
            headline = "DEPARTING ${station.code} • PF ${station.platformNumber}",
            tickerText = "★ ${route.trainNumber} ${route.trainName.uppercase()} DEPARTING ${station.name.uppercase()} • NEXT STOP: ${next?.name?.uppercase() ?: "TERMINUS"} ★",
            englishScript = "Attention please. Train number $spokenNum, ${route.trainName}, is departing from ${station.name}, platform number ${station.platformNumber}.$nextEn",
            hindiScript = "यात्री कृपया ध्यान दें। गाड़ी संख्या $spokenNum, ${route.trainHindiName}, ${station.hindiName} के प्लेटफॉर्म संख्या ${station.platformNumber} से प्रस्थान कर रही है।$nextHi",
            stationCode = station.code,
            kind = AnnouncementKind.DEPARTURE,
        )
    }

    fun approaching(route: RouteDefinition, station: StationStop): AnnouncementEvent {
        val spokenNum = spacedTrainNumber(route.trainNumber)
        return AnnouncementEvent(
            id = seq.getAndIncrement(),
            headline = "ARRIVING ${station.code} • PF ${station.platformNumber}",
            tickerText = "★ यात्री कृपया ध्यान दें • ${route.trainNumber} ${route.trainName.uppercase()} ARRIVING ON PLATFORM ${station.platformNumber} AT ${station.name.uppercase()} ★",
            englishScript = "May I have your attention please. Train number $spokenNum, ${route.trainName}, is arriving shortly on platform number ${station.platformNumber}, ${station.name}. Passengers are requested to stand behind the yellow line.",
            hindiScript = "यात्री कृपया ध्यान दें। गाड़ी संख्या $spokenNum, ${route.trainHindiName}, कुछ ही देर में प्लेटफॉर्म संख्या ${station.platformNumber}, ${station.hindiName} पर आ रही है।",
            stationCode = station.code,
            kind = AnnouncementKind.APPROACHING,
        )
    }

    fun platformArrival(route: RouteDefinition, station: StationStop): AnnouncementEvent {
        val spokenNum = spacedTrainNumber(route.trainNumber)
        val suffixEn = if (station.isTerminus) {
            " This is the final destination. Thank you for travelling with Indian Railways."
        } else {
            " Scheduled halt is ${station.dwellSeconds} seconds."
        }
        val suffixHi = if (station.isTerminus) {
            " यह इस गाड़ी का अंतिम गंतव्य है। भारतीय रेल में यात्रा करने के लिए धन्यवाद।"
        } else {
            " कृपया अपने सामान का ध्यान रखें।"
        }
        return AnnouncementEvent(
            id = seq.getAndIncrement(),
            headline = "AT ${station.name.uppercase()} • PF ${station.platformNumber}",
            tickerText = "★ ${station.name.uppercase()} (${station.code}) • PLATFORM ${station.platformNumber} • ${route.trainNumber} ${route.trainName.uppercase()} ★",
            englishScript = "Train number $spokenNum, ${route.trainName}, has arrived at ${station.name}, platform number ${station.platformNumber}.$suffixEn",
            hindiScript = "गाड़ी संख्या $spokenNum, ${route.trainHindiName}, ${station.hindiName} के प्लेटफॉर्म संख्या ${station.platformNumber} पर आ चुकी है।$suffixHi",
            stationCode = station.code,
            kind = AnnouncementKind.PLATFORM_ARRIVAL,
        )
    }

    fun cautionOrder(route: RouteDefinition, label: String, limitKmh: Int): AnnouncementEvent {
        return AnnouncementEvent(
            id = seq.getAndIncrement(),
            headline = "CAUTION ORDER • $label",
            tickerText = "⚠ PERMANENT SPEED RESTRICTION AHEAD: $label • REDUCE SPEED TO $limitKmh KM/H • APPLY DYNAMIC / AIR BRAKE ⚠",
            englishScript = "Caution order ahead. $label. Reduce speed to $limitKmh kilometers per hour.",
            hindiScript = "सावधानी आदेश। आगे गति सीमा $limitKmh किलोमीटर प्रति घंटा है।",
            stationCode = route.loco.code,
            kind = AnnouncementKind.CAUTION_ORDER,
        )
    }
}
