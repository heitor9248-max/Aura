package com.aura.assistente

import android.animation.ValueAnimator
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.view.animation.LinearEasing
import android.widget.ImageView
import com.aura.assistente.core.Config

/**
 * BOTAO FLUTUANTE DA AURA
 *
 * Aparece por cima dos outros aplicativos quando a Aura esta ouvindo
 * ou pensando. Fica visivel por dez segundos e desaparece sozinho.
 *
 * O botao pode ser arrastado para qualquer posicao da tela; a posicao
 * escolhida e lembrada.
 */
class AuraBotao : Service() {

    private var janela: WindowManager? = null
    private var visao: View? = null
    private var parametros: WindowManager.LayoutParams? = null
    private var animacao: ValueAnimator? = null

    private var xInicial = 0f
    private var yInicial = 0f
    private var toqueX = 0f
    private var toqueY = 0f
    private var arrastando = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        janela = getSystemService(Context.WINDOW_SERVICE) as WindowManager
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACAO_MOSTRAR -> mostrar()
            ACAO_ESCONDER -> esconder()
            ACAO_ALTERNAR -> if (visao == null) mostrar() else esconder()
        }
        return START_NOT_STICKY
    }

    /** Cria e mostra o botao, se ainda nao estiver na tela. */
    private fun mostrar() {
        if (visao != null) {
            reagendarSaida()
            return
        }

        val tipo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE

        val p = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            tipo,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = prefs().getInt("x", 40)
            y = prefs().getInt("y", 120)
        }

        val v = LayoutInflater.from(this).inflate(R.layout.widget_botao, null)
        val icone = v.findViewById<ImageView>(R.id.botao_aura)

        // Arrastar o botao pela tela
        icone.setOnTouchListener { _, evento ->
            when (evento.action) {
                MotionEvent.ACTION_DOWN -> {
                    xInicial = p.x.toFloat()
                    yInicial = p.y.toFloat()
                    toqueX = evento.rawX
                    toqueY = evento.rawY
                    arrastando = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = evento.rawX - toqueX
                    val dy = evento.rawY - toqueY
                    if (dx > 12f || dy > 12f || dx < -12f || dy < -12f) arrastando = true
                    p.x = (xInicial + dx).toInt()
                    p.y = (yInicial + dy).toInt()
                    janela?.updateViewLayout(visao, p)
                    true
                }
                MotionEvent.ACTION_UP -> {
                    prefs().edit().putInt("x", p.x).putInt("y", p.y).apply()
                    if (!arrastando) abrirAura()
                    reagendarSaida()
                    true
                }
                else -> false
            }
        }

        try {
            janela?.addView(v, p)
            visao = v
            parametros = p
            iniciarPulso(icone)
            reagendarSaida()
        } catch (e: Exception) {
            // Sem a permissao "Exibir sobre outros apps" o Android recusa aqui.
            visao = null
            stopSelf()
        }
    }

    /** Faz o circulo pulsar enquanto esta visivel. */
    private fun iniciarPulso(icone: ImageView) {
        animacao?.cancel()
        animacao = ValueAnimator.ofFloat(1f, 1.15f, 1f).apply {
            duration = 1400
            repeatCount = ValueAnimator.INFINITE
            interpolator = LinearEasing
            addUpdateListener {
                val e = it.animatedValue as Float
                icone.scaleX = e
                icone.scaleY = e
            }
            start()
        }
    }

    private fun reagendarSaida() {
        visao?.removeCallbacks(esconderDepois)
        visao?.postDelayed(esconderDepois, Config.SEGUNDOS_BOTAO_VISIVEL * 1000L)
    }

    private val esconderDepois = Runnable { esconder() }

    private fun esconder() {
        animacao?.cancel()
        animacao = null
        visao?.let {
            try { janela?.removeView(it) } catch (e: Exception) { }
        }
        visao = null
        parametros = null
        stopSelf()
    }

    private fun abrirAura() {
        val i = Intent(this, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(i)
        esconder()
    }

    private fun prefs() = getSharedPreferences("aura_botao", Context.MODE_PRIVATE)

    override fun onDestroy() {
        animacao?.cancel()
        visao?.let {
            try { janela?.removeView(it) } catch (e: Exception) { }
        }
        visao = null
        super.onDestroy()
    }

    companion object {
        const val ACAO_MOSTRAR = "com.aura.assistente.MOSTRAR_BOTAO"
        const val ACAO_ESCONDER = "com.aura.assistente.ESCONDER_BOTAO"
        const val ACAO_ALTERNAR = "com.aura.assistente.ALTERNAR_BOTAO"

        fun mostrar(ctx: Context) {
            ctx.startService(Intent(ctx, AuraBotao::class.java).setAction(ACAO_MOSTRAR))
        }

        fun esconder(ctx: Context) {
            ctx.startService(Intent(ctx, AuraBotao::class.java).setAction(ACAO_ESCONDER))
        }

        fun alternar(ctx: Context) {
            ctx.startService(Intent(ctx, AuraBotao::class.java).setAction(ACAO_ALTERNAR))
        }
    }
}
