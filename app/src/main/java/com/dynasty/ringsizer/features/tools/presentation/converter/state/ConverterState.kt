package com.dynasty.ringsizer.features.tools.presentation.converter.state

import com.dynasty.ringsizer.core.common.sizing.RingSizeConversion
import com.dynasty.ringsizer.core.common.sizing.SizeSystem

data class ConverterState(
    val isInitialized: Boolean = false,
    val selectedSystem: SizeSystem = SizeSystem.US,
    val usSize: Double = 7.0,
    val conversion: RingSizeConversion? = null,
    val showFullChart: Boolean = false,
    val showCopiedSnackbar: Boolean = false
) {
    val heroLabel: String
        get() {
            val c = conversion ?: return ""
            return when (selectedSystem) {
                SizeSystem.US -> c.usLabel
                SizeSystem.UK -> c.ukLabel
                SizeSystem.EU -> c.euLabel
                SizeSystem.JP -> c.jpLabel
            }
        }

    /**
     * Caption shown under the hero number when a non-US system is active.
     * Shows the underlying US size so stepping is visible even when the JP
     * or other system label doesn't change between adjacent US quarter steps.
     */
    val captionUsLabel: String?
        get() = if (selectedSystem != SizeSystem.US) {
            conversion?.let { "US ${it.usLabel}" }
        } else {
            null
        }
}