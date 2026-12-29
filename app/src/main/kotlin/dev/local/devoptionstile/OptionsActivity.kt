package dev.local.devoptionstile

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class OptionsActivity : Activity() {

    private lateinit var permissionBanner: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        super.onCreate(savedInstanceState)
        actionBar?.hide()

        val selected = Selection.load(this)
        val secondaryTextColor = resolveColorStateList(android.R.attr.textColorSecondary)

        val scrollView = ScrollView(this).apply {
            fitsSystemWindows = true
            isFillViewport = true
        }

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val hPad = dp(24)
            val vPad = dp(28)
            setPadding(hPad, vPad, hPad, vPad)
        }

        val headerRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
            ).apply {
                bottomMargin = dp(10)
            }
        }

        val logoView = ImageView(this).apply {
            setImageResource(R.drawable.ic_brand_logo)
            contentDescription = null
            layoutParams = LinearLayout.LayoutParams(dp(36), dp(25)).apply {
                marginEnd = dp(10)
            }
        }
        headerRow.addView(logoView)

        val titleView = TextView(this).apply {
            text = getString(R.string.app_name)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f)
            setTypeface(typeface, Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1f,
            )
        }
        headerRow.addView(titleView)
        container.addView(headerRow)

        val guideView = TextView(this).apply {
            text = getString(R.string.options_guide)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
            secondaryTextColor?.let { setTextColor(it) }
            setLineSpacing(0f, 1.25f)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
            ).apply {
                bottomMargin = dp(20)
            }
        }
        container.addView(guideView)

        val errorColor = resolveColor(android.R.attr.colorError, Color.parseColor("#D32F2F"))
        permissionBanner = TextView(this).apply {
            text = getString(R.string.options_no_permission)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            setTextColor(errorColor)
            setLineSpacing(0f, 1.25f)
            val pad = dp(14)
            setPadding(pad, pad, pad, pad)
            background = GradientDrawable().apply {
                cornerRadius = dp(12).toFloat()
                setColor((errorColor and 0x00FFFFFF) or 0x1A000000)
                setStroke(dp(1), (errorColor and 0x00FFFFFF) or 0x66000000)
            }
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
            ).apply {
                bottomMargin = dp(20)
            }
        }
        container.addView(permissionBanner)

        for (option in Option.entries) {
            val itemLayout = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(0, dp(10), 0, dp(10))
            }

            val checkBox = CheckBox(this).apply {
                // 동적으로 생성한 체크박스에는 고유 뷰 ID가 없으므로 뷰 상태 저장을 끄고
                // Selection(SharedPreferences)에서 선택 상태를 복원한다.
                isSaveEnabled = false
                text = getString(option.titleRes())
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f)
                isChecked = option in selected
                // 체크박스를 바꿔도 시스템 설정은 즉시 쓰지 않고 다음 타일 탭에 반영한다.
                setOnCheckedChangeListener { _, isChecked ->
                    Selection.setSelected(this@OptionsActivity, option, isChecked)
                }
            }
            itemLayout.addView(checkBox)

            val descView = TextView(this).apply {
                text = getString(option.descriptionRes())
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
                secondaryTextColor?.let { setTextColor(it) }
                setLineSpacing(0f, 1.2f)
                setPadding(dp(34), dp(4), 0, 0)
            }
            itemLayout.addView(descView)

            container.addView(itemLayout)
        }

        scrollView.addView(
            container,
            ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
            ),
        )
        setContentView(scrollView)
        updatePermissionBanner()
    }

    override fun onResume() {
        super.onResume()
        updatePermissionBanner()
    }

    private fun updatePermissionBanner() {
        val granted = checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) ==
            PackageManager.PERMISSION_GRANTED
        permissionBanner.visibility = if (granted) View.GONE else View.VISIBLE
    }

    private fun Option.titleRes(): Int = when (this) {
        Option.USB_DEBUGGING -> R.string.option_usb_debugging_title
        Option.WIRELESS_DEBUGGING -> R.string.option_wireless_debugging_title
        Option.STAY_AWAKE -> R.string.option_stay_awake_title
        Option.NO_ANIMATIONS -> R.string.option_no_animations_title
    }

    private fun Option.descriptionRes(): Int = when (this) {
        Option.USB_DEBUGGING -> R.string.option_usb_debugging_desc
        Option.WIRELESS_DEBUGGING -> R.string.option_wireless_debugging_desc
        Option.STAY_AWAKE -> R.string.option_stay_awake_desc
        Option.NO_ANIMATIONS -> R.string.option_no_animations_desc
    }

    private fun resolveColorStateList(attr: Int) =
        obtainStyledAttributes(intArrayOf(attr)).run {
            try {
                getColorStateList(0)
            } finally {
                recycle()
            }
        }

    private fun resolveColor(attr: Int, fallback: Int): Int =
        obtainStyledAttributes(intArrayOf(attr)).run {
            try {
                getColor(0, fallback)
            } finally {
                recycle()
            }
        }

    private fun dp(value: Int): Int =
        TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            resources.displayMetrics,
        ).toInt()
}
