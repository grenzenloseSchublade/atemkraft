# Atemkraft – Lizenzen und Drittkomponenten

Was in der App steckt, was sie auf Wunsch lädt und unter welchen Bedingungen. Gegenstück in der App: *Einstellungen → Über Atemkraft → Lizenzen*.

- **Stand:** 2026-10-31, gilt für App-Version 2.0.2 bis 2.11.0 (`versionCode` 31 bis 40; die Abhängigkeiten sind dazwischen gleich) und `main`. Seit 1.6.0 sind die Laufzeit-Abhängigkeiten aktualisiert (§ 1); das sherpa-onnx-AAR ist dieselbe Datei wie bisher, kommt aber seit 2026-10-24 von JitPack statt aus `app/libs/` (§ 2).
- **Belege:** Lizenzangaben aus Maven-POMs, `LICENSE`/`COPYING`-Dateien der Upstream-Repos am genannten Tag oder Commit und den Modellkarten der Stimmen. Die Laufzeit-Abhängigkeiten sind am 2026-10-23 mit `./gradlew :app:dependencies --configuration releaseRuntimeClasspath` am Stand 2.0.2 neu erhoben, ihre Lizenzen aus den POMs und die NOTICE-Texte aus den JARs bzw. den Upstream-Repos am Tag der jeweiligen Version übernommen. Der Inhalt der APK ist mit `unzip -l` an Release-Builds von 2.0.2 und 2.5.0 geprüft (2.5.0 am 2026-10-24, vor und nach dem Wechsel auf JitPack; Unterschied nur die nicht mehr mitgelieferte C- und C++-API, § 2), die gebündelten Bibliotheken über die Build-Skripte von sherpa-onnx v1.13.6 (samt der von dort geladenen Bibliotheken) und Zeichenketten in `libsherpa-onnx-jni.so` und `libsherpa-onnx-c-api.so`.
- **Keine Rechtsberatung.** Die Einordnungen unten geben Lizenztexte und veröffentlichte Auffassungen wieder.

## Kurzfassung

