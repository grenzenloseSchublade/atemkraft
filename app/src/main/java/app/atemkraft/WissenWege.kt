package app.atemkraft

import android.os.SystemClock
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.toRoute
import app.atemkraft.domain.BodyLayer
import app.atemkraft.domain.BodyRegion
import app.atemkraft.ui.editor.EditorBack
import app.atemkraft.ui.tafel.TafelBack
import app.atemkraft.ui.wissen.BegriffeActions
import app.atemkraft.ui.wissen.KoerperActions
import app.atemkraft.ui.wissen.KoerperViewModel
import app.atemkraft.ui.wissen.LehreActions
import app.atemkraft.ui.wissen.WissenActions
import app.atemkraft.ui.wissen.WissenBack
import app.atemkraft.ui.wissen.lehreChapter
import java.util.concurrent.atomic.AtomicLong

// Wege von Wissen, Körper, Yoga-Lehre und Begriffen (Scheibe 6, RN-7 bis RN-10, RN-38, RN-56), aus der Schale ausgelagert wie
// AtemraumWege.kt. Lese-Pfad (navigation N2, 2026-12-04; Eigentümer 2026-12-03: „Zurück beendet direkt, und man findet die
// Stelle nie wieder“): Lese-Seiten legen sich obenauf, Zurück führt Schritt für Schritt dorthin, woher man kam, an die
// Lesestelle. Jede Lese-Seite liegt höchstens einmal im Stapel ([openReading]): Ein Verweis auf eine schon offene führt zu ihr
// zurück – außer die Yoga-Lehre liegt dazwischen: Die räumt kein Verweis ab, die Seite kommt dann ein zweites Mal obenauf
// ([loreAbove], Prüfung 2026-12-04). Die Yoga-Lehre ist ihr Inhalt und darüber höchstens ein Kapitel ([openLore]). Eine Übung aus einer Lese-Seite öffnet
// die Kurz-Tafel als Blatt über ihr, „Ganze Tafel ›“ legt die Tafel obenauf ([openPlateOver]). Blätter (Kurz-Tafel,
// Zonen-Blatt, Studienlage) zählen nicht. Wege nur aus dem aktiven Ziel ([resumed]).

/**
 * Was Wissen auslöst (RN-7): Körper, Energetik und „Der Körper beim Atmen“ als Lese-Seiten ([openReading]); die Yoga-Lehre
 * und „Weiterlesen: <Kapitel> ›“ ([openLore]); „Alle Übungen ›“ am Ende führt zu „Alle Übungen“ an Stelle von Wissen
 * ([listFromWissen], Ebene 1).
 */
internal fun wissenActions(nav: NavHostController, entry: NavBackStackEntry, back: WissenBack, drafts: EditorDrafts): WissenActions {
    fun read(route: (WissenBack) -> Any) {
        if (entry.resumed()) nav.openReading(drafts, route)
    }
    return WissenActions(
        onBack = { if (entry.resumed()) nav.popBackStack() },
        onBody = { read { KoerperRoute(back = it.name) } },
        onAll = { if (entry.resumed()) nav.listFromWissen(back, anlass = null, order = null, drafts) },
        onYoga = { if (entry.resumed()) nav.openLore(drafts) },
        onLoreChapter = { chapter -> if (entry.resumed()) nav.openLore(drafts, chapter) },
        onEnergetics = { read { KoerperRoute(layer = BodyLayer.ENERGETICS.name, back = it.name) } },
        onTerms = { read { BegriffeRoute(back = it.name) } },
        onBreathingBody = { read { KoerperRoute(region = BodyRegion.CHEST_DIAPHRAGM.name, detail = true, back = it.name) } },
    )
}

/**
 * Was der Körper auslöst (RN-8 bis RN-10): Zone, Schicht und Blatt im ViewModel ([vm]); eine Übung („Setzt hier an“,
 * auch aus dem Zonen-Blatt, „Üben: Nadi Shodhana“) öffnet die Kurz-Tafel über dem Körper ([onPeek]); „Mehr in der
 * Yoga-Lehre ›“ öffnet die Yoga-Lehre ([openLore]).
 */
