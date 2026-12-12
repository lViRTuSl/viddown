package com.viddown

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val SITE_GROUPS = listOf(
    "Video ve sosyal medya" to "YouTube · X (Twitter) · Instagram · TikTok · Facebook · Reddit · Vimeo · Dailymotion · Twitch · " +
        "Pinterest · Tumblr · Bluesky · Threads · LinkedIn · Snapchat · VK · OK.ru · Bilibili · Rumble · Kick · Odysee · Streamable · Imgur · 9GAG",
    "Müzik ve ses" to "SoundCloud · Bandcamp · Mixcloud · Audiomack (yalnızca ses kaynakları otomatik MP3)",
    "Canlı yayın kaydı" to "Twitch · YouTube · Kick ve benzeri (yayın bitene kadar veya Durdur'a basana kadar kaydeder)",
    "Haber, TV ve diğerleri" to "TED · BBC · CNN · ARTE · NBC ve yt-dlp'nin desteklediği 1000+ site",
    "Listede olmayan siteler" to "Menü → \"Tarayıcıdan yakala\": siteyi uygulama içinde açıp videoyu oynat, bulunan akışı indir",
    "Uygulamalardan" to "Paylaş menüsü → ViDDoWN, bağlantıya dokunma veya metin seçip \"ViDDoWN ile indir\"",
)

/** Açılışta bilgi amaçlı gösterilir. [onClose] "bir daha gösterme" seçili mi bilgisini verir. */
@Composable
fun SupportedSitesDialog(onClose: (Boolean) -> Unit) {
    var hide by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = { onClose(hide) },
        title = { Text("Desteklenen siteler ve uygulamalar", fontSize = 18.sp) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                SITE_GROUPS.forEach { (t, b) ->
                    Text(t, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Text(b, fontSize = 12.sp, lineHeight = 16.sp)
                    Spacer(Modifier.height(8.dp))
                }
                Row(Modifier.clickable { hide = !hide }, verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = hide, onCheckedChange = { hide = it })
                    Text("Bir daha gösterme (güncellemeden sonra yine gösterilir)", fontSize = 12.sp)
                }
            }
        },
        confirmButton = { TextButton(onClick = { onClose(hide) }) { Text("Tamam") } },
    )
}
