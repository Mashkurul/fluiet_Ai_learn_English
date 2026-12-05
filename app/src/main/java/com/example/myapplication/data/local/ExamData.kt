package com.example.myapplication.data.local

import com.example.myapplication.data.model.ExamQuestion
import com.example.myapplication.data.model.GameDifficulty

object ExamData {
    fun getExamQuestions(gameId: String, difficulty: GameDifficulty): List<ExamQuestion> {
        val allQuestions = when (gameId) {
            "vocab" -> when (difficulty) {
                GameDifficulty.BEGINNER -> vocabBeginnerExams
                GameDifficulty.MEDIUM -> vocabMediumExams
                GameDifficulty.HARD -> vocabHardExams
            }
            "scramble" -> when (difficulty) {
                GameDifficulty.BEGINNER -> scrambleBeginnerExams
                GameDifficulty.MEDIUM -> scrambleMediumExams
                GameDifficulty.HARD -> scrambleHardExams
            }
            "guess" -> when (difficulty) {
                GameDifficulty.BEGINNER -> guessBeginnerExams
                GameDifficulty.MEDIUM -> guessMediumExams
                GameDifficulty.HARD -> guessHardExams
            }
            "grammar" -> when (difficulty) {
                GameDifficulty.BEGINNER -> grammarBeginnerExams
                GameDifficulty.MEDIUM -> grammarMediumExams
                GameDifficulty.HARD -> grammarHardExams
            }
            "memory" -> when (difficulty) {
                GameDifficulty.BEGINNER -> memoryBeginnerExams
                GameDifficulty.MEDIUM -> memoryMediumExams
                GameDifficulty.HARD -> memoryHardExams
            }
            "sentence" -> when (difficulty) {
                GameDifficulty.BEGINNER -> sentenceBeginnerExams
                GameDifficulty.MEDIUM -> sentenceMediumExams
                GameDifficulty.HARD -> sentenceHardExams
            }
            else -> vocabBeginnerExams
        }
        return allQuestions.shuffled().take(10)
    }

    private val vocabBeginnerExams = listOf(
        ExamQuestion("Beautiful", listOf("সুন্দর", "দ্রুত", "দুঃখিত", "শক্তিশালী"), "সুন্দর", "Beautiful means pleasing the senses or mind aesthetically (সুন্দর).", "Beautiful শব্দের অর্থ সুন্দর।"),
        ExamQuestion("Fast", listOf("ধীর", "দ্রুত", "উচ্চ", "ছোট"), "দ্রুত", "Fast means moving or capable of moving at high speed (দ্রুত).", "Fast শব্দের অর্থ দ্রুত।"),
        ExamQuestion("Happy", listOf("দুঃখী", "খুশি", "রাগ", "ক্লান্ত"), "খুশি", "Happy means feeling or showing pleasure or contentment (খুশি).", "Happy শব্দের অর্থ খুশি।"),
        ExamQuestion("Strong", listOf("দুর্বল", "শক্তিশালী", "ছোট", "নরম"), "শক্তিশালী", "Strong means having the power to move heavy objects (শক্তিশালী).", "Strong শব্দের অর্থ শক্তিশালী।"),
        ExamQuestion("Book", listOf("কলম", "বই", "টেবিল", "চেয়ার"), "বই", "A written or printed work consisting of pages (বই).", "Book শব্দের অর্থ বই।"),
        ExamQuestion("Water", listOf("দুধ", "পানি", "চা", "জুস"), "পানি", "A transparent, odorless, tasteless liquid (পানি).", "Water শব্দের অর্থ পানি।"),
        ExamQuestion("Friend", listOf("শত্রু", "বন্ধু", "শিক্ষক", "ডাক্তার"), "বন্ধু", "A person whom one knows and with whom one has a bond of mutual affection (বন্ধু).", "Friend শব্দের অর্থ বন্ধু।"),
        ExamQuestion("School", listOf("হাসপাতাল", "স্কুল", "বাজার", "মসজিদ"), "স্কুল", "An institution for educating children (স্কুল).", "School শব্দের অর্থ স্কুল।"),
        ExamQuestion("House", listOf("গাড়ি", "বাড়ি", "গাছ", "নদী"), "বাড়ি", "A building for human habitation (বাড়ি).", "House শব্দের অর্থ বাড়ি।"),
        ExamQuestion("Food", listOf("খাবার", "পোশাক", "জুতো", "বই"), "খাবার", "Any nutritious substance that people eat (খাবার).", "Food শব্দের অর্থ খাবার।"),
        ExamQuestion("Apple", listOf("আম", "আপেল", "কলা", "কমলা"), "আপেল", "A round fruit with red, green, or yellow skin (আপেল).", "Apple হলো একটি ফল (আপেল)।"),
        ExamQuestion("Cat", listOf("কুকুর", "বিড়াল", "গরু", "ছাগল"), "বিড়াল", "A small domesticated carnivorous mammal (বিড়াল).", "Cat শব্দের অর্থ বিড়াল।")
    )

