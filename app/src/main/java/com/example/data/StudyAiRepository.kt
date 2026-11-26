package com.example.data

import com.example.model.GeneratedContent
import com.example.model.GradeLevel
import com.example.model.LongPaperQuestion
import com.example.model.McqItem
import com.example.model.OutputMode
import com.example.model.ReviewQuestion
import com.example.model.ShortPaperQuestion
import com.example.model.TermDefinition
import kotlinx.coroutines.delay

/**
 * Single repository seam for all generative study features in StudySnap Studio.
 * Replace [PlaceholderStudyAiRepository] with a Firebase AI Logic implementation
 * (`Firebase.ai.generativeModel("gemini-3.8-flash")`) once Firebase is enabled.
 */
interface StudyAiRepository {
    val isPlaceholderBackend: Boolean

    suspend fun generateStudyMaterial(
        topicText: String,
        hasAttachedImage: Boolean,
        imageLabel: String?,
        gradeLevel: GradeLevel,
        outputMode: OutputMode
    ): GeneratedContent
}

/**
 * Clearly labeled sample generator used when Firebase AI Logic is not enabled.
 * Produces structured, topic-aware academic previews so every Study Notes,
 * Interactive MCQ Quiz, and Printable Test Paper workflow can be explored end-to-end.
 */
class PlaceholderStudyAiRepository : StudyAiRepository {

    override val isPlaceholderBackend: Boolean = true

    override suspend fun generateStudyMaterial(
        topicText: String,
        hasAttachedImage: Boolean,
        imageLabel: String?,
        gradeLevel: GradeLevel,
        outputMode: OutputMode
    ): GeneratedContent {
        delay(650L)

        val subject = resolveSubjectLabel(topicText, hasAttachedImage, imageLabel)
        val normalized = subject.lowercase()

        return when (outputMode) {
            OutputMode.STUDY_NOTES -> buildSampleNotes(subject, normalized, topicText, hasAttachedImage, gradeLevel)
            OutputMode.MCQ_QUIZ -> buildSampleQuiz(subject, normalized, gradeLevel)
            OutputMode.PRINTABLE_TEST_PAPER -> buildSampleTestPaper(subject, normalized, gradeLevel)
        }
    }

    private fun resolveSubjectLabel(
        topicText: String,
        hasAttachedImage: Boolean,
        imageLabel: String?
    ): String {
        val cleaned = topicText.trim()
        if (cleaned.isNotEmpty()) {
            val firstLine = cleaned.lineSequence().firstOrNull { it.isNotBlank() }?.trim().orEmpty()
            return if (firstLine.length > 56) {
                firstLine.take(53).trimEnd() + "…"
            } else {
                firstLine
            }
        }
        return if (hasAttachedImage) {
            imageLabel?.takeIf { it.isNotBlank() } ?: "Uploaded Textbook Page"
        } else {
            "Core Study Topic"
        }
    }

