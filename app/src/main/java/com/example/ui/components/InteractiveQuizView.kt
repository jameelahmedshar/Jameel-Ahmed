package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.GeneratedContent
import com.example.model.QuizSessionState
import com.example.ui.theme.LocalStudySnapColors

@Composable
fun InteractiveQuizView(
    quiz: GeneratedContent.McqQuiz,
    quizState: QuizSessionState,
    onSelectOption: (questionIndex: Int, optionIndex: Int) -> Unit,
    onNextQuestion: () -> Unit,
    onPreviousQuestion: () -> Unit,
    onRetryQuiz: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (quiz.questions.isEmpty()) return

    val total = quiz.questions.size
    val score = quizState.scoreFor(quiz.questions)
    val answeredCount = quizState.selectedAnswers.size

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("interactive_quiz_output"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (quizState.isCompleted) {
            QuizCompletionSummaryCard(
                quiz = quiz,
                quizState = quizState,
                score = score,
                onRetryQuiz = onRetryQuiz
            )
        } else {
            val currentIndex = quizState.currentIndex.coerceIn(0, quiz.questions.lastIndex)
            val progress by animateFloatAsState(
                targetValue = (currentIndex + 1).toFloat() / total.toFloat(),
                label = "quiz_progress"
            )
            val extendedColors = LocalStudySnapColors.current

            // Progress Header Card
            Surface(
                shape = MaterialTheme.shapes.large,
                color = extendedColors.paperSheet,
                border = BorderStroke(1.dp, extendedColors.hairline)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = quiz.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.quiz_question_progress, currentIndex + 1, total),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = extendedColors.amberContainer
                        ) {
                            Text(
                                text = stringResource(R.string.quiz_score_badge, score, answeredCount.coerceAtLeast(1)),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = extendedColors.onAmberContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        strokeCap = StrokeCap.Round
                    )
                }
            }

            // One-at-a-Time Question Stepper Card
            AnimatedContent(
                targetState = currentIndex,
                label = "quiz_question_transition"
            ) { idx ->
                val item = quiz.questions[idx]
                val selectedOption = quizState.selectedAnswers[idx]
                val isAnswered = selectedOption != null
                val isCorrectChoice = selectedOption == item.correctIndex

                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = extendedColors.paperSheet,
                    border = BorderStroke(1.dp, extendedColors.hairline)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = item.question,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            item.options.forEachIndexed { optionIdx, optionText ->
                                val letter = ('A' + optionIdx).toString()
                                val isSelected = selectedOption == optionIdx
                                val isCorrectOption = optionIdx == item.correctIndex

                                val containerColor = when {
                                    !isAnswered -> MaterialTheme.colorScheme.background.copy(alpha = 0.65f)
                                    isCorrectOption -> extendedColors.successContainer
                                    isSelected && !isCorrectOption -> MaterialTheme.colorScheme.errorContainer
                                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                }

                                val borderColor = when {
                                    !isAnswered -> MaterialTheme.colorScheme.outline
                                    isCorrectOption -> extendedColors.success
                                    isSelected && !isCorrectOption -> MaterialTheme.colorScheme.error
                                    else -> extendedColors.hairline
                                }

                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 54.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable(enabled = !isAnswered) {
                                            onSelectOption(idx, optionIdx)
                                        }
                                        .testTag("quiz_option_${idx}_$optionIdx"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = containerColor,
                                    border = BorderStroke(if (isSelected || (isAnswered && isCorrectOption)) 1.5.dp else 1.dp, borderColor)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    when {
                                                        isAnswered && isCorrectOption -> extendedColors.success
                                                        isAnswered && isSelected -> MaterialTheme.colorScheme.error
                                                        else -> MaterialTheme.colorScheme.primaryContainer
                                                    }
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = letter,
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = when {
                                                    isAnswered && (isCorrectOption || isSelected) -> MaterialTheme.colorScheme.onPrimary
                                                    else -> MaterialTheme.colorScheme.onPrimaryContainer
                                                }
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(12.dp))

                                        Text(
                                            text = optionText,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f)
                                        )

                                        if (isAnswered && isCorrectOption) {
                                            Icon(
                                                imageVector = Icons.Filled.CheckCircle,
                                                contentDescription = stringResource(R.string.quiz_correct_label),
                                                tint = extendedColors.success,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        } else if (isAnswered && isSelected) {
                                            Icon(
                                                imageVector = Icons.Filled.Cancel,
                                                contentDescription = stringResource(R.string.quiz_incorrect_label),
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Instant Feedback & Explanation Callout
                        AnimatedVisibility(visible = isAnswered) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isCorrectChoice) {
                                    extendedColors.successContainer.copy(alpha = 0.8f)
                                } else {
                                    MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.75f)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("quiz_explanation_box")
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = if (isCorrectChoice) {
                                            stringResource(R.string.quiz_correct_label)
                                        } else {
                                            stringResource(R.string.quiz_incorrect_label)
                                        },
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (isCorrectChoice) {
                                            extendedColors.success
                                        } else {
                                            MaterialTheme.colorScheme.error
                                        }
                                    )
                                    Text(
                                        text = item.explanation,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        // Stepper Navigation Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = onPreviousQuestion,
                                enabled = idx > 0,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("quiz_prev_button"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.quiz_previous_question))
                            }

                            Button(
                                onClick = onNextQuestion,
                                enabled = isAnswered,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("quiz_next_button"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                val isLast = idx == quiz.questions.lastIndex
                                Text(
                                    text = if (isLast) {
                                        stringResource(R.string.quiz_view_score)
                                    } else {
                                        stringResource(R.string.quiz_next_question)
                                    }
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuizCompletionSummaryCard(
    quiz: GeneratedContent.McqQuiz,
    quizState: QuizSessionState,
    score: Int,
    onRetryQuiz: () -> Unit
) {
    val extendedColors = LocalStudySnapColors.current
    val total = quiz.questions.size
    val percent = if (total > 0) (score * 100) / total else 0

    Surface(
        shape = MaterialTheme.shapes.large,
        color = extendedColors.paperSheet,
        border = BorderStroke(1.dp, extendedColors.hairline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("quiz_summary_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(extendedColors.amberContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.EmojiEvents,
                        contentDescription = stringResource(R.string.quiz_complete_title),
                        tint = extendedColors.amberAccent,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Column {
                    Text(
                        text = stringResource(R.string.quiz_complete_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.quiz_final_score_summary, score, total, percent),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            LinearProgressIndicator(
                progress = { if (total > 0) score.toFloat() / total.toFloat() else 0f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = if (percent >= 70) extendedColors.success else extendedColors.amberAccent,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                strokeCap = StrokeCap.Round
            )

            Button(
                onClick = onRetryQuiz,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .testTag("retry_quiz_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Replay,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.quiz_retry_button))
            }

            HorizontalDivider(color = extendedColors.hairline)

            Text(
                text = stringResource(R.string.quiz_review_answers),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            quiz.questions.forEachIndexed { idx, item ->
                val userChoice = quizState.selectedAnswers[idx]
                val wasCorrect = userChoice == item.correctIndex
                val correctLetter = 'A' + item.correctIndex
                val correctText = item.options.getOrElse(item.correctIndex) { "" }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (wasCorrect) {
                        extendedColors.successContainer.copy(alpha = 0.45f)
                    } else {
                        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f)
                    }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Q${idx + 1}. ${item.question}",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Correct Answer: $correctLetter) $correctText",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = extendedColors.success
                        )
                    }
                }
            }
        }
    }
}