    private val vocabMediumExams = listOf(
        ExamQuestion("Courageous", listOf("ভীতু", "সাহসী", "দুর্বল", "অলস"), "সাহসী", "Courageous means brave and showing no fear (সাহসী).", "Courageous শব্দের অর্থ সাহসী।"),
        ExamQuestion("Generous", listOf("কৃপণ", "উদার", "স্বার্থপর", "কঠোর"), "উদার", "Generous means showing a readiness to give more of something (উদার).", "Generous শব্দের অর্থ উদার।"),
        ExamQuestion("Diligent", listOf("অলস", "পরিশ্রমী", "ব্যস্ত", "শান্ত"), "পরিশ্রমী", "Diligent means having or showing care and conscientiousness in one's work (পরিশ্রমী).", "Diligent শব্দের অর্থ পরিশ্রমী।"),
        ExamQuestion("Transparent", listOf("অস্বচ্ছ", "স্বচ্ছ", "রঙিন", "কালো"), "স্বচ্ছ", "Transparent means allowing light to pass through so that objects behind can be distinctly seen (স্বচ্ছ).", "Transparent শব্দের অর্থ স্বচ্ছ।"),
        ExamQuestion("Anxious", listOf("শান্ত", "উদ্বিগ্ন", "খুশি", "নিশ্চিন্ত"), "উদ্বিগ্ন", "Anxious means experiencing worry, unease, or nervousness (উদ্বিগ্ন).", "Anxious শব্দের অর্থ উদ্বিগ্ন।"),
        ExamQuestion("Curious", listOf("উদাসীন", "কৌতূহলী", "ভীত", "ক্লান্ত"), "কৌতূহলী", "Curious means eager to know or learn something (কৌতূহলী).", "Curious শব্দের অর্থ কৌতূহলী।"),
        ExamQuestion("Patience", listOf("অস্থিরতা", "ধৈর্য", "রাগ", "দ্রুততা"), "ধৈর্য", "Patience is the capacity to accept or tolerate delay or trouble without getting angry (ধৈর্য).", "Patience শব্দের অর্থ ধৈর্য।"),
        ExamQuestion("Valuable", listOf("বাজে", "মূল্যবান", "সস্তা", "ক্ষতিকর"), "মূল্যবান", "Valuable means worth a great deal of money or having great usefulness (মূল্যবান).", "Valuable শব্দের অর্থ মূল্যবান।"),
        ExamQuestion("Confident", listOf("ভীতু", "আত্মবিশ্বাসী", "লজ্জালু", "দুর্বল"), "আত্মবিশ্বাসী", "Confident means feeling or showing certainty about one's abilities (আত্মবিশ্বাসী).", "Confident শব্দের অর্থ আত্মবিশ্বাসী।"),
        ExamQuestion("Creative", listOf("অনুলিপিকার", "সৃজনশীল", "সাধারণ", "অলস"), "সৃজনশীল", "Creative means relating to or involving the use of imagination or original ideas (সৃজনশীল).", "Creative শব্দের অর্থ সৃজনশীল।"),
        ExamQuestion("Essential", listOf("অপ্রয়োজনীয়", "অপরিহার্য", "বিকল্প", "ক্ষতিকর"), "অপরিহার্য", "Essential means absolutely necessary (অপরিহার্য).", "Essential শব্দের অর্থ অপরিহার্য।")
    )

