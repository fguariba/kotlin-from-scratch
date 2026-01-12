package lsystem

import javafx.scene.canvas.GraphicsContext
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.round
import kotlin.math.sin

class Turtle (var x: Double, var y: Double, angle: Double) {
    var angleRad = angle * PI /180

    fun lineTo(line: Double, gc: GraphicsContext) {
        val xBegin = x
        val yBegin = y
        x += line * cos(angleRad)
        y += line * sin(angleRad)
        gc.strokeLine(xBegin, yBegin, x, y)
    }

    fun moveTo(line: Double) {
        x += line * cos(angleRad)
        y += line * sin(angleRad)
    }

    fun turnRight(delta: Double) {
        // origin @ bottom left
        angleRad += delta * PI /180
    }

    fun turnLeft(delta: Double) {
        // origin @ bottom left
        angleRad -= delta * PI /180
    }

    fun push() {
        stack.addLast(State(x, y, angleRad))
    }

    fun pop() {
        val (xPop, yPop, anglePop) = stack.removeLast()
        x = xPop
        y = yPop
        angleRad = anglePop
    }

    fun printTurtle() {
        print("x: ${round(x * 100) / 100.0}  y: ${round(y * 100) / 100.0}  ")
        println("angle: ${round((angleRad * 180 / PI) * 100) / 100.0} degrees")
    }
}
