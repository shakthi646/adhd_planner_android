package com.ksp.adhdplanner.domain.model

enum class TaskCategory(val label: String, val emoji: String) {
    WORK("Work", "\uD83D\uDCBC"),
    HEALTH("Health", "\uD83D\uDC9A"),
    PERSONAL("Personal", "\u2728"),
    LEARNING("Learning", "\uD83D\uDCDA"),
    HOME("Home", "\uD83C\uDFE0"),
    OTHER("Other", "\uD83D\uDCCC")
}
