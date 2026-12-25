# ViDDoWN - Video Downloader

YouTube, X (Twitter), Instagram, TikTok, Facebook, Reddit, Vimeo ve yt-dlp'nin desteklediği 1000'den fazla siteden video/ses indirme uygulaması. Android (arm64) ve masaüstü (Windows/Linux/macOS) sürümü.

## Özellikler
- Video ve oynatma listesi bağlantıları; birden çok bağlantı aynı anda
- MP3 (128k / 192k / 320k) ve MP4 (En iyi / 1080p / 720p / 480p)
- **Her cihazda oynayan MP4:** varsayılan olarak H.264 + AAC (Android TV, medya oynatıcılar). Uyumsuz kaynaklar indirirken dönüştürülür.
- **Elle başlatma:** bağlantılar "Hazır" olarak eklenir, ayarları seçip "İndirmeye Başla" ile indirilir
- Kuyruk, eşzamanlı indirme sınırı (1-10), hız sınırı (KB/s - MB/s), durdur / devam / kaldır
- Giriş gerektiren siteler için isteğe bağlı `cookies.txt` desteği
- yt-dlp güncelleme (Android'de otomatik)
- **Android kendini günceller:** yeni sürüm GitHub'da yayınlanınca uygulama bildirir, APK'yı indirir (SHA-256 doğrulaması) ve kurar
- **Uzaktan eklentiler:** GitHub'daki `update.json` ile yt-dlp eklentileri (yeni site desteği) ve siteye özel ön ayarlar uygulamaya otomatik gelir

## Android
`android/` klasörü: Kotlin + Jetpack Compose. yt-dlp, FFmpeg ve Python uygulamanın içinde gelir.
APK: [`releases/ViDDoWN-v1.3.0.apk`](releases/ViDDoWN-v1.3.0.apk) (arm64, Android 10+).

Derleme (JDK 17+, Android SDK):
```
cd android
echo "sdk.dir=/yol/android-sdk" > local.properties
./gradlew assembleRelease
```
Her sürüm iki anahtarla imzalanır (`tools/imzala.sh`): Android 12 ve altı eski anahtarı, 13 ve üstü yeni anahtarı görür. Anahtarlar depoda değil, GitHub Actions gizli değeri `IMZA_PAKETI` içindedir; yedeği kullanıcıdadır. Yalnız Actions'tan yayınla: tek anahtarla imzalı bir APK yayınlanırsa Android 13+ cihazlar bir daha güncellenemez. Kişisel derleme için `keystore.properties.example` dosyasını `android/keystore.properties` olarak doldurun; o APK yayındaki kurulumun üstüne kurulmaz.

## Masaüstü
`desktop/viddown.py` tek dosyadır: `python viddown.py` (PyQt6 ve yt-dlp eksikse otomatik kurulur; FFmpeg için ilk açılışta indirme önerilir).
Tek dosyalık .exe için Windows'ta `derle.bat`, diğer sistemlerde `python derle.py`.

## Notlar
- YouTube ve diğer siteler sık değişir; indirme başarısız olursa yt-dlp'yi güncelleyin.
- Yalnızca indirme hakkına sahip olduğunuz veya izin verilen içerikler için kullanın; sitelerin kullanım koşullarına uyun.

## Yayın ve uzaktan güncelleme (Android)
Uygulama, `update.json` dosyasını (bu deponun ana dalı) açılışta en fazla 6 saatte bir okur.

Yeni sürüm yayınlamak (tek komut: `tools/surum_yayinla.sh 1.4.0 "Yenilikler"`; aşağıdaki adımlar aynı işi elle yapar):
```
cd android && ./gradlew assembleRelease
cd .. && python tools/yayinla.py android/app/build/outputs/apk/release/app-release.apk --code 5 --name 1.4.0 --notes "Yenilikler"
git add -A && git commit -m "v1.4.0" && git push
```
`--code` her sürümde artmalı, APK `tools/imzala.sh` ile iki anahtarla imzalanmış olmalıdır. Eski APK'lar `releases/` klasöründen otomatik silinir.

Eklenti eklemek (yt-dlp `.py` eklentisi, yalnızca sizin yazdığınız/denetlediğiniz kod): `python tools/yayinla.py --plugin benim_site.py` → `plugins/` klasörüne kopyalar, SHA-256 ile `update.json`'a yazar; commit + push sonrası telefonlar alır.
Site ön ayarı: `update.json` içindeki `presets` alanına örn. `{"hostRegex": "instagram\\.com", "options": [["--user-agent", "..."]]}` ekleyin. Yalnızca güvenli seçenekler kabul edilir (`--extractor-args`, `--user-agent`, `--add-header`, `--referer`, `--sleep-*`, `--retries`).
Ayarlar'dan güncelleme ve eklentiler ayrı ayrı kapatılabilir.

## GitHub'da derleme (Actions)
`tools/surum_yayinla.sh 1.4.1 "Notlar"` sürümü artırır ve main'e gönderir (build.gradle.kts değişimi Actions'ı tetikler); `.github/workflows/build.yml`
APK'yı GitHub'da derler (testler + iki anahtarla imza + sanal cihazda güncelleme denemesi), Release'e yükler ve `update.json`'u günceller.
Telefonlar bir sonraki denetimde kendini günceller. `--local` ile yerel derleme yolu da durur.
Yakalama: Paylaş menüsü, bağlantıya dokunma (40+ site), metin seçip "ViDDoWN ile indir", panodan ekleme önerisi;
yalnızca ses kaynakları otomatik MP3, canlı yayınlar uyarıyla atlanır.

### Windows (.exe) otomatik derleme ve güncelleme
Aynı sürüm akışında GitHub (windows-latest) `ViDDoWN.exe`'yi PyInstaller ile derler, Release'e yükler ve `update.json` → `desktop` alanını (sürüm, URL, SHA-256) günceller.
Derlenmiş uygulama açılışta ve 6 saatte bir kontrol eder; yeni sürümü indirir, hash'ini doğrular, indirme yoksa kendini kapatıp değiştirir ve yeniden başlatır. İlk kurulum için Release'den `ViDDoWN.exe` indirilir.

## v1.5.0: daha çok site
- Açılışta "Desteklenen siteler ve uygulamalar" penceresi; "Bir daha gösterme" işaretlenirse güncellemeye kadar gizlenir.
- Android: Menü → "Tarayıcıdan yakala": listede olmayan sitede videoyu oynat, ağdaki HLS/DASH/MP4/MP3 akışı yakalanıp indirilir (referer/çerez/UA ile).
- Canlı yayınlar artık kaydedilir (yayın bitene veya Durdur'a kadar).
- Masaüstü: yt-dlp desteklemeyen fotoğraf/albüm bağlantıları gallery-dl ile indirilir (yedek yol; yt-dlp akışı değişmedi). Android'de gallery-dl yok (cihazda denenemediği için eklenmedi).
