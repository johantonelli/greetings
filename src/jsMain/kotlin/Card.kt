import dom.*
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
            renderChristmasDecoration(this, colors)
        } else if (theme == Theme.Birthday) {
            renderBirthdayDecoration(this, colors)
        }
    }
}

private fun renderChristmasDecoration(container: HTMLElement, colors: ThemeColors) {
    container.div {
        style.marginTop = "1.5rem"
        style.fontSize = "2rem"
        text = "\u2744 \uD83C\uDF84 \u2744"
    }
}

private fun renderBirthdayDecoration(container: HTMLElement, colors: ThemeColors) {
    container.div {
        style.marginTop = "1.5rem"
        style.fontSize = "2rem"
        text = "\uD83C\uDF82 \uD83C\uDF88 \uD83C\uDF89"
    }
}