internal fun koerperActions(
    vm: KoerperViewModel,
    nav: NavHostController,
    entry: NavBackStackEntry,
    drafts: EditorDrafts,
    onPeek: (NavBackStackEntry, String, String?) -> Unit,
): KoerperActions = KoerperActions(
    onBack = { if (entry.resumed()) nav.popBackStack() },
    onRegion = vm::selectRegion,
    onLayer = vm::selectLayer,
    onSheet = vm::setSheet,
    // Nach dem Schließen des Zonen-Blatts (closeThen) ist der Körper wieder oben: nur dann (keine Schicht auf einer Schicht).
    onExercise = { id, name -> if (nav.currentBackStackEntry == entry) onPeek(entry, id, name) },
    onLore = { if (entry.resumed()) nav.openLore(drafts) },
)

/**
 * Was die Yoga-Lehre auslöst, ihr Inhalt wie jedes Kapitel ([entry], RN-38): Ein Kapitel kommt aus dem Inhalt obenauf, aus
 * einem Kapitel („Nächstes Kapitel ›“, Sprung des Zeitstrahls) tritt es an dessen Stelle ([openChapter]). Eine Übung („Üben ›“,
 * „Üben mit“, Zeitstrahl) öffnet die Kurz-Tafel über der Seite ([onPeek], die Lesestelle bleibt); das Muster des Tages das
 * Blatt über ihr ([onDaily]); Energetik und Begriffe sind Lese-Seiten ([openReading]).
 */
internal fun lehreActions(
    nav: NavHostController,
    entry: NavBackStackEntry,
    drafts: EditorDrafts,
    onDaily: () -> Unit,
    onPeek: (NavBackStackEntry, String, String?) -> Unit,
): LehreActions = LehreActions(
    onBack = { if (entry.resumed()) nav.popBackStack() },
    onChapter = { chapter -> if (entry.resumed()) nav.openChapter(entry, chapter) },
    onExercise = { id, name -> if (entry.resumed()) onPeek(entry, id, name) },
    onDaily = { if (entry.resumed()) onDaily() },
    onEnergetics = { if (entry.resumed()) nav.openReading(drafts) { KoerperRoute(layer = BodyLayer.ENERGETICS.name, back = it.name) } },
    onTerms = { if (entry.resumed()) nav.openReading(drafts) { BegriffeRoute(back = it.name) } },
)

/**
 * Was die Begriffe auslösen (RN-56): „<Übung> üben ›“ öffnet die Kurz-Tafel über den Begriffen ([onPeek]); „Im Körper
 * zeigen ›“ und „Mehr in der Yoga-Lehre ›“ öffnen Lese-Seiten ([openReading], [openLore]).
 */
internal fun begriffeActions(
    nav: NavHostController,
    entry: NavBackStackEntry,
    drafts: EditorDrafts,
    onPeek: (NavBackStackEntry, String, String?) -> Unit,
): BegriffeActions = BegriffeActions(
    onBack = { if (entry.resumed()) nav.popBackStack() },
    onExercise = { id, name -> if (entry.resumed()) onPeek(entry, id, name) },
    onBody = { layer -> if (entry.resumed()) nav.openReading(drafts) { KoerperRoute(layer = layer.name, back = it.name) } },
    onLore = { if (entry.resumed()) nav.openLore(drafts) },
)

/**
 * Öffnet die Yoga-Lehre: ohne [chapter] ihren Inhalt, mit [chapter] (und [focus], einer Muster-Karte) dieses Kapitel über
 * dem Inhalt – Zurück führt Kapitel › Inhalt › woher man kam. Liegt schon ein Kapitel im Stapel und ist kein bestimmtes
 * gefragt (oder genau dieses, ohne Sprung), führt der Weg zu ihm zurück, an seine Lesestelle. Sonst kommt der Inhalt obenauf
 * bzw. der Weg führt zum offenen Inhalt zurück ([openReading]); das Kapitel darüber geht dann, seine Lesestelle bleibt in
 * `LehreReading`.
 */
