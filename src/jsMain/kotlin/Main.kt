import dom.*
import kotlinx.browser.document
import kotlinx.browser.window
import org.w3c.dom.HTMLElement

data class CardParams(
    val to: String,
    val from: String,
    val theme: Theme,
    val message: String
)

fun main() {
    window.onload = {
        init()
    }
}

fun init() {
    val root = document.getElementById("root") as? HTMLElement ?: return
    val canvas = document.getElementById("animation-canvas") as? org.w3c.dom.HTMLCanvasElement

    val params = parseQueryParams()
    val cardParams = parseCardParams(params)

    if (cardParams != null) {
        renderCard(root, cardParams)
        canvas?.let { startAnimation(it, cardParams.theme.animationType) }
        applyThemeBackground(cardParams.theme)
        setupAudioToggle(cardParams.theme)
    } else {
        renderGenerator(root)
        document.body?.style?.background = "linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%)"
    }
}

fun parseCardParams(params: Map<String, String>): CardParams? {
    val to = params["to"] ?: return null
    val from = params["from"] ?: return null
    val themeId = params["theme"] ?: return null
    val theme = Theme.fromId(themeId) ?: return null

    val message = if (theme == Theme.Custom) {
        params["message"] ?: return null
    } else {
        params["message"] ?: theme.defaultMessage
    }

    return CardParams(to, from, theme, message)
}

fun applyThemeBackground(theme: Theme) {
    document.body?.style?.background = theme.colors.background
}
