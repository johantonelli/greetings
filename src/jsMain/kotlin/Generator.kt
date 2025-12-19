import dom.*
import kotlinx.browser.document
import kotlinx.browser.window
import org.w3c.dom.*

fun renderGenerator(root: HTMLElement) {
    root.clear()
    root.style.cssText = "display: flex; flex-direction: column; height: 100vh; width: 100%;"

    val urlParams = parseQueryParams()
    val replyTo = urlParams["replyTo"]

    var toInput: HTMLInputElement? = null
    var fromInput: HTMLInputElement? = null
    var themeSelect: HTMLSelectElement? = null
    var messageInput: HTMLTextAreaElement? = null
    var eraSelect: HTMLSelectElement? = null
    var autoplayCheckbox: HTMLInputElement? = null
    var linkOutput: HTMLElement? = null
    var linkUrl: HTMLElement? = null
    var previewContainer: HTMLElement? = null
    var previewCanvas: HTMLCanvasElement? = null

    var lastThemeId: String? = null
    var lastEraId: String? = null

    fun updatePreview() {
        val to = toInput?.value?.ifBlank { "Recipient" } ?: "Recipient"
        val from = fromInput?.value?.ifBlank { "Sender" } ?: "Sender"
        val themeId = themeSelect?.value ?: "christmas"
        val theme = Theme.fromId(themeId) ?: Theme.Christmas
        val message = messageInput?.value?.ifBlank { theme.defaultMessage } ?: theme.defaultMessage
        val eraId = eraSelect?.value ?: "modern"
        val era = Era.fromId(eraId)

        val params = CardParams(to, from, theme, message, false, era)

        // Only update theme/era styling when they change
        if (themeId != lastThemeId) {
            applyThemeToGenerator(theme)
            lastThemeId = themeId
        }
        if (eraId != lastEraId) {
            era?.let { applyEraStyles(it) }
            lastEraId = eraId
        }

        // Render preview card
        previewContainer?.let { container ->
            container.clear()
            renderPreviewCard(container, params)
        }

        // Start animation (will skip if same type already running)
        previewCanvas?.let { canvas ->
            startAnimation(canvas, theme.animationType)
        }
    }

    // Form section (top)
    root.div {
        className = "generator-form"
        style.cssText = """
            padding: 1rem 1.5rem;
            background: rgba(255,255,255,0.95);
            box-shadow: 0 2px 10px rgba(0,0,0,0.1);
            z-index: 10;
            flex-shrink: 0;
        """.trimIndent()

        // Title row
        div {
            style.cssText = "display: flex; justify-content: space-between; align-items: center; margin-bottom: 1rem;"

            h2 {
                className = "card-title"
                style.cssText = "margin: 0; font-size: 1.25rem;"
                text = if (replyTo != null) "Send a Reply" else "Create a Greeting Card"
            }

            // Link output (initially hidden)
            linkOutput = div {
                className = "link-output"
                style.cssText = "display: none; align-items: center; gap: 0.5rem; font-size: 0.8rem;"

                linkUrl = span {
                    style.cssText = "max-width: 200px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; color: #666;"
                }

                button {
                    style.cssText = "padding: 0.25rem 0.5rem; font-size: 0.75rem; background: #e5e7eb; border: none; border-radius: 4px; cursor: pointer;"
                    text = "Copy"
                    onclick = {
                        val url = linkUrl?.textContent ?: ""
                        window.navigator.clipboard.writeText(url).then {
                            textContent = "Copied!"
                            window.setTimeout({ textContent = "Copy" }, 1500)
                        }
                    }
                }
            }
        }

        // Form fields in a grid
        div {
            style.cssText = "display: grid; grid-template-columns: repeat(auto-fit, minmax(150px, 1fr)); gap: 0.75rem; margin-bottom: 0.75rem;"

            // To field
            div {
                label {
                    className = "form-label"
                    style.cssText = "font-size: 0.75rem; margin-bottom: 0.25rem; display: block;"
                    text = "To"
                }
                toInput = input {
                    className = "form-input"
                    style.cssText = "padding: 0.5rem; font-size: 0.9rem;"
                    placeholder = "Recipient"
                    if (replyTo != null) value = replyTo
                    oninput = { updatePreview() }
                }
            }

            // From field
            div {
                label {
                    className = "form-label"
                    style.cssText = "font-size: 0.75rem; margin-bottom: 0.25rem; display: block;"
                    text = "From"
                }
                fromInput = input {
                    className = "form-input"
                    style.cssText = "padding: 0.5rem; font-size: 0.9rem;"
                    placeholder = "Your name"
                    oninput = { updatePreview() }
                }
            }

            // Theme field
            div {
                label {
                    className = "form-label"
                    style.cssText = "font-size: 0.75rem; margin-bottom: 0.25rem; display: block;"
                    text = "Theme"
                }
                themeSelect = select {
                    className = "form-select"
                    style.cssText = "padding: 0.5rem; font-size: 0.9rem;"
                    Theme.all.forEach { theme ->
                        option(theme.id, theme.name)
                    }
                    onchange = {
                        updatePreview()
                        stopPreview()
                    }
                }
            }

            // Era field
            div {
                label {
                    className = "form-label"
                    style.cssText = "font-size: 0.75rem; margin-bottom: 0.25rem; display: block;"
                    text = "Era"
                }
                eraSelect = select {
                    className = "form-select"
                    style.cssText = "padding: 0.5rem; font-size: 0.9rem;"
                    Era.all.forEach { era ->
                        option(era.id, era.displayName)
                    }
                    value = Era.MODERN.id
                    onchange = { updatePreview() }
                }
            }
        }

        // Message row
        div {
            style.cssText = "margin-bottom: 0.75rem;"
            label {
                className = "form-label"
                style.cssText = "font-size: 0.75rem; margin-bottom: 0.25rem; display: block;"
                text = "Message (optional)"
            }
            messageInput = textarea {
                className = "form-textarea"
                style.cssText = "padding: 0.5rem; font-size: 0.9rem; min-height: 60px; resize: vertical;"
                placeholder = "Add your custom message here"
                oninput = { updatePreview() }
            }
        }

        // Actions row
        div {
            style.cssText = "display: flex; align-items: center; gap: 1rem; flex-wrap: wrap;"

            // Auto-play checkbox
            div {
                style.cssText = "display: flex; align-items: center; gap: 0.5rem;"
                autoplayCheckbox = input("checkbox") {
                    id = "autoplay-checkbox"
                }
                label {
                    style.cssText = "font-size: 0.85rem; cursor: pointer; margin: 0;"
                    setAttribute("for", "autoplay-checkbox")
                    text = "Auto-play music"
                }
            }

            // Sound preview button
            button {
                className = "btn btn-secondary"
                style.cssText = "padding: 0.4rem 0.75rem; font-size: 0.85rem; display: flex; align-items: center; gap: 0.4rem;"
                innerHTML = """<svg width="14" height="14" viewBox="0 0 24 24" fill="currentColor"><path d="M8 5v14l11-7z"/></svg> Preview Sound"""

                onclick = {
                    val selectedTheme = Theme.fromId(themeSelect?.value ?: "christmas")
                    selectedTheme?.let { theme ->
                        togglePreview(theme) { isPlaying ->
                            innerHTML = if (isPlaying) {
                                """<svg width="14" height="14" viewBox="0 0 24 24" fill="currentColor"><rect x="6" y="4" width="4" height="16"/><rect x="14" y="4" width="4" height="16"/></svg> Stop"""
                            } else {
                                """<svg width="14" height="14" viewBox="0 0 24 24" fill="currentColor"><path d="M8 5v14l11-7z"/></svg> Preview Sound"""
                            }
                        }
                    }
                }
            }

            // Spacer
            div { style.cssText = "flex: 1;" }

            // Generate link button
            button {
                className = "btn btn-primary"
                style.cssText = "padding: 0.5rem 1rem; font-size: 0.9rem;"
                text = "Generate Link"
                onclick = {
                    val to = toInput?.value ?: ""
                    val from = fromInput?.value ?: ""
                    val theme = themeSelect?.value ?: "christmas"
                    val message = messageInput?.value ?: ""
                    val era = eraSelect?.value ?: "modern"
                    val autoplay = autoplayCheckbox?.checked ?: false

                    val isValid = to.isNotBlank() && from.isNotBlank() &&
                        (theme != "custom" || message.isNotBlank())

                    if (isValid) {
                        val params = mutableMapOf(
                            "to" to to,
                            "from" to from,
                            "theme" to theme
                        )
                        if (message.isNotBlank()) params["message"] = message
                        if (era.isNotBlank() && era != "modern") params["era"] = era
                        if (autoplay) params["sound"] = "on"

                        val url = buildUrl(params)
                        linkUrl?.textContent = url
                        linkOutput?.style?.display = "flex"
                    }
                }
            }
        }
    }

    // Preview section (bottom)
    val previewSection = root.div {
        id = "preview-section"
        style.cssText = """
            flex: 1;
            position: relative;
            overflow: hidden;
            display: flex;
            align-items: center;
            justify-content: center;
            background: linear-gradient(135deg, #1a472a 0%, #2d5a3f 100%);
        """.trimIndent()

        previewCanvas = canvas {
            id = "preview-canvas"
            style.cssText = "position: absolute; top: 0; left: 0; width: 100%; height: 100%; pointer-events: none;"
        }

        previewContainer = div {
            style.cssText = "position: relative; z-index: 1; width: 90%; max-width: 450px;"
        }
    }

    // Initial preview
    updatePreview()
}

