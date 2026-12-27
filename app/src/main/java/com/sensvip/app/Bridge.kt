package com.sensvip.app

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.webkit.JavascriptInterface

/** Funcoes nativas que o app (pagina web) chama pelo objeto "Android". */
class Bridge(private val act: Activity) {

    @Suppress("DEPRECATION")
    @JavascriptInterface
    fun versao(): Int = try {
        val i = act.packageManager.getPackageInfo(act.packageName, 0)
        if (Build.VERSION.SDK_INT >= 28) i.longVersionCode.toInt() else i.versionCode
    } catch (e: Exception) { 0 }

    @JavascriptInterface
    fun abrirLink(url: String) {
        act.runOnUiThread { act.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
    }

    @JavascriptInterface
    fun canWrite(): Boolean = Settings.System.canWrite(act)

    @JavascriptInterface
    fun openWritePermission() {
        act.runOnUiThread {
            act.startActivity(Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, Uri.parse("package:" + act.packageName)))
        }
    }

    @JavascriptInterface
    fun abrir(tela: String) {
        val acao = when (tela) {
            "tela" -> Settings.ACTION_DISPLAY_SETTINGS
            "bateria" -> Settings.ACTION_BATTERY_SAVER_SETTINGS
            "dev" -> Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS
            "sem_fio" -> "android.settings.ADB_WIRELESS_SETTINGS"
            "som" -> Settings.ACTION_SOUND_SETTINGS
            "armazenamento" -> Settings.ACTION_INTERNAL_STORAGE_SETTINGS
            "apps" -> Settings.ACTION_APPLICATION_SETTINGS
            "rede" -> Settings.ACTION_WIRELESS_SETTINGS
            else -> Settings.ACTION_SETTINGS
        }
        act.runOnUiThread {
            try {
                act.startActivity(Intent(acao))
            } catch (e: Exception) {
                try {
                    val alt = if (tela == "sem_fio") Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS else Settings.ACTION_SETTINGS
                    act.startActivity(Intent(alt))
                } catch (e2: Exception) {
                    act.startActivity(Intent(Settings.ACTION_SETTINGS))
                }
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
    fun getBrightness(): Int = try {
        (Settings.System.getInt(act.contentResolver, Settings.System.SCREEN_BRIGHTNESS) * 100 / 255).coerceIn(5, 100)
    } catch (e: Exception) { 50 }

    @JavascriptInterface
    fun setBrightness(pct: Int) {
        if (!Settings.System.canWrite(act)) return
        try {
            Settings.System.putInt(act.contentResolver, Settings.System.SCREEN_BRIGHTNESS_MODE, Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL)
            Settings.System.putInt(act.contentResolver, Settings.System.SCREEN_BRIGHTNESS, (pct.coerceIn(5, 100) * 255 / 100).coerceIn(1, 255))
        } catch (e: Exception) { }
    }
}
