package org.luxverse.app.ui

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

/**
 * L.U.X. VERSE — APP NATIVA (2.0.0)
 * ------------------------------------------------------------
 * Nessuna WebView: ogni schermata e' costruita con View native e
 * parla con le API del sito via HTTPS. Palette del sito: nero,
 * bianco, oro. Il motore IA locale (C++) resta in LocalAiActivity.
 */
class MainActivity : AppCompatActivity() {

    // ---------- palette ----------
    private val ink = Color.parseColor("#0A0B0D")
    private val surface = Color.parseColor("#101214")
    private val surface2 = Color.parseColor("#15181C")
    private val line = Color.parseColor("#22FFFFFF")
    private val gold = Color.parseColor("#C9A86A")
    private val goldSoft = Color.parseColor("#1AC9A86A")
    private val white = Color.parseColor("#FFFFFF")
    private val dim = Color.parseColor("#B9BEC4")
    private val mute = Color.parseColor("#8E949A")

    private lateinit var content: FrameLayout
    private lateinit var tabs: LinearLayout
    private val ui = Handler(Looper.getMainLooper())
    private val net = Executors.newFixedThreadPool(3)
    private val history = ArrayList<Pair<String, String>>()
    private var screen = "home"

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(ink)
        }
        content = FrameLayout(this).apply {
            setBackgroundColor(ink)
            layoutParams = LinearLayout.LayoutParams(-1, 0, 1f)
        }
        tabs = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(surface)
            setPadding(dp(8), dp(6), dp(8), dp(10))
            layoutParams = LinearLayout.LayoutParams(-1, -2)
        }
        root.addView(content)
        root.addView(topLine())
        root.addView(tabs)
        setContentView(root)

        buildTabs()
        go("home")

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (screen != "home") {
                    go("home")
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })
    }

    // ---------- componenti ----------
    private fun topLine(): View = View(this).apply {
        setBackgroundColor(Color.parseColor("#33C9A86A"))
        layoutParams = LinearLayout.LayoutParams(-1, dp(1))
    }

    private fun card(pad: Int = 16): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(pad), dp(pad), dp(pad), dp(pad))
        background = GradientDrawable().apply {
            setColor(surface)
            cornerRadius = dp(14).toFloat()
            setStroke(dp(1), line)
        }
    }

    private fun txt(s: String, size: Float = 14f, color: Int = white, bold: Boolean = false): TextView =
        TextView(this).apply {
            text = s
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(Typeface.DEFAULT_BOLD)
            setLineSpacing(dp(3).toFloat(), 1f)
        }

    private fun label(s: String): TextView = txt(s.uppercase(), 10f, mute, true).apply {
        letterSpacing = 0.16f
        setPadding(0, 0, 0, dp(6))
    }

    private fun btn(text: String, primary: Boolean = false, onClick: () -> Unit): TextView =
        TextView(this).apply {
            this.text = text
            textSize = 13f
            gravity = Gravity.CENTER
            setTypeface(Typeface.DEFAULT_BOLD)
            setTextColor(if (primary) ink else white)
            setPadding(dp(16), dp(11), dp(16), dp(11))
            background = GradientDrawable().apply {
                setColor(if (primary) gold else surface2)
                cornerRadius = dp(10).toFloat()
                setStroke(dp(1), if (primary) gold else line)
            }
            isClickable = true
            setOnClickListener { onClick() }
        }

    private fun scroll(body: LinearLayout): ScrollView = ScrollView(this).apply {
        setBackgroundColor(ink)
        isFillViewport = true
        addView(body, ViewGroup.LayoutParams(-1, -2))
    }

    private fun page(title: String, subtitle: String? = null, body: LinearLayout.() -> Unit): View {
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(26))
        }
        col.addView(label("L.U.X. Verse"))
        col.addView(txt(title, 26f, white, true))
        if (subtitle != null) {
            col.addView(txt(subtitle, 13.5f, dim).apply { setPadding(0, dp(6), 0, 0) })
        }
        col.addView(View(this).apply { layoutParams = LinearLayout.LayoutParams(-1, dp(18)) })
        col.body()
        return scroll(col)
    }

    private fun show(v: View) {
        content.removeAllViews()
        content.addView(v, FrameLayout.LayoutParams(-1, -1))
    }

    // ---------- navigazione ----------
    private data class Tab(val id: String, val label: String)

    private val tabList = listOf(
        Tab("home", "Home"),
        Tab("catalog", "Catalogo"),
        Tab("chat", "Chat AI"),
        Tab("more", "Altro")
    )

    private fun buildTabs() {
        tabs.removeAllViews()
        tabList.forEach { t ->
            val item = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(0, dp(8), 0, dp(6))
                layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
                isClickable = true
                setOnClickListener { go(t.id) }
            }
            val active = screen == t.id || (t.id == "more" && screen !in listOf("home", "catalog", "chat"))
            item.addView(txt(t.label, 12f, if (active) gold else mute, active))
            if (active) {
                item.addView(View(this).apply {
                    setBackgroundColor(gold)
                    layoutParams = LinearLayout.LayoutParams(dp(18), dp(2)).apply {
                        topMargin = dp(5)
                        gravity = Gravity.CENTER_HORIZONTAL
                    }
                })
            }
            tabs.addView(item)
        }
    }

    private fun go(id: String) {
        screen = id
        buildTabs()
        when (id) {
            "home" -> show(homeScreen())
            "catalog" -> show(catalogScreen())
            "chat" -> show(chatScreen())
            "more" -> show(moreScreen())
            else -> {
                val info = InfoPages.pages.firstOrNull { it.id == id }
                if (info != null) show(infoScreen(info)) else show(moreScreen())
            }
        }
    }

    // ---------- HOME ----------
    private fun homeScreen(): View {
        val body = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }

        val hero = card(20)
        hero.addView(label("Tutti i sistemi online"))
        hero.addView(txt("1.000 strumenti AI.\nUn unico ecosistema.", 24f, white, true))
        hero.addView(txt("Zero compromessi.", 24f, gold, true))
        hero.addView(txt(
            "Un ecosistema di strumenti AI per creatività, produttività e innovazione. Tutto gratis, senza registrazione.",
            13.5f, dim
        ).apply { setPadding(0, dp(10), 0, 0) })
        hero.addView(LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(16), 0, 0)
            addView(btn("Catalogo", true) { go("catalog") })
            addView(View(this@MainActivity).apply { layoutParams = LinearLayout.LayoutParams(dp(8), 1) })
            addView(btn("Chat AI") { go("chat") })
        })
        body.addView(hero)
        body.addView(space(14))

        val facts = card()
        facts.addView(label("Il progetto"))
        facts.addView(txt("100% no profit · Nessuna registrazione · Nessun tracciamento", 13f, dim))
        body.addView(facts)
        body.addView(space(14))

        val noticesBox = card()
        noticesBox.addView(label("Ultimi avvisi"))
        val list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        noticesBox.addView(list)
        body.addView(noticesBox)

        api("/api/notices.php") { json ->
            val arr = json.optJSONArray("notices") ?: json.optJSONArray("items") ?: JSONArray()
            list.removeAllViews()
            if (arr.length() == 0) {
                list.addView(txt("Nessun avviso al momento.", 13f, mute))
            } else {
                for (i in 0 until minOf(3, arr.length())) {
                    val n = arr.optJSONObject(i) ?: continue
                    list.addView(txt(n.optString("title", "Avviso"), 14f, white, true)
                        .apply { setPadding(0, dp(10), 0, dp(4)) })
                    list.addView(txt(n.optString("date", ""), 11f, mute))
                    list.addView(txt(shorten(n.optString("body", n.optString("text", "")), 180), 12.5f, dim)
                        .apply { setPadding(0, dp(4), 0, dp(6)) })
                }
                list.addView(btn("Tutti gli avvisi") { go("more") }.apply {
                    setPadding(dp(14), dp(9), dp(14), dp(9))
                })
            }
        }

        return page("Un unico ecosistema.", "Il catalogo curato, la chat e il progetto: tutto qui dentro, senza account.") {
            addView(body)
        }
    }

    // ---------- CATALOGO ----------
    private fun catalogScreen(): View {
        val body = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val search = EditText(this).apply {
            hint = "Cerca uno strumento…"
            setHintTextColor(mute)
            setTextColor(white)
            textSize = 14f
            inputType = InputType.TYPE_CLASS_TEXT
            setSingleLine(true)
            setPadding(dp(14), dp(12), dp(14), dp(12))
            background = GradientDrawable().apply {
                setColor(surface2); cornerRadius = dp(10).toFloat(); setStroke(dp(1), line)
            }
        }
        val results = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        body.addView(search)
        body.addView(space(12))
        body.addView(txt("1.000 strumenti curati", 12f, mute))
        body.addView(space(10))
        body.addView(results)

        fun render(items: List<JSONObject>, q: String) {
            results.removeAllViews()
            val filtered = if (q.isBlank()) items else items.filter {
                (it.optString("name") + " " + it.optString("description")).contains(q, true)
            }
            results.addView(txt("${filtered.size} risultati", 11.5f, mute).apply { setPadding(0, 0, 0, dp(8)) })
            filtered.take(60).forEach { p ->
                val row = card(14).apply { setPadding(dp(14), dp(12), dp(14), dp(12)) }
                row.addView(txt(p.optString("name", "Strumento"), 14.5f, white, true))
                row.addView(txt(shorten(p.optString("description", ""), 140), 12.5f, dim)
                    .apply { setPadding(0, dp(4), 0, 0) })
                val slug = p.optString("slug", "")
                if (slug.isNotEmpty()) {
                    row.addView(txt("/$slug", 11f, gold).apply { setPadding(0, dp(6), 0, 0) })
                }
                results.addView(row)
                results.addView(space(8))
            }
        }

        var all: List<JSONObject> = emptyList()
        api("/api/get_projects.php") { json ->
            val arr = json.optJSONArray("projects") ?: json.optJSONArray("items")
                ?: json.optJSONArray("data") ?: JSONArray()
            val list = ArrayList<JSONObject>()
            for (i in 0 until arr.length()) arr.optJSONObject(i)?.let { list.add(it) }
            all = list
            render(all, search.text.toString())
        }
        search.addTextChangedListener(object : android.text.TextWatcher {
            override fun afterTextChanged(s: android.text.Editable?) { render(all, s?.toString() ?: "") }
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
        })

        return page("Catalogo", "Cercati uno per uno dal team. Nessuna variante generata.") { addView(body) }
    }

    // ---------- CHAT ----------
    private fun chatScreen(): View {
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(12))
        }
        val log = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            layoutParams = LinearLayout.LayoutParams(-1, 0, 1f)
            addView(log, ViewGroup.LayoutParams(-1, -2))
        }
        val input = EditText(this).apply {
            hint = "Scrivi un messaggio…"
            setHintTextColor(mute); setTextColor(white); textSize = 14f
            setPadding(dp(14), dp(12), dp(14), dp(12))
            background = GradientDrawable().apply {
                setColor(surface2); cornerRadius = dp(11).toFloat(); setStroke(dp(1), line)
            }
            layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
        }
        val send = btn("Invia", true) { sendMessage(input, log, scroll) }
        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(10), 0, 0)
            addView(input)
            addView(View(this@MainActivity).apply { layoutParams = LinearLayout.LayoutParams(dp(8), 1) })
            addView(send)
        }
        val state = txt("", 11.5f, mute)

        col.addView(txt("Chat AI", 20f, white, true))
        col.addView(txt("Libera, privata, immediata. Le chat restano sul telefono.", 12f, dim)
            .apply { setPadding(0, dp(4), 0, dp(10)) })
        col.addView(scroll)
        col.addView(state)
        col.addView(bar)

        if (history.isEmpty()) log.addView(card().apply {
            addView(txt("Scrivi quello che ti serve.", 13.5f, dim))
        })
        return col
    }

    private fun sendMessage(input: EditText, log: LinearLayout, scroll: ScrollView) {
        val text = input.text.toString().trim()
        if (text.isEmpty()) return
        input.setText("")
        log.addView(bubble("Tu", text, true))
        log.addView(space(8))
        val pending = txt("Sto pensando…", 11.5f, mute)
        log.addView(pending)
        scroll.post { scroll.fullScroll(View.FOCUS_DOWN) }

        val payload = JSONObject().apply {
            put("message", text)
            put("mode", "balanced")
            put("history", JSONArray().apply {
                history.takeLast(8).forEach {
                    put(JSONObject().put("role", it.first).put("content", it.second))
                }
            })
        }
        post("/api/api.php?__ep=ai", payload.toString()) { json ->
            log.removeView(pending)
            if (json != null && json.optBoolean("success")) {
                val answer = json.optString("content", "")
                history.add("user" to text)
                history.add("assistant" to answer)
                log.addView(bubble("L.U.X.", answer, false))
            } else {
                val err = json?.optString("error") ?: "Errore di rete. Riprova."
                log.addView(bubble("ERRORE", err, false))
            }
            log.addView(space(8))
            scroll.post { scroll.fullScroll(View.FOCUS_DOWN) }
        }
    }

    private fun bubble(who: String, text: String, user: Boolean): View {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(13), dp(11), dp(13), dp(11))
            background = GradientDrawable().apply {
                setColor(if (user) goldSoft else surface)
                cornerRadius = dp(12).toFloat()
                setStroke(dp(1), if (user) Color.parseColor("#44C9A86A") else line)
            }
            addView(txt(who.uppercase(), 9.5f, mute, true).apply { letterSpacing = 0.16f })
            addView(txt(text, 13.5f, if (user) white else dim).apply { setPadding(0, dp(5), 0, 0) })
        }
        return box
    }

    // ---------- ALTRO ----------
    private fun moreScreen(): View {
        val body = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        body.addView(label("Il sito"))
        InfoPages.site.forEach { addRow(body, it) }
        body.addView(space(14))
        body.addView(label("Il progetto"))
        InfoPages.project.forEach { addRow(body, it) }
        body.addView(space(14))
        body.addView(label("Regole"))
        InfoPages.legal.forEach { addRow(body, it) }
        body.addView(space(14))
        body.addView(label("App"))
        addRow(body, InfoPages.app)
        addRow(body, InfoPage("settings", "Impostazioni", listOf("Lingua: italiano.", "Tema: nero, bianco, oro.", "Versione app 2.0.0.")))
        return page("Altro", "Tutte le pagine, anche quelle che non stanno nella barra.") { addView(body) }
    }

    private fun addRow(parent: LinearLayout, p: InfoPage) {
        val row = card(14).apply {
            setPadding(dp(14), dp(13), dp(14), dp(13))
            isClickable = true
            setOnClickListener { show(infoScreen(p)); screen = p.id; buildTabs() }
            addView(txt(p.title, 14.5f, white, true))
            addView(txt(p.paragraphs.firstOrNull()?.let { shorten(it, 90) } ?: "", 12f, mute)
                .apply { setPadding(0, dp(4), 0, 0) })
        }
        parent.addView(row)
        parent.addView(space(8))
    }

    private fun infoScreen(p: InfoPage): View = page(p.title, null) {
        p.paragraphs.forEach { para ->
            addView(txt(para, 13.5f, dim))
            addView(space(10))
        }
        if (p.id == "settings") {
            addView(txt("Le chat sono salvate solo in memoria in questa build.", 12f, mute))
        }
    }

    private fun space(h: Int): View = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(1, dp(h))
    }

    // ---------- rete ----------
    private fun api(path: String, onDone: (JSONObject) -> Unit) {
        net.execute {
            val json = request("GET", path, null)
            ui.post { onDone(json ?: JSONObject()) }
        }
    }

    private fun post(path: String, body: String, onDone: (JSONObject?) -> Unit) {
        net.execute {
            val json = request("POST", path, body)
            ui.post { onDone(json) }
        }
    }

    private fun request(method: String, path: String, body: String?): JSONObject? {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL("https://luxverse.c22.eu$path").openConnection() as HttpURLConnection).apply {
                requestMethod = method
                connectTimeout = 15000
                readTimeout = 60000
                setRequestProperty("Accept", "application/json")
                if (body != null) {
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=utf-8")
                    outputStream.use { it.write(body.toByteArray()) }
                }
            }
            if (conn.responseCode !in 200..299) return null
            JSONObject(conn.inputStream.bufferedReader().readText())
        } catch (e: Exception) {
            null
        } finally {
            conn?.disconnect()
        }
    }

    private fun shorten(s: String, n: Int): String {
        val one = s.replace("\n", " ").trim()
        return if (one.length <= n) one else one.take(n).trimEnd() + "…"
    }

    override fun onDestroy() {
        super.onDestroy()
        net.shutdownNow()
    }
}