private fun renderPreviewCard(container: HTMLElement, params: CardParams) {
    val theme = params.theme
    val colors = theme.colors

    container.div {
        className = "card-container"
        style.backgroundColor = colors.cardBackground

        div {
            className = "card-greeting card-title"
            style.color = colors.textPrimary
            text = "Dear ${params.to},"
        }

        p {
            className = "card-message"
            style.color = colors.textSecondary
            text = params.message
        }

        div {
            className = "card-signature"
            style.color = colors.textPrimary

            p {
                text = theme.signature
                style.marginBottom = "0.5rem"
            }

            p {
                className = "card-title"
                style.fontWeight = "600"
                style.fontSize = "1.25rem"
                text = params.from
            }
        }

        if (theme == Theme.Christmas) {
            div {
                style.marginTop = "1.5rem"
                style.fontSize = "2rem"
                text = "\u2744 \uD83C\uDF84 \u2744"
            }
        } else if (theme == Theme.Birthday) {
            div {
                style.marginTop = "1.5rem"
                style.fontSize = "2rem"
                text = "\uD83C\uDF82 \uD83C\uDF88 \uD83C\uDF89"
            }
        }
    }
}

private fun applyThemeToGenerator(theme: Theme) {
    val previewSection = document.getElementById("preview-section") as? HTMLElement
    previewSection?.style?.background = theme.colors.background
}
