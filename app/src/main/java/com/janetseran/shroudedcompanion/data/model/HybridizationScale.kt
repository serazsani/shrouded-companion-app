package com.janetseran.shroudedcompanion.data.model

enum class HybridizationScale(val label: String, val stepIndex: Int) {
    PURE_HUMAN("Pure Human", 0),
    MOSTLY_HUMAN("Mostly Human", 1),
    PURE_GRAY("Pure Gray", 2),
    MOSTLY_SHADE("Mostly Shade", 3),
    PURE_SHADE("Pure Shade", 4);

    companion object {
        fun fromStepIndex(index: Int): HybridizationScale {
            return entries.firstOrNull { it.stepIndex == index } ?: PURE_HUMAN
        }

        fun fromString(value: String?): HybridizationScale {
            return entries.firstOrNull { it.name == value } ?: PURE_HUMAN
        }
    }
}
