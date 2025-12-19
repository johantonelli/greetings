import kotlinx.browser.document
import org.w3c.dom.HTMLStyleElement

enum class Era(val id: String, val displayName: String) {
    EIGHTIES("80s", "1980s"),
    NINETIES("90s", "1990s"),
    TWOTHOUSANDS("00s", "2000s"),
    TENS("10s", "2010s"),
    MODERN("modern", "Modern");

    companion object {
        fun fromId(id: String): Era? = entries.find { it.id == id.lowercase() }
        val all: List<Era> = entries
    }
}

private var currentEraStyle: HTMLStyleElement? = null

fun applyEraStyles(era: Era) {
    // Remove previous era styles
    currentEraStyle?.remove()
    Era.entries.forEach { document.body?.classList?.remove("era-${it.id}") }

    if (era == Era.MODERN) return

    val style = document.createElement("style") as HTMLStyleElement
    style.textContent = when (era) {
        Era.EIGHTIES -> eightiesStyles()
        Era.NINETIES -> ninetiesStyles()
        Era.TWOTHOUSANDS -> twoThousandsStyles()
        Era.TENS -> tensStyles()
        Era.MODERN -> ""
    }
    document.head?.appendChild(style)
    document.body?.classList?.add("era-${era.id}")
    currentEraStyle = style
}

private fun eightiesStyles(): String = """
    @import url('https://fonts.googleapis.com/css2?family=VT323&display=swap');

    body.era-80s {
        background: #000 !important;
        font-family: 'VT323', monospace !important;
    }

    body.era-80s .card-container {
        background: #000 !important;
        border: 2px solid #0f0 !important;
        border-radius: 0 !important;
        box-shadow: 0 0 20px #0f0, inset 0 0 20px rgba(0, 255, 0, 0.1) !important;
    }

    body.era-80s .card-greeting,
    body.era-80s .card-message,
    body.era-80s .card-signature,
    body.era-80s .card-signature p {
        color: #0f0 !important;
        text-shadow: 0 0 10px #0f0 !important;
        font-family: 'VT323', monospace !important;
    }

    body.era-80s .card-greeting {
        font-size: 2rem !important;
    }

    body.era-80s .card-message {
        font-size: 1.5rem !important;
    }

    body.era-80s .card-container::before {
        content: '> ';
        color: #0f0;
    }

    body.era-80s .audio-toggle {
        background: #000 !important;
        border: 2px solid #0f0 !important;
        border-radius: 0 !important;
    }

    body.era-80s .audio-toggle svg {
        fill: #0f0 !important;
    }
"""

private fun ninetiesStyles(): String = """
    @import url('https://fonts.googleapis.com/css2?family=Comic+Neue:wght@400;700&display=swap');

    body.era-90s {
        background: repeating-linear-gradient(
            45deg,
            #ff00ff,
            #ff00ff 10px,
            #00ffff 10px,
            #00ffff 20px
        ) !important;
        cursor: url('data:image/svg+xml,<svg xmlns="http://www.w3.org/2000/svg" width="32" height="32"><text y="24" font-size="24">👆</text></svg>'), auto;
    }

    body.era-90s .card-container {
        background: #ffff00 !important;
        border: 5px dashed #ff00ff !important;
        border-radius: 0 !important;
        box-shadow: 8px 8px 0 #000 !important;
        font-family: 'Comic Neue', cursive !important;
    }

    body.era-90s .card-greeting {
        color: #ff0000 !important;
        font-family: 'Comic Neue', cursive !important;
        animation: blink90s 1s infinite !important;
    }

    body.era-90s .card-message {
        color: #0000ff !important;
        font-family: 'Comic Neue', cursive !important;
    }

    body.era-90s .card-signature,
    body.era-90s .card-signature p {
        color: #ff00ff !important;
        font-family: 'Comic Neue', cursive !important;
    }

    body.era-90s .card-container::after {
        content: '🚧 Under Construction 🚧';
        display: block;
        margin-top: 1rem;
        font-size: 0.8rem;
        animation: blink90s 0.5s infinite;
    }

    @keyframes blink90s {
        0%, 50% { opacity: 1; }
        51%, 100% { opacity: 0; }
    }

    body.era-90s .audio-toggle {
        background: #00ff00 !important;
        border: 3px outset #008800 !important;
        border-radius: 0 !important;
    }
"""

private fun twoThousandsStyles(): String = """
    @import url('https://fonts.googleapis.com/css2?family=Trebuchet+MS&display=swap');

    body.era-00s {
        background: linear-gradient(180deg, #1e3c72 0%, #2a5298 100%) !important;
    }

    body.era-00s .card-container {
        background: linear-gradient(180deg, #ffffff 0%, #e0e0e0 100%) !important;
        border: 1px solid #999 !important;
        border-radius: 15px !important;
        box-shadow:
            0 4px 15px rgba(0,0,0,0.3),
            inset 0 1px 0 rgba(255,255,255,0.8),
            inset 0 -1px 0 rgba(0,0,0,0.1) !important;
    }

    body.era-00s .card-greeting {
        color: #333 !important;
        //text-shadow: 1px 1px 0 #fff !important;
        background: linear-gradient(180deg, #4a90d9 0%, #1e5799 100%);
        -webkit-background-clip: text;
        -webkit-text-fill-color: transparent;
        background-clip: text;
    }

    body.era-00s .card-message {
        color: #444 !important;
    }

    body.era-00s .card-signature,
    body.era-00s .card-signature p {
        color: #666 !important;
        font-style: italic !important;
    }

    body.era-00s .audio-toggle {
        background: linear-gradient(180deg, #fafafa 0%, #e0e0e0 100%) !important;
        border: 1px solid #999 !important;
        border-radius: 8px !important;
        box-shadow:
            0 2px 4px rgba(0,0,0,0.2),
            inset 0 1px 0 rgba(255,255,255,0.8) !important;
    }

    body.era-00s .audio-toggle:hover {
        background: linear-gradient(180deg, #fff 0%, #eee 100%) !important;
    }
"""

private fun tensStyles(): String = """
    @import url('https://fonts.googleapis.com/css2?family=Roboto:wght@300;400;500&display=swap');

    body.era-10s {
        background: #f5f5f5 !important;
    }

    body.era-10s .card-container {
        background: #fff !important;
        border: none !important;
        border-radius: 2px !important;
        box-shadow: 0 1px 3px rgba(0,0,0,0.12), 0 1px 2px rgba(0,0,0,0.24) !important;
        font-family: 'Roboto', sans-serif !important;
    }

    body.era-10s .card-greeting {
        color: #212121 !important;
        font-weight: 300 !important;
        font-family: 'Roboto', sans-serif !important;
        text-transform: uppercase !important;
        letter-spacing: 2px !important;
    }

    body.era-10s .card-message {
        color: #757575 !important;
        font-weight: 300 !important;
        font-family: 'Roboto', sans-serif !important;
    }

    body.era-10s .card-signature,
    body.era-10s .card-signature p {
        color: #9e9e9e !important;
        font-weight: 400 !important;
        font-family: 'Roboto', sans-serif !important;
    }

    body.era-10s .audio-toggle {
        background: #2196F3 !important;
        border: none !important;
        border-radius: 50% !important;
        box-shadow: 0 2px 5px rgba(0,0,0,0.26) !important;
    }

    body.era-10s .audio-toggle svg {
        fill: #fff !important;
    }

    body.era-10s .audio-toggle:hover {
        box-shadow: 0 4px 10px rgba(0,0,0,0.3) !important;
    }
"""
