package online.ggd.ylwos

import android.app.Activity
import android.content.Intent
import android.content.pm.ResolveInfo
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    private val preferences by lazy { getSharedPreferences("ylw_preferences", MODE_PRIVATE) }
    private val isLightTheme get() = preferences.getBoolean("light_theme", false)
    private val backgroundColor get() = if (isLightTheme) Color.rgb(239, 244, 250) else Color.rgb(12, 18, 34)
    private val foregroundColor get() = if (isLightTheme) Color.rgb(22, 32, 48) else Color.WHITE
    private val secondaryColor get() = if (isLightTheme) Color.rgb(82, 96, 116) else Color.LTGRAY
    private val cardColor get() = if (isLightTheme) Color.rgb(218, 229, 243) else Color.rgb(38, 57, 88)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showHome()
    }

    override fun onResume() {
        super.onResume()
        window.statusBarColor = backgroundColor
        window.navigationBarColor = backgroundColor
    }

    private fun showHome() {
        window.statusBarColor = backgroundColor
        window.navigationBarColor = backgroundColor

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(24), dp(22), dp(20))
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(backgroundColor, if (isLightTheme) Color.rgb(220, 232, 247) else Color.rgb(25, 39, 67))
            )
        }
        val scroll = ScrollView(this).apply { isFillViewport = true }
        val page = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }

        page.addView(TextView(this).apply {
            text = "YouLasnetWave"
            textSize = 28f
            setTextColor(foregroundColor)
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        })
        page.addView(TextView(this).apply {
            text = "Твоя адаптивная главная"
            textSize = 14f
            setTextColor(secondaryColor)
            setPadding(0, dp(5), 0, dp(24))
        })

        val date = SimpleDateFormat("EEEE, d MMMM", Locale("ru")).format(Date())
        page.addView(TextView(this).apply {
            text = "Добро пожаловать"
            textSize = 23f
            setTextColor(foregroundColor)
            typeface = Typeface.DEFAULT_BOLD
        })
        page.addView(TextView(this).apply {
            text = date.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale("ru")) else it.toString() }
            textSize = 14f
            setTextColor(secondaryColor)
            setPadding(0, dp(5), 0, dp(22))
        })

        val columns = if (resources.configuration.screenWidthDp >= 600) 3 else 2
        val grid = GridLayout(this).apply {
            columnCount = columns
            rowCount = 2
            useDefaultMargins = false
        }
        val actions = listOf(
            "▦\nВсе приложения" to { showAppDrawer() },
            "◐\nСменить тему" to {
                preferences.edit().putBoolean("light_theme", !isLightTheme).apply()
                showHome()
            },
            "✦\nПерсонализация" to {
                Toast.makeText(this, "Адаптивная сетка включена. Дополнительные настройки появятся позже.", Toast.LENGTH_LONG).show()
            },
            "ⓘ\nО проекте" to { showAbout() }
        )
        actions.forEach { (label, action) ->
            val tile = Button(this).apply {
                text = label
                textSize = 16f
                isAllCaps = false
                gravity = Gravity.CENTER
                setTextColor(foregroundColor)
                background = roundedBackground(cardColor)
                setPadding(dp(8), dp(18), dp(8), dp(18))
                setOnClickListener { action() }
            }
            val params = GridLayout.LayoutParams().apply {
                width = 0
                height = dp(112)
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                setMargins(dp(4), dp(4), dp(4), dp(4))
            }
            grid.addView(tile, params)
        }
        page.addView(grid)
        page.addView(TextView(this).apply {
            text = "Wave AI · интеллектуальная персонализация находится в разработке"
            textSize = 13f
            setTextColor(secondaryColor)
            setPadding(0, dp(22), 0, dp(8))
        })
        page.addView(TextView(this).apply {
            text = "YouLasnetWave OS 0.2.0"
            textSize = 12f
            setTextColor(secondaryColor)
        })
        scroll.addView(page)
        content.addView(scroll, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))
        setContentView(content)
    }

    private fun showAbout() {
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(28), dp(24), dp(20))
            setBackgroundColor(backgroundColor)
        }
        page.addView(TextView(this).apply {
            text = "О YouLasnetWave OS"
            textSize = 25f
            setTextColor(foregroundColor)
            typeface = Typeface.DEFAULT_BOLD
        })
        page.addView(TextView(this).apply {
            text = "Версия 0.2.0\nАвтор: 777GDONLINE\n\nYouLasnetWave OS — Android-оболочка, которая дополняет установленную систему и не заменяет заводскую прошивку. Настройки темы хранятся локально на устройстве."
            textSize = 16f
            setTextColor(secondaryColor)
            setPadding(0, dp(18), 0, dp(24))
        })
        page.addView(makeButton("Назад").apply { setOnClickListener { showHome() } })
        setContentView(page)
    }

    private fun showAppDrawer() {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(16))
            setBackgroundColor(backgroundColor)
        }
        container.addView(TextView(this).apply {
            text = "Приложения"
            textSize = 26f
            setTextColor(foregroundColor)
            typeface = Typeface.DEFAULT_BOLD
        })
        val scroll = ScrollView(this)
        val list = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(12), 0, 0)
        }
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val apps: List<ResolveInfo> = packageManager.queryIntentActivities(intent, 0)
            .sortedBy { it.loadLabel(packageManager).toString().lowercase() }

        if (apps.isEmpty()) {
            list.addView(TextView(this).apply {
                text = "Не удалось получить список приложений."
                setTextColor(foregroundColor)
                textSize = 15f
            })
        } else {
            apps.forEach { info ->
                val appButton = makeButton(info.loadLabel(packageManager).toString())
                appButton.gravity = Gravity.START or Gravity.CENTER_VERTICAL
                appButton.setOnClickListener {
                    val launch = packageManager.getLaunchIntentForPackage(info.activityInfo.packageName)
                    if (launch != null) startActivity(launch)
                    else Toast.makeText(this, "Не удалось открыть приложение", Toast.LENGTH_SHORT).show()
                }
                list.addView(appButton, matchWidth())
            }
        }
        scroll.addView(list)
        container.addView(scroll, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))
        container.addView(makeButton("На главный экран").apply {
            setOnClickListener { showHome() }
        }, matchWidth())
        setContentView(container)
    }

    private fun makeButton(label: String) = Button(this).apply {
        text = label
        textSize = 15f
        isAllCaps = false
        setTextColor(foregroundColor)
        background = roundedBackground(cardColor)
        setPadding(dp(16), dp(10), dp(16), dp(10))
    }

    private fun roundedBackground(color: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(16).toFloat()
    }

    private fun matchWidth() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
    ).apply { bottomMargin = dp(10) }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}
