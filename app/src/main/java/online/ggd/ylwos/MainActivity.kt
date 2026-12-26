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
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val backgroundColor = Color.rgb(12, 18, 34)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = backgroundColor
        window.navigationBarColor = backgroundColor
        showHome()
    }

    private fun showHome() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(28), dp(24), dp(20))
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(backgroundColor, Color.rgb(25, 39, 67))
            )
        }
        root.addView(TextView(this).apply {
            text = "YouLasnetWave"
            textSize = 28f
            setTextColor(Color.WHITE)
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        })
        root.addView(TextView(this).apply {
            text = "Твоя адаптивная главная"
            textSize = 14f
            setTextColor(Color.LTGRAY)
            setPadding(0, dp(6), 0, dp(24))
        })
        root.addView(TextView(this).apply {
            text = "Добро пожаловать"
            textSize = 22f
            setTextColor(Color.WHITE)
            setPadding(0, 0, 0, dp(18))
        })
        root.addView(makeButton("Все приложения").apply {
            setOnClickListener { showAppDrawer() }
        }, matchWidth())
        root.addView(TextView(this).apply {
            text = "Wave AI · персонализация появится в следующих версиях"
            textSize = 13f
            setTextColor(Color.LTGRAY)
            setPadding(0, dp(18), 0, 0)
        })
        setContentView(root)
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
            setTextColor(Color.WHITE)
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
                setTextColor(Color.WHITE)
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
        setTextColor(Color.WHITE)
        background = GradientDrawable().apply {
            setColor(Color.rgb(38, 57, 88))
            cornerRadius = dp(16).toFloat()
        }
        setPadding(dp(16), dp(10), dp(16), dp(10))
    }

    private fun matchWidth() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
    ).apply { bottomMargin = dp(10) }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}