internal fun NavHostController.openLore(drafts: EditorDrafts, chapter: String? = null, focus: String? = null) {
    val wanted = chapter?.let(::lehreChapter)
    val open = entryOf<LehreKapitelRoute>()
    if (open != null && focus == null && (wanted == null || open.toRoute<LehreKapitelRoute>().chapter == wanted)) {
        popKeepingDraft(drafts) { popBackStack(open.destination.id, inclusive = false) }
        return
    }
    openReading(drafts) { LehreRoute(back = it.name) }
    if (wanted != null) navigate(LehreKapitelRoute(wanted, focus))
}

/**
 * Ein Kapitel aus [from]: aus dem Inhalt obenauf; aus einem Kapitel an dessen Stelle (höchstens ein Kapitel im Stapel, Zurück
 * führt immer zum Inhalt; die Lesestelle des alten bleibt in `LehreReading`).
 */
internal fun NavHostController.openChapter(from: NavBackStackEntry, chapter: String) {
    val route = LehreKapitelRoute(lehreChapter(chapter))
    if (from.destination.hasRoute<LehreKapitelRoute>()) navigate(route) { popUpTo(from.destination.id) { inclusive = true } } else navigate(route)
}

/**
 * „Unter der Form ›“ im Blatt Muster des Tages über der Yoga-Lehre: die Tafel obenauf, Zurück an die Lesestelle
 * ([openPlateOver]); liegt die Lehre nicht oben, kommt sie wie aus dem Raum.
 */
internal fun NavHostController.openFromLore(drafts: EditorDrafts, exerciseId: String, title: String?) {
    val lore = currentBackStackEntry?.takeIf { it.isLore() }
    if (lore != null) openPlateOver(drafts, lore, exerciseId, title) else openTafel(exerciseId, TafelBack.ROOM.name, title)
}

/**
 * „Selbst anpassen“ im Blatt Muster des Tages über der Yoga-Lehre: Der Editor legt sich obenauf, Zurück heißt „Zurück zur
 * Yoga-Lehre“ und führt an die Lesestelle. Liegt schon ein Editor im Stapel oder die Lehre nicht oben, öffnet er wie sonst
 * ([openEditor]).
 */
internal fun NavHostController.openEditorFromLore(route: (EditorBack, String?) -> EditorRoute) {
    val top = currentBackStackEntry
    if (top == null || !top.isLore() || entryOf<EditorRoute>() != null) {
        openEditor(route(EditorBack.ROOM, null))
        return
    }
    navigate(route(EditorBack.LORE, null))
}

/**
 * Öffnet eine Lese-Seite (Wissen, Körper, Yoga-Lehre, Begriffe; [route] bekommt, wie ihr Zurück heißt). Lese-Pfad: Sie kommt
 * obenauf, Zurück nennt die Seite darunter. Liegt dieselbe Seite schon im Stapel, führt der Weg zu ihr zurück (was darüber
 * liegt, geht; ihre Lesestelle bleibt); der Körper zeigt dann die gefragte Schicht und Zone ([KoerperWish]). Liegt der Begriff
 * dort mit anderem Ziel, tritt die neue an ihre Stelle. So liegt jede Lese-Seite höchstens einmal im Stapel, und der Weg bleibt
 * kurz – nur die Yoga-Lehre räumt kein Verweis ab: Liegt sie über der gefundenen Seite, kommt die Seite ein zweites Mal obenauf
 * ([loreAbove]; Eigentümer 2026-12-03: „Zurück beendet direkt, und man findet die Stelle nie wieder“). Geht dabei ein Editor mit
 * ungespeichertem Entwurf mit (er lag über der Seite), wartet der Entwurf auf die Nachfrage „Muster speichern?“ ([drafts], F-01).
 */
