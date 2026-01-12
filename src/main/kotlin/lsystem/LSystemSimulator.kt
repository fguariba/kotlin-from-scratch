package lsystem

import javafx.application.Application
import javafx.scene.Scene
import javafx.scene.canvas.Canvas
import javafx.scene.canvas.GraphicsContext
import javafx.scene.layout.Pane
import javafx.stage.Stage
import kotlin.math.pow

// global declarations
data class Rule(val key: String, val apply: String)
data class State(val x: Double, val y: Double, val angle: Double)
val stack = ArrayDeque<State>()

// problem definition
val axiom = "F++F++F"
val rules: List<Rule> = listOf(
    Rule("F", "F-F++F-F"),
    // Rule(),
    // Rule()
)

var line = 100.0     // in pixels
val scaling = .33    // shrinkage factor per iteration
val ANGLE = 60.0     // turning angle in degrees (fixed)
val depth = 6        // number of iterations

val turtle = Turtle(150.0, 200.0, 0.0)

var finalString = ""

// function to generate final L-system string
fun generate() {
    var nextString = ""
    for (letter in finalString) {
        var match = false
        for (rule in rules) {
            if (letter.toString() == rule.key) {
                match = true
                nextString += rule.apply
                break
            }
        }
        if (!match) nextString += letter
    }
    finalString = nextString
}

// function to draw per finalString instructions
fun draw(gc: GraphicsContext) {
    for (letter in finalString) {
        when (letter.toString()) {
            "F", "G" -> turtle.lineTo(line, gc)
            "J" ->      turtle.moveTo(line)
            "+" ->      turtle.turnRight(ANGLE)
            "-" ->      turtle.turnLeft(ANGLE)
            "[" ->      turtle.push()
            "]" ->      turtle.pop()
            "X" ->      {/* do nothing */}
        }
    }
}

// JavaFX-Kotlin Application class
class LSystemSimulator : Application() {
    override fun start(stage: Stage) {
        val canvas = Canvas(600.0, 600.0)

        val gc = canvas.graphicsContext2D
        // Move the origin to bottom left.
        gc.translate(0.0, canvas.height)
        // Let positive y-axis point up.
        gc.scale(1.0, -1.0)

        val pane = Pane()
        pane.children.add(canvas)
        val scene = Scene(pane, 600.0, 600.0)
        stage.title = "L-system Simulator"
        stage.scene = scene
        stage.show()

        // ---L-system-related code---
        finalString = axiom

        if (depth > 0) {
            for (i in 1..depth) {
                generate()
            }
            line *= (scaling).pow(depth - 1.0)
        }
        draw(gc)
    }
}

fun main() {
    Application.launch(LSystemSimulator::class.java)
}
