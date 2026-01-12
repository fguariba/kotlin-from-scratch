package temperature

import javafx.application.Application
import javafx.scene.Node
import javafx.scene.Scene
import javafx.scene.control.ScrollPane
import javafx.scene.layout.VBox
import javafx.scene.paint.Color
import javafx.scene.chart.*
import javafx.stage.Stage
import java.text.DecimalFormat
import kotlin.math.exp

data class TempState(
    val time: Double,
    val temp: Double
)

// problem definition and global parameters
const val coffeeT0 = 92.0      // degrees Celsius
const val coffeeV = 250.0      // mL
const val coffeeS = 4.190      // J/(gm C) - assumed same as water
const val coffeeD = 1.0        // gm/mL - assumed same as water
const val coffeeK = 0.0116     // 1/min

const val milkT0 = 4.0         // degrees Celsius
const val milkV = 25.0         // mL
const val milkS = 3.890        // J/(gm C)
const val milkD = 1.035        // gm/mL

const val T_ambient = 20.0     // degrees Celsius
const val timeMax = 25.0       // min (length of drive)
const val timeStep = 0.25      // min
val df = DecimalFormat("#.##")

// application class
class MixCoffeeAndMilk : Application() {
    override fun start(primaryStage: Stage) {
        val root = VBox()
        val scroll = ScrollPane()
        scroll.content = root
        val scene = Scene(scroll, 550.0, 600.0, Color.WHITE)
        primaryStage.title = "Coffee Cooling Profile"
        primaryStage.scene = scene
        primaryStage.show()

        // Execute steps for coffee cooling process
        println("\n  *** Coffee Cooling Problem ***  \n")

        // step 1:
        val state1 =
            newtonCooling(t0 = coffeeT0, tA = T_ambient,
                k = coffeeK, tMax = timeMax, dt = timeStep)
        printTimeAndTemp(state1.last(), 1)

        // step 2:
        val finalT1 =
            tempAfterMixing(d1 = coffeeD, v1 = coffeeV, s1 = coffeeS, t1 = state1.last().temp,
                d2 = milkD, v2 = milkV, s2 = milkS, t2 = milkT0)
        println("step 2: final temp with milk: ${df.format(finalT1)} degrees Celsius\n")

        // step 3:
        val initT2 =
            tempAfterMixing(d1 = coffeeD, v1 = coffeeV, s1 = coffeeS, t1 = coffeeT0,
                d2 = milkD, v2 = milkV, s2 = milkS, t2 = milkT0)
        println("step 3: initial temp with milk: ${df.format(initT2)} degrees Celsius")

        // step 4:
        val state2 =
            newtonCooling(t0 = initT2, tA = T_ambient, k = coffeeK,
                tMax = timeMax, dt = timeStep)
        printTimeAndTemp(state2.last(), 4)

        // step 5:
        val state3 =
            newtonCooling(t0 = finalT1, tA = T_ambient,
                k = coffeeK, tMax = timeMax, dt = timeStep,
                start = timeMax)

        val state4 =
            newtonCooling(t0 = state2.last().temp,
                tA = T_ambient, k = coffeeK,
                tMax = timeMax, dt = timeStep, start = timeMax)

        val states = listOf(state1, state2, state3, state4)

        createCoolingChart(root, states = states)
    }
}

fun main() {
    Application.launch(MixCoffeeAndMilk::class.java)
}

fun printTimeAndTemp(datapoint: TempState, step: Int) {
    val (endTime, endTemp) = datapoint
    println("step $step: end time: ${df.format(endTime)} minutes")
    println("step $step: end temp: ${df.format(endTemp)} degrees Celsius")
}

fun newtonCooling(t0: Double, tA: Double, k: Double,
                  tMax: Double, dt: Double, start: Double = 0.0): List<TempState> {
    val state = mutableListOf<TempState>()
    var t = 0.0
    while (t <= tMax) {
        val temp = tA + (t0 - tA) * exp(-k * t)
        state += TempState(t + start, temp)
        t += dt
    }
    return state
}

fun tempAfterMixing(
    d1: Double, v1: Double, s1: Double, t1: Double,
    d2: Double, v2: Double, s2: Double, t2: Double
): Double {
    return (d1 * v1 * s1 * t1 + d2 * v2 * s2 * t2) /
            (d1 * v1 * s1 + d2 * v2 * s2)
}

fun createCoolingChart(root: VBox, states: List<List<TempState>>) {
    val xyChart = singleXYChart(states,
            title = "Temperature of Coffee over Time",
            xLabel = "Time",
            yLabel = "Temperature (degrees Celsius)")
    root.children.add(xyChart)
}

fun singleXYChart(
    states: List<List<TempState>>,
    title: String  = "",
    xLabel: String = "X-axis",
    yLabel: String = "Y-axis",
    sort: String = "default"): LineChart<Number, Number> {

    // define axes
    val xAxis = NumberAxis()
    val yAxis = NumberAxis()
    xAxis.label = xLabel
    yAxis.label = yLabel
    yAxis.isAutoRanging = false
    xAxis.isAutoRanging = false
    yAxis.lowerBound = 40.0
    yAxis.upperBound = 100.0
    xAxis.lowerBound = 0.0
    xAxis.upperBound = 55.0

    // create LineChart
    val lineChart = LineChart(xAxis, yAxis)
    lineChart.title = title

    lineChart.createSymbols = false
    lineChart.isLegendVisible = false
    lineChart.lookup(".chart-plot-background").style = "-fx-background-color: #ffffff;"

    if (sort == "NONE")
        lineChart.axisSortingPolicy = LineChart.SortingPolicy.NONE

    for (state in states) {
        // define series
        val series = XYChart.Series<Number, Number>()
        //series.name = "Series"

        // populate series with data
        for (item in state) {
            val (x, y) = item
            series.data.add(XYChart.Data(x, y))
        }

        // assign series with data to LineChart
        lineChart.data.add(series)
        val line: Node = series.node.lookup(".chart-series-line")
        line.style = "-fx-stroke-width: 2; -fx-stroke: #000000;"
    }

    return lineChart
}