internal fun NavHostController.openReading(drafts: EditorDrafts, route: (WissenBack) -> Any) {
    val top = currentBackStackEntry ?: return
    val target = route(wissenBackOf(top))
    val existing = readingEntryOf(target)
    when {
        existing == null || loreAbove(existing) -> navigate(target)

        target is KoerperRoute -> popKeepingDraft(drafts) {
            popBackStack(existing.destination.id, inclusive = false)
            // Der vorhandene Körper zeigt, was gefragt ist (Schicht, Zone, Blatt) – nicht, was er zuletzt zeigte.
            existing.savedStateHandle[KoerperWish.KEY] = KoerperWish.of(target)
        }

        sameReading(existing, target) -> popKeepingDraft(drafts) { popBackStack(existing.destination.id, inclusive = false) }

        else -> popKeepingDraft(drafts) {
            popBackStack(existing.destination.id, inclusive = true)
            navigate(route(wissenBackOf(currentBackStackEntry ?: return@popKeepingDraft)))
        }
    }
}

/**
 * „Ganze Tafel ›“ der Kurz-Tafel über [over] (und „Unter der Form ›“ im Muster des Tages über der Lehre): Über einer Tafel
 * („Siehe auch“) ersetzt die neue sie (keine Tafel-Ketten, [openTafel]). Über einer Lese-Seite oder dem Editor legt sich die
 * Tafel obenauf, Zurück führt dorthin an die Lesestelle (2026-12-04, Vorgabe nach Empfehlung, S-70); zeigt die oberste Tafel
 * im Stapel schon diese Übung, führt der Weg zu ihr zurück (ein Editor dazwischen wie in [openReading], [drafts]).
 */
internal fun NavHostController.openPlateOver(drafts: EditorDrafts, over: NavBackStackEntry, exerciseId: String, title: String?) {
    if (over.destination.hasRoute<TafelRoute>()) {
        openTafel(exerciseId, TafelBack.ROOM.name, title)
        return
    }
    // Eine Tafel unter der Yoga-Lehre bleibt, wo sie ist: Zurück führt erst an die Lesestelle (Prüfung 2026-12-04).
    val same = entryOf<TafelRoute>()?.takeIf { it.toRoute<TafelRoute>().exerciseId == exerciseId && !loreAbove(it) }
    if (same != null) {
        popKeepingDraft(drafts) { popBackStack(same.destination.id, inclusive = false) }
    } else {
        navigate(TafelRoute(exerciseId, tafelBackFor(over).name, title))
    }
}

/**
 * „Alle Übungen“ aus Wissen ([order], [anlass]): Liegt die Liste schon im Stapel, ersetzt die neue sie (gleicher Zurück-Weg,
 * wie [toList]); sonst ist sie Ebene 1 (navigation §3) und tritt an die Stelle von allem über dem Raum – aus „Mehr“
 * ([back]) öffnet Zurück Mehr wieder (NF6). Geht dabei ein Editor mit (Wissen lag über ihm, etwa Editor › Kurz-Tafel ›
 * Tafel › Studienlage › Wissen), wartet sein ungespeicherter Entwurf auf die Nachfrage wie nach „Zurück in den Raum“ (F-01,
 * [drafts]).
 */
internal fun NavHostController.listFromWissen(back: WissenBack, anlass: String?, order: String?, drafts: EditorDrafts) {
    popKeepingDraft(drafts) {
        val list = entryOf<UebungenRoute>()
        if (list != null) {
            val fromMore = list.toRoute<UebungenRoute>().fromMore
            navigate(UebungenRoute(fromMore = fromMore, anlass = anlass, order = order)) { popUpTo<UebungenRoute> { inclusive = true } }
        } else {
            navigate(UebungenRoute(fromMore = back == WissenBack.MORE, anlass = anlass, order = order)) { popUpTo<RaumRoute> { inclusive = false } }
        }
    }
}

/**
 * „Wie sicher ist das Wissen? ›“ (Blatt Studienlage der Tafel, RN-48): Wissen als Lese-Seite ([openReading]) – liegt Wissen
 * schon im Stapel (Wissen › Körper › Tafel), führt der Weg dorthin zurück statt ein zweites Wissen zu öffnen.
 */