    private val vocabHardExams = listOf(
        ExamQuestion("Melancholy", listOf("আনন্দ", "বিষণ্ণতা", "উত্তেজনা", "শান্তি"), "বিষণ্ণতা", "Melancholy is a pensive sadness, typically with no obvious cause (বিষণ্ণতা).", "Melancholy শব্দের অর্থ বিষণ্ণতা।"),
        ExamQuestion("Ephemeral", listOf("চিরস্থায়ী", "ক্ষণস্থায়ী", "শক্তিশালী", "বিশাল"), "ক্ষণস্থায়ী", "Ephemeral means lasting for a very short time (ক্ষণস্থায়ী).", "Ephemeral শব্দের অর্থ ক্ষণস্থায়ী।"),
        ExamQuestion("Serendipity", listOf("দুর্ভাগ্য", "সৌভাগ্যবশত আবিষ্কার", "পরিকল্পনা", "ভুল"), "সৌভাগ্যবশত আবিষ্কার", "Serendipity is the occurrence of events by chance in a happy or beneficial way (সৌভাগ্যবশত আবিষ্কার).", "Serendipity মানে সৌভাগ্যবশত চমৎকার কিছু আবিষ্কার।"),
        ExamQuestion("Resilient", listOf("দুর্বল", "সহনশীল / স্থিতিস্থাপক", "কঠোর", "ভীতু"), "সহনশীল / স্থিতিস্থাপক", "Resilient means able to withstand or recover quickly from difficult conditions (সহনশীল).", "Resilient শব্দের অর্থ সহনশীল বা স্থিতিস্থাপক।"),
        ExamQuestion("Pragmatic", listOf("কাল্পনিক", "বাস্তববাদী", "অবাস্তব", "বোকা"), "বাস্তববাদী", "Pragmatic means dealing with things sensibly and realistically (বাস্তববাদী).", "Pragmatic শব্দের অর্থ বাস্তববাদী।"),
        ExamQuestion("Ambiguous", listOf("স্পষ্ট", "দ্ব্যর্থক / অস্পষ্ট", "সঠিক", "সহজ"), "দ্ব্যর্থক / অস্পষ্ট", "Ambiguous means open to more than one interpretation; having a double meaning (দ্ব্যর্থক).", "Ambiguous শব্দের অর্থ দ্ব্যর্থক বা অস্পষ্ট।"),
        ExamQuestion("Benevolent", listOf("নিষ্ঠুর", "পরোপকারী / দয়ালু", "স্বার্থপর", "ক্রোধী"), "পরোপকারী / দয়ালু", "Benevolent means well meaning and kindly (পরোপকারী).", "Benevolent শব্দের অর্থ পরোপকারী বা দয়ালু।"),
        ExamQuestion("Meticulous", listOf("অসাবধান", "অতি যত্নবান / নিখুঁত", "দ্রুত", "সাধারণ"), "অতি যত্নবান / নিখুঁত", "Meticulous means showing great attention to detail; very careful and precise (অতি যত্নবান).", "Meticulous শব্দের অর্থ অতি যত্নবান বা নিখুঁত।"),
        ExamQuestion("Ubiquitous", listOf("দুর্লভ", "সর্বত্র বিদ্যমান", "লুকানো", "অদৃশ্য"), "সর্বত্র বিদ্যমান", "Ubiquitous means present, appearing, or found everywhere (সর্বত্র বিদ্যমান).", "Ubiquitous শব্দের অর্থ সর্বত্র বিদ্যমান।"),
        ExamQuestion("Altruistic", listOf("স্বার্থপর", "পরার্থপর / নিঃস্বার্থ", "লোভী", "নিষ্ঠুর"), "পরার্থপর / নিঃস্বার্থ", "Altruistic means showing a disinterested and selfless concern for the well-being of others (নিঃস্বার্থ).", "Altruistic শব্দের অর্থ পরার্থপর বা নিঃস্বার্থ।")
    )

