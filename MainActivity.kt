package com.znyt.aincradpro

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.*

class MainActivity : Activity() {
    private val bg = Color.rgb(10, 13, 22)
    private val panel = Color.rgb(22, 28, 43)
    private val accent = Color.rgb(95, 130, 255)
    private val muted = Color.rgb(160, 170, 190)
    private lateinit var content: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        show("Início")
    }

    private fun show(page: String) {
        val outer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding(dp(18), dp(20), dp(18), dp(12))
        }
        val scroll = ScrollView(this)
        content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(content)
        outer.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, dp(10), 0, 0)
        }
        listOf("Início", "Jogos", "Drivers", "Sistema").forEach { item ->
            val b = Button(this).apply {
                text = item
                isAllCaps = false
                textSize = 11f
                setTextColor(if (item == page) Color.WHITE else muted)
                setBackgroundTintList(android.content.res.ColorStateList.valueOf(if (item == page) accent else panel))
                setOnClickListener { show(item) }
            }
            nav.addView(b, LinearLayout.LayoutParams(0, dp(48), 1f).apply { setMargins(dp(3),0,dp(3),0) })
        }
        outer.addView(nav)
        setContentView(outer)

        when (page) {
            "Início" -> home()
            "Jogos" -> games()
            "Drivers" -> drivers()
            "Sistema" -> system()
        }
    }

    private fun home() {
        title("AINCRAD PRO", "BY ZNYT  •  CENTRAL DE CONTROLE")
        card("Bem-vindo ao Aincrad Pro", "Seu painel Android para organizar jogos e consultar informações do dispositivo.")
        card("Modo sem root", "Este aplicativo não solicita root nem altera o kernel. Recursos que exigem privilégios de administrador ficam apenas informativos.")
        val row = TextView(this).apply {
            text = "ACESSO RÁPIDO"
            setTextColor(muted); textSize = 12f; setPadding(2, dp(18), 0, dp(8))
        }
        content.addView(row)
        action("Ver jogos instalados") { show("Jogos") }
        action("Consultar drivers") { show("Drivers") }
        action("Informações do dispositivo") { show("Sistema") }
    }

    private fun games() {
        title("SEUS JOGOS", "APLICATIVOS COM ÍCONE DE INICIALIZAÇÃO")
        val pm = packageManager
        val intent = Intent(Intent.ACTION_MAIN, null).addCategory(Intent.CATEGORY_LAUNCHER)
        val apps = if (android.os.Build.VERSION.SDK_INT >= 33)
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0))
        else @Suppress("DEPRECATION") pm.queryIntentActivities(intent, 0)
        val own = packageName
        val filtered = apps.filter { it.activityInfo.packageName != own }
            .distinctBy { it.activityInfo.packageName }
            .sortedBy { it.loadLabel(pm).toString().lowercase() }
        if (filtered.isEmpty()) card("Nenhum jogo encontrado", "Não foram encontrados aplicativos lançáveis.")
        filtered.forEach { info ->
            val name = info.loadLabel(pm).toString()
            val pkg = info.activityInfo.packageName
            val item = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(12), dp(10), dp(8), dp(10)); setBackgroundColor(panel)
            }
            val icon = ImageView(this).apply { setImageDrawable(info.loadIcon(pm)) }
            item.addView(icon, LinearLayout.LayoutParams(dp(42), dp(42)))
            val labels = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(10),0,0,0) }
            labels.addView(TextView(this).apply { text=name; setTextColor(Color.WHITE); textSize=15f })
            labels.addView(TextView(this).apply { text=pkg; setTextColor(muted); textSize=10f })
            item.addView(labels, LinearLayout.LayoutParams(0, -2, 1f))
            val open = Button(this).apply {
                text="Abrir"; isAllCaps=false; setOnClickListener {
                    val launch = pm.getLaunchIntentForPackage(pkg)
                    if (launch != null) startActivity(launch)
                }
            }
            item.addView(open)
            content.addView(item, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin=dp(8) })
        }
    }

    private fun drivers() {
        title("DRIVERS & MÓDULOS", "CONSULTA SEGURA • SEM ROOT")
        card("Catálogo de compatibilidade", "Esta versão inicial não instala nem carrega drivers. Ela serve como painel informativo para evitar alterações incompatíveis.")
        card("Drivers de kernel", "Carregar módulos .ko normalmente exige suporte específico do kernel e privilégios elevados. Não é possível garantir instalação universal sem root.")
        card("Próxima etapa", "Adicionar catálogo assinado de drivers, validação de fabricante, arquitetura e versão do kernel. Nenhum script externo é executado.")
        action("Ver informações do sistema") { show("Sistema") }
    }

    private fun system() {
        title("SISTEMA", "DADOS DISPONÍVEIS SEM ROOT")
        val b = android.os.Build.VERSION.RELEASE ?: "—"
        val sdk = android.os.Build.VERSION.SDK_INT
        val maker = android.os.Build.MANUFACTURER ?: "—"
        val model = android.os.Build.MODEL ?: "—"
        val abi = android.os.Build.SUPPORTED_ABIS.firstOrNull() ?: "—"
        val kernel = try {
            System.getProperty("os.version") ?: "Indisponível"
        } catch (_: Exception) { "Indisponível" }
        listOf(
            "Fabricante" to maker, "Modelo" to model, "Android" to b,
            "Nível da API" to sdk.toString(), "Arquitetura" to abi, "Kernel" to kernel,
            "Root" to "Não solicitado / não verificado"
        ).forEach { (k,v) -> card(k, v) }
    }

    private fun title(t: String, sub: String) {
        content.addView(TextView(this).apply {
            text=t; textSize=25f; setTextColor(Color.WHITE); typeface=Typeface.DEFAULT_BOLD
            setPadding(0, dp(8), 0, dp(3))
        })
        content.addView(TextView(this).apply {
            text=sub; textSize=10f; setTextColor(accent); setPadding(0,0,0,dp(18))
        })
    }

    private fun card(head: String, body: String) {
        val box = LinearLayout(this).apply {
            orientation=LinearLayout.VERTICAL; setPadding(dp(15),dp(14),dp(15),dp(14))
            setBackgroundColor(panel)
        }
        box.addView(TextView(this).apply {
            text=head; textSize=15f; typeface=Typeface.DEFAULT_BOLD; setTextColor(Color.WHITE)
        })
        box.addView(TextView(this).apply {
            text=body; textSize=12f; setTextColor(muted); setPadding(0,dp(7),0,0)
        })
        content.addView(box, LinearLayout.LayoutParams(-1,-2).apply { bottomMargin=dp(10) })
    }

    private fun action(label: String, click: () -> Unit) {
        val b = Button(this).apply {
            text=label; isAllCaps=false; setTextColor(Color.WHITE)
            setBackgroundTintList(android.content.res.ColorStateList.valueOf(accent))
            setOnClickListener { click() }
        }
        content.addView(b, LinearLayout.LayoutParams(-1, dp(50)).apply { bottomMargin=dp(9) })
    }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
}
