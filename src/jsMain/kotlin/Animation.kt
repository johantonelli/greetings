import kotlinx.browser.window
import org.w3c.dom.CanvasRenderingContext2D
import org.w3c.dom.HTMLCanvasElement
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private data class Particle(
    var x: Double,
    var y: Double,
    var size: Double,
    var speedX: Double,
    var speedY: Double,
    var rotation: Double = 0.0,
    var rotationSpeed: Double = 0.0,
    var opacity: Double = 1.0,
    var color: String = "#ffffff"
)

private var particles: MutableList<Particle> = mutableListOf()
private var animationId: Int? = null
private var currentAnimationType: AnimationType? = null

fun stopAnimation() {
    animationId?.let { window.cancelAnimationFrame(it) }
    animationId = null
    particles.clear()
}

fun startAnimation(canvas: HTMLCanvasElement, type: AnimationType) {
    // Don't restart if same animation type
    if (currentAnimationType == type && animationId != null) return

    // Stop previous animation
    stopAnimation()
    currentAnimationType = type

    val ctx = canvas.getContext("2d") as CanvasRenderingContext2D

    fun resizeCanvas() {
        canvas.width = canvas.parentElement?.clientWidth ?: window.innerWidth
        canvas.height = canvas.parentElement?.clientHeight ?: window.innerHeight
    }

    resizeCanvas()
    window.onresize = { resizeCanvas() }

    particles.clear()
    initializeParticles(canvas.width, canvas.height, type)

    fun animate() {
        ctx.clearRect(0.0, 0.0, canvas.width.toDouble(), canvas.height.toDouble())

        when (type) {
            AnimationType.SNOW -> updateAndDrawSnow(ctx, canvas.width, canvas.height)
            AnimationType.CONFETTI -> updateAndDrawConfetti(ctx, canvas.width, canvas.height)
            AnimationType.HEARTS -> updateAndDrawHearts(ctx, canvas.width, canvas.height)
            AnimationType.SPARKLES -> updateAndDrawSparkles(ctx, canvas.width, canvas.height)
        }

        animationId = window.requestAnimationFrame { animate() }
    }

    animate()
}

private fun initializeParticles(width: Int, height: Int, type: AnimationType) {
    val count = when (type) {
        AnimationType.SNOW -> 80
        AnimationType.CONFETTI -> 60
        AnimationType.HEARTS -> 30
        AnimationType.SPARKLES -> 50
    }

    repeat(count) {
        particles.add(createParticle(width, height, type))
    }
}

private fun createParticle(width: Int, height: Int, type: AnimationType): Particle {
    return when (type) {
        AnimationType.SNOW -> Particle(
            x = Random.nextDouble() * width,
            y = Random.nextDouble() * height - height,
            size = Random.nextDouble() * 4 + 2,
            speedX = Random.nextDouble() * 1 - 0.5,
            speedY = Random.nextDouble() * 2 + 1,
            opacity = Random.nextDouble() * 0.5 + 0.5
        )
        AnimationType.CONFETTI -> Particle(
            x = Random.nextDouble() * width,
            y = Random.nextDouble() * height - height,
            size = Random.nextDouble() * 8 + 4,
            speedX = Random.nextDouble() * 2 - 1,
            speedY = Random.nextDouble() * 3 + 2,
            rotation = Random.nextDouble() * 360,
            rotationSpeed = Random.nextDouble() * 10 - 5,
            color = listOf("#ff6b6b", "#feca57", "#48dbfb", "#ff9ff3", "#54a0ff", "#5f27cd").random()
        )
        AnimationType.HEARTS -> Particle(
            x = Random.nextDouble() * width,
            y = height + Random.nextDouble() * 100,
            size = Random.nextDouble() * 15 + 10,
            speedX = Random.nextDouble() * 1 - 0.5,
            speedY = -(Random.nextDouble() * 1.5 + 0.5),
            opacity = Random.nextDouble() * 0.6 + 0.4,
            color = listOf("#ee9ca7", "#ff6b6b", "#ff9ff3").random()
        )
        AnimationType.SPARKLES -> Particle(
            x = Random.nextDouble() * width,
            y = Random.nextDouble() * height,
            size = Random.nextDouble() * 3 + 1,
            speedX = 0.0,
            speedY = 0.0,
            opacity = Random.nextDouble(),
            color = listOf("#ffd700", "#ffffff", "#87ceeb").random()
        )
    }
}

