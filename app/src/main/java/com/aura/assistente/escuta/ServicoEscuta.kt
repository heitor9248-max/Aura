package com.aura.assistente.escuta

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.aura.assistente.MainActivity
import com.aura.assistente.core.Config

/**
 * Servico em primeiro plano que mantem a Aura escutando a palavra-chave
 * com o app em segundo plano ou a tela bloqueada.
 *
 * REGRA DO ANDROID 14+: este servico so pode ser iniciado com o app
 * visivel na tela, porque o microfone e uma permissao "while-in-use".
 * Depois de iniciado, ele continua rodando normalmente.
 */
class ServicoEscuta : Service() {

    private lateinit var detector: DetectorPalavra

    override fun onCreate() {
        super.onCreate()
        detector = DetectorPalavra(this)
        detector.aoDetectar = { aoOuvirPalavra() }
        criarCanal()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACAO_PARAR) {
            pararTudo()
            return START_NOT_STICKY
        }

        startForeground(
            ID_NOTIFICACAO,
            notificacao("Escutando a palavra de ativacao..."),
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q)
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE else 0)

        when (val r = detector.ligar()) {
            is DetectorPalavra.Resultado.Ligado -> {
                val aviso = if (r.palavraPersonalizada)
                    "Escutando a palavra \"Aura\""
                else
                    "Escutando \"" + nomeAmigavel() + "\" (modelo de teste)"
                atualizarNotificacao(aviso)
                enviarParaTela("Escuta continua ativa. " + aviso)
            }
            DetectorPalavra.Resultado.JaLigado -> { /* nada a fazer */ }
            is DetectorPalavra.Resultado.Erro ->
                encerrarComAviso("Nao foi possivel iniciar a escuta: " + r.motivo)
        }

        return START_STICKY
    }

    private fun nomeAmigavel(): String = when (Config.MODELO_EMBUTIDO.uppercase()) {
        "ALEXA"       -> "Alexa"
        "HEY_MYCROFT" -> "Hey Mycroft"
        else          -> "Hey Jarvis"
    }

    /**
     * A palavra foi detectada. A escuta e desligada enquanto a Aura
     * responde, para ela nao disparar a si mesma. A tela religa depois.
     */
    private fun aoOuvirPalavra() {
        detector.desligar()
        enviarParaTela(EXTRA_PALAVRA_DETECTADA)
    }

    private fun encerrarComAviso(mensagem: String) {
        enviarParaTela(mensagem)
        stopSelf()
    }

    private fun pararTudo() {
        detector.desligar()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun enviarParaTela(texto: String) {
        sendBroadcast(Intent(ACAO_ATUALIZAR)
            .setPackage(packageName)
            .putExtra(EXTRA_TEXTO, texto))
    }

    // ------------------------------------------------------ Notificacao
    private fun criarCanal() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(NotificationChannel(
                CANAL, "Escuta da Aura", NotificationManager.IMPORTANCE_LOW).apply {
                description = "Aviso permanente enquanto a Aura escuta a palavra-chave"
            })
        }
    }

    private fun notificacao(texto: String): Notification {
        val abrir = PendingIntent.getActivity(this, 0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

        val parar = PendingIntent.getService(this, 1,
            Intent(this, ServicoEscuta::class.java).setAction(ACAO_PARAR),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

        return NotificationCompat.Builder(this, CANAL)
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setContentTitle("Aura ativa")
            .setContentText(texto)
            .setContentIntent(abrir)
            .addAction(0, "Desligar", parar)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun atualizarNotificacao(texto: String) {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(ID_NOTIFICACAO, notificacao(texto))
    }

    override fun onDestroy() {
        detector.desligar()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val CANAL = "aura_escuta"
        const val ID_NOTIFICACAO = 101

        const val ACAO_PARAR = "com.aura.assistente.PARAR_ESCUTA"
        const val ACAO_ATUALIZAR = "com.aura.assistente.ATUALIZAR"
        const val EXTRA_TEXTO = "texto"
        const val EXTRA_PALAVRA_DETECTADA = "PALAVRA_DETECTADA"

        /** Inicie isto SOMENTE com o app visivel. */
        fun iniciar(ctx: Context) {
            val i = Intent(ctx, ServicoEscuta::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                ctx.startForegroundService(i)
            else
                ctx.startService(i)
        }

        fun parar(ctx: Context) {
            ctx.startService(Intent(ctx, ServicoEscuta::class.java)
                .setAction(ACAO_PARAR))
        }
    }
}
