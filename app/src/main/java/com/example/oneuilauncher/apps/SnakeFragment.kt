package com.example.oneuilauncher.apps

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.oneuilauncher.databinding.FragmentSnakeBinding
import java.util.Random

class SnakeFragment : Fragment() {
    private var _binding: FragmentSnakeBinding? = null
    private val binding get() = _binding!!
    private val handler = Handler(Looper.getMainLooper())
    private var direction = Direction.RIGHT
    private var isGameOver = false
    private var score = 0

    enum class Direction { UP, DOWN, LEFT, RIGHT }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSnakeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        binding.btnUp.setOnClickListener { if (direction != Direction.DOWN) direction = Direction.UP }
        binding.btnDown.setOnClickListener { if (direction != Direction.UP) direction = Direction.DOWN }
        binding.btnLeft.setOnClickListener { if (direction != Direction.RIGHT) direction = Direction.LEFT }
        binding.btnRight.setOnClickListener { if (direction != Direction.LEFT) direction = Direction.RIGHT }
        
        binding.gameOverText.setOnClickListener {
            resetGame()
        }

        startGame()
    }

    private fun startGame() {
        isGameOver = false
        score = 0
        direction = Direction.RIGHT
        binding.scoreText.text = "Score: 0"
        binding.gameOverText.visibility = View.GONE
        binding.snakeView.reset()
        handler.post(gameLoop)
    }
    
    private fun resetGame() {
        startGame()
    }

    private val gameLoop = object : Runnable {
        override fun run() {
            if (!isGameOver) {
                binding.snakeView.move(direction)
                if (binding.snakeView.checkCollision()) {
                    isGameOver = true
                    binding.gameOverText.visibility = View.VISIBLE
                } else {
                    if (binding.snakeView.checkFood()) {
                        score++
                        binding.scoreText.text = "Score: $score"
                    }
                    binding.snakeView.invalidate()
                    handler.postDelayed(this, 200)
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        handler.removeCallbacks(gameLoop)
        _binding = null
    }
}

class SnakeView(context: Context, attrs: AttributeSet) : View(context, attrs) {
    private val paint = Paint()
    private val snake = ArrayList<Point>()
    private var food = Point(10, 10)
    private val gridSize = 40
    private val random = Random()

    init {
        reset()
    }

    fun reset() {
        snake.clear()
        snake.add(Point(5, 5))
        snake.add(Point(4, 5))
        snake.add(Point(3, 5))
        spawnFood()
    }

    fun move(direction: SnakeFragment.Direction) {
        val head = snake[0]
        val newHead = when (direction) {
            SnakeFragment.Direction.UP -> Point(head.x, head.y - 1)
            SnakeFragment.Direction.DOWN -> Point(head.x, head.y + 1)
            SnakeFragment.Direction.LEFT -> Point(head.x - 1, head.y)
            SnakeFragment.Direction.RIGHT -> Point(head.x + 1, head.y)
        }
        snake.add(0, newHead)
        snake.removeAt(snake.size - 1)
    }

    fun checkCollision(): Boolean {
        val head = snake[0]
        // Wall collision
        if (head.x < 0 || head.x >= width / gridSize || head.y < 0 || head.y >= height / gridSize) return true
        // Self collision
        for (i in 1 until snake.size) {
            if (head.x == snake[i].x && head.y == snake[i].y) return true
        }
        return false
    }

    fun checkFood(): Boolean {
        val head = snake[0]
        if (head.x == food.x && head.y == food.y) {
            snake.add(snake.last()) // Grow
            spawnFood()
            return true
        }
        return false
    }

    private fun spawnFood() {
        val maxX = width / gridSize
        val maxY = height / gridSize
        if (maxX > 0 && maxY > 0) {
            food = Point(random.nextInt(maxX), random.nextInt(maxY))
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        paint.color = Color.GREEN
        for (point in snake) {
            canvas.drawRect(
                (point.x * gridSize).toFloat(),
                (point.y * gridSize).toFloat(),
                ((point.x + 1) * gridSize).toFloat(),
                ((point.y + 1) * gridSize).toFloat(),
                paint
            )
        }
        paint.color = Color.RED
        canvas.drawRect(
            (food.x * gridSize).toFloat(),
            (food.y * gridSize).toFloat(),
            ((food.x + 1) * gridSize).toFloat(),
            ((food.y + 1) * gridSize).toFloat(),
            paint
        )
    }

    data class Point(val x: Int, val y: Int)
}
