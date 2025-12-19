# Greeting Card

A personalized greeting card static site built with Kotlin/JS. Create shareable links for Christmas, Birthday, Thank You, or custom messages.

## Usage

Visit the site without parameters to use the link generator, or create URLs directly:

```
?to=Sarah&from=Johanna&theme=christmas
?to=Mom&from=Kids&theme=birthday
?to=Boss&from=Team&theme=thankyou
?to=Friend&from=Me&theme=custom&message=You're%20awesome!
```

### Parameters

| Param | Required | Description |
|-------|----------|-------------|
| `to` | Yes | Recipient name |
| `from` | Yes | Sender name |
| `theme` | Yes | `christmas`, `birthday`, `thankyou`, or `custom` |
| `message` | Only for custom | Custom message text |

### Themes

- **Christmas** - Falling snow animation, red/green colors
- **Birthday** - Confetti animation, bright festive colors
- **Thank You** - Floating hearts, warm pink tones
- **Custom** - Sparkle animation, purple gradient

Each theme includes optional background music (muted by default).

## Development

```bash
./gradlew jsBrowserDevelopmentRun    # Dev server at localhost:8080
./gradlew jsBrowserProductionWebpack # Production build
```

Requires JDK 17+.

## Deployment

Push to GitHub and enable Pages (Settings > Pages > Source: GitHub Actions). The included workflow auto-deploys on push to `main`.

## Tech Stack

- Kotlin/JS with IR compiler
- Plain DOM manipulation (no frameworks)
- HTML5 Canvas for animations
- GitHub Actions for CI/CD