internal fun NavHostController.openKnowledge(drafts: EditorDrafts) {
    openReading(drafts) { WissenRoute(it.name) }
}

/**
 * Liegt die Yoga-Lehre im Stapel über [entry]? Dann räumte ein Weg zurück zu [entry] sie ab – das tut kein Verweis
 * ([openReading], [openPlateOver]). Kommt der Verweis aus der Lehre selbst, liegt sie immer darüber; sonst entscheidet die
 * Reihenfolge, in der die Einträge auf den Stapel kamen ([stackOrder]).
 */
private fun NavHostController.loreAbove(entry: NavBackStackEntry): Boolean {
    if (entry.isLore()) return false
    val lore = entryOf<LehreRoute>() ?: return false
    if (currentBackStackEntry?.isLore() == true) return true
    val loreAt = lore.stackOrder() ?: return false
    val entryAt = entry.stackOrder() ?: return false
    return loreAt > entryAt
}

/** Ist [this] eine Seite der Yoga-Lehre (Inhalt oder Kapitel)? */
internal fun NavBackStackEntry.isLore(): Boolean = destination.hasRoute<LehreRoute>() || destination.hasRoute<LehreKapitelRoute>()

/**
 * Führt [pop] aus (ein Weg, der Seiten abräumt). Geht dabei ein Editor mit (er lag über dem Ziel), wartet sein ungespeicherter
 * Entwurf auf die Nachfrage „Muster speichern?“ wie nach „Zurück in den Raum“ (F-01) – nie still verloren. Lag er darunter,
 * bleibt er, und nichts geschieht.
 */
private inline fun NavHostController.popKeepingDraft(drafts: EditorDrafts, pop: () -> Unit) {
    val editor = entryOf<EditorRoute>()
    val draft = editor?.let { drafts.unsaved(it.id) }
    pop()
    if (editor != null && entryOf<EditorRoute>()?.id != editor.id) {
        draft?.let(drafts::keep)
        drafts.release(editor.id)
    }
}

/** Der oberste Eintrag derselben Lese-Seite wie [target] im Stapel, sonst null. */
private fun NavHostController.readingEntryOf(target: Any): NavBackStackEntry? = when (target) {
    is WissenRoute -> entryOf<WissenRoute>()
    is LehreRoute -> entryOf<LehreRoute>()
    is KoerperRoute -> entryOf<KoerperRoute>()
    is BegriffeRoute -> entryOf<BegriffeRoute>()
    else -> null
}

/** Zeigt [entry] dieselbe Lese-Seite wie [target] (alles gleich außer dem Namen von Zurück)? Den Körper regelt [KoerperWish]. */
private fun sameReading(entry: NavBackStackEntry, target: Any): Boolean = when (target) {
    is LehreRoute, is WissenRoute -> true
    is BegriffeRoute -> entry.toRoute<BegriffeRoute>().copy(back = target.back) == target
    else -> false
}

/** Wie Zurück einer Lese-Seite heißt, die über [entry] liegt. */
private fun wissenBackOf(entry: NavBackStackEntry): WissenBack {
    val destination = entry.destination
    return when {
        destination.hasRoute<WissenRoute>() -> WissenBack.WISSEN
        entry.isLore() -> WissenBack.LORE
        destination.hasRoute<KoerperRoute>() -> WissenBack.BODY
        destination.hasRoute<BegriffeRoute>() -> WissenBack.TERMS
        destination.hasRoute<TafelRoute>() -> WissenBack.PLATE
        destination.hasRoute<UebungenRoute>() -> WissenBack.LIST
        destination.hasRoute<MeinsRoute>() -> WissenBack.MINE
        destination.hasRoute<LogbuchRoute>() -> WissenBack.LOG
        destination.hasRoute<EditorRoute>() -> WissenBack.EDITOR
        destination.hasRoute<EinstellungenRoute>() -> WissenBack.SETTINGS
        destination.hasRoute<UeberRoute>() -> WissenBack.ABOUT
        else -> WissenBack.ROOM
    }
}

