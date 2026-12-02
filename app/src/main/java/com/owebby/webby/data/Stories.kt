package com.owebby.webby.data

/** Cerita pendek / dialog untuk level Explorer & Star, ditutup soal pemahaman. */
data class StoryLine(val en: String, val id: String, val pic: String, val speaker: String? = null)

data class Question(val en: String, val id: String, val options: List<String>, val answer: String)

data class Story(
    val id: String,
    val title: String,
    val titleId: String,
    val pic: String,
    val minLevel: Level,
    val lines: List<StoryLine>,
    val questions: List<Question>,
) {
    /** Kunci progres (dipakai sebagai topicKey di Store). */
    val key: String get() = "story:$id"
}

object Stories {

    private fun l(en: String, id: String, pic: String, speaker: String? = null) = StoryLine(en, id, pic, speaker)
    private fun q(en: String, id: String, answer: String, vararg wrong: String) =
        Question(en, id, (listOf(answer) + wrong).shuffled(), answer)

    val all: List<Story> = listOf(
        Story(
            "mimi", "Tom's Cat", "Kucing Tom", "🐱", Level.EXPLORER,
            listOf(
                l("Tom has a cat.", "Tom punya seekor kucing.", "👦"),
                l("The cat is small and gray.", "Kucing itu kecil dan abu-abu.", "🐱"),
                l("Her name is Mimi.", "Namanya Mimi.", "🐱"),
                l("Mimi likes milk.", "Mimi suka susu.", "🥛"),
                l("Every morning, Mimi drinks milk.", "Setiap pagi, Mimi minum susu.", "🌅"),
                l("Then she sleeps in the sun.", "Lalu dia tidur di bawah sinar matahari.", "☀️"),
            ),
            listOf(
                q("What is the cat's name?", "Siapa nama kucingnya?", "Mimi", "Tom", "Milk"),
                q("What does Mimi like?", "Mimi suka apa?", "milk", "rice", "juice"),
                q("Where does Mimi sleep?", "Mimi tidur di mana?", "in the sun", "in the car", "in a box"),
            ),
        ),
        Story(
            "breakfast", "Breakfast", "Sarapan", "🍞", Level.EXPLORER,
            listOf(
                l("Good morning, Budi!", "Selamat pagi, Budi!", "👩", "Mom"),
                l("Good morning, Mom!", "Selamat pagi, Bu!", "👦", "Budi"),
                l("Do you want bread or rice?", "Kamu mau roti atau nasi?", "👩", "Mom"),
                l("Bread, please.", "Roti, ya.", "🍞", "Budi"),
                l("Here you are.", "Ini dia.", "👩", "Mom"),
                l("Thank you, Mom!", "Terima kasih, Bu!", "👦", "Budi"),
            ),
            listOf(
                q("What does Budi want?", "Budi mau apa?", "bread", "rice", "milk"),
                q("When do they talk?", "Kapan mereka berbicara?", "in the morning", "at night", "at school"),
                q("What does Budi say at the end?", "Apa yang Budi ucapkan di akhir?", "Thank you", "Sorry", "Goodbye"),
            ),
        ),
        Story(
            "friend", "My New Friend", "Teman Baruku", "👧", Level.EXPLORER,
            listOf(
                l("At school, Ani meets a new girl.", "Di sekolah, Ani bertemu anak perempuan baru.", "🏫"),
                l("Hello! What is your name?", "Halo! Siapa namamu?", "👧", "Ani"),
                l("My name is Lia.", "Namaku Lia.", "👧", "Lia"),
                l("How old are you?", "Berapa umurmu?", "👧", "Ani"),
                l("I am eight.", "Umurku delapan tahun.", "8", "Lia"),
                l("Me too! Let's play together.", "Aku juga! Ayo main bersama.", "⚽", "Ani"),
            ),
            listOf(
                q("What is the new girl's name?", "Siapa nama anak baru itu?", "Lia", "Ani", "Mimi"),
                q("How old is Lia?", "Berapa umur Lia?", "eight", "six", "ten"),
                q("Where do they meet?", "Di mana mereka bertemu?", "at school", "at the beach", "at home"),
            ),
        ),
        Story(
            "beach", "A Day at the Beach", "Sehari di Pantai", "🏖️", Level.STAR,
            listOf(
                l("Sara goes to the beach with her family.", "Sara pergi ke pantai bersama keluarganya.", "🏖️"),
                l("The sky is blue and the sun is hot.", "Langitnya biru dan mataharinya panas.", "☀️"),
                l("Her father swims in the sea.", "Ayahnya berenang di laut.", "🏊"),
                l("Her mother reads a book under an umbrella.", "Ibunya membaca buku di bawah payung.", "📖"),
                l("Sara and her brother make a sand castle.", "Sara dan adiknya membuat istana pasir.", "🏰"),
                l("They are very happy.", "Mereka sangat senang.", "😀"),
            ),
            listOf(
                q("Who swims in the sea?", "Siapa yang berenang di laut?", "her father", "her mother", "Sara"),
                q("What does her mother do?", "Apa yang dilakukan ibunya?", "reads a book", "swims", "sleeps"),
                q("What do Sara and her brother make?", "Apa yang dibuat Sara dan adiknya?", "a sand castle", "a cake", "a kite"),
            ),
        ),
        Story(
            "rain", "The Rainy Day", "Hari Hujan", "🌧️", Level.STAR,
            listOf(
                l("It is raining today.", "Hari ini hujan.", "🌧️"),
                l("Dika cannot play outside.", "Dika tidak bisa bermain di luar.", "👦"),
                l("He is sad.", "Dia sedih.", "😢"),
                l("His grandma gives him paper and crayons.", "Neneknya memberinya kertas dan krayon.", "👵"),
                l("Dika draws a big rainbow.", "Dika menggambar pelangi yang besar.", "🌈"),
                l("Now he is happy again.", "Sekarang dia senang lagi.", "😀"),
            ),
            listOf(
                q("Why can't Dika play outside?", "Kenapa Dika tidak bisa bermain di luar?", "It is raining", "It is night", "He is sick"),
                q("What does Dika draw?", "Apa yang Dika gambar?", "a rainbow", "a cat", "a house"),
                q("How does Dika feel at the end?", "Bagaimana perasaan Dika di akhir?", "happy", "sad", "angry"),
            ),
        ),
    )

    fun byId(id: String): Story? = all.firstOrNull { it.id == id }
}