| Teil | Lizenz | Bedeutung |
|---|---|---|
| Quellcode von Atemkraft (dieses Repo) | MIT ([LICENSE](LICENSE)) | frei nutzbar, auch kommerziell, mit Copyright-Hinweis |
| Verteilte APK | enthält Bausteine unter Apache-2.0, MIT, BSD-2-Clause, BSD-3-Clause, MPL-2.0, Unlicense, der Unicode-Lizenz und **eSpeak NG unter GPL-3.0-or-later**; als Ganzes weitergegeben unter **GPL-3.0-or-later**; dazu die Schrift Atkinson Hyperlegible als eigene Datei unter der SIL OFL 1.1 ([§ 3](#3-in-der-apk-eigene-ressourcen)) | siehe [GPL und die APK](#gpl) |
| Stimmmodelle | je Stimme verschieden, teils nur nicht kommerziell, teils nur mit Lizenz der Trainingsdaten | **nicht in der APK**; die App lädt sie auf Wunsch direkt von GitHub ([Stimmen](#stimmen)) |

<a id="gpl"></a>
### GPL und die APK

eSpeak NG ist über piper-phonemize statisch in `libsherpa-onnx-jni.so` gelinkt (Zeichenketten wie `Wrong version of espeak-ng-data` und `phondata`; ebenso in der C-API `libsherpa-onnx-c-api.so` des AAR, die seit 2026-10-24 nicht mehr in der APK liegt). Die Free Software Foundation vertritt die Auffassung, dass ein Programm, das mit einer GPL-Bibliothek gelinkt ist, mit ihr ein kombiniertes Werk bildet, für das als Ganzes die GPL gilt – gleich ob statisch oder dynamisch gelinkt ([GPL-FAQ „IfLibraryIsGPL“](https://www.gnu.org/licenses/gpl-faq.html#IfLibraryIsGPL), [„GPLStaticVsDynamic“](https://www.gnu.org/licenses/gpl-faq.html#GPLStaticVsDynamic)). Nach dieser Auffassung gilt für die **Weitergabe der APK** die GPL-3.0; die übrigen Lizenzen (MIT, Apache-2.0, BSD-2-Clause, BSD-3-Clause, MPL-2.0, Unlicense, Unicode-Lizenz) sind laut FSF mit ihr vereinbar ([Lizenzliste der FSF](https://www.gnu.org/licenses/license-list.html)). Der Quellcode von Atemkraft bleibt davon unberührt MIT-lizenziert und darf auch ohne die GPL-Teile weiterverwendet werden. Die Schrift Atkinson Hyperlegible (SIL OFL 1.1, seit dem Neubau v3.0 im Modul `:core:designsystem`) liegt unverändert als eigene Datei bei und behält ihre eigene Lizenz; wie sie sich zur GPL-Weitergabe der APK verhält, ist noch nicht eigens geprüft (offen bis zur Umschaltung).

**Entscheidung (2026-10-24, SECURITY.md SEC-LEGAL-03):** Atemkraft folgt dieser Auffassung. Quelltext: MIT. APK als Ganzes, auf jedem Kanal (GitHub, Google Play, F-Droid): GPL-3.0-or-later; so steht es auch in Store-Angaben und im F-Droid-Rezept. Dass die Nutzungsbedingungen von Google Play mit der GPL-3.0 vereinbar sind, ist rechtlich nicht unumstritten; GPL-3-Apps in Play sind dennoch verbreitet, und das Projekt nimmt das bewusst in Kauf.

Was das praktisch heißt (GPL-3.0 §§ 4–6): Wer die APK weitergibt, gibt die Lizenztexte mit (sie liegen in der APK unter `assets/licenses/`) und macht den vollständigen Quellcode zugänglich. Dazu gehören dieses Repo und der Quellstand von sherpa-onnx samt den gebündelten Bibliotheken, siehe [Quellcode der Native-Bibliotheken](#quellcode). Wer nur Links weitergibt, bleibt nach § 6 d selbst dafür verantwortlich, dass der Quellcode erreichbar bleibt.

## 1 In der APK: Kotlin- und Java-Bibliotheken

Ermittelt mit `./gradlew :app:dependencies --configuration releaseRuntimeClasspath`. Alle stehen unter Apache-2.0; den Lizenztext enthält [`Apache-2.0.txt`](app/src/main/assets/licenses/Apache-2.0.txt), die Hinweise nach Apache-2.0 § 4 d [`NOTICE.txt`](app/src/main/assets/licenses/NOTICE.txt).

| Komponente | Version | Lizenz | Rechteinhaber / Quelle | Hinweis |
|---|---|---|---|---|
| AndroidX Core, Activity, Lifecycle, Navigation, NavigationEvent, Room, SQLite, DataStore, SavedState, Window, Startup, Emoji2, Autofill, Profile Installer, Tracing, Collection, Annotation, Arch Core, Concurrent Futures, Graphics Path u. a. | Core 1.19.1, Activity 1.13.0, Lifecycle 2.11.0, Navigation 2.10.2, NavigationEvent 1.1.2, Room 2.8.5, SQLite 2.6.2, DataStore 1.3.0, SavedState 1.5.0, Window 1.5.0 | Apache-2.0 | The Android Open Source Project ([androidx/androidx](https://github.com/androidx/androidx)) | bringt die Native-Bibliotheken `libandroidx.graphics.path.so` (Graphics Path) und `libdatastore_shared_counter.so` (DataStore) mit |
| Jetpack Compose (UI, Foundation, Animation, Runtime, Material 3, Material Icons Core, Ripple) | BOM 2026.09.00: UI 1.12.1, Material 3 1.4.0, Material Icons Core 1.7.8 | Apache-2.0 | The Android Open Source Project | – |
| Kotlin Standardbibliothek | 2.4.21 (jdk7/jdk8-Teile 1.8.0, Parcelize- und Android-Extensions-Runtime 1.9.22) | Apache-2.0 | JetBrains s.r.o. ([JetBrains/kotlin](https://github.com/JetBrains/kotlin)) | NOTICE |
| kotlinx.coroutines | 1.9.0 | Apache-2.0 | JetBrains s.r.o. | NOTICE |
| kotlinx.serialization | 1.13.0 | Apache-2.0 | JetBrains s.r.o. | NOTICE |
| JetBrains Annotations | 23.0.0 | Apache-2.0 | JetBrains s.r.o. | nur Annotationen |
| JSpecify | 1.0.0 | Apache-2.0 (POM) | The JSpecify Authors ([jspecify/jspecify](https://github.com/jspecify/jspecify)) | nur Annotationen; Abhängigkeit von AndroidX |
| Apache Commons Compress | 1.28.0 | Apache-2.0 | The Apache Software Foundation | entpackt die Stimm-Archive; NOTICE |
| Apache Commons IO, Lang, Codec | 2.20.0, 3.18.0, 1.19.0 | Apache-2.0 | The Apache Software Foundation | Abhängigkeiten von Commons Compress; NOTICE |
| Okio | 3.17.0 | Apache-2.0 | Square, Inc. | Abhängigkeit von DataStore |
| Guava ListenableFuture | 1.0 | Apache-2.0 | Google | Abhängigkeit von AndroidX |

## 2 In der APK: Native Bibliotheken aus sherpa-onnx

Quelle: das AAR `com.github.k2-fsa.sherpa-onnx:sherpa-onnx:v1.13.6` von JitPack, byte-gleich mit dem Asset der Release [v1.13.6 von k2-fsa/sherpa-onnx](https://github.com/k2-fsa/sherpa-onnx/releases/tag/v1.13.6) (SHA-256 `0012d9a2…1698`, gepinnt in `gradle/verification-metadata.xml`, siehe [SECURITY.md](docs/SECURITY.md#lieferkette); bis 2026-10-24 lag dieselbe Datei als `app/libs/sherpa-onnx-1.13.6.aar` im Repo). Die APK enthält daraus `libsherpa-onnx-jni.so` und `libonnxruntime.so` für `arm64-v8a` und `armeabi-v7a`, byte-gleich mit dem AAR. Die C- und C++-API (`libsherpa-onnx-c-api.so`, `libsherpa-onnx-cxx-api.so`) lag bis 2.5.0 ebenfalls in der APK; die Kotlin-API lädt sie nicht, seither ist sie ausgeschlossen. Sie enthielt dieselben Bausteine wie die JNI-Bibliothek, an der Tabelle unten ändert das nichts. Versionen und Commits der gebündelten Bibliotheken stammen aus `cmake/*.cmake` und `build-android-arm64-v8a.sh` am Tag v1.13.6 sowie aus den CMake-Dateien der dort geladenen Bibliotheken (kaldi-decoder, kaldifst, kaldi-native-fbank).

| Komponente | Version / Commit | Lizenz | Rechteinhaber / Quelle | Lizenztext in der APK |
|---|---|---|---|---|
| sherpa-onnx | 1.13.6 | Apache-2.0 | Xiaomi Corporation und Mitwirkende ([k2-fsa/sherpa-onnx](https://github.com/k2-fsa/sherpa-onnx)) | `Apache-2.0.txt` |
| Supertonic (Teile, in sherpa-onnx) | wie sherpa-onnx; die Dateien `offline-tts-supertonic-*` beruhen laut Dateikopf auf [Supertone-Inc/supertonic](https://github.com/Supertone-Inc/supertonic) | MIT | Supertone Inc. | `supertonic-LICENSE.txt` |
| **eSpeak NG** (Fork für Piper) | Commit [`ed530aa`](https://github.com/csukuangfj/espeak-ng/tree/ed530aa113046142eb5115cf2fc9157854d0ffe1) von csukuangfj/espeak-ng (Fork von rhasspy/espeak-ng) | **GPL-3.0-or-later**; enthaltene Unicode-Daten unter der Unicode-Lizenz (`COPYING.UCD`) | Jonathan Duddington, Reece H. Dunn und Mitwirkende | `GPL-3.0.txt`, `espeak-ng-COPYING.UCD.txt` |
| piper-phonemize (Fork) | Commit [`f3ff95a`](https://github.com/csukuangfj/piper-phonemize/tree/f3ff95afc03640bc1399e113e83361192a2fafb4) von csukuangfj/piper-phonemize | MIT | Michael Hansen | `piper-phonemize-LICENSE.txt` |
| uni-algo (in piper-phonemize) | wie piper-phonemize | Unlicense oder MIT | uni-algo-Projekt | `uni-algo-LICENSE.txt` |
| ONNX Runtime | 1.27.1 (Binärpaket aus [csukuangfj/onnxruntime-libs](https://github.com/csukuangfj/onnxruntime-libs/releases/tag/v1.27.1), Quelle [microsoft/onnxruntime v1.27.1](https://github.com/microsoft/onnxruntime/tree/v1.27.1)) | MIT; enthaltene Drittbausteine laut `ThirdPartyNotices.txt` | Microsoft Corporation | `onnxruntime-LICENSE.txt`, `onnxruntime-ThirdPartyNotices.txt` |
| OpenFst (Fork) | [csukuangfj/openfst v1.8.5-2026-07-09](https://github.com/csukuangfj/openfst/tree/v1.8.5-2026-07-09) | Apache-2.0 | Google und Mitwirkende | `Apache-2.0.txt` |
| kaldifst | 1.8.0 ([k2-fsa/kaldifst](https://github.com/k2-fsa/kaldifst/tree/v1.8.0), über kaldi-decoder) | Apache-2.0 | Xiaomi Corporation; Teile aus Kaldi (u. a. Microsoft Corporation, Johns Hopkins University) | `Apache-2.0.txt` |
| kaldi-decoder | [0.3.0](https://github.com/k2-fsa/kaldi-decoder/tree/v0.3.0) | Apache-2.0 | Xiaomi Corporation; Teile aus Kaldi (u. a. Microsoft Corporation, Johns Hopkins University) | `Apache-2.0.txt` |
| kaldi-native-fbank | [1.22.3](https://github.com/csukuangfj/kaldi-native-fbank/tree/v1.22.3) | Apache-2.0 | Xiaomi Corporation und Mitwirkende | `Apache-2.0.txt` |
| KISS FFT (in kaldi-native-fbank) | Commit [`febd4ca`](https://github.com/mborgerding/kissfft/tree/febd4caeed32e33ad8b2e0bb5ea77542c40f18ec) laut `cmake/kissfft.cmake` von kaldi-native-fbank 1.22.3 | BSD-3-Clause | Mark Borgerding | `kissfft-LICENSE.txt` |
| simple-sentencepiece | [0.7](https://github.com/pkufool/simple-sentencepiece/tree/v0.7) | Apache-2.0 | Wei Kang (pkufool) | `Apache-2.0.txt` |
| Darts-clone (in simple-sentencepiece) | 0.32 (`ssentencepiece/csrc/darts.h`, aus [s-yata/darts-clone](https://github.com/s-yata/darts-clone)) | BSD-2-Clause | Susumu Yata | `darts-clone-LICENSE.txt` |
| Eigen (Header-Bibliothek, über kaldi-decoder) | 5.0.1 laut `cmake/eigen.cmake` von sherpa-onnx v1.13.6 | MPL-2.0 | Eigen-Projekt ([libeigen/eigen](https://gitlab.com/libeigen/eigen)) | `MPL-2.0.txt`; Quellcode unter dem Link (MPL-2.0 § 3.2) |
| hclust-cpp (fastcluster) | [csukuangfj/hclust-cpp 2026-02-25](https://github.com/csukuangfj/hclust-cpp/tree/2026-02-25) | BSD-2-Clause | Daniel Müllner, Christoph Dalitz | `hclust-cpp-LICENSE.txt` |
| JSON for Modern C++ (Header-Bibliothek) | [3.12.0](https://github.com/nlohmann/json/tree/v3.12.0) | MIT | Niels Lohmann | `nlohmann-json-LICENSE.txt` |

Die sherpa-onnx-Bibliothek bringt auch Spracherkennung und Sprecher-Diarisierung mit; Atemkraft nutzt davon nur die Sprachsynthese. Aus der Unicode Character Database abgeleitete Zeichentabellen (in eSpeak NG über ucd-tools, in sherpa-onnx für Supertonic) stehen unter der Unicode-Lizenz; den Text enthält `espeak-ng-COPYING.UCD.txt`.

<a id="quellcode"></a>
### Quellcode der Native-Bibliotheken

Der vollständige Quellstand des AAR ist der Tag [`v1.13.6` von k2-fsa/sherpa-onnx](https://github.com/k2-fsa/sherpa-onnx/tree/v1.13.6) mit dem Build-Skript [`build-android-arm64-v8a.sh`](https://github.com/k2-fsa/sherpa-onnx/blob/v1.13.6/build-android-arm64-v8a.sh) (bzw. `build-android-armv7-eabi.sh`). Die Build-Skripte unter [`cmake/`](https://github.com/k2-fsa/sherpa-onnx/tree/v1.13.6/cmake) laden die Bibliotheken der Tabelle oben mit fester URL und SHA-256, darunter eSpeak NG ([Quellarchiv des Commits `ed530aa`](https://github.com/csukuangfj/espeak-ng/archive/ed530aa113046142eb5115cf2fc9157854d0ffe1.zip)) und piper-phonemize ([Quellarchiv des Commits `f3ff95a`](https://github.com/csukuangfj/piper-phonemize/archive/f3ff95afc03640bc1399e113e83361192a2fafb4.zip)).

## 3 In der APK: eigene Ressourcen

| Teil | Herkunft | Lizenz |
|---|---|---|
| Symbole `Icons.*` | Material Icons aus `material-icons-core` (Google) | Apache-2.0 |
| `ic_delete_forever` (Material „Delete Forever“), `ic_open_in_new` (Material „Open In New“), `ic_remove`, `ic_reset`, `ic_meditation` (Material „Timer“), `ic_sound_on`/`ic_sound_off` (Material „Volume Up/Off“), `ic_pause`, `ic_stop`, `ic_grid_view` (Material „Grid View“), `ic_save` (Material „Save“), `ic_learn` (Material „Menu Book“), `ic_breathe` (Material „Air“), Shortcut-Symbole `ic_launcher_shortcut_*` (dieselben Pfade aus „Air“, „Timer“ und `ic_reset`) | Pfade aus den Material Icons/Symbols von Google | Apache-2.0 |
| App-Symbol (`ic_launcher_foreground`), `ic_breath_mark`/`ic_breath_mark_filled` (Zeichen „zu mir“: „Tut mir gut“, „In Eigene speichern“) | eigene Gestaltung (konzentrische Atemringe bzw. Ring des Atemkreises) | MIT wie die App |
| Töne und Gong | zur Laufzeit im Code synthetisiert (`ToneCuePlayer`, `ContinuousTonePlayer`, in der Vorschau des Muster-Editors über `PreviewCuePlayer`); keine Audiodateien | MIT wie die App |
| Schrift Atkinson Hyperlegible 1.006 (Regular, Bold, Italic, Bold Italic; `core/designsystem/src/main/res/font/`) | Braille Institute of America, unverändert aus [googlefonts/atkinson-hyperlegible](https://github.com/googlefonts/atkinson-hyperlegible/tree/1cb311624b2ddf88e9e37873999d165a8cd28b46) (Commit `1cb3116`, 2021-04-30); SHA-256 je Datei in [SECURITY.md](docs/SECURITY.md#lieferkette). Seit v3.0 (Umschalten 2026-12-02) schreibt die App in dieser Schrift, die vier Dateien liegen unverändert im Release-APK (unter `res/`, Namen von der Ressourcen-Optimierung gekürzt), der Lizenztext unter `assets/licenses/OFL-1.1.txt`; bis v2.11 schrieb sie in der Systemschrift | SIL Open Font License 1.1, `OFL-1.1.txt` |
| Hörproben `assets/voice_samples/*.mp3` (6 Dateien, je 2–4 s) | mit der jeweiligen Stimme erzeugt (Abtastrate passt zum Modell: 16 kHz bei „low“/„x_low“, 22,05 kHz bei „high“) | siehe [Stimmen](#stimmen). Ob eine Modelllizenz auch für damit erzeugtes Audio gilt, ist rechtlich nicht eindeutig; die Proben sind deshalb vorsorglich mit der Lizenz und Namensnennung ihrer Stimme aufgeführt. Die Proben von Miro und Dii (CC BY-NC-ND 4.0) sind nicht frei im Sinne von F-Droid: dort Anti-Feature *NonFreeAssets* (Nutzerentscheidung: beide Stimmen bleiben). |
| Texte, Übungen, Quellenangaben | eigene Inhalte; Studien sind zitiert (`data/Refs.kt`), nicht übernommen | MIT wie die App |

<a id="stimmen"></a>
## 4 Stimmen (nicht in der APK)

Die App lädt eine Stimme nur nach ausdrücklichem Tippen aus der Release [`tts-models` von k2-fsa/sherpa-onnx](https://github.com/k2-fsa/sherpa-onnx/releases/tag/tts-models) (Größe und SHA-256 in `VoiceCatalog.kt` gepinnt). Atemkraft verbreitet die Modelle nicht selbst. Jedes Archiv enthält neben dem Modell `espeak-ng-data` (Sprachdaten von eSpeak NG, GPL-3.0-or-later) und die Modellkarte bzw. ein README des Herausgebers.

| Stimme | Archiv | Lizenz | Rechteinhaber / Quelle | Hinweis |
|---|---|---|---|---|
| Thorsten | `vits-piper-de_DE-thorsten-high` | Trainingsdaten CC0 1.0; für das Modell selbst nennt die Karte keine eigene Lizenz | Thorsten Müller ([Thorsten-Voice](https://github.com/thorstenMueller/Thorsten-Voice)); Modell aus [rhasspy/piper-voices](https://huggingface.co/rhasspy/piper-voices/blob/main/de/de_DE/thorsten/high/MODEL_CARD) (Repo-Metadaten: MIT) | laut Modellkarte feinjustiert aus der englischen Stimme „lessac“, deren Trainingsdaten (Blizzard Challenge 2013) unter einer [Forschungslizenz](https://www.cstr.ed.ac.uk/projects/blizzard/2013/lessac_blizzard2013/license.html) stehen; ob diese Einschränkung auf das feinjustierte Modell durchschlägt, ist offen. Die App zeigt deshalb „Daten CC0; Basismodell: Daten mit Forschungslizenz“ |
| Miro | `vits-piper-de_DE-miro-high` | **CC BY-NC-ND 4.0** laut Rechteinhaber ([Modellkarte](https://huggingface.co/OpenVoiceOS/pipertts_de-DE_miro), so seit 2026-08-10; vorher ohne Lizenzangabe); das Archiv von sherpa-onnx nennt CC BY-NC-SA 4.0 | TigreGotico Lda ([tigregotico.pt](https://tigregotico.pt)); Stimme einer realen Person | **nur nicht kommerziell**; Namensnennung TigreGotico Lda; keine Bearbeitung, keine abgeleiteten Stimmen |
| Dii | `vits-piper-de_DE-dii-high` | wie Miro ([Modellkarte](https://huggingface.co/OpenVoiceOS/pipertts_de-DE_dii)) | TigreGotico Lda; Stimme einer realen Person | wie Miro; weibliche Stimme |
| Kerstin | `vits-piper-de_DE-kerstin-low` | Trainingsdaten CC0 1.0; keine eigene Modelllizenz genannt | Datensatz [rhasspy/dataset-voice-kerstin](https://github.com/rhasspy/dataset-voice-kerstin); Modell aus [rhasspy/piper-voices](https://huggingface.co/rhasspy/piper-voices/blob/main/de/de_DE/kerstin/low/MODEL_CARD) | laut Modellkarte feinjustiert aus der englischen Stimme „ryan“, deren Trainingsdaten unter CC BY-NC-SA 4.0 stehen; ob das NC auf das feinjustierte Modell durchschlägt, ist offen. Die App zeigt deshalb „Daten CC0; Basismodell: Daten CC BY-NC-SA“, kennzeichnet die Stimme aber nicht als „nur nicht kommerziell“ (das tut sie nur, wo die Lizenz der Stimme selbst NC ist) |
| Ramona | `vits-piper-de_DE-ramona-low` | Trainingsdaten unter der M-AILABS-Lizenz (BSD-artig: Weitergabe und kommerzielle Nutzung mit Copyright-Hinweis) | M-AILABS Speech Dataset, Aufnahmen von LibriVox (gemeinfrei); Modell aus [rhasspy/piper-voices](https://huggingface.co/rhasspy/piper-voices/blob/main/de/de_DE/ramona/low/MODEL_CARD) | von Grund auf trainiert; die Website des Datensatzes (caito.de) ist offline, Lizenztext über das [Internet Archive](https://web.archive.org/web/2023/https://www.caito.de/2019/01/03/the-m-ailabs-speech-dataset/) |
| Eva | `vits-piper-de_DE-eva_k-x_low` | wie Ramona | wie Ramona ([Modellkarte](https://huggingface.co/rhasspy/piper-voices/blob/main/de/de_DE/eva_k/x_low/MODEL_CARD)) | von Grund auf trainiert |

Copyright-Hinweis der M-AILABS-Lizenz: „Copyright (c) 2017-2019 by the original creators @ M-AILABS“.

## 5 Lizenztexte

Die Volltexte liegen im Repo unter [`app/src/main/assets/licenses/`](app/src/main/assets/licenses/) und damit in jeder APK unter `assets/licenses/`:

| Datei | Inhalt |
|---|---|
| `Apache-2.0.txt` | Apache License 2.0 (aus sherpa-onnx v1.13.6) |
| `NOTICE.txt` | NOTICE-Hinweise nach Apache-2.0 § 4 d: Apache Commons Compress, IO, Lang, Codec; Kotlin; kotlinx.coroutines; kotlinx.serialization |
| `GPL-3.0.txt` | GNU General Public License 3 (aus eSpeak NG, Commit `ed530aa`) |
| `espeak-ng-COPYING.UCD.txt` | Unicode-Lizenz der Zeichendaten in eSpeak NG |
| `MPL-2.0.txt` | Mozilla Public License 2.0 (aus Eigen 5.0.1) |
| `onnxruntime-LICENSE.txt`, `onnxruntime-ThirdPartyNotices.txt` | MIT-Lizenz und Drittanbieter-Hinweise von ONNX Runtime v1.27.1 |
| `piper-phonemize-LICENSE.txt` | MIT-Lizenz von piper-phonemize |
| `uni-algo-LICENSE.txt` | Unlicense/MIT von uni-algo |
| `kissfft-LICENSE.txt` | Copyright-Hinweis (`COPYING`) und BSD-3-Clause-Text (`LICENSES/BSD-3-Clause`) von KISS FFT, Commit `febd4ca` |
| `darts-clone-LICENSE.txt` | BSD-2-Clause von Darts-clone, aus dem Dateikopf von `darts.h` in simple-sentencepiece 0.7 |
| `supertonic-LICENSE.txt` | MIT-Lizenz von Supertonic (Supertone Inc.) |
| `hclust-cpp-LICENSE.txt` | BSD-2-Clause von hclust-cpp |
| `nlohmann-json-LICENSE.txt` | MIT-Lizenz von JSON for Modern C++ |
| `OFL-1.1.txt` | SIL Open Font License 1.1 mit Copyright-Hinweis von Atkinson Hyperlegible (`OFL.txt` am Commit `1cb3116`) |

Lizenztexte der Stimmen: [CC BY-NC-ND 4.0](https://creativecommons.org/licenses/by-nc-nd/4.0/legalcode), [CC BY-NC-SA 4.0](https://creativecommons.org/licenses/by-nc-sa/4.0/legalcode), [CC0 1.0](https://creativecommons.org/publicdomain/zero/1.0/legalcode).

## 6 Pflege

Bei jeder neuen Abhängigkeit, neuer sherpa-onnx-Version (Prüfsummen in `gradle/verification-metadata.xml`) oder neuer Stimme im selben Commit: Tabelle hier, Liste in `data/ThirdParty.kt` bzw. `license`/`rightsHolder` in `VoiceCatalog.kt` und, falls nötig, ein Lizenztext unter `assets/licenses/` (SEC-LEGAL-03). Der Abgleich zwischen App-Liste, Stimmen-Katalog, Lizenztexten und dieser Datei ist manuell; der frühere `LicenseInventoryTest` ist mit dem Kürzen der Tests entfallen. Bei jeder Versionsänderung einer Bibliothek mit NOTICE (Apache Commons, Kotlin, kotlinx) auch `NOTICE.txt` gegen die neue Version abgleichen.