/**
 * Wie Zurück einer Tafel heißt, die über [entry] liegt (Wissen, Yoga-Lehre, Körper, Begriffe, „Alle Übungen“, Meins, Logbuch,
 * Editor; sonst der Raum).
 */
internal fun tafelBackFor(entry: NavBackStackEntry?): TafelBack {
    val destination = entry?.destination ?: return TafelBack.ROOM
    return when {
        destination.hasRoute<WissenRoute>() -> TafelBack.KNOWLEDGE
        entry.isLore() -> TafelBack.LORE
        destination.hasRoute<KoerperRoute>() -> TafelBack.BODY
        destination.hasRoute<BegriffeRoute>() -> TafelBack.TERMS
        destination.hasRoute<EditorRoute>() -> TafelBack.EDITOR
        destination.hasRoute<UebungenRoute>() -> TafelBack.LIST
        destination.hasRoute<MeinsRoute>() -> TafelBack.MINE
        destination.hasRoute<LogbuchRoute>() -> TafelBack.LOG
        else -> TafelBack.ROOM
    }
}

/** Ist [this] eine Lese-Seite (Wissen, Yoga-Lehre, Körper, Begriffe)? */
internal fun NavBackStackEntry.isReading(): Boolean = destination.let {
    it.hasRoute<WissenRoute>() || it.hasRoute<KoerperRoute>() || it.hasRoute<BegriffeRoute>()
} || isLore()

/**
 * Was ein Verweis auf den schon offenen Körper zeigen soll (Prüfung 2026-12-04): Schicht, Zone und Blatt der Route. Liegt als
 * Text im `savedStateHandle` des Eintrags ([KEY], nur im Zustand der Activity, nichts gespeichert); die Seite nimmt ihn einmal
 * an ([KoerperViewModel.show]) und löscht ihn.
 */
internal object KoerperWish {
    const val KEY = "koerper_wish"
    private const val SEP = ";"

    fun of(route: KoerperRoute): String = listOf(route.layer, route.region.orEmpty(), route.detail.toString()).joinToString(SEP)

    /** Schicht, Zone (oder null) und Blatt aus [text]; Unbekanntes gilt als Vorgabe (CODE-05). */
    fun apply(text: String, vm: KoerperViewModel) {
        val parts = text.split(SEP)
        val layer = BodyLayer.entries.firstOrNull { it.name == parts.getOrNull(0) } ?: BodyLayer.ANATOMY
        val region = BodyRegion.entries.firstOrNull { it.name == parts.getOrNull(1) }
        vm.show(layer, region, detail = parts.getOrNull(2) == true.toString())
    }
}

/**
 * Reihenfolge der Einträge im Stapel ([loreAbove]): Jeder Eintrag bekommt beim Ankommen eine steigende Nummer in seinen
 * `savedStateHandle` ([stampStackOrder], aus der Schale bei jedem Zielwechsel). Sie übersteht Drehen und Prozessende wie der
 * Stapel selbst; die Zählung beginnt je Prozess bei der Laufzeit seit dem Gerätestart, liegt also immer über allen alten Nummern.
 * Nur Navigation, nichts gespeichert. (`NavController.currentBackStack` wäre die Liste, ist aber eingeschränkte API.)
 */
private const val STACK_ORDER_KEY = "stack_order"
private val stackCounter = AtomicLong(SystemClock.elapsedRealtimeNanos())

/** Gibt dem obersten Eintrag seine Nummer, falls er noch keine hat. */
internal fun NavHostController.stampStackOrder() {
    val top = currentBackStackEntry ?: return
    if (top.stackOrder() == null) top.savedStateHandle[STACK_ORDER_KEY] = stackCounter.incrementAndGet()
}

private fun NavBackStackEntry.stackOrder(): Long? = savedStateHandle.get<Long>(STACK_ORDER_KEY)
