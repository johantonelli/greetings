import dom.*
import kotlinx.browser.document
import kotlinx.browser.window
import org.w3c.dom.*

fun renderGenerator(root: HTMLElement) {
    root.clear()

    var toInput: HTMLInputElement? = null
    var fromInput: HTMLInputElement? = null
    var themeSelect: HTMLSelectElement? = null
    var messageGroup: HTMLElement? = null
    var messageInput: HTMLTextAreaElement? = null
    var linkOutput: HTMLElement? = null
    var linkUrl: HTMLElement? = null

    root.div {
        className = "generator-container"

        h2 {
            className = "generator-title card-title"
            text = "Create a Greeting Card"
        }

        div {
            className = "form-group"
            label {
                className = "form-label"
                text = "To"
            }
            toInput = input {
                className = "form-input"
                placeholder = "Recipient's name"
            }
        }

        div {
            className = "form-group"
            label {
                className = "form-label"
                text = "From"
            }
            fromInput = input {
                className = "form-input"
                placeholder = "Your name"
            }
        }

        div {
            className = "form-group"
            label {
                className = "form-label"
                text = "Theme"
            }
            themeSelect = select {
                className = "form-select"
                Theme.all.forEach { theme ->
                    option(theme.id, theme.name)
                }

                onchange = {
                    val selectedTheme = Theme.fromId(value)
                    if (selectedTheme == Theme.Custom) {
                        messageGroup?.show()
                    } else {
                        messageGroup?.hide()
                    }
                }
            }
        }

        messageGroup = div {
            className = "form-group hidden"
            label {
                className = "form-label"
                text = "Custom Message"
            }
            messageInput = textarea {
                className = "form-textarea"
                placeholder = "Enter your custom message..."
            }
        }

        div {
            className = "button-group"

            button {
                className = "btn btn-primary"
                text = "Generate Link"
                onclick = {
                    val to = toInput?.value ?: ""
                    val from = fromInput?.value ?: ""
                    val theme = themeSelect?.value ?: "christmas"
                    val message = messageInput?.value ?: ""

                    if (to.isNotBlank() && from.isNotBlank()) {
                        val params = mutableMapOf(
                            "to" to to,
                            "from" to from,
                            "theme" to theme
                        )
                        if (theme == "custom" && message.isNotBlank()) {
                            params["message"] = message
                        }

                        val url = buildUrl(params)
                        linkUrl?.textContent = url
                        linkOutput?.classList?.add("visible")
                    }
                }
            }

            button {
                className = "btn btn-secondary"
                text = "Preview"
                onclick = {
                    val to = toInput?.value ?: ""
                    val from = fromInput?.value ?: ""
                    val themeId = themeSelect?.value ?: "christmas"
                    val message = messageInput?.value ?: ""

                    if (to.isNotBlank() && from.isNotBlank()) {
                        val params = mutableMapOf(
                            "to" to to,
                            "from" to from,
                            "theme" to themeId
                        )
                        if (themeId == "custom" && message.isNotBlank()) {
                            params["message"] = message
                        }

                        val url = buildUrl(params)
                        window.location.href = url
                    }
                }
            }
        }

        linkOutput = div {
            className = "link-output"

            p {
                className = "link-output-label"
                text = "Share this link:"
            }

            linkUrl = div {
                className = "link-output-url"
            }

            button {
                className = "copy-btn"
                text = "Copy to Clipboard"
                onclick = {
                    val url = linkUrl?.textContent ?: ""
                    window.navigator.clipboard.writeText(url).then {
                        textContent = "Copied!"
                        window.setTimeout({
                            textContent = "Copy to Clipboard"
                        }, 2000)
                    }
                }
            }
        }
    }
}
