package io.github.hypercar.settings

/**
 * 主题：两套玻璃基础款 + 晨曦蓝 / 曜石黑两套风格款。
 * [dark] 只表达底色明暗，具体色板由 UI 主题层按枚举映射。
 */
enum class AppThemeMode(val value: String, val label: String) {
    System("system", "跟随系统"),
    Light("light", "浅色"),
    Dark("dark", "深色"),
    Dawn("dawn", "晨曦蓝"),
    Obsidian("obsidian", "曜石黑");

    fun isDark(systemDark: Boolean): Boolean = when (this) {
        System -> systemDark
        Light, Dawn -> false
        Dark, Obsidian -> true
    }

    companion object {
        fun fromValue(value: String?): AppThemeMode = entries.firstOrNull { it.value == value } ?: System
    }
}