    private fun buildSampleNotes(
        subject: String,
        normalized: String,
        rawText: String,
        hasAttachedImage: Boolean,
        gradeLevel: GradeLevel
    ): GeneratedContent.StudyNotes {
        if (normalized.contains("photosynthesis")) {
            return GeneratedContent.StudyNotes(
                title = "Sample Notes: Photosynthesis & Plant Energy",
                gradeLabel = gradeLevel.academicDescriptor,
                overview = "Placeholder study guide tailored for ${gradeLevel.displayName}. Connect Firebase AI Logic to generate live Gemini notes directly from your text or textbook photos.",
                keyConcepts = listOf(
                    "Photosynthesis converts light energy, water (H₂O), and carbon dioxide (CO₂) into glucose (C₆H₁₂O₆) and oxygen (O₂).",
                    "The process takes place inside chloroplasts, primarily in leaf mesophyll cells rich in chlorophyll pigments.",
                    "Light-dependent reactions happen in the thylakoid membranes, splitting water to release O₂ and producing ATP and NADPH.",
                    "The Calvin Cycle (light-independent reactions) occurs in the stroma, fixing CO₂ into energy-rich organic sugars.",
                    "Environmental factors such as light intensity, CO₂ concentration, and temperature directly regulate the overall rate."
                ),
                definitions = listOf(
                    TermDefinition(
                        term = "Chlorophyll",
                        definition = "The green pigment in thylakoid membranes that absorbs red and blue light wavelengths to power electron transport."
                    ),
                    TermDefinition(
                        term = "Stomata",
                        definition = "Microscopic pores on leaf surfaces flanked by guard cells that regulate gas exchange and water vapor release."
                    ),
                    TermDefinition(
                        term = "Calvin Cycle",
                        definition = "The enzyme-driven sequence in the chloroplast stroma that uses ATP and NADPH to synthesize carbohydrates from CO₂."
                    ),
                    TermDefinition(
                        term = "Photolysis",
                        definition = "The light-driven splitting of water molecules during the light-dependent stage, releasing oxygen gas as a byproduct."
                    )
                ),
                reviewQuestions = listOf(
                    ReviewQuestion(
                        question = "Why do light-dependent reactions depend on water, and what gas is released as a result?",
                        sampleHint = "Water provides replacement electrons to Photosystem II when split via photolysis, releasing molecular oxygen (O₂)."
                    ),
                    ReviewQuestion(
                        question = "How are the products of the light-dependent reactions used in the Calvin Cycle?",
                        sampleHint = "ATP supplies chemical energy and NADPH supplies reducing power (electrons/H⁺) to convert CO₂ into G3P and glucose."
                    ),
                    ReviewQuestion(
                        question = "What happens to the rate of photosynthesis if stomata stay closed during extreme heat?",
                        sampleHint = "Closed stomata conserve water but restrict CO₂ intake, slowing carbon fixation in the Calvin Cycle."
                    )
                )
            )
        }

        if (normalized.contains("quadratic")) {
            return GeneratedContent.StudyNotes(
                title = "Sample Notes: Quadratic Equations & Parabolas",
                gradeLabel = gradeLevel.academicDescriptor,
                overview = "Placeholder study guide tailored for ${gradeLevel.displayName}. Enable Firebase AI Logic to unlock live Gemini analysis for any math problem or textbook page.",
                keyConcepts = listOf(
                    "A quadratic equation in standard form is written as ax² + bx + c = 0, where a ≠ 0.",
                    "Its graph forms a U-shaped parabola opening upward when a > 0 and downward when a < 0.",
                    "Solutions (roots or x-intercepts) can be found by factoring, completing the square, or applying the quadratic formula.",
                    "The discriminant Δ = b² − 4ac reveals whether there are two real roots, one repeated real root, or two complex roots.",
                    "The vertex lies on the axis of symmetry x = −b / (2a), representing the minimum or maximum value."
                ),
                definitions = listOf(
                    TermDefinition(
                        term = "Discriminant (b² − 4ac)",
                        definition = "The expression inside the square root of the quadratic formula that determines the nature and number of solutions."
                    ),
                    TermDefinition(
                        term = "Vertex",
                        definition = "The turning point of a parabola where the function attains its global maximum (a < 0) or minimum (a > 0)."
                    ),
                    TermDefinition(
                        term = "Axis of Symmetry",
                        definition = "The vertical line x = −b / (2a) that divides a parabola into two mirror-image halves."
                    ),
                    TermDefinition(
                        term = "Zero-Product Property",
                        definition = "If the product of two algebraic factors equals zero, at least one of the factors must equal zero."
                    )
                ),
                reviewQuestions = listOf(
                    ReviewQuestion(
                        question = "How does the sign of the discriminant predict the number of x-intercepts of a parabola?",
                        sampleHint = "Positive gives 2 real intercepts, zero gives 1 tangent intercept, and negative means the graph does not cross the x-axis."
                    ),
                    ReviewQuestion(
                        question = "When is factoring faster than using the quadratic formula?",
                        sampleHint = "Factoring is quickest when a = 1 (or small integers) and b, c yield simple integer pairs whose product is ac and sum is b."
                    ),
                    ReviewQuestion(
                        question = "How do you locate the exact coordinates of the vertex from standard form ax² + bx + c?",
                        sampleHint = "Compute h = −b / (2a), then substitute h back into the function to find k = f(h)."
                    )
                )
            )
        }

        val sourceHint = when {
            hasAttachedImage && rawText.isNotBlank() -> "Sample preview based on \"$subject\" and your attached textbook page."
            hasAttachedImage -> "Sample preview representing an uploaded textbook page ($subject)."
            else -> "Sample preview generated locally for \"$subject\" (${gradeLevel.displayName})."
        }

        return GeneratedContent.StudyNotes(
            title = "Sample Notes: $subject",
            gradeLabel = gradeLevel.academicDescriptor,
            overview = "$sourceHint Connect Firebase AI Logic to analyze real textbook pages and custom passages with Gemini.",
            keyConcepts = listOf(
                "Core Foundation: $subject builds on clear cause-and-effect principles that connect foundational ideas to real-world applications.",
                "Key Structure: Breaking $subject into sequential stages makes complex details easier to recall during exams.",
                "Supporting Evidence: Strong answers cite accurate terminology, concrete examples, and clear logical transitions.",
                "Common Pitfall: Confusing related sub-concepts under $subject can be avoided by contrasting their primary functions.",
                "Exam Strategy (${gradeLevel.displayName}): Summarize each section in two concise sentences before attempting practice questions."
            ),
            definitions = listOf(
                TermDefinition(
                    term = "Primary Principle ($subject)",
                    definition = "The central rule or mechanism that explains how the main components of $subject interact."
                ),
                TermDefinition(
                    term = "Core Variable / Factor",
                    definition = "An influential condition or element whose change measurably alters the outcome in $subject."
                ),
                TermDefinition(
                    term = "Applied Context",
                    definition = "A practical or real-world scenario demonstrating why $subject matters outside the textbook."
                ),
                TermDefinition(
                    term = "Comparative Distinction",
                    definition = "A clear boundary separating closely related terms or phases within $subject."
                )
            ),
            reviewQuestions = listOf(
                ReviewQuestion(
                    question = "In your own words, what is the central purpose or main idea behind $subject?",
                    sampleHint = "Focus on the overarching goal, the primary components involved, and one clear outcome."
                ),
                ReviewQuestion(
                    question = "Identify two key factors within $subject and explain how a change in one affects the other.",
                    sampleHint = "Describe a direct relationship using clear cause-and-effect phrasing and an example."
                ),
                ReviewQuestion(
                    question = "Give one real-world application of $subject appropriate for ${gradeLevel.displayName} study.",
                    sampleHint = "Connect a textbook concept to an everyday observation, experiment, or historical/scientific case."
                )
            )
        )
    }

