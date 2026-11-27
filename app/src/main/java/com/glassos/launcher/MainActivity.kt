package com.glassos.launcher

import android.app.Activity
import android.content.Intent
import android.content.pm.ResolveInfo
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.os.Build
import android.os.Bundle
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.FrameLayout
import android.widget.GridView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextClock
import android.widget.TextView

class MainActivity : Activity() {

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    // Tuile en verre : dégradé translucide + liseré + reflet en haut
    private fun glassTile(): Drawable {
        val r = dp(20).toFloat()
        val base = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(0x66FFFFFF, 0x14FFFFFF)
        ).apply { cornerRadius = r; setStroke(dp(1), 0x66FFFFFF) }
        val gloss = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(0x55FFFFFF, 0x00FFFFFF)
        ).apply { cornerRadius = r }
        return LayerDrawable(arrayOf(base, gloss)).apply {
            setLayerHeight(1, dp(30))
            setLayerGravity(1, Gravity.TOP)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Fond d'écran flouté (Android 12+), teinté légèrement
        window.setBackgroundDrawable(ColorDrawable(0x33000000))
        if (Build.VERSION.SDK_INT >= 31) window.setBackgroundBlurRadius(60)

        val pm = packageManager
        val apps: List<ResolveInfo> = pm
            .queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)
            .filter { it.activityInfo.packageName != packageName }
            .sortedBy { it.loadLabel(pm).toString().lowercase() }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(48), dp(20), dp(16))
        }

        root.addView(TextClock(this).apply {
            format24Hour = "HH:mm"; format12Hour = "HH:mm"
            textSize = 64f
            setTextColor(Color.WHITE)
            typeface = Typeface.create("sans-serif-thin", Typeface.NORMAL)
        })
        root.addView(TextClock(this).apply {
            format24Hour = "EEEE d MMMM"; format12Hour = "EEEE d MMMM"
            textSize = 16f
            setTextColor(0xCCFFFFFF.toInt())
            setPadding(dp(4), 0, 0, dp(24))
        })

        val grid = GridView(this).apply {
            numColumns = 4
            verticalSpacing = dp(22)
            selector = ColorDrawable(0)
            overScrollMode = View.OVER_SCROLL_NEVER
            adapter = object : BaseAdapter() {
                override fun getCount() = apps.size
                override fun getItem(i: Int) = apps[i]
                override fun getItemId(i: Int) = i.toLong()
                override fun getView(i: Int, v: View?, p: ViewGroup?): View {
                    val ri = apps[i]
                    val tile = FrameLayout(this@MainActivity).apply {
                        background = glassTile()
                        addView(ImageView(this@MainActivity).apply {
                            setImageDrawable(ri.loadIcon(pm))
                        }, FrameLayout.LayoutParams(dp(40), dp(40), Gravity.CENTER))
                    }
                    val label = TextView(this@MainActivity).apply {
                        text = ri.loadLabel(pm)
                        textSize = 11f
                        setTextColor(Color.WHITE)
                        maxLines = 1
                        ellipsize = TextUtils.TruncateAt.END
                        gravity = Gravity.CENTER
                        setPadding(0, dp(6), 0, 0)
                    }
                    return LinearLayout(this@MainActivity).apply {
                        orientation = LinearLayout.VERTICAL
                        gravity = Gravity.CENTER_HORIZONTAL
                        addView(tile, LinearLayout.LayoutParams(dp(64), dp(64)))
                        addView(label, LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT))
                    }
                }
            }
            setOnItemClickListener { _, _, pos, _ ->
                pm.getLaunchIntentForPackage(apps[pos].activityInfo.packageName)
                    ?.let { startActivity(it) }
            }
        }
        root.addView(grid, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))

        setContentView(root)
    }

    // Un launcher ne se ferme pas avec « retour »
    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {}
}
