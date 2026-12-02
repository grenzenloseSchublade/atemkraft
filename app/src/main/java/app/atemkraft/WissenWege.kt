package app.atemkraft

import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.toRoute
import app.atemkraft.domain.BodyLayer
import app.atemkraft.domain.BodyRegion
import app.atemkraft.ui.editor.EditorBack
import app.atemkraft.ui.tafel.TafelBack
import app.atemkraft.ui.uebungen.UebungenOrder
import app.atemkraft.ui.wissen.BegriffeActions
import app.atemkraft.ui.wissen.KoerperActions
import app.atemkraft.ui.wissen.KoerperViewModel
import app.atemkraft.ui.wissen.LehreActions
import app.atemkraft.ui.wissen.WissenActions
import app.atemkraft.ui.wissen.WissenBack

// Wege von Wissen, Körper, Yoga-Lehre und Begriffen (Scheibe 6, RN-7 bis RN-10, RN-38, RN-56), aus der Schale ausgelagert wie AtemraumWege.kt. Tiefe ≤ 2
// (navigation N2): Wissen ist Ebene 1, Körper, Yoga-Lehre und Begriffe Ebene 2. Läge eine Lese-Seite auf Ebene 3, tritt
// sie an die Stelle der obersten Seite ([openReading]); eine Übung aus einer Lese-Seite tritt an deren Stelle
// ([openFromReading]). Blätter (Zonen-Blatt, Studienlage) zählen nicht. Wege nur aus dem aktiven Ziel ([resumed]).

/**
 * Was Wissen auslöst (RN-7): Körper, Energetik und „Der Körper beim Atmen“ als Lese-Seiten ([openReading]); Atemform,
 * Anlass und A–Z führen zu „Alle Übungen“ an Stelle von Wissen ([listFromWissen], Ebene 1). Yoga-Lehre und Begriffe sind
 * Lese-Seiten.
 */
internal fun wissenActions(nav: NavHostController, entry: NavBackStackEntry, back: WissenBack): WissenActions {
    fun read(route: (WissenBack) -> Any) {
        if (entry.resumed()) nav.openReading(route)
    }
    fun list(anlass: String? = null, order: String? = null) {
        if (entry.resumed()) nav.listFromWissen(back, anlass, order)
    }
    return WissenActions(
        onBack = { if (entry.resumed()) nav.popBackStack() },
        onBody = { read { KoerperRoute(back = it.name) } },
        onShape = { list(order = UebungenOrder.SHAPE.name) },
        onAnlass = { list() },
        onAz = { list(order = UebungenOrder.AZ.name) },
        onYoga = { read { LehreRoute(back = it.name) } },
        onEnergetics = { read { KoerperRoute(layer = BodyLayer.ENERGETICS.name, back = it.name) } },
        onTerms = { read { BegriffeRoute(back = it.name) } },
        onBreathingBody = { read { KoerperRoute(region = BodyRegion.CHEST_DIAPHRAGM.name, detail = true, back = it.name) } },
    )
}

/**
 * Was der Körper auslöst (RN-8 bis RN-10): Zone, Schicht und Blatt im ViewModel ([vm]); eine Übung („Setzt hier an“,
 * auch aus dem Zonen-Blatt, „Üben: Nadi Shodhana“) tritt an die Stelle des Körpers ([openFromReading]); „Mehr in der
 * Yoga-Lehre ›“ öffnet die Yoga-Lehre ([openReading]).
 */
internal fun koerperActions(vm: KoerperViewModel, nav: NavHostController, entry: NavBackStackEntry): KoerperActions = KoerperActions(
    onBack = { if (entry.resumed()) nav.popBackStack() },
    onRegion = vm::selectRegion,
    onLayer = vm::selectLayer,
    onSheet = vm::setSheet,
    // Nach dem Schließen des Blatts (closeThen) ist der Körper wieder oben: nur dann.
    onExercise = { id, name -> if (nav.currentBackStackEntry == entry) nav.openFromReading(entry, id, name) },
    onLore = { if (entry.resumed()) nav.openReading { LehreRoute(back = it.name) } },
)

