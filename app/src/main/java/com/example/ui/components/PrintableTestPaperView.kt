package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.GeneratedContent
import com.example.ui.theme.LocalStudySnapColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PrintableTestPaperView(
    paper: GeneratedContent.PrintableTestPaper,
    showAnswerKey: Boolean,
    onToggleAnswerKey: (Boolean) -> Unit,
    onPrintOrSavePdf: () -> Unit,
    onSharePdf: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extendedColors = LocalStudySnapColors.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("printable_test_paper_output"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Non-printed Paper Controls Bar (explicitly omitted from rendered PDFs)
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
            border = BorderStroke(1.dp, extendedColors.hairline)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.paper_show_answer_key),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Switch(
                        checked = showAnswerKey,
                        onCheckedChange = onToggleAnswerKey,
                        modifier = Modifier.testTag("answer_key_switch")
                    )
                }

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onPrintOrSavePdf,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("print_pdf_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Print,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.paper_print_save_pdf))
                    }

                    FilledTonalButton(
                        onClick = onSharePdf,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("share_pdf_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.paper_share_pdf))
                    }
                }
            }
        }

        // Authentic Printable Question Paper Sheet Preview
        Surface(
            shape = MaterialTheme.shapes.large,
            color = extendedColors.paperSheet,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
            tonalElevation = 1.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Masthead
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = paper.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${paper.gradeLabel}  •  Time: ${paper.timeAllowed}  •  Total Marks: ${paper.totalMarks}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Name: _______________________    Date: _____________",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                HorizontalDivider(color = extendedColors.hairline)

                Text(
                    text = paper.instructions,
                    style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Section A — MCQs
                Text(
                    text = stringResource(R.string.paper_section_a),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )

                paper.mcqs.forEachIndexed { index, mcq ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "${index + 1}. ${mcq.question}",
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        mcq.options.forEachIndexed { optIdx, opt ->
                            Text(
                                text = "${'A' + optIdx}) $opt",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(start = 16.dp)
                            )
                        }
                    }
                }

                HorizontalDivider(color = extendedColors.hairline)

                // Section B — Short Questions
                Text(
                    text = stringResource(R.string.paper_section_b),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )

                paper.shortQuestions.forEachIndexed { index, sq ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = "${index + 1}. ${sq.question}",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "[${sq.marks}m]",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                HorizontalDivider(color = extendedColors.hairline)

                // Section C — Long Question
                Text(
                    text = stringResource(R.string.paper_section_c),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = "1. ${paper.longQuestion.question}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "[${paper.longQuestion.marks}m]",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Toggleable Answer Key
                AnimatedVisibility(visible = showAnswerKey) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp)
                            .testTag("paper_answer_key_section"),
                        shape = RoundedCornerShape(12.dp),
                        color = extendedColors.amberContainer.copy(alpha = 0.5f),
                        border = BorderStroke(1.dp, extendedColors.amberAccent.copy(alpha = 0.4f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.paper_answer_key_title),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = extendedColors.onAmberContainer
                            )

                            Text(
                                text = "Section A (MCQs)",
                                style = MaterialTheme.typography.labelLarge,
                                color = extendedColors.onAmberContainer
                            )
                            paper.mcqs.forEachIndexed { idx, mcq ->
                                val letter = 'A' + mcq.correctIndex
                                val text = mcq.options.getOrElse(mcq.correctIndex) { "" }
                                Text(
                                    text = "${idx + 1}. $letter) $text — ${mcq.explanation}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Text(
                                text = "Section B (Short Questions)",
                                style = MaterialTheme.typography.labelLarge,
                                color = extendedColors.onAmberContainer
                            )
                            paper.shortQuestions.forEachIndexed { idx, sq ->
                                Text(
                                    text = "${idx + 1}. ${sq.modelAnswer}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Text(
                                text = "Section C (Long Question Guide)",
                                style = MaterialTheme.typography.labelLarge,
                                color = extendedColors.onAmberContainer
                            )
                            Text(
                                text = paper.longQuestion.markingGuide,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Printed Page Footer Preview
                Spacer(modifier = Modifier.height(6.dp))
                HorizontalDivider(color = extendedColors.hairline)
                Text(
                    text = stringResource(R.string.pdf_page_credit),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
