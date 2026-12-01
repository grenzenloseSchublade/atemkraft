package app.atemkraft.domain

/**
 * Tageszeit für den Vorschlag im Raum (RN-1, adr-nachtrag §4): aus der Ortszeit des Geräts, ohne
 * Standort. Nichts davon wird gespeichert; der Vorschlag ist eine reine Funktion von Stunde und Inhalt.
 */
enum class Daypart {
    /** 5 bis vor 10 Uhr. */
    MORNING,

    /** 10 bis vor 17 Uhr. */
    DAY,

    /** 17 bis vor 22 Uhr. */
    EVENING,

    /** 22 bis vor 5 Uhr. */
    NIGHT,
}

/** Tageszeit zur Stunde [hour] (0…23, Ortszeit); Grenzen nach adr-nachtrag §4: 5, 10, 17, 22 Uhr. */
fun daypartOf(hour: Int): Daypart = when (hour.mod(HOURS_PER_DAY)) {
    in MORNING_FROM until DAY_FROM -> Daypart.MORNING
    in DAY_FROM until EVENING_FROM -> Daypart.DAY
    in EVENING_FROM until NIGHT_FROM -> Daypart.EVENING
    else -> Daypart.NIGHT
}

private const val HOURS_PER_DAY = 24
private const val MORNING_FROM = 5
private const val DAY_FROM = 10
private const val EVENING_FROM = 17
private const val NIGHT_FROM = 22