private fun updateAndDrawSnow(ctx: CanvasRenderingContext2D, width: Int, height: Int) {
    particles.forEach { p ->
        p.y += p.speedY
        p.x += p.speedX + sin(p.y * 0.01) * 0.5

        if (p.y > height) {
            p.y = -10.0
            p.x = Random.nextDouble() * width
        }

        ctx.beginPath()
        ctx.arc(p.x, p.y, p.size, 0.0, PI * 2)
        ctx.fillStyle = "rgba(255, 255, 255, ${p.opacity})"
        ctx.fill()
    }
}

private fun updateAndDrawConfetti(ctx: CanvasRenderingContext2D, width: Int, height: Int) {
    particles.forEach { p ->
        p.y += p.speedY
        p.x += p.speedX
        p.rotation += p.rotationSpeed

        if (p.y > height + 20) {
            p.y = -20.0
            p.x = Random.nextDouble() * width
        }

        ctx.save()
        ctx.translate(p.x, p.y)
        ctx.rotate(p.rotation * PI / 180)
        ctx.fillStyle = p.color
        ctx.fillRect(-p.size / 2, -p.size / 4, p.size, p.size / 2)
        ctx.restore()
    }
}

private fun updateAndDrawHearts(ctx: CanvasRenderingContext2D, width: Int, height: Int) {
    particles.forEach { p ->
        p.y += p.speedY
        p.x += p.speedX + sin(p.y * 0.02) * 0.3

        if (p.y < -30) {
            p.y = height + 30.0
            p.x = Random.nextDouble() * width
        }

        drawHeart(ctx, p.x, p.y, p.size, p.color, p.opacity)
    }
}

private fun drawHeart(ctx: CanvasRenderingContext2D, x: Double, y: Double, size: Double, color: String, opacity: Double) {
    ctx.save()
    ctx.beginPath()
    ctx.translate(x, y)
    ctx.scale(size / 30, size / 30)

    ctx.moveTo(0.0, -5.0)
    ctx.bezierCurveTo(-10.0, -15.0, -20.0, 0.0, 0.0, 15.0)
    ctx.bezierCurveTo(20.0, 0.0, 10.0, -15.0, 0.0, -5.0)

    ctx.globalAlpha = opacity
    ctx.fillStyle = color
    ctx.fill()
    ctx.restore()
}

private fun updateAndDrawSparkles(ctx: CanvasRenderingContext2D, width: Int, height: Int) {
    particles.forEach { p ->
        p.opacity += (Random.nextDouble() - 0.5) * 0.1
        p.opacity = p.opacity.coerceIn(0.1, 1.0)

        if (Random.nextDouble() < 0.01) {
            p.x = Random.nextDouble() * width
            p.y = Random.nextDouble() * height
        }

        drawSparkle(ctx, p.x, p.y, p.size, p.color, p.opacity)
    }
}

private fun drawSparkle(ctx: CanvasRenderingContext2D, x: Double, y: Double, size: Double, color: String, opacity: Double) {
    ctx.save()
    ctx.globalAlpha = opacity
    ctx.fillStyle = color

    ctx.beginPath()
    ctx.moveTo(x, y - size * 2)
    ctx.lineTo(x + size * 0.5, y - size * 0.5)
    ctx.lineTo(x + size * 2, y)
    ctx.lineTo(x + size * 0.5, y + size * 0.5)
    ctx.lineTo(x, y + size * 2)
    ctx.lineTo(x - size * 0.5, y + size * 0.5)
    ctx.lineTo(x - size * 2, y)
    ctx.lineTo(x - size * 0.5, y - size * 0.5)
    ctx.closePath()
    ctx.fill()

    ctx.restore()
}
