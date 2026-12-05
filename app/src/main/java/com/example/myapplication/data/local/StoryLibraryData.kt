package com.example.myapplication.data.local

import com.example.myapplication.data.model.StoryItem
import com.example.myapplication.data.model.StoryQuizQuestion
import com.example.myapplication.data.model.StoryVocabulary

object StoryLibraryData {
    val beginnerStories = listOf(
        StoryItem(
            id = "story_1",
            title = "1. The Morning Routine",
            description = "Follow Rahim as he starts his busy morning in Dhaka.",
            level = "Beginner",
            readTime = "3 min read",
            englishParagraphs = listOf(
                "Rahim wakes up early every morning at 6:00 AM. He hears the birds singing outside his bedroom window.",
                "After washing his face, he drinks a warm cup of milk and eats some fresh bread with eggs.",
                "Before leaving for school, Rahim reviews his English vocabulary words for ten minutes.",
                "He walks to school with his best friend, talking about their weekend football match."
            ),
            banglaParagraphs = listOf(
                "রহিম প্রতিদিন সকাল ৬টায় ঘুম থেকে ওঠে। সে তার বেডরুমের জানালার বাইরে পাখির গান শুনতে পায়।",
                "মুখ ধোয়ার পর সে এক কাপ গরম দুধ এবং ডিমসহ কিছু তাজা রুটি খায়।",
                "স্কুলে যাওয়ার আগে রহিম দশ মিনিট তার ইংরেজি ভোকাবুলারি রিভিশন করে।",
                "সে তার সেরা বন্ধুর সাথে হেঁটে স্কুলে যায় এবং তাদের ছুটির দিনের ফুটবল ম্যাচ নিয়ে কথা বলে।"
            ),
            vocabulary = listOf(
                StoryVocabulary("Routine", "রুটিন / দৈনন্দিন কাজ", "A customary sequence of operations or daily activities.", "He has a strict morning routine."),
                StoryVocabulary("Fresh", "তাজা", "Recently made or obtained; not preserved.", "She bought fresh fruit from the market."),
                StoryVocabulary("Review", "পুনরালোচনা করা", "View, inspect, or examine critically or deliberately.", "Please review your lesson before the test.")
            ),
            quizQuestions = listOf(
                StoryQuizQuestion("What time does Rahim wake up?", listOf("5:00 AM", "6:00 AM", "7:00 AM", "8:00 AM"), "6:00 AM", "Story states: 'Rahim wakes up early every morning at 6:00 AM.' (রহিম প্রতিদিন সকাল ৬টায় ওঠে।)"),
                StoryQuizQuestion("What does Rahim drink in the morning?", listOf("Tea", "Coffee", "Warm milk", "Juice"), "Warm milk", "Story states: 'he drinks a warm cup of milk.' (সে এক কাপ গরম দুধ খায়।)"),
                StoryQuizQuestion("What does Rahim review before leaving?", listOf("Math formulas", "English vocabulary", "Science notes", "History dates"), "English vocabulary", "Story states: 'Rahim reviews his English vocabulary words for ten minutes.'"),
                StoryQuizQuestion("How does Rahim go to school?", listOf("By bus", "By car", "By bicycle", "He walks"), "He walks", "Story states: 'He walks to school with his best friend.'"),
                StoryQuizQuestion("Who does Rahim walk to school with?", listOf("His brother", "His father", "His best friend", "His teacher"), "His best friend", "Story states: 'with his best friend.'")
            )
        ),
        StoryItem(
            id = "story_2",
            title = "2. A Visit to the Market",
            description = "Join Mina on her trip to buy fresh vegetables and fruits.",
            level = "Beginner",
            readTime = "3 min read",
            englishParagraphs = listOf(
                "Mina and her mother go to the local market on Friday afternoon. The market is very crowded and noisy.",
                "They buy red tomatoes, green cucumbers, and fresh carrots from a friendly farmer.",
                "Mina loves sweet mangoes. Her mother buys one kilogram of ripe mangoes for the family.",
                "After shopping, they return home happily with heavy shopping bags."
            ),
            banglaParagraphs = listOf(
                "মিনা এবং তার মা শুক্রবার বিকেলে স্থানীয় বাজারে যান। বাজারটি খুব জনবহুল এবং কোলাহলপূর্ণ ছিল।",
                "তারা একজন বন্ধুত্বপূর্ণ কৃষকের কাছ থেকে লাল টমেটো, সবুজ শসা এবং তাজা গাজর কেনেন।",
                "মিনা মিষ্টি আম খুব পছন্দ করে। তার মা পরিবারের জন্য এক কেজি পাকা আম কেনেন।",
                "কেনাকাটার পর তারা ভারী শপিং ব্যাগ নিয়ে আনন্দের সাথে বাড়ি ফিরে আসে।"
            ),
            vocabulary = listOf(
                StoryVocabulary("Crowded", "জনবহুল", "Full of people; crowded with activity.", "The street market was very crowded."),
                StoryVocabulary("Ripe", "পাকা", "(Of fruit or grain) developed to the point of readiness for harvesting.", "These mangoes are sweet and ripe."),
                StoryVocabulary("Farmer", "কৃষক", "A person who owns or manages a farm.", "The farmer grew fresh vegetables.")
            ),
            quizQuestions = listOf(
                StoryQuizQuestion("When do Mina and her mother go to the market?", listOf("Friday morning", "Friday afternoon", "Saturday evening", "Sunday afternoon"), "Friday afternoon", "Story states: 'on Friday afternoon.'"),
                StoryQuizQuestion("What is the market like?", listOf("Quiet and empty", "Crowded and noisy", "Dark and cold", "Clean and peaceful"), "Crowded and noisy", "Story states: 'The market is very crowded and noisy.'"),
                StoryQuizQuestion("Who do they buy vegetables from?", listOf("A supermarket", "A friendly farmer", "Their neighbor", "A fisherman"), "A friendly farmer", "Story states: 'from a friendly farmer.'"),
                StoryQuizQuestion("What fruit does Mina love?", listOf("Apples", "Bananas", "Mangoes", "Oranges"), "Mangoes", "Story states: 'Mina loves sweet mangoes.'"),
                StoryQuizQuestion("How much mangoes does her mother buy?", listOf("Half a kg", "One kg", "Two kgs", "Five kgs"), "One kg", "Story states: 'one kilogram of ripe mangoes.'")
            )
        ),
        StoryItem(
            id = "story_3",
            title = "3. The Rainy Day",
            description = "Enjoy a cozy rainy afternoon indoors with hot tea and books.",
            level = "Beginner",
            readTime = "4 min read",
            englishParagraphs = listOf(
                "Dark clouds cover the sky, and heavy rain starts falling outside. The streets quickly get wet.",
                "Tanvir closes all the windows to keep his room dry and cozy.",
                "He sits on the sofa with a warm cup of tea and opens his favorite storybook.",
                "Listening to the sound of raindrops on the roof makes him feel peaceful and happy."
            ),
            banglaParagraphs = listOf(
                "আকাশে কালো মেঘ জমে এবং বাইরে মুষলধারে বৃষ্টি শুরু হয়। রাস্তাগুলো দ্রুত ভিজে যায়।",
                "তানভীর তার ঘর শুকনো এবং আরামদায়ক রাখতে সমস্ত জানালা বন্ধ করে দেয়।",
                "সে এক কাপ গরম চা নিয়ে সোফায় বসে এবং তার প্রিয় গল্পের বই খোলে।",
                "ছাদের ওপর বৃষ্টির ফোঁটার শব্দ শোনার ফলে তার মন শান্ত ও খুশি হয়ে ওঠে।"
            ),
            vocabulary = listOf(
                StoryVocabulary("Cozy", "আরামদায়ক", "Giving a sense of comfort, warmth, and relaxation.", "His room is warm and cozy."),
                StoryVocabulary("Peaceful", "শান্তিময়", "Free from disturbance; tranquil.", "The village night was quiet and peaceful."),
                StoryVocabulary("Raindrop", "বৃষ্টির ফোঁটা", "A single drop of rain.", "Raindrops hit the glass window.")
            ),
            quizQuestions = listOf(
                StoryQuizQuestion("What weather is described in the story?", listOf("Sunny and hot", "Heavy rain", "Snowy and cold", "Windy and dry"), "Heavy rain", "Story states: 'heavy rain starts falling outside.'"),
                StoryQuizQuestion("What does Tanvir do to keep his room dry?", listOf("Turns on the fan", "Closes all the windows", "Lights a fire", "Cleans the floor"), "Closes all the windows", "Story states: 'Tanvir closes all the windows.'"),
                StoryQuizQuestion("What does Tanvir drink?", listOf("Cold water", "Warm cup of tea", "Fresh milk", "Hot soup"), "Warm cup of tea", "Story states: 'with a warm cup of tea.'"),
                StoryQuizQuestion("What does Tanvir read?", listOf("A newspaper", "A textbook", "His favorite storybook", "A magazine"), "His favorite storybook", "Story states: 'opens his favorite storybook.'"),
                StoryQuizQuestion("How does the rain sound make him feel?", listOf("Sad and bored", "Scared", "Peaceful and happy", "Angry"), "Peaceful and happy", "Story states: 'makes him feel peaceful and happy.'")
            )
        ),
        StoryItem(
            id = "story_4",
            title = "4. My Pet Cat",
            description = "Meet Mimi, a playful and cute cat who loves sunbathing.",
            level = "Beginner",
            readTime = "3 min read",
            englishParagraphs = listOf(
                "I have a pet cat named Mimi. She has soft white fur and bright green eyes.",
                "Mimi loves to sleep on the warm rug near the living room window during the afternoon.",
                "Whenever I play with her using a small red ball, she chases it with great excitement.",
                "At night, she curls up at the foot of my bed and purrs softly."
            ),
            banglaParagraphs = listOf(
                "আমার মিমি নামের একটি পোষা বিড়াল আছে। তার নরম সাদা পশম এবং উজ্জ্বল সবুজ চোখ রয়েছে।",
                "মিমি দুপুরের দিকে লিভিং রুমের জানালার কাছে গরম কার্পেটের উপর ঘুমাতে খুব পছন্দ করে।",
                "আমি যখনই একটি ছোট লাল বল দিয়ে তার সাথে খেলি, সে দারুণ উত্তেজনার সাথে সেটির পিছনে ছোটে।",
                "রাতে সে আমার বিছানার পায়ের কাছে কুকড়ি হয়ে শুয়ে থাকে এবং মৃদু স্বরে ঘোঁত ঘোঁত শব্দ করে।"
            ),
            vocabulary = listOf(
                StoryVocabulary("Fur", "পশম", "The short, fine, soft hair of certain animals.", "The cat has thick white fur."),
                StoryVocabulary("Excitement", "উত্তেজনা", "A feeling of great enthusiasm and eagerness.", "The children watched the game with excitement."),
                StoryVocabulary("Curl up", "কুকড়ি হয়ে শুয়া", "To sit or lie in a position with your limbs close to your body.", "She curled up on the sofa to read.")
            ),
            quizQuestions = listOf(
                StoryQuizQuestion("What is the cat's name?", listOf("Luna", "Mimi", "Simba", "Kitty"), "Mimi", "Story states: 'I have a pet cat named Mimi.'"),
                StoryQuizQuestion("What color are Mimi's eyes?", listOf("Blue", "Brown", "Bright green", "Black"), "Bright green", "Story states: 'bright green eyes.'"),
                StoryQuizQuestion("Where does Mimi like to sleep in the afternoon?", listOf("Under the bed", "On the warm rug near the window", "In the kitchen", "On the balcony"), "On the warm rug near the window", "Story states: 'sleep on the warm rug near the living room window.'"),
                StoryQuizQuestion("What toy does the owner use to play with Mimi?", listOf("A stuffed mouse", "A small red ball", "A piece of string", "A feather"), "A small red ball", "Story states: 'using a small red ball.'"),
                StoryQuizQuestion("Where does Mimi sleep at night?", listOf("In her own basket", "At the foot of the bed", "On the sofa", "Outside the room"), "At the foot of the bed", "Story states: 'at the foot of my bed.'")
            )
        ),
        StoryItem(
            id = "story_5",
            title = "5. The Helpful Student",
            description = "A story about kindness and helping others in need.",
            level = "Beginner",
            readTime = "3 min read",
            englishParagraphs = listOf(
                "Anika is a kind and helpful student in class five. She always arrives at school on time.",
                "One day, her classmate Sajib forgot to bring his extra pen and was worried about the exam.",
                "Anika smiled warmly and shared her extra blue pen with him.",
                "Sajib was very grateful and thanked Anika for her timely help."
            ),
            banglaParagraphs = listOf(
                "আনিকা পঞ্চম শ্রেণির একজন দয়ালু এবং সাহায্যকারী ছাত্রী। সে সর্বদা সঠিক সময়ে স্কুলে পৌঁছায়।",
                "একদিন তার সহপাঠী সজীব তার অতিরিক্ত কলমটি আনতে ভুলে যায় এবং পরীক্ষা নিয়ে চিন্তিত ছিল।",
                "আনিকা মিষ্টি হেসে তার অতিরিক্ত নীল কলমটি সজীবের সাথে ভাগ করে নেয়।",
                "সজীব খুব কৃতজ্ঞ ছিল এবং সময়মতো সাহায্যের জন্য আনিকাকে ধন্যবাদ জানায়।"
            ),
            vocabulary = listOf(
                StoryVocabulary("Kind", "দয়ালু", "Having or showing a friendly, generous, and considerate nature.", "She is a kind person."),
                StoryVocabulary("Grateful", "কৃতজ্ঞ", "Feeling or showing an appreciation of kindness.", "I am very grateful for your support."),
                StoryVocabulary("Share", "ভাগ করে নেওয়া", "Use, occupy, or enjoy jointly with others.", "Please share your toys.")
            ),
            quizQuestions = listOf(
                StoryQuizQuestion("What class is Anika in?", listOf("Class four", "Class five", "Class six", "Class seven"), "Class five", "Story states: 'student in class five.'"),
                StoryQuizQuestion("What did Sajib forget to bring?", listOf("His notebook", "His geometry box", "His extra pen", "His lunch box"), "His extra pen", "Story states: 'forgot to bring his extra pen.'"),
                StoryQuizQuestion("What color was Anika's extra pen?", listOf("Red", "Blue", "Black", "Green"), "Blue", "Story states: 'her extra blue pen.'"),
                StoryQuizQuestion("How did Anika react?", listOf("She ignored him", "She scolded him", "She smiled warmly and shared", "She laughed"), "She smiled warmly and shared", "Story states: 'Anika smiled warmly and shared her extra blue pen.'"),
                StoryQuizQuestion("How did Sajib feel?", listOf("Angry", "Very grateful", "Sad", "Confused"), "Very grateful", "Story states: 'Sajib was very grateful.'")
            )
        ),
        StoryItem(
            id = "story_6",
            title = "6. A Day at the Park",
            description = "Family weekend outings bring joy and relaxation.",
            level = "Beginner",
            readTime = "3 min read",
            englishParagraphs = listOf(
                "Saturday is a holiday, so Arif's family goes to the city park for a picnic.",
                "The park has green grass, colorful flowers, and a large playground for children.",
                "Arif and his little sister fly a red paper kite high up in the clear blue sky.",
                "They eat sandwiches and drink fresh orange juice under the shade of a big banyan tree."
            ),
            banglaParagraphs = listOf(
                "শনিবার ছুটির দিন, তাই আরিফের পরিবার পিকনিকের জন্য শহরের পার্কে যায়।",
                "পার্কটিতে সবুজ ঘাস, রঙিন ফুল এবং শিশুদের জন্য একটি বড় খেলার মাঠ রয়েছে।",
                "আরিফ এবং তার ছোট বোন পরিষ্কার নীল আকাশে একটি লাল কাগজের ঘুড়ি ওড়ায়।",
                "তারা একটি বড় বটগাছের ছায়ায় বসে স্যান্ডউইচ খায় এবং তাজা কমলার জুস পান করে।"
            ),
            vocabulary = listOf(
                StoryVocabulary("Holiday", "ছুটির দিন", "A day of recreation or festivity, apart from work or school.", "Sunday is our weekly holiday."),
                StoryVocabulary("Playground", "খেলার মাঠ", "An outdoor area provided for children to play on.", "Children are playing in the school playground."),
                StoryVocabulary("Shade", "ছায়া", "Comparative darkness and coolness caused by sheltering from direct sunlight.", "We rested in the shade of the tree.")
            ),
            quizQuestions = listOf(
                StoryQuizQuestion("When does Arif's family visit the park?", listOf("Friday", "Saturday", "Sunday", "Monday"), "Saturday", "Story states: 'Saturday is a holiday, so Arif's family goes...'"),
                StoryQuizQuestion("What do Arif and his sister fly?", listOf("A drone", "A red paper kite", "A balloon", "A toy airplane"), "A red paper kite", "Story states: 'fly a red paper kite.'"),
                StoryQuizQuestion("What do they eat?", listOf("Burger and fries", "Sandwiches", "Pizza", "Rice and curry"), "Sandwiches", "Story states: 'They eat sandwiches.'"),
                StoryQuizQuestion("Where do they sit?", listOf("On a bench", "Under the shade of a big banyan tree", "Inside a cafe", "On the roof"), "Under the shade of a big banyan tree", "Story states: 'under the shade of a big banyan tree.'"),
                StoryQuizQuestion("What is in the park for children?", listOf("A swimming pool", "A large playground", "A cinema", "A zoo"), "A large playground", "Story states: 'a large playground for children.'")
            )
        ),
        StoryItem(
            id = "story_7",
            title = "7. Learning to Cook",
            description = "Nusrat tries making vegetable fried rice with her grandmother.",
            level = "Beginner",
            readTime = "3 min read",
            englishParagraphs = listOf(
                "Nusrat loves spending her weekends with her grandmother in the kitchen.",
                "Today, her grandmother teaches her how to cook simple vegetable fried rice.",
                "Nusrat carefully washes the vegetables and cuts them into small, neat pieces.",
                "The rice smells wonderful, and the whole family enjoys the delicious meal together."
            ),
            banglaParagraphs = listOf(
                "নুসরাত রান্নাঘরে তার দাদীর সাথে তার ছুটির দিন কাটাতে খুব পছন্দ করে।",
                "আজ তার দাদী তাকে কীভাবে সহজ সবজি ফ্রাইড রাইস রান্না করতে হয় তা শেখাচ্ছেন।",
                "নুসরাত সাবধানে সবজিগুলো ধোয় এবং ছোট ছোট সুন্দর টুকরো করে কাটে।",
                "ভাত থেকে চমৎকার গন্ধ বের হয় এবং পুরো পরিবার মিলে সুস্বাদু খাবারটি উপভোগ করে।"
            ),
            vocabulary = listOf(
                StoryVocabulary("Kitchen", "রান্নাঘর", "A room or area where food is prepared and cooked.", "She is working in the kitchen."),
                StoryVocabulary("Delicious", "সুস্বাদু", "Highly pleasant to the taste.", "The soup prepared by mom was delicious."),
                StoryVocabulary("Carefully", "সাবধানে", "In a way that is careful or attentive.", "Drive the car carefully.")
            ),
            quizQuestions = listOf(
                StoryQuizQuestion("Who does Nusrat spend her weekend with?", listOf("Her friends", "Her grandmother", "Her brother", "Her uncle"), "Her grandmother", "Story states: 'with her grandmother in the kitchen.'"),
                StoryQuizQuestion("What dish are they cooking?", listOf("Chicken biryani", "Vegetable fried rice", "Pasta", "Soup"), "Vegetable fried rice", "Story states: 'cook simple vegetable fried rice.'"),
                StoryQuizQuestion("What does Nusrat do with the vegetables?", listOf("Throws them away", "Washes and cuts them into small pieces", "Boils them whole", "Paints them"), "Washes and cuts them into small pieces", "Story states: 'washes the vegetables and cuts them into small, neat pieces.'"),
                StoryQuizQuestion("How does the food taste?", listOf("Awful", "Salty", "Delicious", "Bitter"), "Delicious", "Story states: 'enjoys the delicious meal.'"),
                StoryQuizQuestion("Who enjoys the meal?", listOf("Only Nusrat", "The whole family", "Only grandmother", "Neighbors"), "The whole family", "Story states: 'the whole family enjoys the delicious meal together.'")
            )
        ),
        StoryItem(
            id = "story_8",
            title = "8. The Little Gardener",
            description = "Sabbir grows colorful sunflowers in his rooftop garden.",
            level = "Beginner",
            readTime = "3 min read",
            englishParagraphs = listOf(
                "Sabbir has a small rooftop garden filled with pots of flowering plants.",
                "Every morning before sunrise, he waters his plants and removes dry leaves.",
                "His favorite plants are the tall yellow sunflowers that bloom in the sunshine.",
                "Bees and butterflies visit his garden daily, making it feel like a tiny nature sanctuary."
            ),
            banglaParagraphs = listOf(
                "সাব্বিরের একটি ছোট ছাদ বাগান রয়েছে যা ফুলের গাছের টবে ভরপুর।",
                "প্রতিদিন সূর্যোদয়ের আগে সে তার গাছে পানি দেয় এবং শুকনো পাতা পরিষ্কার করে।",
                "তার প্রিয় গাছগুলো হলো লম্বা হলুদ সূর্যমুখী যা রোদে ফোটে।",
                "মৌমাছি এবং প্রজাপতির দল প্রতিদিন তার বাগান পরিদর্শন করে, এটিকে একটি ছোট প্রকৃতির অভয়ারণ্য করে তোলে।"
            ),
            vocabulary = listOf(
                StoryVocabulary("Rooftop", "ছাদ", "The outer surface of a roof.", "They have a garden on the rooftop."),
                StoryVocabulary("Bloom", "ফুটা / প্রস্ফুটিত হওয়া", "Produce flowers; be in flower.", "Roses bloom in spring."),
                StoryVocabulary("Sanctuary", "অভয়ারণ্য / শান্ত স্থান", "A place of safety or refuge.", "The quiet park is a wildlife sanctuary.")
            ),
            quizQuestions = listOf(
                StoryQuizQuestion("Where is Sabbir's garden located?", listOf("In the backyard", "On the rooftop", "On the balcony", "Inside his room"), "On the rooftop", "Story states: 'small rooftop garden.'"),
                StoryQuizQuestion("When does Sabbir water his plants?", listOf("At night", "Every morning before sunrise", "At noon", "In the evening"), "Every morning before sunrise", "Story states: 'Every morning before sunrise.'"),
                StoryQuizQuestion("What are Sabbir's favorite plants?", listOf("Red roses", "White jasmine", "Tall yellow sunflowers", "Orchids"), "Tall yellow sunflowers", "Story states: 'tall yellow sunflowers.'"),
                StoryQuizQuestion("What insects visit his garden?", listOf("Mosquitoes and flies", "Bees and butterflies", "Ants only", "Spiders"), "Bees and butterflies", "Story states: 'Bees and butterflies visit his garden.'"),
                StoryQuizQuestion("How does the garden feel?", listOf("Messy", "Scary", "Like a tiny nature sanctuary", "Loud"), "Like a tiny nature sanctuary", "Story states: 'making it feel like a tiny nature sanctuary.'")
            )
        ),
        StoryItem(
            id = "story_9",
            title = "9. A Library Adventure",
            description = "Nabila discovers fascinating books in the town library.",
            level = "Beginner",
            readTime = "3 min read",
            englishParagraphs = listOf(
                "Nabila loves reading stories about space and science exploration.",
                "On Saturday morning, she visits the quiet town library to borrow new books.",
                "The librarian helps her find an amazing book about stars and distant planets.",
                "Nabila sits at a wooden desk and reads with great curiosity and wonder."
            ),
            banglaParagraphs = listOf(
                "নাবিলা মহাকাশ এবং বিজ্ঞান অনুসন্ধান সম্পর্কে গল্প পড়তে খুব পছন্দ করে।",
                "শনিবার সকালে সে নতুন বই ধার করতে শহরের শান্ত লাইব্রেরি পরিদর্শন করে।",
                "লাইব্রেরিয়ান তাকে তারা এবং দূরবর্তী গ্রহ সম্পর্কে একটি আশ্চর্যজনক বই খুঁজে পেতে সাহায্য করেন।",
                "নাবিলা একটি কাঠের টেবিলে বসে এবং অত্যন্ত কৌতূহল ও বিস্ময়ের সাথে পড়তে শুরু করে।"
            ),
            vocabulary = listOf(
                StoryVocabulary("Librarian", "গ্রন্থাগারিক", "A person in charge of a library.", "The librarian helped me find the book."),
                StoryVocabulary("Explore", "অন্বেষণ করা / ঘুরে দেখা", "Travel through (an unfamiliar area) in order to learn about it.", "Scientists explore outer space."),
                StoryVocabulary("Curiosity", "কৌতূহল", "A strong desire to know or learn something.", "Children have natural curiosity.")
            ),
            quizQuestions = listOf(
                StoryQuizQuestion("What kind of stories does Nabila love?", listOf("Ghost stories", "Space and science exploration", "Fairy tales", "Horror novels"), "Space and science exploration", "Story states: 'stories about space and science exploration.'"),
                StoryQuizQuestion("When does she visit the library?", listOf("Saturday morning", "Friday night", "Sunday afternoon", "Monday evening"), "Saturday morning", "Story states: 'On Saturday morning.'"),
                StoryQuizQuestion("Who helps Nabila find a book?", listOf("Her mother", "The librarian", "Her friend", "A security guard"), "The librarian", "Story states: 'The librarian helps her.'"),
                StoryQuizQuestion("What is the book about?", listOf("Dinosaurs", "Cars", "Stars and distant planets", "Cooking"), "Stars and distant planets", "Story states: 'amazing book about stars and distant planets.'"),
                StoryQuizQuestion("Where does Nabila sit to read?", listOf("On the floor", "At a wooden desk", "On a sofa", "In the garden"), "At a wooden desk", "Story states: 'sits at a wooden desk.'")
            )
        ),
        StoryItem(
            id = "story_10",
            title = "10. The Kind Stranger",
            description = "A heartwarming encounter on a bus ride home.",
            level = "Beginner",
            readTime = "3 min read",
            englishParagraphs = listOf(
                "Imran drops his notebook while getting onto the crowded city bus after class.",
                "An elderly gentleman picks it up quickly and hands it back to him with a kind smile.",
                "Imran feels very thankful and politely says, 'Thank you so much, uncle.'",
                "This small act of kindness makes Imran's whole day wonderful and bright."
            ),
            banglaParagraphs = listOf(
                "ক্লাসের পর জনাকীর্ণ সিটি বাসে ওঠার সময় ইমরান তার নোটবুকটি ফেলে দেয়।",
                "এক প্রবীণ ভদ্রলোক দ্রুত এটি তুলে নেন এবং একটি দয়ালু হাসির সাথে তার হাতে ফিরিয়ে দেন।",
                "ইমরান অত্যন্ত কৃতজ্ঞতাবোধ করে এবং বিনীতভাবে বলে, 'আপনাকে অনেক ধন্যবাদ, চাচা।'",
                "দয়ালুতার এই ছোট্ট কাজটি ইমরানের পুরো দিনটিকে সুন্দর ও উজ্জ্বল করে তোলে।"
            ),
            vocabulary = listOf(
                StoryVocabulary("Stranger", "অপরিচিত ব্যক্তি", "A person whom one does not know or with whom one is not familiar.", "Never talk to strangers."),
                StoryVocabulary("Polite", "ভদ্র / নম্র", "Having or showing good manners.", "He is a very polite young man."),
                StoryVocabulary("Kindness", "দয়ালুতা", "The quality of being friendly, generous, and considerate.", "We should practice kindness daily.")
            ),
            quizQuestions = listOf(
                StoryQuizQuestion("What does Imran drop?", listOf("His phone", "His wallet", "His notebook", "His pen"), "His notebook", "Story states: 'Imran drops his notebook.'"),
                StoryQuizQuestion("Where does this happen?", listOf("At school", "On a crowded city bus", "In a park", "At a restaurant"), "On a crowded city bus", "Story states: 'getting onto the crowded city bus.'"),
                StoryQuizQuestion("Who picks up the notebook?", listOf("A student", "An elderly gentleman", "The bus driver", "A shopkeeper"), "An elderly gentleman", "Story states: 'An elderly gentleman picks it up.'"),
                StoryQuizQuestion("What does Imran say?", listOf("Nothing", "Thank you so much, uncle", "Goodbye", "Excuse me"), "Thank you so much, uncle", "Story states: 'Thank you so much, uncle.'"),
                StoryQuizQuestion("How does the act of kindness make Imran feel?", listOf("Sad", "Angry", "Wonderful and bright", "Tired"), "Wonderful and bright", "Story states: 'makes Imran's whole day wonderful and bright.'")
            )
        )
    )
}
