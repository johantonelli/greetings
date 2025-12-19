import dom.*
import org.w3c.dom.HTMLAnchorElement
import org.w3c.dom.HTMLElement

fun renderCard(root: HTMLElement, params: CardParams) {
    root.clear()

    val theme = params.theme
    val colors = theme.colors

    root.div {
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
            renderChristmasDecoration(this)
        } else if (theme == Theme.Birthday) {
            renderBirthdayDecoration(this)
        }

        // Reply link
        div {
            style.marginTop = "2rem"
            style.paddingTop = "1.5rem"
            style.borderTop = "1px solid ${colors.textSecondary}22"

            val replyUrl = buildUrl(mapOf("replyTo" to params.from))
            val link = kotlinx.browser.document.createElement("a") as HTMLAnchorElement
            link.href = replyUrl
            link.textContent = "Send a reply to ${params.from} \u2192"
            link.style.color = colors.accent
            link.style.textDecoration = "none"
            link.style.fontSize = "0.9rem"
            link.style.fontWeight = "500"
            link.onmouseover = { link.style.textDecoration = "underline"; null }
            link.onmouseout = { link.style.textDecoration = "none"; null }
            appendChild(link)
        }
    }
}

private fun renderChristmasDecoration(container: HTMLElement) {
    container.div {
        style.marginTop = "1.5rem"
        style.fontSize = "2rem"
        text = "\u2744 \uD83C\uDF84 \u2744"
    }
}

private fun renderBirthdayDecoration(container: HTMLElement) {
    container.div {
        style.marginTop = "1.5rem"
        style.fontSize = "2rem"
        text = "\uD83C\uDF82 \uD83C\uDF88 \uD83C\uDF89"
    }
}
