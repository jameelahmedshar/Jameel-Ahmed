package com.example.viewmodel

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.PlaceholderStudyAiRepository
import com.example.data.StudyAiRepository
import com.example.model.GeneratedContent
import com.example.model.GenerationState
import com.example.model.GradeLevel
import com.example.model.OutputMode
import com.example.model.QuizSessionState
import com.example.model.StudySnapUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "StudySnapViewModel"

class StudySnapViewModel(
    private val repository: StudyAiRepository = PlaceholderStudyAiRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(StudySnapUiState())
    val uiState: StateFlow<StudySnapUiState> = _uiState.asStateFlow()

    fun onTopicChanged(text: String) {
        _uiState.update { it.copy(topicText = text) }
    }

    fun onQuickTopicSelected(topic: String) {
        _uiState.update { it.copy(topicText = topic) }
    }

    fun onImageSelected(uri: Uri, label: String?) {
        _uiState.update {
            it.copy(
                selectedImageUri = uri,
                selectedImageLabel = label ?: "Textbook page photo"
            )
        }
    }

    fun onRemoveImage() {
        _uiState.update {
            it.copy(
                selectedImageUri = null,
                selectedImageLabel = null
            )
        }
    }

    fun onGradeSelected(gradeLevel: GradeLevel) {
        _uiState.update { it.copy(selectedGrade = gradeLevel) }
    }

    fun onOutputModeSelected(outputMode: OutputMode) {
        _uiState.update { it.copy(selectedMode = outputMode) }
    }

    fun onGenerate() {
        val current = _uiState.value
        if (!current.hasValidInput) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    generationState = GenerationState.Loading,
                    quizState = QuizSessionState(),
                    showAnswerKey = false
                )
            }
            try {
                val result = repository.generateStudyMaterial(
                    topicText = current.topicText,
                    hasAttachedImage = current.selectedImageUri != null,
                    imageLabel = current.selectedImageLabel,
                    gradeLevel = current.selectedGrade,
                    outputMode = current.selectedMode
                )
                _uiState.update {
                    it.copy(
                        generationState = GenerationState.Success(
                            content = result,
                            isPlaceholderSample = repository.isPlaceholderBackend
                        ),
                        quizState = QuizSessionState(),
                        showAnswerKey = false
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Study material generation failed", e)
                _uiState.update {
                    it.copy(
                        generationState = GenerationState.Error(
                            e.localizedMessage ?: "Unable to generate study material. Please try again."
                        )
                    )
                }
            }
        }
    }

    fun onSelectQuizOption(questionIndex: Int, optionIndex: Int) {
        _uiState.update { state ->
            if (state.quizState.isQuestionAnswered(questionIndex)) {
                state
            } else {
                val updatedAnswers = state.quizState.selectedAnswers + (questionIndex to optionIndex)
                state.copy(
                    quizState = state.quizState.copy(selectedAnswers = updatedAnswers)
                )
            }
        }
    }

    fun onNextQuizQuestion() {
        _uiState.update { state ->
            val quiz = (state.generationState as? GenerationState.Success)
                ?.content as? GeneratedContent.McqQuiz ?: return@update state
            val lastIndex = quiz.questions.lastIndex
            if (state.quizState.currentIndex < lastIndex) {
                state.copy(
                    quizState = state.quizState.copy(
                        currentIndex = state.quizState.currentIndex + 1
                    )
                )
            } else {
                state.copy(
                    quizState = state.quizState.copy(isCompleted = true)
                )
            }
        }
    }

    fun onPreviousQuizQuestion() {
        _uiState.update { state ->
            if (state.quizState.currentIndex > 0) {
                state.copy(
                    quizState = state.quizState.copy(
                        currentIndex = state.quizState.currentIndex - 1
                    )
                )
            } else {
                state
            }
        }
    }

    fun onRetryQuiz() {
        _uiState.update { state ->
            state.copy(quizState = QuizSessionState())
        }
    }

    fun onToggleAnswerKey(show: Boolean) {
        _uiState.update { it.copy(showAnswerKey = show) }
    }

    fun onClearAll() {
        _uiState.update {
            StudySnapUiState(
                selectedGrade = it.selectedGrade,
                selectedMode = it.selectedMode
            )
        }
    }
}