    private val scrambleBeginnerExams = listOf(
        ExamQuestion("APPLE", listOf("APPLE", "PAPLE", "APLEP"), "APPLE", "Unscrambled word is APPLE (আপেল).", "সঠিক শব্দ: APPLE (আপেল)।"),
        ExamQuestion("CAT", listOf("CAT", "ACT", "CTA"), "CAT", "Unscrambled word is CAT (বিড়াল).", "সঠিক শব্দ: CAT (বিড়াল)।"),
        ExamQuestion("DOG", listOf("DOG", "GOD", "ODG"), "DOG", "Unscrambled word is DOG (কুকুর).", "সঠিক শব্দ: DOG (কুকুর)।"),
        ExamQuestion("BOOK", listOf("BOOK", "BOKO", "OBOK"), "BOOK", "Unscrambled word is BOOK (বই).", "সঠিক শব্দ: BOOK (বই)।"),
        ExamQuestion("WATER", listOf("WATER", "WETAR", "TWARE"), "WATER", "Unscrambled word is WATER (পানি).", "সঠিক শব্দ: WATER (পানি)।"),
        ExamQuestion("SUN", listOf("SUN", "NUS", "NSU"), "SUN", "Unscrambled word is SUN (সূর্য).", "সঠিক শব্দ: SUN (সূর্য)।"),
        ExamQuestion("MOON", listOf("MOON", "MONO", "NOOM"), "MOON", "Unscrambled word is MOON (চাঁদ).", "সঠিক শব্দ: MOON (চাঁদ)।"),
        ExamQuestion("MILK", listOf("MILK", "MLIK", "KLIM"), "MILK", "Unscrambled word is MILK (দুধ).", "সঠিক শব্দ: MILK (দুধ)।"),
        ExamQuestion("TREE", listOf("TREE", "TERE", "EERT"), "TREE", "Unscrambled word is TREE (গাছ).", "সঠিক শব্দ: TREE (গাছ)।"),
        ExamQuestion("FISH", listOf("FISH", "FSIH", "HSIF"), "FISH", "Unscrambled word is FISH (মাছ).", "সঠিক শব্দ: FISH (মাছ)।")
    )
    private val scrambleMediumExams = scrambleBeginnerExams
    private val scrambleHardExams = scrambleBeginnerExams

    private val guessBeginnerExams = vocabBeginnerExams
    private val guessMediumExams = vocabMediumExams
    private val guessHardExams = vocabHardExams

    private val grammarBeginnerExams = GrammarData.beginner.map { ExamQuestion(it.question, it.options, it.correctAnswer, it.explanationEn, it.explanationBn) }
    private val grammarMediumExams = GrammarData.medium.map { ExamQuestion(it.question, it.options, it.correctAnswer, it.explanationEn, it.explanationBn) }
    private val grammarHardExams = GrammarData.hard.map { ExamQuestion(it.question, it.options, it.correctAnswer, it.explanationEn, it.explanationBn) }

    private val memoryBeginnerExams = MemoryMatchData.beginnerPairs.map { ExamQuestion(it.english, listOf(it.bangla), it.bangla, "Match pair: ${it.english} - ${it.bangla}", "সঠিক জুটি: ${it.english} - ${it.bangla}") }
    private val memoryMediumExams = MemoryMatchData.mediumPairs.map { ExamQuestion(it.english, listOf(it.bangla), it.bangla, "Match pair: ${it.english} - ${it.bangla}", "সঠিক জুটি: ${it.english} - ${it.bangla}") }
    private val memoryHardExams = MemoryMatchData.hardPairs.map { ExamQuestion(it.english, listOf(it.bangla), it.bangla, "Match pair: ${it.english} - ${it.bangla}", "সঠিক জুটি: ${it.english} - ${it.bangla}") }

    private val sentenceBeginnerExams = SentenceBuilderData.beginner.map { ExamQuestion(it.banglaHint, listOf(it.correctWords.joinToString(" ")), it.correctWords.joinToString(" "), "Correct sentence: ${it.correctWords.joinToString(" ")}", "সঠিক বাক্য: ${it.banglaHint}") }
    private val sentenceMediumExams = SentenceBuilderData.medium.map { ExamQuestion(it.banglaHint, listOf(it.correctWords.joinToString(" ")), it.correctWords.joinToString(" "), "Correct sentence: ${it.correctWords.joinToString(" ")}", "সঠিক বাক্য: ${it.banglaHint}") }
    private val sentenceHardExams = SentenceBuilderData.hard.map { ExamQuestion(it.banglaHint, listOf(it.correctWords.joinToString(" ")), it.correctWords.joinToString(" "), "Correct sentence: ${it.correctWords.joinToString(" ")}", "সঠিক বাক্য: ${it.banglaHint}") }
}
