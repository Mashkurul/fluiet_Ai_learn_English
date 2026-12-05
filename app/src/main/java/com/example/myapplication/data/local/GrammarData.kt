package com.example.myapplication.data.local

import com.example.myapplication.data.model.GrammarQuestion

object GrammarData {
    val beginner = listOf(
        GrammarQuestion(
            topic = "Present Simple",
            question = "She _____ to school every day.",
            options = listOf("go", "goes", "going", "gone"),
            correctAnswer = "goes",
            explanationEn = "With he, she, or it, we add -s or -es to the verb in the present simple tense.",
            explanationBn = "He, She, It-এর সাথে Present Simple Tense-এ verb-এর শেষে s বা es যোগ হয়।"
        ),
        GrammarQuestion(
            topic = "Articles",
            question = "I saw _____ elephant at the zoo.",
            options = listOf("a", "an", "the", "none"),
            correctAnswer = "an",
            explanationEn = "Use 'an' before words starting with a vowel sound (a, e, i, o, u).",
            explanationBn = "Vowel sound (a, e, i, o, u)-এর পূর্বে 'an' বসে।"
        ),
        GrammarQuestion(
            topic = "Prepositions",
            question = "The cat is sleeping _____ the table.",
            options = listOf("in", "on", "at", "under"),
            correctAnswer = "on",
            explanationEn = "Use 'on' when something is physically touching a surface.",
            explanationBn = "কোনো কিছুর উপর স্পর্শ করে থাকলে 'on' বসে।"
        ),
        GrammarQuestion(
            topic = "Pronouns",
            question = "This is my book. Give it to _____.",
            options = listOf("he", "she", "me", "I"),
            correctAnswer = "me",
            explanationEn = "Object pronoun 'me' receives the action.",
            explanationBn = "Object হিসেবে pronoun 'me' ব্যবহৃত হয়।"
        ),
        GrammarQuestion(
            topic = "Singular and Plural",
            question = "I have two _____ in my bag.",
            options = listOf("book", "books", "bookes", "booki"),
            correctAnswer = "books",
            explanationEn = "Regular plural nouns add '-s'.",
            explanationBn = "Regular plural noun তৈরিতে শেষে '-s' যোগ হয়।"
        ),
        GrammarQuestion(
            topic = "Basic Sentence Structure",
            question = "Which sentence has the correct word order in English?",
            options = listOf("She plays tennis everyday.", "Plays she tennis everyday.", "Tennis she plays everyday.", "Everyday plays tennis she."),
            correctAnswer = "She plays tennis everyday.",
            explanationEn = "Standard English sentence structure is Subject + Verb + Object.",
            explanationBn = "সাধারণ ইংরেজি বাক্যের গঠন হলো Subject + Verb + Object।"
        )
    )

    val medium = listOf(
        GrammarQuestion(
            topic = "Present Continuous",
            question = "Look! The children _____ in the park.",
            options = listOf("play", "plays", "are playing", "played"),
            correctAnswer = "are playing",
            explanationEn = "Actions happening right now use 'am/is/are' + verb-ing.",
            explanationBn = "এই মুহূর্তে ঘটছে এমন কাজের জন্য am/is/are + verb-ing ব্যবহৃত হয়।"
        ),
        GrammarQuestion(
            topic = "Past Simple",
            question = "Yesterday, I _____ to the market.",
            options = listOf("go", "goes", "went", "gone"),
            correctAnswer = "went",
            explanationEn = "Past simple tense of 'go' is 'went'.",
            explanationBn = "'Go'-এর past simple রূপ হলো 'went'।"
        ),
        GrammarQuestion(
            topic = "Future Simple",
            question = "I _____ visit my grandparents tomorrow.",
            options = listOf("will", "do", "did", "am"),
            correctAnswer = "will",
            explanationEn = "Future actions use 'will' followed by the base verb.",
            explanationBn = "ভবিষ্যতের কাজের জন্য will-এর পর verb-এর মূল রূপ বসে।"
        ),
        GrammarQuestion(
            topic = "Prepositions",
            question = "She lives _____ Dhaka.",
            options = listOf("on", "at", "in", "to"),
            correctAnswer = "in",
            explanationEn = "Use 'in' for cities, countries, and larger areas.",
            explanationBn = "বড় শহর, দেশ বা এলাকার নামের পূর্বে 'in' বসে।"
        ),
        GrammarQuestion(
            topic = "Subject-Verb Agreement",
            question = "Each of the students _____ a prize.",
            options = listOf("get", "gets", "getting", "gotten"),
            correctAnswer = "gets",
            explanationEn = "Words like 'Each' take a singular verb.",
            explanationBn = "'Each' শব্দের পর singular verb বসে।"
        )
    )

    val hard = listOf(
        GrammarQuestion(
            topic = "Advanced Grammar",
            question = "Hardly had I arrived at the station _____ the train left.",
            options = listOf("than", "when", "then", "after"),
            correctAnswer = "when",
            explanationEn = "The correlative conjunction 'Hardly ... when' is used to express an action happening immediately after another.",
            explanationBn = "'Hardly had ... when' cấu trúc-টি একটি ঘটনার ঠিক পরেই আরেকটি ঘটনা ঘটা বোঝাতে ব্যবহৃত হয়।"
        ),
        GrammarQuestion(
            topic = "Advanced Grammar",
            question = "If I _____ known about the traffic, I would have taken another route.",
            options = listOf("have", "had", "would have", "did"),
            correctAnswer = "had",
            explanationEn = "Third conditional sentences use 'if + past perfect (had + V3)' in the condition clause.",
            explanationBn = "Third conditional-এ condition clause-এ past perfect (had + V3) ব্যবহৃত হয়।"
        ),
        GrammarQuestion(
            topic = "Advanced Grammar",
            question = "Not only _____ he win the prize, but he also got a scholarship.",
            options = listOf("did", "does", "was", "has"),
            correctAnswer = "did",
            explanationEn = "When a sentence begins with a negative expression like 'Not only', subject-auxiliary inversion is required.",
            explanationBn = "'Not only' দিয়ে বাক্য শুরু হলে subject-এর আগে auxiliary verb বসে (inversion)।"
        )
    )
}
