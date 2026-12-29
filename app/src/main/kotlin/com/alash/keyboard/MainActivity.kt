package com.alash.keyboard

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("alash_keyboard_prefs", MODE_PRIVATE)
        val savedTheme = prefs.getString("theme", "dark") ?: "dark"

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 80, 48, 48)
        }

        val title = TextView(this).apply {
            text = "نورت كيبورد عللوش"
            textSize = 26f
            setPadding(0, 0, 0, 24)
        }

        val subtitle = TextView(this).apply {
            text = "مجاني وبدون إعلانات • زخرفة عربية • رموز • حافظة دائمة • سمايلات"
            textSize = 14f
            setPadding(0, 0, 0, 40)
        }

        val enableBtn = Button(this).apply {
            text = "تفعيل كيبورد عللوش في الإعدادات"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
            }
        }

        val pickerBtn = Button(this).apply {
            text = "اختيار كيبورد عللوش كلوحة افتراضية"
            setOnClickListener {
                val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
                imm.showInputMethodPicker()
            }
        }

        val themeLabel = TextView(this).apply {
            text = "اختر ثيم الكيبورد:"
            textSize = 16f
            setPadding(0, 48, 0, 12)
        }

        val radioDark = RadioButton(this).apply {
            id = 1001
            text = "ليلي داكن"
            isChecked = savedTheme == "dark"
        }
        val radioLight = RadioButton(this).apply {
            id = 1002
            text = "نهاري فاتح"
            isChecked = savedTheme == "light"
        }
        val radioAmoled = RadioButton(this).apply {
            id = 1003
            text = "أسود AMOLED"
            isChecked = savedTheme == "amoled"
        }

        val radioGroup = RadioGroup(this).apply {
            addView(radioDark)
            addView(radioLight)
            addView(radioAmoled)
            setOnCheckedChangeListener { _, checkedId ->
                val mode = when (checkedId) {
                    1002 -> "light"
                    1003 -> "amoled"
                    else -> "dark"
                }
                prefs.edit().putString("theme", mode).apply()
                applyThemeColors(root, title, subtitle, themeLabel, mode)
                Toast.makeText(this@MainActivity, "تم حفظ الثيم", Toast.LENGTH_SHORT).show()
            }
        }

        root.addView(title)
        root.addView(subtitle)
        root.addView(enableBtn)
        root.addView(pickerBtn)
        root.addView(themeLabel)
        root.addView(radioGroup)

        applyThemeColors(root, title, subtitle, themeLabel, savedTheme)
        setContentView(root)
    }

    private fun applyThemeColors(
        root: LinearLayout,
        title: TextView,
        subtitle: TextView,
        themeLabel: TextView,
        mode: String
    ) {
        when (mode) {
            "light" -> {
                root.setBackgroundColor(0xFFF5F5F5.toInt())
                title.setTextColor(0xFF111111.toInt())
                subtitle.setTextColor(0xFF444444.toInt())
                themeLabel.setTextColor(0xFF111111.toInt())
            }
            "amoled" -> {
                root.setBackgroundColor(0xFF000000.toInt())
                title.setTextColor(0xFFFFFFFF.toInt())
                subtitle.setTextColor(0xFFBBBBBB.toInt())
                themeLabel.setTextColor(0xFFFFFFFF.toInt())
            }
            else -> {
                root.setBackgroundColor(0xFF16181D.toInt())
                title.setTextColor(0xFFFFFFFF.toInt())
                subtitle.setTextColor(0xFFCCCCCC.toInt())
                themeLabel.setTextColor(0xFFFFFFFF.toInt())
            }
        }
    }
}
