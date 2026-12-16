package com.aura.assistente.core

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import java.util.Calendar

/** Guarda lembretes e dispara notificacao na hora marcada. */
object Lembretes {

    private const val CANAL = "aura_lembretes"
    private const val PREFS = "aura_prefs"

    fun criar(ctx: Context, texto: String, hora: Int, minuto: Int, emMinutos: Int? = null): String {
        val cal = Calendar.getInstance()
        if (emMinutos != null) {
            cal.add(Calendar.MINUTE, emMinutos)
        } else {
            cal.set(Calendar.HOUR_OF_DAY, hora)
            cal.set(Calendar.MINUTE, minuto)
            cal.set(Calendar.SECOND, 0)
            if (cal.timeInMillis <= System.currentTimeMillis())
                cal.add(Calendar.DAY_OF_YEAR, 1)
        }

        val id = (System.currentTimeMillis() % 100000).toInt()
        val intent = Intent(ctx, ReceptorLembrete::class.java)
            .putExtra("texto", texto)
            .putExtra("id", id)

        val pi = PendingIntent.getBroadcast(ctx, id, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        try {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pi)
        } catch (e: SecurityException) {
            return "Preciso da permissao de alarmes exatos para lembrar voce."
        }

        salvar(ctx, texto)
        val h = cal.get(Calendar.HOUR_OF_DAY); val m = cal.get(Calendar.MINUTE)
        return "Lembrete salvo para as %02d:%02d.".format(h, m)
    }

    private fun salvar(ctx: Context, texto: String) {
        val p = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val atual = p.getString("lista", "").orEmpty()
        p.edit().putString("lista", atual + texto + "\n").apply()
    }

    fun listar(ctx: Context): String {
        val p = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val lista = p.getString("lista", "").orEmpty().trim()
        if (lista.isBlank()) return "Voce nao tem lembretes salvos."
        return "Seus lembretes sao: " + lista.replace("\n", ", ")
    }

    fun limpar(ctx: Context) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString("lista", "").apply()
    }

    fun mostrar(ctx: Context, texto: String, id: Int) {
        val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            nm.createNotificationChannel(NotificationChannel(
                CANAL, "Lembretes da Aura", NotificationManager.IMPORTANCE_HIGH))
        }
        val n = NotificationCompat.Builder(ctx, CANAL)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Aura - Lembrete")
            .setContentText(texto)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()
        nm.notify(id, n)
    }
}

/** Recebe o alarme e mostra a notificacao. */
class ReceptorLembrete : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        val texto = intent.getStringExtra("texto").orEmpty()
        val id = intent.getIntExtra("id", 0)
        Lembretes.mostrar(ctx, texto, id)
    }
}
