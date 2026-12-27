package com.sensvip.app

import android.Manifest
import android.app.Activity
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.webkit.JavascriptInterface

/** Funcoes nativas que o app (pagina web) chama pelo objeto "Android". */
class Bridge(private val act: Activity) {

    @JavascriptInterface
    fun canWrite(): Boolean = Settings.System.canWrite(act)

    @JavascriptInterface
    fun openWritePermission() {
        act.runOnUiThread {
            val i = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, Uri.parse("package:" + act.packageName))
            act.startActivity(i)
        }
    }

    @JavascriptInterface
    fun openBatterySaver() {
        act.runOnUiThread {
            try {
                act.startActivity(Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS))
            } catch (e: Exception) {
                act.startActivity(Intent(Settings.ACTION_SETTINGS))
            }
        }
    }

    @JavascriptInterface
    fun setRefreshRate(hz: Int): String {
        if (!Settings.System.canWrite(act)) return "Libere a permissão primeiro."
        return try {
            Settings.System.putFloat(act.contentResolver, "min_refresh_rate", hz.toFloat())
            Settings.System.putFloat(act.contentResolver, "peak_refresh_rate", hz.toFloat())
            "Pedido enviado: $hz Hz. Se a tela não mudar, seu celular usa outro ajuste (veja Configurações > Tela)."
        } catch (e: Exception) {
            "Não foi possível mudar: ${e.message}"
        }
    }

    @JavascriptInterface
    fun resetRefreshRate(): String {
        if (!Settings.System.canWrite(act)) return "Libere a permissão primeiro."
        return try {
            Settings.System.putFloat(act.contentResolver, "min_refresh_rate", 0f)
            Settings.System.putFloat(act.contentResolver, "peak_refresh_rate", 0f)
            "Taxa da tela voltou ao padrão."
        } catch (e: Exception) {
            "Não foi possível voltar: ${e.message}"
        }
    }

    @JavascriptInterface
    fun notifica(titulo: String, texto: String) {
        act.runOnUiThread {
            if (Build.VERSION.SDK_INT >= 33 &&
                act.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) {
                act.requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
                return@runOnUiThread
            }
            val nm = act.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(NotificationChannel("dicas", "Dicas", NotificationManager.IMPORTANCE_DEFAULT))
            val n = android.app.Notification.Builder(act, "dicas")
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(titulo)
                .setContentText(texto)
                .build()
            nm.notify(1, n)
        }
    }
}
