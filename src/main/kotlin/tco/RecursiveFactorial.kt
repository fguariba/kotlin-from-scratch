package tco

fun main() {
    print("Give a number to calculate its factorial: ")
    val input = readln()
    val n = input.toIntOrNull()
    if (n == null) {
        println("ERROR: Given input is not a number")
        return
    }

    val factorial = getFactorial(n)
    println("The factorial of $n is: $factorial")
}

tailrec fun getFactorial(n: Int, result: Int = 1): Int {
    return if (n <= 1) {
        result
    } else {
        getFactorial(n - 1, n * result)
    }
}
