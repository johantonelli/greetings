package dom

import kotlinx.browser.document
import kotlinx.browser.window
import org.w3c.dom.*

fun createElement(tag: String, block: HTMLElement.() -> Unit = {}): HTMLElement {
    return (document.createElement(tag) as HTMLElement).apply(block)
}

fun HTMLElement.div(block: HTMLDivElement.() -> Unit = {}): HTMLDivElement {
    val element = document.createElement("div") as HTMLDivElement
    element.apply(block)
    appendChild(element)
    return element
}

fun HTMLElement.span(block: HTMLSpanElement.() -> Unit = {}): HTMLSpanElement {
    val element = document.createElement("span") as HTMLSpanElement
    element.apply(block)
    appendChild(element)
    return element
}

fun HTMLElement.p(block: HTMLParagraphElement.() -> Unit = {}): HTMLParagraphElement {
    val element = document.createElement("p") as HTMLParagraphElement
    element.apply(block)
    appendChild(element)
    return element
}

fun HTMLElement.h1(block: HTMLHeadingElement.() -> Unit = {}): HTMLHeadingElement {
    val element = document.createElement("h1") as HTMLHeadingElement
    element.apply(block)
    appendChild(element)
    return element
}

fun HTMLElement.h2(block: HTMLHeadingElement.() -> Unit = {}): HTMLHeadingElement {
    val element = document.createElement("h2") as HTMLHeadingElement
    element.apply(block)
    appendChild(element)
    return element
}

fun HTMLElement.input(type: String = "text", block: HTMLInputElement.() -> Unit = {}): HTMLInputElement {
    val element = document.createElement("input") as HTMLInputElement
    element.type = type
    element.apply(block)
    appendChild(element)
    return element
}

fun HTMLElement.select(block: HTMLSelectElement.() -> Unit = {}): HTMLSelectElement {
    val element = document.createElement("select") as HTMLSelectElement
    element.apply(block)
    appendChild(element)
    return element
}

fun HTMLSelectElement.option(value: String, text: String, block: HTMLOptionElement.() -> Unit = {}): HTMLOptionElement {
    val element = document.createElement("option") as HTMLOptionElement
    element.value = value
    element.textContent = text
    element.apply(block)
    appendChild(element)
    return element
}

fun HTMLElement.textarea(block: HTMLTextAreaElement.() -> Unit = {}): HTMLTextAreaElement {
    val element = document.createElement("textarea") as HTMLTextAreaElement
    element.apply(block)
    appendChild(element)
    return element
}

fun HTMLElement.button(block: HTMLButtonElement.() -> Unit = {}): HTMLButtonElement {
    val element = document.createElement("button") as HTMLButtonElement
    element.apply(block)
    appendChild(element)
    return element
}

fun HTMLElement.label(block: HTMLLabelElement.() -> Unit = {}): HTMLLabelElement {
    val element = document.createElement("label") as HTMLLabelElement
    element.apply(block)
    appendChild(element)
    return element
}

fun HTMLElement.canvas(block: HTMLCanvasElement.() -> Unit = {}): HTMLCanvasElement {
    val element = document.createElement("canvas") as HTMLCanvasElement
    element.apply(block)
    appendChild(element)
    return element
}

fun HTMLElement.audio(block: HTMLAudioElement.() -> Unit = {}): HTMLAudioElement {
    val element = document.createElement("audio") as HTMLAudioElement
    element.apply(block)
    appendChild(element)
    return element
}

var HTMLElement.text: String
    get() = textContent ?: ""
    set(value) {
        textContent = value
    }

fun parseQueryParams(): Map<String, String> {
    val search = window.location.search
    if (search.isEmpty() || search == "?") return emptyMap()

    return search.substring(1)
        .split("&")
        .mapNotNull { param ->
            val parts = param.split("=", limit = 2)
            if (parts.size == 2) {
                val key = decodeURIComponent(parts[0])
                val value = decodeURIComponent(parts[1])
                key to value
            } else null
        }
        .toMap()
}

external fun decodeURIComponent(encodedURI: String): String
external fun encodeURIComponent(str: String): String

fun buildUrl(params: Map<String, String>): String {
    val base = window.location.origin + window.location.pathname
    val query = params.entries
        .filter { it.value.isNotEmpty() }
        .joinToString("&") { (key, value) ->
            "${encodeURIComponent(key)}=${encodeURIComponent(value)}"
        }
    return if (query.isNotEmpty()) "$base?$query" else base
}

fun HTMLElement.clear() {
    while (firstChild != null) {
        removeChild(firstChild!!)
    }
}

fun HTMLElement.show() {
    classList.remove("hidden")
}

fun HTMLElement.hide() {
    classList.add("hidden")
}
