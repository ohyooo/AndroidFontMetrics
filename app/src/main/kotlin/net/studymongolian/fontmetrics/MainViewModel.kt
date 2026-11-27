package net.studymongolian.fontmetrics

import androidx.databinding.ObservableField
import androidx.lifecycle.ViewModel

class MainViewModel : ViewModel() {
    val text = ObservableField("My text line")
    val textSize = ObservableField(FontMetricsView.DEFAULT_FONT_SIZE_PX.toString())
}
