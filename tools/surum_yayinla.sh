#!/usr/bin/env bash
# Yeni Android sürümü. Varsayılan: sürümü artırır, commit + etiket (vX.Y.Z) gönderir;
# APK'yı GitHub Actions derler, Release'e yükler ve update.json'u günceller (telefonlar kendini günceller).
# Kullanım: tools/surum_yayinla.sh 1.4.1 "Yenilikler"          (GitHub'da derle)
#           tools/surum_yayinla.sh 1.4.1 "Yenilikler" --local   (yerelde derle, APK'yı depoya koy)
set -euo pipefail
NAME="${1:?sürüm adı (örn. 1.4.1)}"; NOTES="${2:-}"; MODE="${3:-}"
ROOT="$(cd "$(dirname "$0")/.." && pwd)"; cd "$ROOT/android"
CODE=$(grep -oP 'versionCode = \K[0-9]+' app/build.gradle.kts)
REMOTE=$(python3 -c "import json;print(json.load(open('../update.json'))['app']['versionCode'])" 2>/dev/null || echo 0)
[ "$REMOTE" -gt "$CODE" ] && CODE=$REMOTE
CODE=$((CODE+1))
sed -i "s/versionCode = [0-9]*/versionCode = $CODE/; s/versionName = \"[^\"]*\"/versionName = \"$NAME\"/" app/build.gradle.kts
cd "$ROOT"
if [ "$MODE" = "--local" ]; then
  GRADLE="${GRADLE:-./gradlew}"
  (cd android && $GRADLE :app:testDebugUnitTest :app:assembleRelease -q)
  python3 tools/yayinla.py android/app/build/outputs/apk/release/app-release.apk --code "$CODE" --name "$NAME" --notes "$NOTES"
  git add -A && git commit -qm "v$NAME: $NOTES" && git push origin main
else
  git add -A && git commit -qm "v$NAME: $NOTES" && git tag "v$NAME" && git push origin main "v$NAME"
  echo "Etiket gönderildi; derleme: https://github.com/lViRTuSl/viddown/actions"
fi
echo "Sürüm v$NAME (kod $CODE)"
