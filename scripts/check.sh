#!/usr/bin/env bash
# Einziger Einstieg für alle Prüfungen, lokal und im CI (docs/STYLEGUIDE.md §13.1).
#
#   scripts/check.sh          # Stil-Checks, Sicherheits-Checks, ktlint, Unit-Tests samt Gates der
#                             # Screenshot-Szenen, Android Lint, Release-Build (unsigniert) samt verify-apk
#   scripts/check.sh --fast   # ohne Android Lint und Release-Build
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "${ROOT}"

FAST=false
[[ "${1:-}" == "--fast" ]] && FAST=true

step() { printf '\n== %s ==\n' "$1"; }

# Stil- und statische Sicherheits-Checks (sec-*, docs/SECURITY.md) laufen im selben Skript.
step "Stil- und Sicherheits-Checks (Selbsttest)"
scripts/check-style.sh --self-test
step "Stil- und Sicherheits-Checks"
scripts/check-style.sh

# Der Release-Build prüft, was nur dort läuft: R8 samt Keep-Regeln, Ressourcen-Shrinking,
# lintVitalRelease und das Paketieren. Ob die neuronale Stimme über JNI zur Laufzeit geht, prüft
# er nicht (das bleibt die Gerätesprobe der Release-Checkliste). Er bleibt immer unsigniert,
# auch wenn lokal ein Release-Keystore liegt, und lässt eine signierte APK liegen (siehe unten).
# :app:testDebugUnitTest führt alle Tests der App samt der Gates über den Szenen-Katalog (A-12); Referenzbilder gibt es
# seit 2026-12-05 nicht mehr (Eigentümer). Bilder zum Ansehen: `scripts/build.sh recordRoborazziDebug`.
# Unit-Tests der Module ohne Referenzbilder (Neubau v3.0, docs/spec/v3-migration.md §2): reine
# Kotlin-Module mit `test`, Android-Bibliotheken mit `testDebugUnitTest`. Alle Module stehen hier, auch die ohne Tests
# (Tests verschlankt 2026-12-05, docs/CHECKS.md): Ohne Quellen ist die Aufgabe NO-SOURCE und kostet nichts, und ein später
# dort angelegter Test läuft sicher mit, statt still nur in der IDE.
MODULE_TESTS=(:core:domain:test :core:content:test :core:data:testDebugUnitTest :core:playback:testDebugUnitTest :core:designsystem:testDebugUnitTest :feature:raum:testDebugUnitTest :feature:ablauf:testDebugUnitTest :feature:einstellungen:testDebugUnitTest :feature:uebungen:testDebugUnitTest :feature:tafel:testDebugUnitTest :feature:meins:testDebugUnitTest :feature:editor:testDebugUnitTest :feature:wissen:testDebugUnitTest)
TASKS=(ktlintCheck :app:testDebugUnitTest "${MODULE_TESTS[@]}")
$FAST || TASKS+=(lintDebug assembleRelease -PunsignedRelease=true)

# Das Paketieren räumt das Ausgabeverzeichnis des Release-Builds; dort liegende signierte APKs
# (app-*-release.apk von scripts/build.sh assembleRelease mit Keystore) wären danach weg. Deshalb wird
# das Verzeichnis vorher beiseitegelegt und am Ende – auch bei Fehlern – unverändert
# zurückgestellt; die unsignierten Prüf-APKs werden verworfen.
RELEASE_OUT="app/build/outputs/apk/release"
RELEASE_KEEP="app/build/check-release-keep"
restore_release() {
  [[ -d "${RELEASE_KEEP}" ]] || return 0
  rm -rf "${RELEASE_OUT}"
  mv "${RELEASE_KEEP}" "${RELEASE_OUT}"
  echo "check.sh: signierte Release-APKs in ${RELEASE_OUT} wiederhergestellt"
}
if ! $FAST && compgen -G "${RELEASE_OUT}/*-release.apk" >/dev/null; then
  rm -rf "${RELEASE_KEEP}"
  mv "${RELEASE_OUT}" "${RELEASE_KEEP}"
  trap restore_release EXIT
fi
step "Gradle: ${TASKS[*]}"
scripts/build.sh "${TASKS[@]}"

# Die Prüf-APKs gegen die Allowlists (Berechtigungen, Exporte, Native Libs, 16 KB, Lizenzen);
# nur das Zertifikat fehlt ihnen, das prüft die Release-Checkliste an der signierten APK.
if ! $FAST; then
  step "verify-apk (Prüf-Build)"
  scripts/verify-apk.sh --allow-unsigned --mapping app/build/outputs/mapping/release/mapping.txt "${RELEASE_OUT}"/*-release-unsigned.apk
fi

printf '\ncheck.sh: alles grün\n'
