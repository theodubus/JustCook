#!/usr/bin/env bash
# Prépare une machine Linux neuve à construire l'app : les outils en ligne de
# commande du kit Android et la plateforme de l'app. Gradle télécharge le reste
# du kit à la première construction.
#
# Usage : app/preparer-machine.sh [dossier du kit]   (/opt/android-sdk par défaut)
set -euo pipefail

racine="$(cd "$(dirname "$0")/.." && pwd)"
kit="${1:-${ANDROID_HOME:-/opt/android-sdk}}"
archive="commandlinetools-linux-17093898_latest.zip"
empreinte="c71a5ad028f8cd0ed744b0876beb0007f93d082a7ba3e215685bb2b6420da9d3"

if [ ! -x "$kit/cmdline-tools/latest/bin/sdkmanager" ]; then
    travail="$(mktemp -d)"
    trap 'rm -rf "$travail"' EXIT
    curl -fsS -o "$travail/$archive" "https://dl.google.com/android/repository/$archive"
    echo "$empreinte  $travail/$archive" | sha256sum -c --quiet -
    unzip -q "$travail/$archive" -d "$travail"
    mkdir -p "$kit/cmdline-tools"
    mv "$travail/cmdline-tools" "$kit/cmdline-tools/latest"
fi
# La plateforme contre laquelle l'app compile, lue dans ses versions. Installer
# un paquet accepte ses licences, que Gradle exige pour télécharger le reste.
version() { sed -n "s/^$1 = \"\(.*\)\"$/\1/p" "$racine/gradle/libs.versions.toml"; }
plateforme="platforms;android-$(version android-compile).$(version android-compile-mineure)"
(yes || true) | "$kit/cmdline-tools/latest/bin/sdkmanager" --sdk_root="$kit" "$plateforme" > /dev/null
[ -d "$kit/${plateforme/;//}" ] || { echo "paquet non installé : $plateforme" >&2; exit 1; }
echo "sdk.dir=$kit" > "$racine/local.properties"

# Dans une session cloud, Maven Central refuse ou renvoie vers un hôte bloqué
# une partie des téléchargements : Gradle y passe par le miroir de Google.
if [ "${CLAUDE_CODE_REMOTE:-}" = "true" ]; then
    mkdir -p "$HOME/.gradle/init.d"
    cp "$racine/gradle/miroir-maven.init.gradle.kts" "$HOME/.gradle/init.d/"
fi
echo "Kit Android prêt : $kit"