/**
 * Was die Yoga-Lehre auslöst (RN-38): Eine Übung („Üben ›“, „Üben mit“, Zeitstrahl) tritt an die Stelle der Lehre
 * ([openFromReading]); das Muster des Tages öffnet das Blatt über der Lehre ([onDaily]); Energetik und Begriffe sind
 * Lese-Seiten ([openReading]).
 */
internal fun lehreActions(nav: NavHostController, entry: NavBackStackEntry, onDaily: () -> Unit): LehreActions = LehreActions(
    onBack = { if (entry.resumed()) nav.popBackStack() },
    onExercise = { id, name -> if (entry.resumed()) nav.openFromReading(entry, id, name) },
    onDaily = { if (entry.resumed()) onDaily() },
    onEnergetics = { if (entry.resumed()) nav.openReading { KoerperRoute(layer = BodyLayer.ENERGETICS.name, back = it.name) } },
    onTerms = { if (entry.resumed()) nav.openReading { BegriffeRoute(back = it.name) } },
)

/**
 * Was die Begriffe auslösen (RN-56): „<Übung> üben ›“ tritt an die Stelle der Begriffe ([openFromReading]); „Im Körper
 * zeigen ›“ und „Mehr in der Yoga-Lehre ›“ öffnen Lese-Seiten ([openReading], Tiefe ≤ 2).
 */
internal fun begriffeActions(nav: NavHostController, entry: NavBackStackEntry): BegriffeActions = BegriffeActions(
    onBack = { if (entry.resumed()) nav.popBackStack() },
    onExercise = { id, name -> if (entry.resumed()) nav.openFromReading(entry, id, name) },
    onBody = { layer -> if (entry.resumed()) nav.openReading { KoerperRoute(layer = layer.name, back = it.name) } },
    onLore = { if (entry.resumed()) nav.openReading { LehreRoute(back = it.name) } },
)

/**
 * „Unter der Form ›“ im Blatt Muster des Tages über der Yoga-Lehre: Die Tafel tritt an die Stelle der Lehre (wie jede Übung
 * aus ihr); liegt die Lehre nicht oben, kommt sie wie aus dem Raum.
 */
internal fun NavHostController.openFromLore(exerciseId: String, title: String?) {
    val lore = currentBackStackEntry?.takeIf { it.destination.hasRoute<LehreRoute>() }
    if (lore != null) openFromReading(lore, exerciseId, title) else openTafel(exerciseId, TafelBack.ROOM.name, title)
}

/**
 * „Selbst anpassen“ im Blatt Muster des Tages über der Yoga-Lehre: Der Editor tritt an die Stelle der Lehre (Tiefe ≤ 2), sein
 * Zurück nennt die Seite darunter ([route] bekommt Herkunft und Namen der Tafel). Liegt schon ein Editor im Stapel oder die
 * Lehre nicht oben, öffnet er wie sonst ([openEditor]).
 */
internal fun NavHostController.openEditorFromLore(route: (EditorBack, String?) -> EditorRoute) {
    val top = currentBackStackEntry
    if (top == null || !top.destination.hasRoute<LehreRoute>() || entryOf<EditorRoute>() != null) {
        openEditor(route(EditorBack.ROOM, null))
        return
    }
    val under = previousBackStackEntry?.destination
    val back = when {
        under == null -> EditorBack.ROOM
        under.hasRoute<UebungenRoute>() -> EditorBack.LIST
        under.hasRoute<MeinsRoute>() -> EditorBack.MINE
        under.hasRoute<TafelRoute>() -> EditorBack.PLATE
        under.hasRoute<WissenRoute>() -> EditorBack.KNOWLEDGE
        else -> EditorBack.ROOM
    }
    val title = previousBackStackEntry?.takeIf { back == EditorBack.PLATE }?.toRoute<TafelRoute>()?.title
    navigate(route(back, title)) { popUpTo(top.destination.id) { inclusive = true } }
}

/**
 * Öffnet eine Lese-Seite ([route] bekommt, wie ihr Zurück heißt). Liegen schon zwei Seiten über dem Raum (unter der obersten
 * liegt nicht der Raum), tritt sie an die Stelle der obersten, und Zurück nennt die Seite darunter; sonst kommt sie obenauf
 * und Zurück nennt die oberste. Ein Editor wird nie ersetzt (sein Entwurf ginge mit ihm, F-01).
 */
