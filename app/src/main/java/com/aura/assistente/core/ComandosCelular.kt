package com.aura.assistente.core

import android.Manifest
import android.app.SearchManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.Uri
import android.provider.AlarmClock
import android.provider.ContactsContract
import android.provider.MediaStore
import android.provider.Settings
import androidx.core.content.ContextCompat
import java.net.URLEncoder

/**
 * Executa os comandos que mexem no proprio celular.
 * Devolve um texto curto: o que a Aura vai FALAR depois de agir,
 * ou null quando o comando nao era de celular (e deve ir para a IA).
 */
class ComandosCelular(private val ctx: Context) {

    var lanternaAcesa = false
        private set

    fun executar(fraseOriginal: String): String? {
        val f = fraseOriginal.lowercase().trim()
            .replace("á", "a").replace("ã", "a").replace("â", "a")
            .replace("é", "e").replace("ê", "e").replace("í", "i")
            .replace("ó", "o").replace("ô", "o").replace("ú", "u")
            .replace("ç", "c")

        return when {

            // ---------- APLICATIVOS ----------
            tem(f, "abra o whatsapp", "abrir whatsapp", "abre whatsapp") ->
                abrirPacote("com.whatsapp", "WhatsApp")

            tem(f, "abra o instagram", "abrir instagram", "abre instagram") ->
                abrirPacote("com.instagram.android", "Instagram")

            tem(f, "abra o facebook", "abrir facebook", "abre facebook") ->
                abrirPacote("com.facebook.katana", "Facebook")

            tem(f, "abra o youtube", "abrir youtube", "abre youtube") ->
                abrirPacote("com.google.android.youtube", "YouTube")

            tem(f, "abra o spotify", "abrir spotify", "abre spotify") ->
                abrirPacote("com.spotify.music", "Spotify")

            tem(f, "abra o telegram", "abrir telegram") ->
                abrirPacote("org.telegram.messenger", "Telegram")

            tem(f, "abra o tiktok", "abrir tiktok") ->
                abrirPacote("com.zhiliaoapp.musically", "TikTok")

            tem(f, "abra o picpay", "abrir picpay") ->
                abrirPacote("com.picpay", "PicPay")

            tem(f, "abra a camera", "abrir camera") -> {
                val i = Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                ctx.startActivity(i); "Abrindo a camera."
            }

            tem(f, "abra a galeria", "abrir galeria") -> {
                val i = Intent(Intent.ACTION_VIEW,
                    Uri.parse("content://media/internal/images/media"))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                try { ctx.startActivity(i) } catch (e: Exception) { }
                "Abrindo a galeria."
            }

            tem(f, "abra as configuracoes", "abrir configuracoes", "abra a configuracao") -> {
                ctx.startActivity(Intent(Settings.ACTION_SETTINGS)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                "Abrindo as configuracoes."
            }

            tem(f, "abra o wifi", "configuracoes de wifi") -> {
                ctx.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                "Abrindo o WiFi."
            }

            tem(f, "abra o bluetooth", "abrir bluetooth") -> {
                ctx.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                "Abrindo o Bluetooth."
            }

            // ---------- LANTERNA ----------
            tem(f, "acenda a lanterna", "ligue a lanterna", "ligar lanterna", "acender lanterna") -> {
                ligarLanterna(true); "Lanterna ligada."
            }
            tem(f, "apague a lanterna", "desligue a lanterna", "desligar lanterna", "apagar lanterna") -> {
                ligarLanterna(false); "Lanterna desligada."
            }

            // ---------- VOLUME ----------
            tem(f, "aumente o volume", "aumenta o volume", "sobe o volume") -> {
                ajustarVolume(AudioManager.ADJUST_RAISE, 2); "Volume aumentado."
            }
            tem(f, "diminua o volume", "abaixe o volume", "baixa o volume") -> {
                ajustarVolume(AudioManager.ADJUST_LOWER, 2); "Volume diminuido."
            }
            tem(f, "silencie", "modo silencioso", "deixe no silencioso") -> {
                val am = ctx.getSystemService(Context.AUDIO_SERVICE) as AudioManager
                am.ringerMode = AudioManager.RINGER_MODE_SILENT
                "Celular no modo silencioso."
            }

            // ---------- ALARME ----------
            tem(f, "me acorde", "crie um alarme", "coloque um alarme", "despertador") -> alarme(f)

            // ---------- WHATSAPP ----------
            f.startsWith("mande mensagem") || f.startsWith("envie mensagem") ||
            f.startsWith("manda mensagem") || f.startsWith("mensagem para") -> {
                val resto = f.substringAfter("mensagem").trim()
                    .removePrefix("para").trim()
                    .removePrefix("ao").removePrefix("a").trim()
                if (resto.isBlank()) {
                    abrirPacote("com.whatsapp", "WhatsApp")
                } else {
                    var nome = resto
                    var msg = ""
                    for (chave in listOf("dizendo que", "dizendo", "falando que",
                                         "falando", "escrevendo")) {
                        if (nome.contains(chave)) {
                            msg = nome.substringAfter(chave).trim()
                            nome = nome.substringBefore(chave).trim()
                            break
                        }
                    }
                    abrirWhatsApp(nome, msg)
                }
            }

            // ---------- MAPAS ----------
            f.startsWith("navegue para ") || f.startsWith("me leve para ") ||
            f.startsWith("rota para ") -> {
                val destino = f.substringAfter(" para ").trim()
                if (destino.isBlank()) null else {
                    val i = Intent(Intent.ACTION_VIEW,
                        Uri.parse("google.navigation:q=" +
                            URLEncoder.encode(destino, "UTF-8")))
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    try {
                        ctx.startActivity(i)
                    } catch (e: Exception) {
                        ctx.startActivity(Intent(Intent.ACTION_VIEW,
                            Uri.parse("geo:0,0?q=" + URLEncoder.encode(destino, "UTF-8")))
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    }
                    "Traçando a rota para $destino."
                }
            }

            // ---------- TELEFONE ----------
            f.startsWith("ligue para ") || f.startsWith("ligar para ") -> {
                val nome = f.substringAfter(" para ").trim()
                if (nome.isBlank()) null else ligar(nome)
            }

            // ---------- YOUTUBE COM BUSCA ----------
            f.startsWith("youtube ") || f.contains("no youtube") ||
            f.startsWith("toque ") || f.startsWith("coloque ") -> {
                var termo = f
                    .replace("no youtube", "")
                    .replace("youtube", "")
                    .removePrefix("toque ")
                    .removePrefix("coloque ")
                    .replace("a musica de", "")
                    .replace("a musica do", "")
                    .replace("a musica da", "")
                    .replace("a musica", "")
                    .replace("musica de", "")
                    .replace("musica do", "")
                    .replace("musica da", "")
                    .replace("musica", "")
                    .replace(" de ", " ")
                    .replace(" do ", " ")
                    .replace(" da ", " ")
                    .trim()
                if (termo.isBlank()) null else {
                    val i = Intent(Intent.ACTION_VIEW,
                        Uri.parse("https://www.youtube.com/results?search_query=" +
                            URLEncoder.encode(termo, "UTF-8")))
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    ctx.startActivity(i)
                    "Abrindo o YouTube com $termo."
                }
            }

            // ---------- PESQUISA ----------
            f.startsWith("pesquise ") || f.startsWith("pesquisar ") ||
            f.startsWith("procure ") || f.startsWith("busque ") -> {
                val termo = f.substringAfter(" ").trim()
                if (termo.isBlank()) null else {
                    val i = Intent(Intent.ACTION_WEB_SEARCH)
                        .putExtra(SearchManager.QUERY, termo)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    ctx.startActivity(i)
                    "Pesquisando $termo."
                }
            }

            // ---------- BATERIA ----------
            tem(f, "nivel da bateria", "quanta bateria", "como esta a bateria") ->
                nivelBateria()

            else -> null
        }
    }

    // ----------------------------- Implementacoes -----------------------------

    private fun tem(texto: String, vararg chaves: String) =
        chaves.any { texto.contains(it) }

    private fun abrirPacote(pacote: String, nomeAmigavel: String): String {
        val i = ctx.packageManager.getLaunchIntentForPackage(pacote)
            ?: return "Nao encontrei o $nomeAmigavel instalado neste celular."
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        ctx.startActivity(i)
        return "Abrindo o $nomeAmigavel."
    }

    private fun ligarLanterna(ligar: Boolean) {
        try {
            val cm = ctx.getSystemService(Context.CAMERA_SERVICE) as CameraManager
            val id = cm.cameraIdList.firstOrNull {
                cm.getCameraCharacteristics(it)
                    .get(android.hardware.camera2.CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            } ?: return
            cm.setTorchMode(id, ligar)
            lanternaAcesa = ligar
        } catch (e: Exception) { }
    }

    private fun ajustarVolume(direcao: Int, passos: Int) {
        val am = ctx.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        repeat(passos) { am.adjustStreamVolume(AudioManager.STREAM_MUSIC, direcao, 0) }
    }

    private fun alarme(f: String): String {
        val regex = Regex("""(\d{1,2})\s*(?:h|:|e)\s*(\d{2})?""")
        val achado = regex.find(f.substringAfter("as", f))
        val h = achado?.groupValues?.get(1)?.toIntOrNull() ?: 7
        val m = achado?.groupValues?.get(2)?.toIntOrNull() ?: 0

        val i = Intent(AlarmClock.ACTION_SET_ALARM).apply {
            putExtra(AlarmClock.EXTRA_HOUR, h)
            putExtra(AlarmClock.EXTRA_MINUTES, m)
            putExtra(AlarmClock.EXTRA_MESSAGE, "Aura")
            putExtra(AlarmClock.EXTRA_SKIP_UI, true)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            ctx.startActivity(i)
            "Alarme criado para as %02d:%02d.".format(h, m)
        } catch (e: Exception) {
            "Nao consegui criar o alarme. Verifique a permissao de alarmes."
        }
    }

    private fun ligar(nome: String): String {
        if (ContextCompat.checkSelfPermission(ctx, Manifest.permission.CALL_PHONE)
            != PackageManager.PERMISSION_GRANTED) {
            return "Preciso da permissao de telefone para ligar."
        }
        val numero = buscarNumero(nome)
            ?: return "Nao encontrei $nome nos seus contatos."
        val i = Intent(Intent.ACTION_CALL, Uri.parse("tel:" + numero))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return try {
            ctx.startActivity(i); "Ligando para $nome."
        } catch (e: Exception) { "Nao consegui completar a ligacao." }
    }

    private fun buscarNumero(nome: String): String? {
        if (ContextCompat.checkSelfPermission(ctx, Manifest.permission.READ_CONTACTS)
            != PackageManager.PERMISSION_GRANTED) return null
        val uri = Uri.withAppendedPath(
            ContactsContract.CommonDataKinds.Phone.CONTENT_FILTER_URI,
            Uri.encode(nome))
        ctx.contentResolver.query(uri,
            arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER),
            null, null, null)?.use { c ->
            if (c.moveToFirst()) return c.getString(0)
        }
        return null
    }

    private fun abrirWhatsApp(nomeContato: String, mensagem: String): String {
        val temWhats = try {
            ctx.packageManager.getPackageInfo("com.whatsapp", 0); true
        } catch (e: Exception) { false }

        val numero = buscarNumero(nomeContato)

        val i = when {
            numero != null -> {
                val limpo = numero.replace(Regex("[^0-9+]"), "")
                val texto = if (mensagem.isBlank()) "" else
                    "?text=" + URLEncoder.encode(mensagem, "UTF-8")
                Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$limpo$texto"))
            }
            temWhats -> {
                Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://wa.me/?text=" +
                        URLEncoder.encode(mensagem, "UTF-8")))
            }
            else -> {
                Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:"))
                    .putExtra("sms_body", mensagem)
            }
        }
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        return try {
            ctx.startActivity(i)
            when {
                numero == null -> "Nao achei $nomeContato nos contatos. Abri o mensageiro para voce escolher."
                mensagem.isBlank() -> "Abri a conversa com $nomeContato."
                else -> "Mensagem escrita para $nomeContato. Toque em enviar."
            }
        } catch (e: Exception) { "Nao consegui abrir o mensageiro." }
    }

    private fun nivelBateria(): String {
        val bm = ctx.getSystemService(Context.BATTERY_SERVICE) as android.os.BatteryManager
        val nivel = bm.getIntProperty(android.os.BatteryManager.BATTERY_PROPERTY_CAPACITY)
        return "A bateria esta em $nivel por cento."
    }
}
