package com.osako.blue

import android.app.Activity
import android.app.AlertDialog
import android.app.WallpaperManager
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.graphics.drawable.RippleDrawable
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    private val bg = Color.rgb(5, 14, 29)
    private val panel = Color.rgb(13, 34, 60)
    private val panel2 = Color.rgb(18, 48, 81)
    private val blue = Color.rgb(83, 184, 255)
    private var language = "en"
    private lateinit var root: LinearLayout
    private lateinit var clock: TextView
    private var cachedApps: List<AppItem>? = null
    private val labels = mapOf(
        "en" to listOf("Good evening", "Search apps", "All apps", "Settings", "Quick controls", "Language", "Wallpaper", "System settings", "No apps found"),
        "fr" to listOf("Bonsoir", "Rechercher des applications", "Toutes les apps", "Paramètres", "Commandes rapides", "Langue", "Fond d’écran", "Paramètres système", "Aucune application trouvée"),
        "ar" to listOf("مساء الخير", "ابحث عن تطبيق", "كل التطبيقات", "الإعدادات", "مركز التحكم", "اللغة", "الخلفية", "إعدادات النظام", "لم يتم العثور على تطبيقات")
    )
    private fun t(i: Int) = labels[language]?.get(i) ?: labels["en"]!![i]

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = Color.rgb(3, 9, 18)
        window.decorView.systemUiVisibility = 0
        showHome()
    }

    private fun rounded(color: Int, radius: Float = 24f, stroke: Int = 0): GradientDrawable = GradientDrawable().apply {
        setColor(color); cornerRadius = radius
        if (stroke != 0) setStroke(1, stroke)
    }
    private fun text(value: String, size: Float, color: Int = Color.WHITE, bold: Boolean = false): TextView = TextView(this).apply {
        text = value; textSize = size; setTextColor(color)
        if (bold) typeface = Typeface.create("sans-serif", Typeface.BOLD)
    }
    private fun base(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL; setPadding(22, 18, 22, 18)
        background = GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(bg, Color.rgb(8, 29, 54), bg))
        layoutParams = ViewGroup.LayoutParams(-1, -1)
    }
    private fun addGap(parent: LinearLayout, h: Int) { parent.addView(View(this), LinearLayout.LayoutParams(1, h)) }
    private fun card(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL; setPadding(18, 16, 18, 16)
        background = rounded(panel, 28f, Color.rgb(35, 75, 112))
    }
    private fun showHome() {
        root = base(); setContentView(root)
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            overScrollMode = View.OVER_SCROLL_NEVER
            isSmoothScrollingEnabled = true
        }
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 0, 0, 14)
        }
        scroll.addView(content, ScrollView.LayoutParams(-1, -2))
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        val top = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL; orientation = LinearLayout.HORIZONTAL }
        top.addView(text("OSAKO", 17f, blue, true))
        top.addView(text(" BLUE", 17f, Color.WHITE, true))
        val spacer = View(this); top.addView(spacer, LinearLayout.LayoutParams(0, 1, 1f))
        top.addView(text("●  ◔  ▰", 13f, Color.LTGRAY))
        content.addView(top)
        addGap(content, 36)
        clock = text(SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()), 52f, Color.WHITE, true)
        content.addView(clock)
        content.addView(text(SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date()), 14f, Color.rgb(156, 190, 220)))
        addGap(content, 22)
        val welcome = card()
        welcome.addView(text(t(0), 14f, blue, true))
        addGap(welcome, 7)
        welcome.addView(text("Your phone. Your blue world.", 19f, Color.WHITE, true))
        welcome.addView(text("OSAKO BLUE · Launcher 1.0", 11f, Color.rgb(153, 183, 211)))
        content.addView(welcome)
        addGap(content, 18)
        val search = EditText(this).apply {
            hint = t(1); setHintTextColor(Color.rgb(151, 179, 205)); setTextColor(Color.WHITE)
            textSize = 14f; setSingleLine(true); setPadding(18, 10, 18, 10)
            background = rounded(panel2, 30f, Color.rgb(45, 89, 130))
        }
        content.addView(search, LinearLayout.LayoutParams(-1, 52))
        addGap(content, 18)
        val heading = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        heading.addView(text(t(2), 17f, Color.WHITE, true))
        val sp = View(this); heading.addView(sp, LinearLayout.LayoutParams(0, 1, 1f))
        val all = text("VIEW ALL  ›", 11f, blue, true).apply { setOnClickListener { showDrawer("") } }
        heading.addView(all); content.addView(heading)
        addGap(content, 12)
        val grid = GridLayout(this).apply { columnCount = 4 }
        content.addView(grid)
        val apps = loadApps().take(8)
        apps.forEach { app -> grid.addView(appTile(app), GridLayout.LayoutParams().apply { width = 0; height = 100; columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f); setMargins(2, 4, 2, 4) }) }
        search.addTextChangedListener(SimpleWatcher { q -> showFilteredGrid(grid, q) })
        val dock = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER
            background = rounded(Color.rgb(15, 39, 67), 32f, Color.rgb(39, 80, 119)); setPadding(8, 8, 8, 8)
        }
        listOf("☎", "✉", "◎", "⚙").forEachIndexed { index, glyph ->
            val v = text(glyph, 25f, if (index == 3) blue else Color.WHITE, true).apply {
                gravity = Gravity.CENTER; setOnClickListener { if (index == 3) showSettings() else showDrawer("") }
            }
            dock.addView(v, LinearLayout.LayoutParams(0, 52, 1f))
        }
        root.addView(dock)
        addGap(root, 10)
        val controls = text("⌄   ${t(4)}", 12f, Color.rgb(143, 185, 221)).apply {
            gravity = Gravity.CENTER; setPadding(8, 4, 8, 4); setOnClickListener { showControls() }
        }
        root.addView(controls)
    }

    private data class AppItem(val label: String, val packageName: String, val icon: android.graphics.drawable.Drawable)
    private fun loadApps(): List<AppItem> {
        cachedApps?.let { return it }
        val pm = packageManager
        val result = try {
            pm.getInstalledApplications(PackageManager.GET_META_DATA)
                .asSequence()
                .filter { it.packageName != packageName && pm.getLaunchIntentForPackage(it.packageName) != null }
                .map { AppItem(pm.getApplicationLabel(it).toString(), it.packageName, pm.getApplicationIcon(it)) }
                .sortedBy { it.label.lowercase() }
                .toList()
        } catch (_: Exception) { emptyList() }
        cachedApps = result
        return result
    }
    private fun appTile(app: AppItem): View {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(3, 7, 3, 7)
            background = RippleDrawable(ColorStateList.valueOf(Color.rgb(42, 100, 151)), null, null)
            isClickable = true
            isFocusable = true
        }
        val icon = ImageView(this).apply { setImageDrawable(app.icon); scaleType = ImageView.ScaleType.FIT_CENTER }
        box.addView(icon, LinearLayout.LayoutParams(48, 48))
        box.addView(text(app.label, 10.5f, Color.rgb(225, 239, 252)).apply { gravity = Gravity.CENTER; maxLines = 1 })
        box.setOnClickListener {
            box.animate().scaleX(0.94f).scaleY(0.94f).setDuration(75).withEndAction {
                box.animate().scaleX(1f).scaleY(1f).setDuration(90).start()
                try { packageManager.getLaunchIntentForPackage(app.packageName)?.let { startActivity(it) } } catch (_: Exception) {}
            }.start()
        }
        return box
    }
    private fun showFilteredGrid(grid: GridLayout, query: String) {
        grid.removeAllViews()
        val filtered = loadApps().filter { it.label.contains(query.trim(), true) }.take(8)
        filtered.forEach { app -> grid.addView(appTile(app), GridLayout.LayoutParams().apply { width = 0; height = 100; columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f) }) }
    }
    private fun showDrawer(query: String) {
        val layout = base(); setContentView(layout)
        val header = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        header.addView(text("‹  ${t(2)}", 22f, Color.WHITE, true).apply { setOnClickListener { showHome() } }); layout.addView(header)
        addGap(layout, 18)
        val search = EditText(this).apply { hint = t(1); setTextColor(Color.WHITE); setHintTextColor(Color.GRAY); setSingleLine(true); background = rounded(panel, 24f); setPadding(16, 10, 16, 10); setText(query) }
        layout.addView(search, LinearLayout.LayoutParams(-1, 52)); addGap(layout, 14)
        val scroll = ScrollView(this).apply { overScrollMode = View.OVER_SCROLL_NEVER; isSmoothScrollingEnabled = true }
        val grid = GridLayout(this).apply { columnCount = 4; useDefaultMargins = true }
        scroll.addView(grid); layout.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        fun fill(q: String) { grid.removeAllViews(); val found = loadApps().filter { it.label.contains(q, true) }; found.forEach { grid.addView(appTile(it), GridLayout.LayoutParams().apply { width = 0; height = 100; columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f) }) }; if (found.isEmpty()) grid.addView(text(t(8), 14f, Color.LTGRAY)) }
        fill(query); search.addTextChangedListener(SimpleWatcher { fill(it) })
    }
    private fun showSettings() {
        val layout = base(); setContentView(layout)
        layout.addView(text("‹  ${t(3)}", 24f, Color.WHITE, true).apply { setOnClickListener { showHome() } })
        addGap(layout, 20)
        val box = card(); box.addView(text("OSAKO BLUE", 20f, blue, true)); box.addView(text("Launcher version 1.0.0", 12f, Color.LTGRAY)); addGap(layout, 16); layout.addView(box)
        addGap(layout, 16)
        val lang = card(); lang.addView(text(t(5), 16f, Color.WHITE, true)); addGap(lang, 10)
        listOf("العربية" to "ar", "Français" to "fr", "English" to "en").forEach { (name, code) ->
            val b = text("◉   $name", 15f, if (language == code) blue else Color.WHITE).apply { setPadding(4, 12, 4, 12); setOnClickListener { language = code; showSettings() } }; lang.addView(b)
        }
        layout.addView(lang); addGap(layout, 16)
        val wallpaper = card(); wallpaper.addView(text(t(6), 16f, Color.WHITE, true)); wallpaper.addView(text("Use your Android wallpaper settings", 12f, Color.LTGRAY)); wallpaper.setOnClickListener { try { startActivity(Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER)) } catch (_: Exception) { startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS)) } }; layout.addView(wallpaper)
        addGap(layout, 16)
        val sys = card(); sys.addView(text(t(7), 16f, Color.WHITE, true)); sys.setOnClickListener { startActivity(Intent(Settings.ACTION_SETTINGS)) }; layout.addView(sys)
    }
    private fun showControls() {
        val items = arrayOf("Wi-Fi settings", "Bluetooth settings", "Display settings", "Sound settings", "OSAKO Settings")
        AlertDialog.Builder(this).setTitle(t(4)).setItems(items) { _, which ->
            val action = when (which) { 0 -> Settings.ACTION_WIFI_SETTINGS; 1 -> Settings.ACTION_BLUETOOTH_SETTINGS; 2 -> Settings.ACTION_DISPLAY_SETTINGS; 3 -> Settings.ACTION_SOUND_SETTINGS; else -> null }
            if (action == null) showSettings() else startActivity(Intent(action))
        }.setNegativeButton("Close", null).show()
    }
    override fun onBackPressed() { showHome() }
}

private class SimpleWatcher(val changed: (String) -> Unit) : android.text.TextWatcher {
    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { changed(s?.toString() ?: "") }
    override fun afterTextChanged(s: android.text.Editable?) {}
}
