#!/usr/bin/env bash
# Yeni Android sürümü. Varsayılan: sürümü artırır, commit gönderir (build.gradle.kts değişimi Actions'ı tetikler);
# APK'yı GitHub Actions derler, Release'e yükler ve update.json'u günceller (telefonlar kendini günceller).
# Kullanım: tools/surum_yayinla.sh 1.4.1 "Yenilikler"          (GitHub'da derle)
# Yerelden yayın yok: imza anahtarları yalnız GitHub Actions'ta.
set -euo pipefail
NAME="${1:?sürüm adı (örn. 1.4.1)}"; NOTES="${2:-}"
ROOT="$(cd "$(dirname "$0")/.." && pwd)"; cd "$ROOT/android"
CODE=$(grep -oP 'versionCode = \K[0-9]+' app/build.gradle.kts)
REMOTE=$(python3 -c "import json;print(json.load(open('../update.json'))['app']['versionCode'])" 2>/dev/null || echo 0)
[ "$REMOTE" -gt "$CODE" ] && CODE=$REMOTE
CODE=$((CODE+1))
sed -i "s/versionCode = [0-9]*/versionCode = $CODE/; s/versionName = \"[^\"]*\"/versionName = \"$NAME\"/" app/build.gradle.kts
cd "$ROOT"
git add -A && git commit -qm "v$NAME: $NOTES" && git push origin main
echo "Gönderildi; derleme: https://github.com/lViRTuSl/viddown/actions"
echo "Sürüm v$NAME (kod $CODE)"
