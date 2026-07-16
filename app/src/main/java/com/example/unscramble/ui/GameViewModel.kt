/*
 * Copyright (C) 2023 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.example.unscramble.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.unscramble.data.MAX_NO_OF_WORDS
import com.example.unscramble.data.SCORE_INCREASE
import com.example.unscramble.data.allWords
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class GameViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private lateinit var currentWord: String
    private val usedWords = mutableSetOf<String>()

    var userGuess by mutableStateOf("")
        private set

    init {
        resetGame()
    }

    private fun shuffleCurrentWord(word: String): String {
        val shuffledWord = word.toCharArray()
        do {
            shuffledWord.shuffle()
        } while (String(shuffledWord) == word)
        return String(shuffledWord)
    }

    private fun pickRandomWordAndShuffle(): String {
        currentWord = allWords.filterNot { it in usedWords }.random()
        usedWords.add(currentWord)
        return shuffleCurrentWord(currentWord)
    }

    fun resetGame() {
        usedWords.clear()
        userGuess = ""
        val firstScrambledWord = pickRandomWordAndShuffle()
        _uiState.update { currentState ->
            currentState.copy(
                currentScrambledWord = firstScrambledWord,
                currentWordCount = 1,
                score = 0,
                isGuessedWordWrong = false,
                isGameOver = false
            )
        }
    }

    fun updateUserGuess(guessedWord: String) {
        userGuess = guessedWord
    }

    fun checkUserGuess() {
        if (userGuess.equals(currentWord, ignoreCase = true)) {
            val updatedScore = _uiState.value.score + SCORE_INCREASE
            updateGameState(updatedScore)
        } else {
            _uiState.update { currentState ->
                currentState.copy(isGuessedWordWrong = true)
            }
        }
        updateUserGuess("")
    }

    private fun updateGameState(updatedScore: Int) {
        if (usedWords.size == MAX_NO_OF_WORDS) {
            _uiState.update { currentState ->
                currentState.copy(
                    score = updatedScore,
                    isGuessedWordWrong = false,
                    isGameOver = true
                )
            }
        } else {
            val nextScrambledWord = pickRandomWordAndShuffle()
            _uiState.update { currentState ->
                currentState.copy(
                    currentScrambledWord = nextScrambledWord,
                    currentWordCount = currentState.currentWordCount + 1,
                    score = updatedScore,
                    isGuessedWordWrong = false
                )
            }
        }
    }

    fun skipWord() {
        updateGameState(_uiState.value.score)
        updateUserGuess("")
    }
}
