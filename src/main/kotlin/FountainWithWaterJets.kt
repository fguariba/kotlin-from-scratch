// Import JavaFX features.
import javafx.application.Application
import javafx.scene.Scene
import javafx.scene.canvas.Canvas
import javafx.scene.canvas.GraphicsContext
import javafx.scene.layout.Pane
import javafx.scene.paint.Color
import javafx.stage.Stage

// Import required math functions.
import kotlin.math.sin
import kotlin.math.cos
import kotlin.math.tan
import kotlin.math.atan
import kotlin.math.pow
import kotlin.math.PI
import kotlin.math.sqrt

// Set global parameters and variables.
const val baseWidth = 6.5  // m
val xMaxJet = doubleArrayOf(2.25, 2.55, 2.85, 3.0)
val yMaxJet = doubleArrayOf(1.5, 3.0, 4.25, 5.5)
val angles = DoubleArray(4)
val velocities = DoubleArray(4)
const val gravity = 9.8  // m/s2

// Set canvas properties.
const val xMin = -0.5
const val xMax = baseWidth + 0.5
const val yMin = -0.5
const val yMax = 6.0
const val xRange = xMax - xMin
const val yRange = yMax - yMin
const val canvasW = 700.0
const val canvasH = (canvasW/ xRange) * yRange

// the primary application class
class ShapeOfWater : Application() {
    override fun start(stage: Stage) {
        val canvas = Canvas(canvasW, canvasH)

        val graphicsContext = canvas.graphicsContext2D
        graphicsContext.translate(0.0, canvas.height)
        graphicsContext.scale(1.0, -1.0)

        val pane = Pane()
        pane.children.add(canvas)

        val scene = Scene(pane, canvasW, canvasH)
        scene.fill = Color.WHITE
        stage.title = "Shape of Water"
        stage.scene = scene
        stage.show()

        // problem-specific section
        getAngleAndVel()
        getTrajectories(graphicsContext)
        println("\nNozzle velocities:")
        for (v in velocities)
            print(String.format("%.2f  ", v))

        println("\nNozzle angles:")
        for (theta in angles)
            print(String.format("%.2f  ", theta))
    }
}

fun main() {
    Application.launch(ShapeOfWater::class.java)
}

fun getAngleAndVel() {
    var index = 0

    xMaxJet.zip(yMaxJet) { x, y ->
        val theta = atan(2 * y / x)
        angles[index] = theta * 180/ PI
        velocities[index] = sqrt(2 * gravity * y) / sin(theta)
        index += 1
    }
}

fun getTrajectories(graphicsContext: GraphicsContext) {
    // Generate trajectories by iterating over time.
    velocities.zip(angles) { velocity, thetaValue ->
        val theta = thetaValue * PI / 180
        val tMax = 1.1 * velocity * sin(theta)/ gravity
        val delta = tMax / 50

        // Calculate trajectory coordinates.
        var t = 0.0
        while (t <= tMax) {
            val x = velocity * cos(theta) * t
            val y = x * tan(theta) -
                    (gravity / (2 * (velocity * cos(theta)).pow(2))) * x.pow(2)

            // Draw points on canvas
            graphicsContext.fillOval(canvasW * (x - xMin)/ xRange,
                canvasH * (y - yMin)/ yRange, 3.0, 3.0)
            graphicsContext.fillOval(
                canvasW * ((baseWidth - x) - xMin)/ xRange,
                canvasH * (y - yMin)/ yRange, 3.0, 3.0)
            t += delta
        }
    }
}
