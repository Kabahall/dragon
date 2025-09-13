import kotlin.random.Random
import kotlin.system.exitProcess
// да дракона зовут пекман , та4 в паспорте написано
class DragonGame(private val width: Int = 10, private val height: Int = 10) {
    private var pacmanX = 1
    private var pacmanY = 1
    private var score = 0
    private var gameOver = false
    private var dots = 0

    private val walls = mutableSetOf<Pair<Int, Int>>()
    private val knight = mutableListOf<Knight>()
    private val dotsSet = mutableSetOf<Pair<Int, Int>>()

    init {
        initializeGame()
    }

    private fun initializeGame() {
        // Создаем стены по периметру
        for (x in 0 until width) {
            walls.add(Pair(x, 0))
            walls.add(Pair(x, height - 1))
        }
        for (y in 0 until height) {
            walls.add(Pair(0, y))
            walls.add(Pair(width - 1, y))
        }

        // Добавляем несколько внутренних стен
        for (i in 2 until width - 2 step 2) {
            walls.add(Pair(i, 2))
            walls.add(Pair(i, height - 3))
        }

        // Создаем точки
        for (y in 1 until height - 1) {
            for (x in 1 until width - 1) {
                if (!walls.contains(Pair(x, y)) && Random.nextDouble() > 0.3) {
                    dotsSet.add(Pair(x, y))
                    dots++
                }
            }
        }

        // Создаем рыцарей
        knight.add(Knight(width / 2, height / 2))
        knight.add(Knight(width / 3, height / 3))
    }

    fun play() {
        println("Добро пожаловать в Лудоманию!")
        println("Управление: w - вверх, s - вниз, a - влево, d - вправо, q - выход")
        println("Соберите все золото и избегайте охотников!")

        while (!gameOver) {
            printGameState()
            print("Ваш ход: ")
            val input = readLine()?.lowercase() ?: ""

            when (input) {
                "q" -> {
                    println("Игра завершена. Ваш счет: $score")
                    exitProcess(0)
                }
                "w" -> movePacman(0, -1)
                "s" -> movePacman(0, 1)
                "a" -> movePacman(-1, 0)
                "d" -> movePacman(1, 0)
                else -> println("Неверная команда! Используйте w, a, s, d или q")
            }

            moveKnight()
            checkGameState()
        }

        printGameState()
        println("Игра окончена! Ваш счет: $score")
    }

    private fun movePacman(dx: Int, dy: Int) {
        val newX = pacmanX + dx
        val newY = pacmanY + dy

        if (!walls.contains(Pair(newX, newY))) {
            pacmanX = newX
            pacmanY = newY

            // Проверяем, собрали ли монетку
            if (dotsSet.remove(Pair(pacmanX, pacmanY))) {
                score += 10
                dots--
            }
        }
    }

    private fun moveKnight() {
        for (knight in knight) {
            val directions = listOf(
                Pair(0, 1), Pair(1, 0), Pair(0, -1), Pair(-1, 0)
            )

            val validMoves = directions.filter { (dx, dy) ->
                val newX = knight.x + dx
                val newY = knight.y + dy
                !walls.contains(Pair(newX, newY))
            }

            if (validMoves.isNotEmpty()) {
                val (dx, dy) = validMoves.random()
                knight.x += dx
                knight.y += dy
            }
        }
    }

    private fun checkGameState() {
        // Проверяем столкновение с рыцарем
        for (knight in knight) {
            if (knight.x == pacmanX && knight.y == pacmanY) {
                gameOver = true
                println("Дракон пойман охотником!")
                return
            }
        }

        // Проверяем, собраны ли все монетки
        if (dots == 0) {
            gameOver = true
            println("Поздравляем! Вы собрали все монетки!")
        }
    }

    private fun printGameState() {
        println("\n".repeat(10)) // Очистка экрана
        println("Счет: $score | Осталось монеток: $dots")
        println()

        for (y in 0 until height) {
            for (x in 0 until width) {
                when {
                    walls.contains(Pair(x, y)) -> print("▓▓")
                    x == pacmanX && y == pacmanY -> print("🐉")
                    dotsSet.contains(Pair(x, y)) -> print("• ")
                    knight.any { it.x == x && it.y == y } -> print("👹")
                    else -> print("  ")
                }
            }
            println()
        }
        println()
    }

    private inner class Knight(var x: Int, var y: Int)
}

fun main() {
    val game = DragonGame(15, 12)
    game.play()
}