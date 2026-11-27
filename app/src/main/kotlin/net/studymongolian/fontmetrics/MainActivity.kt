package net.studymongolian.fontmetrics

import android.graphics.Typeface
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.CompoundButton
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import net.studymongolian.fontmetrics.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private val vm by viewModels<MainViewModel>()
    private val vdb by lazy(LazyThreadSafetyMode.NONE) {
        ActivityMainBinding.inflate(layoutInflater).apply { vm = this@MainActivity.vm }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(vdb.root)
        // Keep the initial focus away from the editors. Explicit taps still open the IME.
        if (savedInstanceState == null) vdb.activityMain.requestFocus()
        applyWindowInsets()
        setupFontPicker()
        setupMetricToggles()
        updateTextViews()

        vdb.viewWindow.onMetricsChanged = ::updateTextViews
    }

    private fun applyWindowInsets() {
        val initialPaddingLeft = vdb.activityMain.paddingLeft
        val initialPaddingTop = vdb.activityMain.paddingTop
        val initialPaddingRight = vdb.activityMain.paddingRight
        val initialPaddingBottom = vdb.activityMain.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(vdb.activityMain) { view, windowInsets ->
            val insets = windowInsets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout() or
                    WindowInsetsCompat.Type.ime()
            )
            view.updatePadding(
                left = initialPaddingLeft + insets.left,
                top = initialPaddingTop + insets.top,
                right = initialPaddingRight + insets.right,
                bottom = initialPaddingBottom + insets.bottom
            )
            windowInsets
        }
        ViewCompat.requestApplyInsets(vdb.activityMain)
    }

    private fun setupMetricToggles() {
        bindMetricToggle(vdb.cbTop, vdb.viewWindow::setTopVisible)
        bindMetricToggle(vdb.cbAscent, vdb.viewWindow::setAscentVisible)
        bindMetricToggle(vdb.cbBaseline, vdb.viewWindow::setBaselineVisible)
        bindMetricToggle(vdb.cbDescent, vdb.viewWindow::setDescentVisible)
        bindMetricToggle(vdb.cbBottom, vdb.viewWindow::setBottomVisible)
        bindMetricToggle(vdb.cbBounds, vdb.viewWindow::setBoundsVisible)
        bindMetricToggle(vdb.cbWidth, vdb.viewWindow::setWidthVisible)
    }

    private fun bindMetricToggle(checkBox: CompoundButton, setter: (Boolean) -> Unit) {
        setter(checkBox.isChecked)
        checkBox.setOnCheckedChangeListener { _, isChecked -> setter(isChecked) }
    }

    private fun updateTextViews() {
        val metrics = vdb.viewWindow.fontMetrics
        val bounds = vdb.viewWindow.textBounds
        vdb.tvTop.text = metrics.top.toString()
        vdb.tvAscent.text = metrics.ascent.toString()
        vdb.tvBaseline.text = 0f.toString()
        vdb.tvDescent.text = metrics.descent.toString()
        vdb.tvBottom.text = metrics.bottom.toString()
        vdb.tvBounds.text = getString(R.string.metric_bounds_value, bounds.width(), bounds.height())
        vdb.tvWidth.text = vdb.viewWindow.measuredTextWidth.toString()
        vdb.tvLeading.text = metrics.leading.toString()
    }

    private fun setupFontPicker() {
        vdb.fontPicker.adapter = ArrayAdapter.createFromResource(
            this, R.array.font_choices, android.R.layout.simple_spinner_item
        ).apply { setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        vdb.fontPicker.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                val font = when (position) {
                    1 -> ResourcesCompat.getFont(this@MainActivity, R.font.noto_sans)
                    2 -> ResourcesCompat.getFont(this@MainActivity, R.font.noto_serif)
                    3 -> ResourcesCompat.getFont(this@MainActivity, R.font.noto_sans_mono)
                    else -> null
                }
                vdb.viewWindow.setTypeface(font ?: Typeface.DEFAULT)
            }

            override fun onNothingSelected(parent: AdapterView<*>) = Unit
        }
    }
}
