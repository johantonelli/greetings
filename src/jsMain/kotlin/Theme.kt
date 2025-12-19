enum class AnimationType {
    SNOW,
    CONFETTI,
    HEARTS,
    SPARKLES
}

data class ThemeColors(
    val background: String,
    val cardBackground: String,
    val textPrimary: String,
    val textSecondary: String,
    val accent: String
)

sealed class Theme(
    val id: String,
    val name: String,
    val colors: ThemeColors,
    val defaultMessage: String,
    val signature: String,
    val animationType: AnimationType,
    val emoji: String
) {
    data object Christmas : Theme(
        id = "christmas",
        name = "Christmas",
        colors = ThemeColors(
            background = "linear-gradient(135deg, #1a472a 0%, #2d5a3f 100%)",
            cardBackground = "#fef7f0",
            textPrimary = "#1a472a",
            textSecondary = "#2d5a3f",
            accent = "#c41e3a"
        ),
        defaultMessage = "Wishing you a Merry Christmas and a Happy New Year!",
        signature = "With love and warm wishes,",
        animationType = AnimationType.SNOW,
        emoji = "\uD83C\uDF84"
    )

    data object Birthday : Theme(
        id = "birthday",
        name = "Birthday",
        colors = ThemeColors(
            background = "linear-gradient(135deg, #ff6b6b 0%, #feca57 100%)",
            cardBackground = "#ffffff",
            textPrimary = "#2d3436",
            textSecondary = "#636e72",
            accent = "#ff6b6b"
        ),
        defaultMessage = "Wishing you the happiest of birthdays!",
        signature = "Cheers to you,",
        animationType = AnimationType.CONFETTI,
        emoji = "\uD83C\uDF82"
    )

    data object ThankYou : Theme(
        id = "thankyou",
        name = "Thank You",
        colors = ThemeColors(
            background = "linear-gradient(135deg, #ee9ca7 0%, #ffdde1 100%)",
            cardBackground = "#ffffff",
            textPrimary = "#4a4a4a",
            textSecondary = "#7a7a7a",
            accent = "#ee9ca7"
        ),
        defaultMessage = "Thank you so much for everything!",
        signature = "With gratitude,",
        animationType = AnimationType.HEARTS,
        emoji = "\u2764\uFE0F"
    )

    data object Custom : Theme(
        id = "custom",
        name = "Custom",
        colors = ThemeColors(
            background = "linear-gradient(135deg, #667eea 0%, #764ba2 100%)",
            cardBackground = "#ffffff",
            textPrimary = "#2d3436",
            textSecondary = "#636e72",
            accent = "#667eea"
        ),
        defaultMessage = "",
        signature = "Best wishes,",
        animationType = AnimationType.SPARKLES,
        emoji = "\u2728"
    )

    companion object {
        fun fromId(id: String): Theme? = when (id.lowercase()) {
            "christmas" -> Christmas
            "birthday" -> Birthday
            "thankyou" -> ThankYou
            "custom" -> Custom
            else -> null
        }

        val all: List<Theme> = listOf(Christmas, Birthday, ThankYou, Custom)
    }
}