    private fun buildSampleQuiz(
        subject: String,
        normalized: String,
        gradeLevel: GradeLevel
    ): GeneratedContent.McqQuiz {
        if (normalized.contains("photosynthesis")) {
            return GeneratedContent.McqQuiz(
                title = "Sample MCQ Quiz: Photosynthesis",
                gradeLabel = gradeLevel.academicDescriptor,
                questions = listOf(
                    McqItem(
                        question = "Which cell organelle is the primary site of photosynthesis in plants?",
                        options = listOf("Mitochondrion", "Chloroplast", "Ribosome", "Golgi apparatus"),
                        correctIndex = 1,
                        explanation = "Chloroplasts contain chlorophyll and the thylakoid/stroma machinery required to capture light and synthesize glucose."
                    ),
                    McqItem(
                        question = "What are the two main end products of oxygenic photosynthesis?",
                        options = listOf(
                            "Carbon dioxide and water",
                            "Nitrogen and starch",
                            "Glucose and oxygen",
                            "Lactic acid and ATP"
                        ),
                        correctIndex = 2,
                        explanation = "Plants convert CO₂ and H₂O using light energy into glucose (C₆H₁₂O₆) and release oxygen gas (O₂)."
                    ),
                    McqItem(
                        question = "Where do the light-dependent reactions take place inside the chloroplast?",
                        options = listOf(
                            "Stroma fluid",
                            "Outer membrane",
                            "Thylakoid membranes",
                            "Central vacuole"
                        ),
                        correctIndex = 2,
                        explanation = "Photosystems I and II are embedded in the thylakoid membranes, where light energy splits water and builds ATP/NADPH."
                    ),
                    McqItem(
                        question = "Which microscopic leaf structures regulate the entry of carbon dioxide?",
                        options = listOf("Xylem vessels", "Root hairs", "Stomata", "Cuticle wax"),
                        correctIndex = 2,
                        explanation = "Stomata are tiny pores controlled by guard cells that open to admit CO₂ for the Calvin Cycle."
                    ),
                    McqItem(
                        question = "Which molecule directly supplies the oxygen gas (O₂) released during photosynthesis?",
                        options = listOf("Water (H₂O)", "Carbon dioxide (CO₂)", "Glucose", "Chlorophyll a"),
                        correctIndex = 0,
                        explanation = "During photolysis in the light-dependent stage, water molecules are split to release O₂."
                    ),
                    McqItem(
                        question = "What is the primary purpose of the Calvin Cycle?",
                        options = listOf(
                            "Breaking down glucose during respiration",
                            "Absorbing green light wavelengths",
                            "Fixing carbon dioxide into organic sugars",
                            "Transporting minerals from soil"
                        ),
                        correctIndex = 2,
                        explanation = "The Calvin Cycle uses ATP and NADPH in the stroma to convert inorganic CO₂ into carbohydrate molecules."
                    )
                )
            )
        }

        if (normalized.contains("quadratic")) {
            return GeneratedContent.McqQuiz(
                title = "Sample MCQ Quiz: Quadratic Equations",
                gradeLabel = gradeLevel.academicDescriptor,
                questions = listOf(
                    McqItem(
                        question = "Which expression represents the discriminant of ax² + bx + c = 0?",
                        options = listOf("b² + 4ac", "b² − 4ac", "−b / (2a)", "4ac − b²"),
                        correctIndex = 1,
                        explanation = "The discriminant Δ = b² − 4ac appears under the square root in the quadratic formula."
                    ),
                    McqItem(
                        question = "If the discriminant of a quadratic equation equals zero, how many real solutions exist?",
                        options = listOf(
                            "No real solutions",
                            "Exactly one repeated real solution",
                            "Two distinct real solutions",
                            "Infinitely many solutions"
                        ),
                        correctIndex = 1,
                        explanation = "When b² − 4ac = 0, ±√0 collapses to 0, leaving one double root at x = −b / (2a)."
                    ),
                    McqItem(
                        question = "What are the roots of the equation x² − 5x + 6 = 0?",
                        options = listOf("x = 2 and x = 3", "x = −2 and x = −3", "x = 1 and x = 6", "x = −1 and x = 6"),
                        correctIndex = 0,
                        explanation = "Factoring gives (x − 2)(x − 3) = 0, so x = 2 or x = 3."
                    ),
                    McqItem(
                        question = "When the leading coefficient a in y = ax² + bx + c is negative, the parabola:",
                        options = listOf(
                            "Opens upward with a minimum vertex",
                            "Becomes a straight horizontal line",
                            "Opens downward with a maximum vertex",
                            "Never crosses the y-axis"
                        ),
                        correctIndex = 2,
                        explanation = "A negative coefficient a reflects the parabola downward, making the vertex its highest point."
                    ),
                    McqItem(
                        question = "What is the equation of the axis of symmetry for y = 2x² − 8x + 5?",
                        options = listOf("x = −2", "x = 2", "x = 4", "x = −4"),
                        correctIndex = 1,
                        explanation = "Using x = −b / (2a) = −(−8) / (2 × 2) = 8 / 4 = 2."
                    ),
                    McqItem(
                        question = "Which property justifies solving (x + 4)(x − 7) = 0 by setting each factor to zero?",
                        options = listOf(
                            "Distributive Property",
                            "Zero-Product Property",
                            "Associative Property",
                            "Commutative Property"
                        ),
                        correctIndex = 1,
                        explanation = "The Zero-Product Property states that if A · B = 0, then A = 0 or B = 0."
                    )
                )
            )
        }

        return GeneratedContent.McqQuiz(
            title = "Sample MCQ Quiz: $subject",
            gradeLabel = gradeLevel.academicDescriptor,
            questions = listOf(
                McqItem(
                    question = "[Sample Q1] Which study approach best builds long-term mastery of $subject?",
                    options = listOf(
                        "Passively rereading headings once",
                        "Active recall using targeted practice questions",
                        "Skipping key vocabulary terms",
                        "Memorizing page numbers only"
                    ),
                    correctIndex = 1,
                    explanation = "Active recall strengthens memory pathways and immediately exposes gaps in understanding $subject."
                ),
                McqItem(
                    question = "[Sample Q2] When explaining a core concept in $subject, what makes an answer complete?",
                    options = listOf(
                        "Listing a single word without context",
                        "Defining the principle and linking it to a concrete example",
                        "Repeating the question prompt verbatim",
                        "Omitting cause-and-effect reasoning"
                    ),
                    correctIndex = 1,
                    explanation = "Strong ${gradeLevel.displayName} responses pair accurate terminology with clear reasoning and an example."
                ),
                McqItem(
                    question = "[Sample Q3] Why is comparing two closely related terms in $subject helpful before an exam?",
                    options = listOf(
                        "It prevents mixing up similar definitions under time pressure",
                        "It removes the need to understand core principles",
                        "It shortens all answers to yes/no responses",
                        "It only applies to multiple-choice items"
                    ),
                    correctIndex = 0,
                    explanation = "Explicitly contrasting related concepts sharpens distinctions and avoids common distractor traps."
                ),
                McqItem(
                    question = "[Sample Q4] When analyzing a diagram or textbook page on $subject, what should you check first?",
                    options = listOf(
                        "Decorative page borders",
                        "Title, labels, and directional relationships",
                        "Font size of page numbers",
                        "Unrelated chapter footnotes"
                    ),
                    correctIndex = 1,
                    explanation = "Titles, axis labels, and arrows reveal the exact relationship the textbook diagram illustrates."
                ),
                McqItem(
                    question = "[Sample Q5] How should you structure a short-answer response about $subject?",
                    options = listOf(
                        "Direct claim → key mechanism → brief supporting evidence",
                        "Unconnected bullet fragments with no conclusion",
                        "One long paragraph about a different topic",
                        "Only a list of unrelated dates"
                    ),
                    correctIndex = 0,
                    explanation = "Claim + mechanism + evidence ensures graders can immediately award full marks."
                ),
                McqItem(
                    question = "[Sample Q6] What is the best step after missing a quiz question on $subject?",
                    options = listOf(
                        "Ignore the explanation and move on",
                        "Review the explanation and retry the quiz to confirm retention",
                        "Delete your study notes immediately",
                        "Guess randomly on remaining questions"
                    ),
                    correctIndex = 1,
                    explanation = "Reading the explanation and re-testing yourself converts mistakes into lasting recall."
                )
            )
        )
    }

