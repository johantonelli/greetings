import dom.*
import kotlinx.browser.document
import kotlinx.browser.window
import org.w3c.dom.HTMLElement
import org.w3c.dom.HTMLLinkElement

data class CardParams(
    val to: String,
    val from: String,
    val theme: Theme,
    val message: String,
    val autoplay: Boolean = false,
    val era: Era? = null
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
        cardParams.era?.let { applyEraStyles(it) }
        renderCard(root, cardParams)
        canvas?.let { startAnimation(it, cardParams.theme.animationType) }
        applyThemeBackground(cardParams.theme)
        setFavicon(cardParams.theme)
        setupAudioToggle(cardParams.theme, cardParams.autoplay)
    } else {
        canvas?.style?.display = "none"
        renderGenerator(root)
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

    val autoplay = params["sound"] == "on" || params["autoplay"] == "true"
    val era = params["era"]?.let { Era.fromId(it) }

    return CardParams(to, from, theme, message, autoplay, era)
}

fun applyThemeBackground(theme: Theme) {
    document.body?.style?.background = theme.colors.background
}

fun setFavicon(theme: Theme) {
    val svg = """<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100"><text y=".9em" font-size="90">${theme.emoji}</text></svg>"""

    val dataUrl = "data:image/svg+xml,${encodeURIComponent(svg)}"

    val existingLink = document.querySelector("link[rel*='icon']") as? HTMLLinkElement
    val link = existingLink ?: (document.createElement("link") as HTMLLinkElement)

    link.rel = "icon"
    link.href = dataUrl

    if (existingLink == null) {
        document.head?.appendChild(link)
    }
}
