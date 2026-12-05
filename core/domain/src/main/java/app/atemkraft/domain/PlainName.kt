package app.atemkraft.domain

/**
 * Name einer eingebauten Übung ohne das Original in Klammern („Wechselatmung (Nadi Shodhana)“ → „Wechselatmung“,
 * „Feueratmung (Kapalabhati)“ → „Feueratmung“): für Orte, an denen der volle Name umbräche oder abgeschnitten würde (Kopf
 * des Ablaufs, Zeilen im Raum); die Tafel nennt ihn ganz. Eigene Muster und das Muster des Tages ([ExerciseIds.SAVED_PREFIX])
 * behalten ihren Namen, wie er gegeben wurde – auch mit Klammer.
 */
fun plainName(name: String, exerciseId: String): String {
    if (exerciseId.startsWith(ExerciseIds.SAVED_PREFIX) || !name.endsWith(")")) return name
    val open = name.lastIndexOf(" (")
    return if (open > 0) name.substring(0, open) else name
}
