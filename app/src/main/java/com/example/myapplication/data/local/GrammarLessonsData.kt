package com.example.myapplication.data.local

import com.example.myapplication.data.model.GrammarLesson
import com.example.myapplication.data.model.GrammarPracticeQuestion

object GrammarLessonsData {
    val beginnerLessons = listOf(
        GrammarLesson(
            id = "parts_of_speech",
            title = "1. Parts of Speech",
            category = "Beginner",
            level = "Beginner",
            description = "Understand the 8 fundamental building blocks of English sentences.",
            englishExplanation = "Every word in English belongs to a category called 'Part of Speech' depending on its function in a sentence. The 8 main parts are Noun, Pronoun, Verb, Adjective, Adverb, Preposition, Conjunction, and Interjection.",
            banglaExplanation = "ইংরেজিতে প্রতিটি শব্দ বাক্যে তাদের কাজের ওপর ভিত্তি করে কোনো না কোনো 'Parts of Speech' বা পদ এর অন্তর্ভুক্ত। প্রধান ৮টি পদ হলো Noun, Pronoun, Verb, Adjective, Adverb, Preposition, Conjunction এবং Interjection।",
            rules = listOf(
                "Nouns name people, places, things, or ideas.",
                "Verbs express actions or states of being.",
                "Adjectives describe nouns, while Adverbs describe verbs."
            ),
            correctExamples = listOf("She runs quickly. (Quickly is an adverb)", "This is a red apple. (Red is an adjective)"),
            incorrectExamples = listOf("She quick runs.", "This is apple red."),
            mistakeExplanation = "Adverbs modify verbs and usually come after the verb or describe how an action is performed. Adjectives typically come before nouns in English.",
            conversationExamples = listOf(
                "A: What is she doing?\nB: She is writing a letter carefully. (Writing = Verb, Carefully = Adverb)"
            ),
            questions = listOf(
                GrammarPracticeQuestion(
                    question = "Identify the part of speech of the word 'quickly' in: 'He ran quickly.'",
                    options = listOf("Noun", "Verb", "Adjective", "Adverb"),
                    correctAnswer = "Adverb",
                    explanationBn = "'quickly' শব্দটি verb (ran)-কে modify করছে, তাই এটি একটি adverb।"
                ),
                GrammarPracticeQuestion(
                    question = "Which word in the sentence 'The tall tree is green' is an adjective?",
                    options = listOf("The", "tall", "tree", "is"),
                    correctAnswer = "tall",
                    explanationBn = "'tall' শব্দটি noun (tree)-এর দোষ বা গুণ প্রকাশ করছে, তাই এটি adjective।"
                ),
                GrammarPracticeQuestion(
                    question = "What part of speech is 'Apple' in 'I ate an apple'?",
                    options = listOf("Noun", "Verb", "Preposition", "Pronoun"),
                    correctAnswer = "Noun",
                    explanationBn = "'Apple' একটি ফল বা বস্তুর নাম, তাই এটি noun।"
                ),
                GrammarPracticeQuestion(
                    question = "Identify the verb in: 'Children play football in the field.'",
                    options = listOf("Children", "play", "football", "field"),
                    correctAnswer = "play",
                    explanationBn = "'play' হলো কাজ করা বা action verb।"
                ),
                GrammarPracticeQuestion(
                    question = "Which of the following is a pronoun?",
                    options = listOf("Table", "Run", "She", "Happy"),
                    correctAnswer = "She",
                    explanationBn = "'She' noun-এর পরিবর্তে বসে, তাই এটি pronoun।"
                )
            )
        ),
        GrammarLesson(
            id = "nouns",
            title = "2. Nouns",
            category = "Beginner",
            level = "Beginner",
            description = "Learn about common, proper, countable, and uncountable nouns.",
            englishExplanation = "A noun is a word that functions as the name of a specific object or set of objects, such as living creatures, places, actions, qualities, states of existence, or ideas.",
            banglaExplanation = "Noun হলো কোনো ব্যক্তি, বস্তু, স্থান, প্রাণী বা গুণের নাম। Noun প্রধানত Proper, Common, Collective, Material এবং Abstract হতে পারে।",
            rules = listOf(
                "Proper nouns always start with a capital letter (e.g. Dhaka, John).",
                "Countable nouns can be counted (one book, two books).",
                "Uncountable nouns cannot be counted directly (water, sugar, milk)."
            ),
            correctExamples = listOf("I need two bottles of water.", "Dhaka is a big city."),
            incorrectExamples = listOf("I need two waters. (Uncountable)", "dhaka is nice."),
            mistakeExplanation = "Uncountable nouns do not take plural '-s' directly unless quantified with units like 'bottles of' or 'cups of'.",
            conversationExamples = listOf(
                "A: Do you want some coffee?\nB: Yes, please. Just one cup of coffee."
            ),
            questions = listOf(
                GrammarPracticeQuestion(
                    question = "Which of the following is a proper noun?",
                    options = listOf("city", "country", "London", "river"),
                    correctAnswer = "London",
                    explanationBn = "'London' একটি নির্দিষ্ট শহরের নাম, তাই এটি proper noun।"
                ),
                GrammarPracticeQuestion(
                    question = "Which word is an uncountable noun?",
                    options = listOf("Chair", "Water", "Book", "Apple"),
                    correctAnswer = "Water",
                    explanationBn = "'Water' গণনা করা যায় না, তাই এটি uncountable noun।"
                ),
                GrammarPracticeQuestion(
                    question = "Identify the noun in: 'Honesty is the best policy.'",
                    options = listOf("is", "best", "Honesty", "the"),
                    correctAnswer = "Honesty",
                    explanationBn = "'Honesty' একটি গুণের নাম (Abstract noun)।"
                ),
                GrammarPracticeQuestion(
                    question = "What is the plural form of 'child'?",
                    options = listOf("childs", "childes", "children", "child"),
                    correctAnswer = "children",
                    explanationBn = "'child'-এর irregular plural রূপ হলো 'children'।"
                ),
                GrammarPracticeQuestion(
                    question = "Choose the correct sentence:",
                    options = listOf("I bought three furnitures.", "I bought three pieces of furniture.", "I bought three furniture.", "I bought furniture three."),
                    correctAnswer = "I bought three pieces of furniture.",
                    explanationBn = "'Furniture' একটি uncountable noun, তাই গণনার জন্য 'pieces of' ব্যবহার করতে হয়।"
                )
            )
        ),
        GrammarLesson(
            id = "pronouns",
            title = "3. Pronouns",
            category = "Beginner",
            level = "Beginner",
            description = "Master subject, object, and possessive pronouns.",
            englishExplanation = "A pronoun is a word that replaces a noun in a sentence, avoiding repetitive naming of people or objects (e.g., he, she, it, they, me, him, her).",
            banglaExplanation = "Noun-এর পরিবর্তে যে শব্দ ব্যবহৃত হয় তাকে Pronoun বলে। যেমন: he, she, it, they, me ইত্যাদি।",
            rules = listOf(
                "Subject pronouns do the action (I, you, he, she, it, we, they).",
                "Object pronouns receive the action (me, you, him, her, it, us, them).",
                "Possessive pronouns show ownership (mine, yours, his, hers, ours, theirs)."
            ),
            correctExamples = listOf("Give the book to me.", "This pen is mine."),
            incorrectExamples = listOf("Give the book to I.", "This pen is my."),
            mistakeExplanation = "Always use object pronouns (me, him, her) after prepositions and verbs, not subject pronouns (I, he, she).",
            conversationExamples = listOf(
                "A: Is this bag yours?\nB: Yes, it is mine."
            ),
            questions = listOf(
                GrammarPracticeQuestion(
                    question = "Choose the correct pronoun: '_____ went to the market with her friend.'",
                    options = listOf("Me", "Him", "She", "Her"),
                    correctAnswer = "She",
                    explanationBn = "বাক্যের subject হিসেবে 'She' বসবে।"
                ),
                GrammarPracticeQuestion(
                    question = "Identify the object pronoun in: 'John gave him a present.'",
                    options = listOf("John", "gave", "him", "present"),
                    correctAnswer = "him",
                    explanationBn = "'him' হলো object pronoun যা verb-এর পরে বসেছে।"
                ),
                GrammarPracticeQuestion(
                    question = "Fill in the blank: 'This car belongs to us. It is _____.'",
                    options = listOf("our", "ours", "we", "us"),
                    correctAnswer = "ours",
                    explanationBn = "মালিকানা বোঝাতে noun ছাড়া possessive pronoun 'ours' বসে।"
                ),
                GrammarPracticeQuestion(
                    question = "Which word is a reflexive pronoun?",
                    options = listOf("myself", "they", "his", "someone"),
                    correctAnswer = "myself",
                    explanationBn = "'myself' হলো reflexive pronoun।"
                ),
                GrammarPracticeQuestion(
                    question = "Choose the correct sentence:",
                    options = listOf("Him and I are friends.", "He and I are friends.", "His and me are friends.", "Him and me are friends."),
                    correctAnswer = "He and I are friends.",
                    explanationBn = "Subject হিসেবে subject pronouns 'He' এবং 'I' ব্যবহার করতে হয়।"
                )
            )
        ),
        GrammarLesson(
            id = "verbs",
            title = "4. Verbs",
            category = "Beginner",
            level = "Beginner",
            description = "Explore action verbs, auxiliary verbs, and modal verbs.",
            englishExplanation = "A verb is the action or state of being in a sentence. Without a verb, a sentence cannot exist.",
            banglaExplanation = "যেসকল শব্দ দ্বারা কোনো কিছু করা, হওয়া, খাওয়া বা কোনো অবস্থা বোঝায় তাদেরকে Verb বলে।",
            rules = listOf(
                "Action verbs show physical or mental action (run, think).",
                "Auxiliary verbs help main verbs (is, am, are, have, do).",
                "Modal verbs express necessity or possibility (can, could, should, must)."
            ),
            correctExamples = listOf("She can swim very well.", "They are playing cricket."),
            incorrectExamples = listOf("She can swims.", "They is playing."),
            mistakeExplanation = "Modal verbs (can, could, should) must always be followed by the base form of the verb without '-s' or '-ed'.",
            conversationExamples = listOf(
                "A: Can you speak English?\nB: Yes, I can speak fluently."
            ),
            questions = listOf(
                GrammarPracticeQuestion(
                    question = "Identify the modal verb in: 'You should study hard.'",
                    options = listOf("You", "should", "study", "hard"),
                    correctAnswer = "should",
                    explanationBn = "'should' একটি modal verb।"
                ),
                GrammarPracticeQuestion(
                    question = "Choose the correct form: 'He can _____ fast.'",
                    options = listOf("runs", "running", "run", "ran"),
                    correctAnswer = "run",
                    explanationBn = "Modal verb 'can'-এর পর verb-এর base form 'run' বসে।"
                ),
                GrammarPracticeQuestion(
                    question = "Which of the following is an auxiliary verb?",
                    options = listOf("Jump", "Eat", "Have", "Write"),
                    correctAnswer = "Have",
                    explanationBn = "'Have' একটি auxiliary বা helping verb।"
                ),
                GrammarPracticeQuestion(
                    question = "Identify the action verb in: 'The dog barked loudly.'",
                    options = listOf("dog", "barked", "loudly", "The"),
                    correctAnswer = "barked",
                    explanationBn = "'barked' হলো dog-এর কাজটি প্রকাশ করার verb।"
                ),
                GrammarPracticeQuestion(
                    question = "Choose the correct sentence:",
                    options = listOf("She does likes music.", "She like music.", "She likes music.", "She liking music."),
                    correctAnswer = "She likes music.",
                    explanationBn = "Third person singular-এর সাথে present simple-এ verb-এর শেষে -s যোগ হয়।"
                )
            )
        ),
        GrammarLesson(
            id = "adjectives",
            title = "5. Adjectives",
            category = "Beginner",
            level = "Beginner",
            description = "Describe nouns using descriptive adjectives and degrees of comparison.",
            englishExplanation = "An adjective is a word that describes a noun or pronoun, giving details about its color, size, shape, quality, or quantity.",
            banglaExplanation = "যে শব্দ কোনো Noun বা Pronoun-এর দোষ, গুণ, অবস্থা, সংখ্যা বা পরিমাণ প্রকাশ করে তাকে Adjective বলে।",
            rules = listOf(
                "Adjectives usually come before nouns (e.g. blue sky) or after linking verbs (e.g. sky is blue).",
                "Comparative adjectives compare two things (-er or 'more').",
                "Superlative adjectives compare three or more things (-est or 'most')."
            ),
            correctExamples = listOf("This is the tallest building in the city.", "She is smarter than her brother."),
            incorrectExamples = listOf("This is the most tallest building.", "She is more smarter."),
            mistakeExplanation = "Never combine 'most' with '-est' (double superlative) or 'more' with '-er' (double comparative).",
            conversationExamples = listOf(
                "A: Which car is better?\nB: The blue one is faster and more comfortable."
            ),
            questions = listOf(
                GrammarPracticeQuestion(
                    question = "Identify the adjective in: 'The clever fox escaped.'",
                    options = listOf("The", "clever", "fox", "escaped"),
                    correctAnswer = "clever",
                    explanationBn = "'clever' (চতুর) শব্দটি fox (noun)-কে বর্ণনা করছে।"
                ),
                GrammarPracticeQuestion(
                    question = "What is the superlative form of 'good'?",
                    options = listOf("gooder", "goodest", "best", "better"),
                    correctAnswer = "best",
                    explanationBn = "'good'-এর superlative form হলো 'best' (irregular comparison)।"
                ),
                GrammarPracticeQuestion(
                    question = "Choose the correct sentence:",
                    options = listOf("He is more taller than me.", "He is taller than me.", "He is tall than me.", "He is tallest than me."),
                    correctAnswer = "He is taller than me.",
                    explanationBn = "Comparative form-এ 'taller than' সঠিক, 'more taller' ভুল।"
                ),
                GrammarPracticeQuestion(
                    question = "Which word is an adjective of quality?",
                    options = listOf("Three", "This", "Beautiful", "My"),
                    correctAnswer = "Beautiful",
                    explanationBn = "'Beautiful' গুণবাচক adjective।"
                ),
                GrammarPracticeQuestion(
                    question = "Choose the correct superlative:",
                    options = listOf("This is the most easiest test.", "This is the easiest test.", "This is easier test.", "This is easy test."),
                    correctAnswer = "This is the easiest test.",
                    explanationBn = "'easy'-এর superlative form 'easiest' এবং তার আগে 'the' বসে।"
                )
            )
        ),
        GrammarLesson(
            id = "adverbs",
            title = "6. Adverbs",
            category = "Beginner",
            level = "Beginner",
            description = "Modify verbs, adjectives, and other adverbs expressing manner, time, and place.",
            englishExplanation = "An adverb modifies a verb, an adjective, or another adverb, answering questions like how, when, where, or to what degree.",
            banglaExplanation = "যে শব্দ Verb, Adjective বা অন্য কোনো Adverb-কে modify বা বিশেষিত করে তাকে Adverb বলে।",
            rules = listOf(
                "Adverbs of manner describe how something happens (quickly, softly).",
                "Adverbs of time describe when something happens (yesterday, soon).",
                "Many adverbs are formed by adding '-ly' to adjectives (quick -> quickly)."
            ),
            correctExamples = listOf("He speaks English fluently.", "She arrived very late."),
            incorrectExamples = listOf("He speaks English fluent.", "She arrived late very."),
            mistakeExplanation = "Do not use adjectives (fluent) where adverbs (fluently) are required to modify action verbs.",
            conversationExamples = listOf(
                "A: How did you solve the puzzle?\nB: I solved it easily."
            ),
            questions = listOf(
                GrammarPracticeQuestion(
                    question = "Identify the adverb in: 'She sings beautifully.'",
                    options = listOf("She", "sings", "beautifully", "none"),
                    correctAnswer = "beautifully",
                    explanationBn = "'beautifully' verb (sings)-কে modify করছে।"
                ),
                GrammarPracticeQuestion(
                    question = "Choose the correct adverb form of 'quick':",
                    options = listOf("quick", "quickly", "quicken", "quickness"),
                    correctAnswer = "quickly",
                    explanationBn = "Adjective 'quick'-এর সাথে '-ly' যোগ করে adverb 'quickly' গঠিত হয়।"
                ),
                GrammarPracticeQuestion(
                    question = "Which word is an adverb of time?",
                    options = listOf("Here", "Yesterday", "Slowly", "Very"),
                    correctAnswer = "Yesterday",
                    explanationBn = "'Yesterday' সময় নির্দেশ করে, তাই এটি adverb of time।"
                ),
                GrammarPracticeQuestion(
                    question = "Choose the correct sentence:",
                    options = listOf("He drives careless.", "He drives carelessly.", "He careless drives.", "He drive carelessly."),
                    correctAnswer = "He drives carelessly.",
                    explanationBn = "Verb (drives)-কে modify করার জন্য adverb 'carelessly' প্রয়োজন।"
                ),
                GrammarPracticeQuestion(
                    question = "What does the adverb modify in 'The coffee is very hot'?",
                    options = listOf("Noun", "Verb", "Adjective", "Another adverb"),
                    correctAnswer = "Adjective",
                    explanationBn = "'very' adverb-টি adjective 'hot'-কে modify করছে।"
                )
            )
        ),
        GrammarLesson(
            id = "articles",
            title = "7. Articles (A, An, The)",
            category = "Beginner",
            level = "Beginner",
            description = "Master definite and indefinite articles for singular and unique nouns.",
            englishExplanation = "Articles ('a', 'an', 'the') are words that define a noun as specific or unspecific. 'A' and 'an' are indefinite, while 'the' is definite.",
            banglaExplanation = "Articles ('a', 'an', 'the') হলো Noun-এর পূর্বে বসে তাকে নির্দিষ্ট বা অনির্দিষ্ট করা নির্দেশক শব্দ। 'A' ও 'an' অনির্দিষ্ট (Indefinite) এবং 'the' নির্দিষ্ট (Definite)।",
            rules = listOf(
                "Use 'a' before consonant sounds (a book, a car).",
                "Use 'an' before vowel sounds (an apple, an hour).",
                "Use 'the' for specific or unique things (the sun, the red book I bought)."
            ),
            correctExamples = listOf("I saw an elephant.", "The moon shines at night."),
            incorrectExamples = listOf("I saw a elephant.", "Sun rises in east."),
            mistakeExplanation = "Check the sound of the word, not just the spelling. 'Hour' starts with a consonant letter 'h' but a vowel sound 'owr', so it takes 'an'.",
            conversationExamples = listOf(
                "A: Pass me the pen on the desk, please.\nB: Which pen? The blue one?"
            ),
            questions = listOf(
                GrammarPracticeQuestion(
                    question = "Fill in the blank: 'She is _____ honest girl.'",
                    options = listOf("a", "an", "the", "none"),
                    correctAnswer = "an",
                    explanationBn = "'honest' শব্দে 'h' উচ্চারণ হয় না, vowel sound থাকায় 'an' বসে।"
                ),
                GrammarPracticeQuestion(
                    question = "Choose the correct article: 'I want to buy _____ new car.'",
                    options = listOf("a", "an", "the", "none"),
                    correctAnswer = "a",
                    explanationBn = "'new' consonant sound দিয়ে শুরু, তাই 'a' বসে।"
                ),
                GrammarPracticeQuestion(
                    question = "Which article is used before unique objects like rivers and oceans?",
                    options = listOf("A", "An", "The", "None"),
                    correctAnswer = "The",
                    explanationBn = "নদী, সাগর, মহাসাগরের নামের পূর্বে definite article 'The' বসে।"
                ),
                GrammarPracticeQuestion(
                    question = "Choose the correct sentence:",
                    options = listOf("He is the university student.", "He is a university student.", "He is an university student.", "He is university student."),
                    correctAnswer = "He is a university student.",
                    explanationBn = "'university' উচ্চারণ 'you'-এর মতো (consonant sound), তাই 'a' বসে।"
                ),
                GrammarPracticeQuestion(
                    question = "Identify the article in: 'An apple a day keeps the doctor away.'",
                    options = listOf("An", "a", "the", "All of the above"),
                    correctAnswer = "All of the above",
                    explanationBn = "বাক্যটিতে An, a এবং the তিনটি article-ই ব্যবহৃত হয়েছে।"
                )
            )
        ),
        GrammarLesson(
            id = "prepositions",
            title = "8. Prepositions",
            category = "Beginner",
            level = "Beginner",
            description = "Connect nouns and pronouns showing time, place, and direction.",
            englishExplanation = "A preposition is a word placed before a noun or pronoun to show its relation to another word in the sentence (e.g., in, on, at, under, by, with).",
            banglaExplanation = "যে শব্দ Noun বা Pronoun-এর পূর্বে বসে বাক্যের অন্য শব্দের সাথে তার সম্পর্ক স্থাপন করে তাকে Preposition বলে। যেমন: in, on, at ইত্যাদি।",
            rules = listOf(
                "Use 'in' for enclosed spaces or large areas (in Dhaka, in the room).",
                "Use 'on' for surfaces or specific days (on the table, on Monday).",
                "Use 'at' for precise times or specific locations (at 5 PM, at the station)."
            ),
            correctExamples = listOf("The meeting is on Monday at 3 PM.", "He lives in Bangladesh."),
            incorrectExamples = listOf("The meeting is at Monday.", "He lives on Dhaka."),
            mistakeExplanation = "Do not confuse 'in', 'on', and 'at' for time and place. Months/years take 'in', days take 'on', exact times take 'at'.",
            conversationExamples = listOf(
                "A: Where are you?\nB: I am at the station, waiting for the train."
            ),
            questions = listOf(
                GrammarPracticeQuestion(
                    question = "Choose the correct preposition: 'The cat is sleeping _____ the bed.'",
                    options = listOf("in", "on", "at", "to"),
                    correctAnswer = "on",
                    explanationBn = "বিছানার উপর স্পর্শ করে থাকলে preposition 'on' বসে।"
                ),
                GrammarPracticeQuestion(
                    question = "Fill in the blank: 'My birthday is _____ July.'",
                    options = listOf("on", "at", "in", "by"),
                    correctAnswer = "in",
                    explanationBn = "মাস বা বছরের নামের পূর্বে preposition 'in' বসে।"
                ),
                GrammarPracticeQuestion(
                    question = "Choose the correct preposition for time: 'The train leaves _____ 6:30 AM.'",
                    options = listOf("in", "on", "at", "under"),
                    correctAnswer = "at",
                    explanationBn = "নির্দিষ্ট ঘড়ির সময়ের পূর্বে 'at' বসে।"
                ),
                GrammarPracticeQuestion(
                    question = "Identify the preposition in: 'She walked across the bridge.'",
                    options = listOf("She", "walked", "across", "bridge"),
                    correctAnswer = "across",
                    explanationBn = "'across' একটি preposition যা দিক বা স্থান অতিক্রম করা বোঝায়।"
                ),
                GrammarPracticeQuestion(
                    question = "Choose the correct sentence:",
                    options = listOf("He arrived to London yesterday.", "He arrived in London yesterday.", "He arrived at London yesterday.", "He arrived on London yesterday."),
                    correctAnswer = "He arrived in London yesterday.",
                    explanationBn = "বড় শহর বা দেশের ক্ষেত্রে 'arrive in' ব্যবহৃত হয়।"
                )
            )
        ),
        GrammarLesson(
            id = "present_tense",
            title = "9. Present Tense",
            category = "Beginner",
            level = "Beginner",
            description = "Express habits, universal truths, and actions happening now.",
            englishExplanation = "The present tense describes things that are happening right now or happen regularly (Present Simple, Present Continuous, Present Perfect, Present Perfect Continuous).",
            banglaExplanation = "বর্তমান কালে কোনো কাজ সংঘটিত হয় বা হচ্ছে বোঝালে তাকে Present Tense বলে।",
            rules = listOf(
                "Present Simple: Subject + V1 (adds -s/es for he/she/it). Habits and facts.",
                "Present Continuous: Subject + am/is/are + V1-ing. Actions happening now.",
                "Present Perfect: Subject + have/has + V3. Completed actions with current relevance."
            ),
            correctExamples = listOf("Water boils at 100°C.", "I have finished my homework."),
            incorrectExamples = listOf("Water boil at 100°C.", "I has finished my homework."),
            mistakeExplanation = "Use 'has' with third person singular subjects (he, she, it) and 'have' with all other subjects in present perfect tense.",
            conversationExamples = listOf(
                "A: What do you do?\nB: I work as a teacher. And what are you doing now?\nA: I am reading a novel."
            ),
            questions = listOf(
                GrammarPracticeQuestion(
                    question = "Choose the correct verb: 'The earth _____ round the sun.'",
                    options = listOf("move", "moves", "moving", "moved"),
                    correctAnswer = "moves",
                    explanationBn = "চিরন্তন সত্য (Universal truth) বোঝাতে Present Simple tense ব্যবহৃত হয়।"
                ),
                GrammarPracticeQuestion(
                    question = "Identify the tense in: 'They are playing football.'",
                    options = listOf("Present Simple", "Present Continuous", "Present Perfect", "Past Simple"),
                    correctAnswer = "Present Continuous",
                    explanationBn = "are + playing গঠনটি Present Continuous tense নির্দেশ করে।"
                ),
                GrammarPracticeQuestion(
                    question = "Choose the correct sentence in Present Perfect:",
                    options = listOf("She has wrote a letter.", "She has written a letter.", "She have written a letter.", "She is written a letter."),
                    correctAnswer = "She has written a letter.",
                    explanationBn = "Present perfect-এ has-এর পর verb-এর past participle (written) বসে।"
                ),
                GrammarPracticeQuestion(
                    question = "What auxiliary verb is used with 'He' in Present Simple negative?",
                    options = listOf("do", "does", "did", "is"),
                    correctAnswer = "does",
                    explanationBn = "He-এর সাথে Present Simple negative-এ 'does not' বসে।"
                ),
                GrammarPracticeQuestion(
                    question = "Choose the correct sentence:",
                    options = listOf("I am knowing the answer.", "I know the answer.", "I knows the answer.", "I knowing the answer."),
                    correctAnswer = "I know the answer.",
                    explanationBn = "'Know' একটি stative verb, তাই এটি continuous tense-এ সচরাচর ব্যবহৃত হয় না।"
                )
            )
        ),
        GrammarLesson(
            id = "past_tense",
            title = "10. Past Tense",
            category = "Beginner",
            level = "Beginner",
            description = "Talk about completed actions and events in the past.",
            englishExplanation = "The past tense expresses actions, events, or states that happened in the past (Past Simple, Past Continuous, Past Perfect).",
            banglaExplanation = "অতীতকালের কোনো কাজ বা অবস্থাকে Past Tense বলা হয়।",
            rules = listOf(
                "Past Simple: Subject + V2. Used for completed past actions (went, played).",
                "Past Continuous: Subject + was/were + V1-ing. Ongoing action in the past.",
                "Past Perfect: Subject + had + V3. An action completed before another past action."
            ),
            correctExamples = listOf("I went to Cox's Bazar last year.", "She was cooking when I called."),
            incorrectExamples = listOf("I go to Cox's Bazar last year.", "She were cooking."),
            mistakeExplanation = "Signal words like 'last year', 'yesterday', 'ago' require Past Simple (V2), not Present Simple.",
            conversationExamples = listOf(
                "A: Where did you go yesterday?\nB: I visited my grandparents."
            ),
            questions = listOf(
                GrammarPracticeQuestion(
                    question = "Choose the correct past form of 'eat':",
                    options = listOf("eated", "ate", "eaten", "eating"),
                    correctAnswer = "ate",
                    explanationBn = "'eat'-এর past simple (V2) রূপ হলো 'ate'।"
                ),
                GrammarPracticeQuestion(
                    question = "Fill in the blank: 'He _____ a movie when I saw him.'",
                    options = listOf("watched", "was watching", "watches", "watch"),
                    correctAnswer = "was watching",
                    explanationBn = "অতীতকালের চলমান কাজের জন্য Past Continuous (was/were + v-ing) বসে।"
                ),
                GrammarPracticeQuestion(
                    question = "Choose the correct negative past sentence:",
                    options = listOf("He didn't went there.", "He didn't go there.", "He not went there.", "He weren't go there."),
                    correctAnswer = "He didn't go there.",
                    explanationBn = "Past simple-এর negative বাক্যে 'didn't'-এর পর verb-এর মূল রূপ (go) বসে।"
                ),
                GrammarPracticeQuestion(
                    question = "Identify the tense in: 'We had reached the station before the train left.'",
                    options = listOf("Past Simple", "Past Continuous", "Past Perfect", "Present Perfect"),
                    correctAnswer = "Past Perfect",
                    explanationBn = "had + V3 গঠনটি Past Perfect tense নির্দেশ করে।"
                ),
                GrammarPracticeQuestion(
                    question = "Choose the correct sentence:",
                    options = listOf("I saw him yesterday.", "I seen him yesterday.", "I see him yesterday.", "I am seeing him yesterday."),
                    correctAnswer = "I saw him yesterday.",
                    explanationBn = "অতীতের নির্দিষ্ট সময়ের উল্লেখ থাকলে Past Simple (saw) ব্যবহার করতে হয়।"
                )
            )
        ),
        GrammarLesson(
            id = "future_tense",
            title = "11. Future Tense",
            category = "Beginner",
            level = "Beginner",
            description = "Express future plans, predictions, and intentions.",
            englishExplanation = "The future tense is used to describe actions or events that have not yet happened and will happen in the future (Future Simple using 'will' or 'going to').",
            banglaExplanation = "ভবিষ্যতে কোনো কাজ ঘটবে বা সংঘটিত হবে বোঝালে তাকে Future Tense বলে।",
            rules = listOf(
                "Future Simple: Subject + will + V1. Used for predictions and spontaneous decisions.",
                "Going to: Subject + am/is/are + going to + V1. Used for planned future actions."
            ),
            correctExamples = listOf("I will help you with your project.", "We are going to visit Sylhet next month."),
            incorrectExamples = listOf("I will helps you.", "We is going to visit."),
            mistakeExplanation = "Always use the base form of the verb after 'will' and match 'am/is/are' correctly with the subject before 'going to'.",
            conversationExamples = listOf(
                "A: What are your plans for the weekend?\nB: I am going to study for my exams."
            ),
            questions = listOf(
                GrammarPracticeQuestion(
                    question = "Choose the correct future form: 'She _____ win the competition.'",
                    options = listOf("will", "is", "did", "does"),
                    correctAnswer = "will",
                    explanationBn = "ভবিষ্যতের সম্ভাবনার জন্য 'will' ব্যবহৃত হয়।"
                ),
                GrammarPracticeQuestion(
                    question = "Fill in the blank with 'going to': 'Look at those clouds! It _____ rain.'",
                    options = listOf("is going to", "are going to", "am going to", "will going to"),
                    correctAnswer = "is going to",
                    explanationBn = "Subject 'It'-এর সাথে 'is going to' বসে।"
                ),
                GrammarPracticeQuestion(
                    question = "Choose the correct sentence:",
                    options = listOf("I will to go there.", "I will go there.", "I will going there.", "I will went there."),
                    correctAnswer = "I will go there.",
                    explanationBn = "'will'-এর পর সরাসরি verb-এর base form (go) বসে।"
                ),
                GrammarPracticeQuestion(
                    question = "Which tense form expresses a pre-planned intention?",
                    options = listOf("will", "going to", "Present Simple", "Past Simple"),
                    correctAnswer = "going to",
                    explanationBn = "পূর্বপরিকল্পিত কাজের জন্য 'be going to' ব্যবহৃত হয়।"
                ),
                GrammarPracticeQuestion(
                    question = "Choose the correct negative future sentence:",
                    options = listOf("They won't come tomorrow.", "They will not comes tomorrow.", "They not will come tomorrow.", "They won't comes tomorrow."),
                    correctAnswer = "They won't come tomorrow.",
                    explanationBn = "'will not' বা 'won't'-এর পর verb-এর মূল রূপ (come) বসে।"
                )
            )
        ),
        GrammarLesson(
            id = "sentence_structure",
            title = "12. Sentence Structure",
            category = "Beginner",
            level = "Beginner",
            description = "Build correct sentences using Subject-Verb-Object (SVO) order.",
            englishExplanation = "In English, a standard affirmative sentence follows the Subject + Verb + Object (SVO) word order.",
            banglaExplanation = "ইংরেজি সাধারণ বাক্যের গঠন প্রণালী হলো Subject + Verb + Object (SVO)।",
            rules = listOf(
                "Subject comes first (who/what is doing the action).",
                "Verb comes second (the action itself).",
                "Object comes third (who/what receives the action)."
            ),
            correctExamples = listOf("Cats eat fish.", "The teacher explained the lesson clearly."),
            incorrectExamples = listOf("Cats fish eat.", "Eat cats fish."),
            mistakeExplanation = "Do not place the object before the verb in standard English affirmative sentences.",
            conversationExamples = listOf(
                "A: Who wrote this book?\nB: Shakespeare wrote this masterpiece."
            ),
            questions = listOf(
                GrammarPracticeQuestion(
                    question = "What is the standard word order in English sentences?",
                    options = listOf("Verb-Subject-Object", "Subject-Verb-Object", "Object-Subject-Verb", "Subject-Object-Verb"),
                    correctAnswer = "Subject-Verb-Object",
                    explanationBn = "ইংরেজি বাক্যের মূল কাঠামো হলো Subject + Verb + Object (SVO)।"
                ),
                GrammarPracticeQuestion(
                    question = "Identify the Subject in: 'The brave soldier saved the boy.'",
                    options = listOf("The brave soldier", "saved", "the boy", "soldier"),
                    correctAnswer = "The brave soldier",
                    explanationBn = "যিনি কাজটি করেছেন অর্থাৎ 'The brave soldier' হলো subject।"
                ),
                GrammarPracticeQuestion(
                    question = "Choose the correctly structured sentence:",
                    options = listOf("English speaks he fluently.", "He speaks English fluently.", "Fluently he speaks English.", "Speaks he English fluently."),
                    correctAnswer = "He speaks English fluently.",
                    explanationBn = "Subject (He) + Verb (speaks) + Object (English) + Adverb (fluently) হলো সঠিক বিন্যাস।"
                ),
                GrammarPracticeQuestion(
                    question = "Identify the Object in: 'She painted a picture.'",
                    options = listOf("She", "painted", "a picture", "None"),
                    correctAnswer = "a picture",
                    explanationBn = "যেটি বা যা আঁকা হয়েছে অর্থাৎ 'a picture' হলো object।"
                ),
                GrammarPracticeQuestion(
                    question = "Choose the correct affirmative sentence order:",
                    options = listOf("They football play.", "Play they football.", "They play football.", "Football play they."),
                    correctAnswer = "They play football.",
                    explanationBn = "Subject (They) + Verb (play) + Object (football) হলো সঠিক ক্রম।"
                )
            )
        ),
        GrammarLesson(
            id = "subject_verb_agreement",
            title = "13. Subject-Verb Agreement",
            category = "Beginner",
            level = "Beginner",
            description = "Match singular subjects with singular verbs and plural subjects with plural verbs.",
            englishExplanation = "The verb in a sentence must agree in number (singular or plural) with its subject.",
            banglaExplanation = "Subject যদি Singular হয়, তবে Verb ও Singular হবে; Subject যদি Plural হয়, তবে Verb ও Plural হবে। এটিকে Subject-Verb Agreement বলে।",
            rules = listOf(
                "Singular subject takes singular verb (The dog barks).",
                "Plural subject takes plural verb (The dogs bark).",
                "Compound subjects joined by 'and' take plural verbs."
            ),
            correctExamples = listOf("My friend and I are studying.", "Everyone is ready."),
            incorrectExamples = listOf("My friend and I is studying.", "Everyone are ready."),
            mistakeExplanation = "Words like 'everyone', 'someone', 'each', and 'every' are grammatically singular and take singular verbs.",
            conversationExamples = listOf(
                "A: Is everybody here?\nB: Yes, everyone has arrived."
            ),
            questions = listOf(
                GrammarPracticeQuestion(
                    question = "Choose the correct verb: 'Neither he nor his friends _____ coming.'",
                    options = listOf("is", "are", "was", "has"),
                    correctAnswer = "are",
                    explanationBn = "Neither...nor-এর ক্ষেত্রে শেষের subject (friends - plural) অনুযায়ী verb plural (are) হবে।"
                ),
                GrammarPracticeQuestion(
                    question = "Fill in the blank: 'Each of the boys _____ a prize.'",
                    options = listOf("get", "gets", "getting", "have"),
                    correctAnswer = "gets",
                    explanationBn = "'Each'-এর পরে singular verb (gets) বসে।"
                ),
                GrammarPracticeQuestion(
                    question = "Choose the correct sentence:",
                    options = listOf("The quality of these mangoes are good.", "The quality of these mangoes is good.", "Mangoes quality are good.", "Is good the quality."),
                    correctAnswer = "The quality of these mangoes is good.",
                    explanationBn = "এখানে মূল subject হলো 'quality' (singular), তাই verb 'is' হবে।"
                ),
                GrammarPracticeQuestion(
                    question = "Fill in the blank: 'Bread and butter _____ my favorite breakfast.'",
                    options = listOf("is", "are", "were", "be"),
                    correctAnswer = "is",
                    explanationBn = "একই খাদ্য বা ধারণা প্রকাশ করায় 'Bread and butter' singular হিসেবে গণ্য হয়।"
                ),
                GrammarPracticeQuestion(
                    question = "Choose the correct verb: 'Mathematics _____ a difficult subject for some.'",
                    options = listOf("is", "are", "were", "have"),
                    correctAnswer = "is",
                    explanationBn = "বিষয়ের নাম দেখতে plural মনে হলেও এগুলো singular verb নেয়।"
                )
            )
        ),
        GrammarLesson(
            id = "questions_and_negatives",
            title = "14. Questions & Negatives",
            category = "Beginner",
            level = "Beginner",
            description = "Form questions and negative statements using auxiliary verbs.",
            englishExplanation = "To form questions and negative sentences in English, we use auxiliary verbs like do, does, did, is, are, have, or modals.",
            banglaExplanation = "ইংরেজিতে প্রশ্নবোধক (Interrogative) এবং না বোধক (Negative) বাক্য তৈরি করতে auxiliary verb (do, does, did, is, are ইত্যাদি) ব্যবহার করতে হয়।",
            rules = listOf(
                "Present Simple negative: do not / does not + base verb.",
                "Past Simple negative: did not + base verb.",
                "Questions start with auxiliary verbs (Do you..., Did you..., Are you...)."
            ),
            correctExamples = listOf("Do you like ice cream?", "She does not know the answer."),
            incorrectExamples = listOf("Like you ice cream?", "She knows not the answer."),
            mistakeExplanation = "Never form negative sentences in simple tenses by adding 'not' directly to the main verb without 'do/does/did'.",
            conversationExamples = listOf(
                "A: Do you speak French?\nB: No, I don't speak French, but I speak English."
            ),
            questions = listOf(
                GrammarPracticeQuestion(
                    question = "Choose the correct negative sentence:",
                    options = listOf("I not like coffee.", "I don't like coffee.", "I doesn't like coffee.", "I no like coffee."),
                    correctAnswer = "I don't like coffee.",
                    explanationBn = "Present simple negative-এ 'I'-এর সাথে 'do not' বা 'don't' বসে।"
                ),
                GrammarPracticeQuestion(
                    question = "Form a question: 'She plays piano.' -> _____?",
                    options = listOf("Does she play piano?", "Do she play piano?", "Is she play piano?", "Did she plays piano?"),
                    correctAnswer = "Does she play piano?",
                    explanationBn = "Third person singular-এর প্রশ্ন করতে শুরুতে 'Does' বসে এবং মূল verb-এর base form (play) হয়।"
                ),
                GrammarPracticeQuestion(
                    question = "Choose the correct past negative sentence:",
                    options = listOf("He didn't came yesterday.", "He didn't come yesterday.", "He not came yesterday.", "He wasn't come yesterday."),
                    correctAnswer = "He didn't come yesterday.",
                    explanationBn = "'didn't'-এর পর verb-এর base form (come) বসে।"
                ),
                GrammarPracticeQuestion(
                    question = "Fill in the blank: '_____ they studying for the exam?'",
                    options = listOf("Do", "Are", "Does", "Did"),
                    correctAnswer = "Are",
                    explanationBn = "Present continuous continuous প্রশ্ন করতে subject (they)-এর আগে 'Are' বসে।"
                ),
                GrammarPracticeQuestion(
                    question = "Choose the correct question format:",
                    options = listOf("Where you live?", "Where do you live?", "Where does you live?", "Where you lives?"),
                    correctAnswer = "Where do you live?",
                    explanationBn = "WH-question গঠনের নিয়ম: Wh-word + auxiliary (do) + subject + verb।"
                )
            )
        )
    )
}
