package com.example.oneuilauncher.apps

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.fragment.app.Fragment
import com.example.oneuilauncher.R
import com.example.oneuilauncher.databinding.FragmentTictactoeBinding

class TicTacToeFragment : Fragment() {

    private var _binding: FragmentTictactoeBinding? = null
    private val binding get() = _binding!!
    
    private var currentPlayer = "X"
    private var board = Array(3) { arrayOfNulls<String>(3) }
    private var gameActive = true

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTictactoeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupBoard()
        binding.btnReset.setOnClickListener { resetGame() }
    }

    private fun setupBoard() {
        val buttons = arrayOf(
            arrayOf(binding.btn00, binding.btn01, binding.btn02),
            arrayOf(binding.btn10, binding.btn11, binding.btn12),
            arrayOf(binding.btn20, binding.btn21, binding.btn22)
        )

        for (i in 0..2) {
            for (j in 0..2) {
                buttons[i][j].setOnClickListener {
                    onCellClicked(buttons[i][j], i, j)
                }
            }
        }
    }

    private fun onCellClicked(btn: Button, row: Int, col: Int) {
        if (!gameActive || board[row][col] != null) return

        board[row][col] = currentPlayer
        btn.text = currentPlayer
        
        if (checkWin()) {
            binding.statusText.text = "Player $currentPlayer Wins!"
            gameActive = false
        } else if (isBoardFull()) {
            binding.statusText.text = "It's a Draw!"
            gameActive = false
        } else {
            currentPlayer = if (currentPlayer == "X") "O" else "X"
            binding.statusText.text = "Player $currentPlayer Turn"
        }
    }

    private fun checkWin(): Boolean {
        // Check rows and cols
        for (i in 0..2) {
            if (board[i][0] == currentPlayer && board[i][1] == currentPlayer && board[i][2] == currentPlayer) return true
            if (board[0][i] == currentPlayer && board[1][i] == currentPlayer && board[2][i] == currentPlayer) return true
        }
        // Check diagonals
        if (board[0][0] == currentPlayer && board[1][1] == currentPlayer && board[2][2] == currentPlayer) return true
        if (board[0][2] == currentPlayer && board[1][1] == currentPlayer && board[2][0] == currentPlayer) return true
        
        return false
    }

    private fun isBoardFull(): Boolean {
        for (row in board) {
            for (cell in row) {
                if (cell == null) return false
            }
        }
        return true
    }

    private fun resetGame() {
        currentPlayer = "X"
        gameActive = true
        board = Array(3) { arrayOfNulls<String>(3) }
        binding.statusText.text = "Player X Turn"
        
        val buttons = arrayOf(
            binding.btn00, binding.btn01, binding.btn02,
            binding.btn10, binding.btn11, binding.btn12,
            binding.btn20, binding.btn21, binding.btn22
        )
        
        for (btn in buttons) {
            btn.text = ""
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
