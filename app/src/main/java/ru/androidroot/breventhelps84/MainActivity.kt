package ru.androidroot.breventhelps84

import android.app.Activity
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private val blue = Color.rgb(0, 136, 204)
    private lateinit var root: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(0, 105, 170)
        window.navigationBarColor = Color.BLACK
        showWelcome()
    }

    private fun baseScreen(): LinearLayout {
        val scroll = ScrollView(this)
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(28, 36, 28, 36)
            setBackgroundColor(Color.rgb(245, 248, 252))
        }
        scroll.addView(root)
        setContentView(scroll)
        return root
    }

    private fun heading(text: String) {
        root.addView(TextView(this).apply {
            this.text = text
            textSize = 27f
            setTextColor(Color.rgb(25, 38, 55))
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(0, 12, 0, 18)
        })
    }

    private fun paragraph(text: String, size: Float = 17f) {
        root.addView(TextView(this).apply {
            this.text = text
            textSize = size
            setTextColor(Color.rgb(55, 66, 80))
            gravity = Gravity.CENTER
            setPadding(4, 8, 4, 16)
        })
    }

    private fun actionButton(text: String, onClick: () -> Unit) {
        root.addView(Button(this).apply {
            this.text = text
            textSize = 17f
            isAllCaps = false
            setTextColor(Color.WHITE)
            backgroundTintList = android.content.res.ColorStateList.valueOf(blue)
            minHeight = 56
            setOnClickListener { onClick() }
        }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 12; bottomMargin = 8 })
    }

    private fun showWelcome() {
        baseScreen()
        heading("BreventHelpS84")
        paragraph("Помощник по поиску пункта «Способ разблокировки» в настройках Android.")
        val circle = TextView(this).apply {
            text = "➜\nНАЧАТЬ"
            textSize = 22f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            background = android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.OVAL
                setColor(blue)
            }
            setOnClickListener { showDeviceConfirmation() }
        }
        root.addView(circle, LinearLayout.LayoutParams(190, 190).apply { topMargin = 28; bottomMargin = 24 })
        paragraph("Приложение определит только модель и производителя телефона. Пароли и PIN-коды оно не запрашивает.")
    }

    private fun showDeviceConfirmation() {
        baseScreen()
        heading("Проверка телефона")
        val model = Build.MODEL.ifBlank { "Не определена" }
        val maker = Build.MANUFACTURER.ifBlank { "Не определён" }
        paragraph("Модель", 15f)
        paragraph(model, 21f)
        paragraph("Производитель", 15f)
        paragraph(maker, 21f)
        paragraph("Проверьте данные. Они получены из системной информации Android.")
        actionButton("Подтвердить") { showInstructions(model, maker) }
        actionButton("Назад") { showWelcome() }
    }

    private fun showInstructions(model: String, maker: String) {
        getSharedPreferences("guide", MODE_PRIVATE).edit().putBoolean("confirmed", true)
            .putString("model", model).putString("manufacturer", maker).apply()
        baseScreen()
        heading("Способ разблокировки")
        paragraph("Телефон: $maker $model")
        paragraph("1. Нажмите кнопку ниже — откроются системные настройки Android.")
        paragraph("2. Найдите раздел «Безопасность» или «Экран блокировки».")
        paragraph("3. Выберите «Способ разблокировки» (название зависит от производителя и версии Android).")
        paragraph("Если Android попросит старый PIN или пароль, вводите его только в системном окне телефона. Не сообщайте его приложению и другим людям.")
        actionButton("Открыть настройки безопасности") { openSecuritySettings() }
        actionButton("На главный экран") { showWelcome() }
    }

    private fun openSecuritySettings() {
        try {
            startActivity(Intent(Settings.ACTION_SECURITY_SETTINGS))
        } catch (_: Exception) {
            try {
                startActivity(Intent(Settings.ACTION_SETTINGS))
            } catch (_: Exception) {
                paragraph("Не удалось открыть настройки автоматически. Откройте приложение «Настройки» вручную.")
            }
        }
    }
}