    private fun buildSampleTestPaper(
        subject: String,
        normalized: String,
        gradeLevel: GradeLevel
    ): GeneratedContent.PrintableTestPaper {
        if (normalized.contains("photosynthesis")) {
            return GeneratedContent.PrintableTestPaper(
                title = "Sample Test Paper: Photosynthesis",
                gradeLabel = gradeLevel.academicDescriptor,
                timeAllowed = "45 Minutes",
                totalMarks = 20,
                instructions = "Attempt all sections neatly. Section A carries 1 mark per MCQ (5 marks), Section B carries 3 marks per short question (9 marks), and Section C carries 6 marks.",
                mcqs = listOf(
                    McqItem(
                        question = "Which pigment captures light energy inside chloroplasts?",
                        options = listOf("Hemoglobin", "Chlorophyll", "Melanin", "Keratin"),
                        correctIndex = 1,
                        explanation = "Chlorophyll absorbs light energy to initiate photosynthesis."
                    ),
                    McqItem(
                        question = "Which gas is absorbed from the atmosphere during photosynthesis?",
                        options = listOf("Oxygen", "Nitrogen", "Carbon dioxide", "Argon"),
                        correctIndex = 2,
                        explanation = "Plants take in CO₂ through stomata to build glucose."
                    ),
                    McqItem(
                        question = "The Calvin Cycle takes place in which region of the chloroplast?",
                        options = listOf("Stroma", "Thylakoid lumen", "Cell wall", "Nucleus"),
                        correctIndex = 0,
                        explanation = "Carbon fixation occurs in the fluid-filled stroma."
                    ),
                    McqItem(
                        question = "Which energy-carrying molecules link the light reactions to the Calvin Cycle?",
                        options = listOf("DNA and RNA", "ATP and NADPH", "Glucose and starch", "Water and oxygen"),
                        correctIndex = 1,
                        explanation = "ATP and NADPH transfer chemical energy and electrons to the Calvin Cycle."
                    ),
                    McqItem(
                        question = "Which condition most directly slows photosynthesis on a dry, hot afternoon?",
                        options = listOf("Excess oxygen", "Closing of stomata", "Abundant chlorophyll", "Warm soil minerals"),
                        correctIndex = 1,
                        explanation = "Closed stomata limit CO₂ entry, lowering the rate of carbon fixation."
                    )
                ),
                shortQuestions = listOf(
                    ShortPaperQuestion(
                        question = "Write the balanced chemical equation for photosynthesis and identify the reactants and products.",
                        marks = 3,
                        modelAnswer = "6CO₂ + 6H₂O + light energy → C₆H₁₂O₆ + 6O₂. Reactants: carbon dioxide and water (with light energy); Products: glucose and oxygen."
                    ),
                    ShortPaperQuestion(
                        question = "Distinguish between the light-dependent reactions and the Calvin Cycle in terms of location and key inputs.",
                        marks = 3,
                        modelAnswer = "Light-dependent reactions occur in thylakoid membranes using light and H₂O to produce O₂, ATP, and NADPH. The Calvin Cycle occurs in the stroma using CO₂, ATP, and NADPH to synthesize sugars."
                    ),
                    ShortPaperQuestion(
                        question = "Explain two environmental factors that limit the rate of photosynthesis.",
                        marks = 3,
                        modelAnswer = "1) Light intensity: low light limits ATP/NADPH formation until saturation. 2) CO₂ concentration or temperature: low CO₂ slows carbon fixation, while extreme temperatures denature Calvin Cycle enzymes."
                    )
                ),
                longQuestion = LongPaperQuestion(
                    question = "Describe the complete pathway of energy transformation during photosynthesis, from light absorption in leaf cells to glucose storage, and explain why photosynthesis is vital to ecosystems.",
                    marks = 6,
                    markingGuide = "Award 2 marks for light absorption in thylakoids (photolysis, O₂ release, ATP/NADPH synthesis); 2 marks for carbon fixation in the Calvin Cycle producing glucose/starch; 2 marks for ecological importance (primary energy entry into food webs and maintaining atmospheric O₂/CO₂ balance)."
                )
            )
        }

        return GeneratedContent.PrintableTestPaper(
            title = "Sample Test Paper: $subject",
            gradeLabel = gradeLevel.academicDescriptor,
            timeAllowed = "45 Minutes",
            totalMarks = 20,
            instructions = "Sample printable paper generated locally (enable Firebase AI Logic for live Gemini exam generation). Attempt all sections cleanly.",
            mcqs = listOf(
                McqItem(
                    question = "Which element best defines the primary focus of $subject?",
                    options = listOf(
                        "Unrelated trivia facts",
                        "Core governing principles and mechanisms",
                        "Formatting styles only",
                        "Random estimation without evidence"
                    ),
                    correctIndex = 1,
                    explanation = "Understanding core principles anchors every question in $subject."
                ),
                McqItem(
                    question = "Which skill is most important when interpreting diagrams related to $subject?",
                    options = listOf(
                        "Ignoring axis and legend labels",
                        "Connecting visual labels to underlying concepts",
                        "Copying colors without reading captions",
                        "Skipping scale units"
                    ),
                    correctIndex = 1,
                    explanation = "Labels and relationships translate diagrams into clear explanations."
                ),
                McqItem(
                    question = "When two concepts in $subject appear similar, how should you differentiate them?",
                    options = listOf(
                        "Compare their defining conditions and outcomes",
                        "Treat them as interchangeable",
                        "Omit both from your notes",
                        "Rely only on alphabetical order"
                    ),
                    correctIndex = 0,
                    explanation = "Comparing conditions and outcomes clarifies exact distinctions."
                ),
                McqItem(
                    question = "What strengthens a ${gradeLevel.displayName} written explanation of $subject?",
                    options = listOf(
                        "Vague generalizations",
                        "Precise terminology backed by a concrete example",
                        "Incomplete sentence fragments",
                        "Repeating the prompt"
                    ),
                    correctIndex = 1,
                    explanation = "Accurate terms plus concrete evidence demonstrate mastery."
                ),
                McqItem(
                    question = "Which revision technique best prepares students for structured test papers on $subject?",
                    options = listOf(
                        "Practicing timed short and long responses with self-checks",
                        "Skimming once without writing",
                        "Studying only the title page",
                        "Avoiding feedback on mistakes"
                    ),
                    correctIndex = 0,
                    explanation = "Timed practice with marking guides mirrors real exam demands."
                )
            ),
            shortQuestions = listOf(
                ShortPaperQuestion(
                    question = "Define the core idea of $subject and state two essential characteristics.",
                    marks = 3,
                    modelAnswer = "State a concise definition of $subject (1 mark) and clearly explain two accurate, distinct characteristics (1 mark each)."
                ),
                ShortPaperQuestion(
                    question = "Explain one key cause-and-effect relationship found within $subject.",
                    marks = 3,
                    modelAnswer = "Identify the initiating factor (1 mark), describe the intermediate mechanism (1 mark), and state the resulting outcome (1 mark)."
                ),
                ShortPaperQuestion(
                    question = "Contrast two related concepts or stages in $subject using a brief example.",
                    marks = 3,
                    modelAnswer = "Identify both concepts clearly (1 mark), provide an accurate point of difference (1 mark), and illustrate with a relevant example (1 mark)."
                )
            ),
            longQuestion = LongPaperQuestion(
                question = "Write a structured essay examining the core principles of $subject, how its key components interact, and why it is significant in practical or real-world contexts.",
                marks = 6,
                markingGuide = "Award 2 marks for clear conceptual framework and accurate definitions; 2 marks for logical explanation of interactions/mechanisms; 2 marks for well-reasoned real-world application and coherent structure."
            )
        )
    }
}