internal fun NavHostController.openReading(route: (WissenBack) -> Any) {
    val top = currentBackStackEntry ?: return
    val under = previousBackStackEntry
    if (under != null && !under.destination.hasRoute<RaumRoute>() && !top.destination.hasRoute<EditorRoute>()) {
        navigate(route(wissenBackOf(under))) { popUpTo(top.destination.id) { inclusive = true } }
    } else {
        navigate(route(wissenBackOf(top)))
    }
}

/**
 * Öffnet die Tafel von [exerciseId] aus der Lese-Seite [entry]: Liegt schon eine Tafel im Stapel (und kein Editor), ersetzt
 * die neue sie samt allem darüber ([openTafel], keine Tafel-Ketten); sonst tritt sie an die Stelle der Lese-Seite, und
 * Zurück nennt die Seite darunter (Wissen, „Alle Übungen“, Meins …).
 */
internal fun NavHostController.openFromReading(entry: NavBackStackEntry, exerciseId: String, title: String?) {
    if (hasTafel() && entryOf<EditorRoute>() == null) {
        openTafel(exerciseId, TafelBack.ROOM.name, title)
        return
    }
    // Die Lese-Seite liegt oben (die Aufrufer prüfen es): Darunter liegt der vorige Eintrag.
    val under = previousBackStackEntry.takeIf { currentBackStackEntry == entry }
    navigate(TafelRoute(exerciseId, tafelBackFor(under).name, title)) { popUpTo(entry.destination.id) { inclusive = true } }
}

/**
 * „Alle Übungen“ aus Wissen ([order], [anlass]): Liegt die Liste schon im Stapel, ersetzt die neue sie (gleicher Zurück-Weg,
 * wie [toList]); sonst ist sie Ebene 1 (navigation §3) und tritt an die Stelle von allem über dem Raum – aus „Mehr“
 * ([back]) öffnet Zurück Mehr wieder (NF6).
 */
internal fun NavHostController.listFromWissen(back: WissenBack, anlass: String?, order: String?) {
    val list = entryOf<UebungenRoute>()
    if (list != null) {
        val fromMore = list.toRoute<UebungenRoute>().fromMore
        navigate(UebungenRoute(fromMore = fromMore, anlass = anlass, order = order)) { popUpTo<UebungenRoute> { inclusive = true } }
    } else {
        navigate(UebungenRoute(fromMore = back == WissenBack.MORE, anlass = anlass, order = order)) { popUpTo<RaumRoute> { inclusive = false } }
    }
}

/** Wie Zurück einer Lese-Seite heißt, die über [entry] liegt. */
private fun wissenBackOf(entry: NavBackStackEntry): WissenBack {
    val destination = entry.destination
    return when {
        destination.hasRoute<WissenRoute>() -> WissenBack.WISSEN
        destination.hasRoute<TafelRoute>() -> WissenBack.PLATE
        destination.hasRoute<UebungenRoute>() -> WissenBack.LIST
        destination.hasRoute<MeinsRoute>() -> WissenBack.MINE
        destination.hasRoute<LogbuchRoute>() -> WissenBack.LOG
        destination.hasRoute<EditorRoute>() -> WissenBack.EDITOR
        else -> WissenBack.ROOM
    }
}

/** Wie Zurück einer Tafel heißt, die über [entry] liegt (Wissen, „Alle Übungen“, Meins, Logbuch; sonst der Raum). */
private fun tafelBackFor(entry: NavBackStackEntry?): TafelBack {
    val destination = entry?.destination ?: return TafelBack.ROOM
    return when {
        destination.hasRoute<WissenRoute>() -> TafelBack.KNOWLEDGE
        destination.hasRoute<UebungenRoute>() -> TafelBack.LIST
        destination.hasRoute<MeinsRoute>() -> TafelBack.MINE
        destination.hasRoute<LogbuchRoute>() -> TafelBack.LOG
        else -> TafelBack.ROOM
    }
}
