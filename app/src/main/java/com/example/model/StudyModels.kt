package com.example.model

import android.net.Uri

enum class GradeLevel(val displayName: String, val academicDescriptor: String) {
    GENERAL("General / Auto", "General Academic"),
    GRADE_6_8("Grade 6–8", "Middle School (Grades 6–8)"),
    GRADE_9_10("Grade 9–10", "High School (Grades 9–10)"),
    GRADE_11_12("Grade 11–12", "Senior High (Grades 11–12)"),
    COLLEGE("College / University", "College / University")
}

enum class OutputMode(val displayName: String, val shortHint: String) {
    STUDY_NOTES("Study Notes", "Key concepts, definitions & 3 review questions"),
    MCQ_QUIZ("Interactive MCQ Quiz", "One-at-a-time quiz with instant explanations"),
    PRINTABLE_TEST_PAPER("Printable Test Paper", "Exam sheet with answer key, Print & Share PDF")
}

data class TermDefinition(
    val term: String,
    val definition: String
)

data class ReviewQuestion(
    val question: String,
    val sampleHint: String
)

data class McqItem(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class ShortPaperQuestion(
    val question: String,
    val marks: Int,
    val modelAnswer: String
)

data class LongPaperQuestion(
    val question: String,
    val marks: Int,
    val markingGuide: String
)

sealed interface GeneratedContent {
    val title: String
    val gradeLabel: String

    data class StudyNotes(
        override val title: String,
        override val gradeLabel: String,
        val overview: String,
        val keyConcepts: List<String>,
        val definitions: List<TermDefinition>,
        val reviewQuestions: List<ReviewQuestion>
    ) : GeneratedContent

    data class McqQuiz(
        override val title: String,
        override val gradeLabel: String,
        val questions: List<McqItem>
    ) : GeneratedContent

    data class PrintableTestPaper(
        override val title: String,
        override val gradeLabel: String,
        val timeAllowed: String,
        val totalMarks: Int,
        val instructions: String,
        val mcqs: List<McqItem>,
        val shortQuestions: List<ShortPaperQuestion>,
        val longQuestion: LongPaperQuestion
    ) : GeneratedContent
}

sealed interface GenerationState {
    data object Idle : GenerationState
    data object Loading : GenerationState
    data class Success(
        val content: GeneratedContent,
        val isPlaceholderSample: Boolean
    ) : GenerationState

    data class Error(val message: String) : GenerationState
}

data class QuizSessionState(
    val currentIndex: Int = 0,
    val selectedAnswers: Map<Int, Int> = emptyMap(),
    val isCompleted: Boolean = false
) {
    fun scoreFor(questions: List<McqItem>): Int {
        return selectedAnswers.entries.count { (index, choice) ->
            questions.getOrNull(index)?.correctIndex == choice
        }
    }

    fun isQuestionAnswered(index: Int): Boolean = selectedAnswers.containsKey(index)
}

data class StudySnapUiState(
    val topicText: String = "",
    val selectedImageUri: Uri? = null,
    val selectedImageLabel: String? = null,
    val selectedGrade: GradeLevel = GradeLevel.GRADE_9_10,
    val selectedMode: OutputMode = OutputMode.STUDY_NOTES,
    val generationState: GenerationState = GenerationState.Idle,
    val quizState: QuizSessionState = QuizSessionState(),
    val showAnswerKey: Boolean = false
) {
    val hasValidInput: Boolean
        get() = topicText.isNotBlank() || selectedImageUri != null
}
