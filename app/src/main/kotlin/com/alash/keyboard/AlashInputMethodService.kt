package com.alash.keyboard

import android.content.ClipboardManager
import android.content.Context
import android.graphics.Color
import android.inputmethodservice.InputMethodService
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.InputConnection
import android.widget.Button
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class AlashInputMethodService : InputMethodService() {

    private var currentStyle = DecorationEngine.Style.NORMAL
    private var topBarVisible = true
    private var activePanel = Panel.KEYS

    private enum class Panel { KEYS, CLIPBOARD, EMOJIS }

    private lateinit var clipboardStore: ClipboardStore
    private lateinit var topBarScroll: HorizontalScrollView
    private lateinit var panelContainer: LinearLayout

    private val emojis = listOf(
        "😂", "❤️", "🔥", "🥹", "😭", "✨", "🙏", "👍",
        "😎", "🤍", "🌹", "💔", "🤝", "🫡", "🎉", "🤩"
    )

    override fun onCreate() {
        super.onCreate()
        clipboardStore = ClipboardStore(this)
    }

    override fun onCreateInputView(): View {
        val prefs = getSharedPreferences("alash_keyboard_prefs", MODE_PRIVATE)
        val theme = prefs.getString("theme", "dark") ?: "dark"

        val bgColor = when (theme) {
            "light" -> Color.parseColor("#ECEFF1")
            "amoled" -> Color.BLACK
            else -> Color.parseColor("#181A20")
        }
        val keyColor = when (theme) {
            "light" -> Color.WHITE
            "amoled" -> Color.parseColor("#121212")
            else -> Color.parseColor("#262A34")
        }
        val textColor = if (theme == "light") Color.BLACK else Color.WHITE

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bgColor)
            setPadding(8, 8, 8, 12)
        }

        // صف التحكم العلوي: إخفاء/إظهار الشريط + الأنماط (عادي / زخرفه اولىَ / الرموز) + الحافظة + السمايلات
        val controlRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        controlRow.addView(makeMiniBtn(if (topBarVisible) "إخفاء ↑" else "الشريط ↓", keyColor, textColor) {
            topBarVisible = !topBarVisible
            topBarScroll.visibility = if (topBarVisible) View.VISIBLE else View.GONE
            (it as Button).text = if (topBarVisible) "إخفاء ↑" else "الشريط ↓"
        })

        DecorationEngine.Style.entries.forEach { style ->
            controlRow.addView(makeMiniBtn(style.label, keyColor, textColor) {
                currentStyle = style
                activePanel = Panel.KEYS
                renderPanel(keyColor, textColor)
            })
        }

        controlRow.addView(makeMiniBtn("الحافظة", keyColor, textColor) {
            syncSystemClipboard()
            activePanel = if (activePanel == Panel.CLIPBOARD) Panel.KEYS else Panel.CLIPBOARD
            renderPanel(keyColor, textColor)
        })

        controlRow.addView(makeMiniBtn("سمايلات", keyColor, textColor) {
            activePanel = if (activePanel == Panel.EMOJIS) Panel.KEYS else Panel.EMOJIS
            renderPanel(keyColor, textColor)
        })

        val controlScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            addView(controlRow)
        }
        root.addView(controlScroll)

        // الشريط العلوي الثابت (8 أزرار مخصصة)
        val topButtonsRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 6, 0, 6)
        }
        DecorationEngine.topBarSymbols.forEach { sym ->
            topButtonsRow.addView(makeMiniBtn(sym, keyColor, textColor) {
                currentInputConnection?.commitText(sym, 1)
            })
        }
        topBarScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            addView(topButtonsRow)
        }
        root.addView(topBarScroll)

        panelContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        root.addView(panelContainer)

        renderPanel(keyColor, textColor)
        return root
    }

    private fun renderPanel(keyColor: Int, textColor: Int) {
        panelContainer.removeAllViews()
        when (activePanel) {
            Panel.CLIPBOARD -> renderClipboard(keyColor, textColor)
            Panel.EMOJIS -> renderEmojis(keyColor, textColor)
            Panel.KEYS -> {
                if (currentStyle == DecorationEngine.Style.SYMBOLS) {
                    renderSymbolsPanel(keyColor, textColor)
                }
                renderArabicKeys(keyColor, textColor)
            }
        }
    }

    private fun renderSymbolsPanel(keyColor: Int, textColor: Int) {
        val pairsRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        DecorationEngine.symbolPairs.forEach { (left, right) ->
            pairsRow.addView(makeMiniBtn("$left $right", keyColor, textColor) {
                insertPair(left, right)
            })
        }
        panelContainer.addView(HorizontalScrollView(this).apply { addView(pairsRow) })

        val singlesRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        DecorationEngine.singleSymbols.forEach { sym ->
            singlesRow.addView(makeMiniBtn(sym, keyColor, textColor) {
                currentInputConnection?.commitText(sym, 1)
            })
        }
        panelContainer.addView(HorizontalScrollView(this).apply { addView(singlesRow) })
    }

    private fun insertPair(left: String, right: String) {
        val ic = currentInputConnection ?: return
        val selected = ic.getSelectedText(0)?.toString()
        if (!selected.isNullOrEmpty()) {
            ic.commitText("$left$selected$right", 1)
        } else {
            ic.commitText("$left$right", 1)
            val backPos = right.length
            val before = ic.getTextBeforeCursor(100, 0)?.length ?: 0
            val target = (before - backPos).coerceAtLeast(0)
            ic.setSelection(target, target)
        }
    }

    private fun renderArabicKeys(keyColor: Int, textColor: Int) {
        val rows = listOf(
            listOf("ض", "ص", "ث", "ق", "ف", "غ", "ع", "ه", "خ", "ح", "ج", "د"),
            listOf("ش", "س", "ي", "ب", "ل", "ا", "ت", "ن", "م", "ك", "ط", "ذ"),
            listOf("ئ", "ء", "ؤ", "ر", "لا", "ى", "ة", "و", "ز", "ظ", "⌫")
        )
        rows.forEach { row ->
            val line = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }
            row.forEach { label ->
                val btn = Button(this).apply {
                    text = label
                    textSize = 16f
                    setTextColor(textColor)
                    setBackgroundColor(keyColor)
                    layoutParams = LinearLayout.LayoutParams(0, 120, 1f).apply {
                        setMargins(3, 3, 3, 3)
                    }
                    setOnClickListener {
                        val ic: InputConnection = currentInputConnection ?: return@setOnClickListener
                        if (label == "⌫") {
                            ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DEL))
                        } else {
                            val decorated = DecorationEngine.decorateText(label, currentStyle)
                            ic.commitText(decorated, 1)
                        }
                    }
                }
                line.addView(btn)
            }
            panelContainer.addView(line)
        }

        val bottomRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        bottomRow.addView(Button(this).apply {
            text = "مسافة"
            setTextColor(textColor)
            setBackgroundColor(keyColor)
            layoutParams = LinearLayout.LayoutParams(0, 115, 3f).apply { setMargins(3, 3, 3, 3) }
            setOnClickListener { currentInputConnection?.commitText(" ", 1) }
        })
        bottomRow.addView(Button(this).apply {
            text = "إدخال ↵"
            setTextColor(textColor)
            setBackgroundColor(keyColor)
            layoutParams = LinearLayout.LayoutParams(0, 115, 1f).apply { setMargins(3, 3, 3, 3) }
            setOnClickListener {
                currentInputConnection?.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
            }
        })
        panelContainer.addView(bottomRow)
    }

    private fun renderClipboard(keyColor: Int, textColor: Int) {
        val list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val items = clipboardStore.getAll()
        if (items.isEmpty()) {
            list.addView(TextView(this).apply {
                text = "الحافظة فارغة — أي نص تنسخه ينحفظ هنا تلقائياً"
                setTextColor(textColor)
                setPadding(16, 24, 16, 24)
            })
        } else {
            items.take(25).forEach { item ->
                list.addView(Button(this).apply {
                    text = item
                    maxLines = 2
                    setTextColor(textColor)
                    setBackgroundColor(keyColor)
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { setMargins(4, 4, 4, 4) }
                    setOnClickListener { currentInputConnection?.commitText(item, 1) }
                })
            }
        }
        panelContainer.addView(ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                520
            )
            addView(list)
        })
    }

    private fun renderEmojis(keyColor: Int, textColor: Int) {
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        emojis.forEach { emoji ->
            row.addView(makeMiniBtn(emoji, keyColor, textColor) {
                currentInputConnection?.commitText(emoji, 1)
            })
        }
        panelContainer.addView(HorizontalScrollView(this).apply { addView(row) })
        renderArabicKeys(keyColor, textColor)
    }

    private fun syncSystemClipboard() {
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = cm.primaryClip
        if (clip != null && clip.itemCount > 0) {
            val text = clip.getItemAt(0).coerceToText(this)?.toString()
            if (!text.isNullOrBlank()) {
                clipboardStore.addItem(text)
            }
        }
    }

    private fun makeMiniBtn(label: String, bg: Int, fg: Int, onClick: (View) -> Unit): Button {
        return Button(this).apply {
            text = label
            textSize = 13f
            setTextColor(fg)
            setBackgroundColor(bg)
            setPadding(20, 8, 20, 8)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                96
            ).apply { setMargins(4, 2, 4, 2) }
            setOnClickListener(onClick)
        }
    }
}
