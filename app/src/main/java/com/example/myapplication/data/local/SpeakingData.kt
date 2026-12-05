package com.example.myapplication.data.local

import com.example.myapplication.data.model.PronunciationItem

object SpeakingData {
    val conversationTopics = listOf(
        "Daily Routine (দৈনন্দিন রুটিন)",
        "Introducing Yourself (নিজের পরিচয়)",
        "Family & Friends (পরিবার ও বন্ধু)",
        "Food & Cooking (খাবার ও রান্না)",
        "Shopping & Markets (কেনাকাটা)",
        "University Life (বিশ্ববিদ্যালয় জীবন)",
        "Travel & Transport (ভ্রমণ ও যাতায়াত)",
        "Hobbies & Sports (শখ ও খেলাধুলা)",
        "Job Interviews (চাকরির ইন্টারভিউ)",
        "Everyday Situations (দৈনন্দিন পরিস্থিতি)"
    )

    val pronunciationSentences = listOf(
        PronunciationItem("Hello, how are you today?", "হ্যালো, আজ আপনি কেমন আছেন?"),
        PronunciationItem("What is your favorite food?", "আপনার প্রিয় খাবার কি?"),
        PronunciationItem("I want to learn English fluently.", "আমি সাবলীলভাবে ইংরেজি শিখতে চাই।"),
        PronunciationItem("Where is the nearest railway station?", "নিকটতম রেলস্টেশন কোথায়?"),
        PronunciationItem("Could you please help me with this?", "আপনি কি এই বিষয়ে আমাকে একটু সাহায্য করতে পারেন?"),
        PronunciationItem("Practice makes a man perfect.", "অনুশীলন মানুষকে নিখুঁত করে তোলে।"),
        PronunciationItem("Knowledge is power.", "জ্ঞানই শক্তি।"),
        PronunciationItem("It is raining outside right now.", "বাইরে এখন বৃষ্টি হচ্ছে।"),
        PronunciationItem("She is reading a very interesting book.", "সে একটি খুব আকর্ষণীয় বই পড়ছে।"),
        PronunciationItem("Thank you very much for your kind help.", "আপনার দয়ালু সাহায্যের জন্য অনেক ধন্যবাদ।")
    )
}
