package com.owebby.webby.data

/**
 * Materi tahap 3: ABC (huruf + kata awalan) dan 5 topik baru.
 * Emoji hanya dipakai sebagai gambar kata (menunggu set ilustrasi Webby).
 */
object ContentMore {

    private fun w(en: String, id: String, pic: String) = Word(en, id, pic)
    private fun s(en: String, id: String) = Sentence(en, id)

    /** Huruf: pic = "Aa", dibacakan "A. A is for apple.", petunjuk gambar 🍎. */
    private fun l(letter: Char, word: String, wordId: String, hint: String) = Word(
        en = letter.toString(),
        id = "$word · $wordId",
        pic = "$letter${letter.lowercaseChar()}",
        // X jarang di awal kata untuk anak, jadi pakai kata yang berakhiran X.
        say = if (letter == 'X') "X. Box ends with X." else "$letter. $letter is for $word.",
        hint = hint,
    )

    val abc = Topic(
        "abc", "ABC", "Huruf", 0xFFFFF3C4,
        listOf(
            l('A', "apple", "apel", "🍎"), l('B', "ball", "bola", "⚽"), l('C', "cat", "kucing", "🐱"),
            l('D', "dog", "anjing", "🐶"), l('E', "egg", "telur", "🥚"), l('F', "fish", "ikan", "🐟"),
            l('G', "grapes", "anggur", "🍇"), l('H', "hat", "topi", "👒"), l('I', "ice cream", "es krim", "🍦"),
            l('J', "jet", "pesawat jet", "✈️"), l('K', "key", "kunci", "🔑"), l('L', "lion", "singa", "🦁"),
            l('M', "moon", "bulan", "🌙"), l('N', "nose", "hidung", "👃"), l('O', "orange", "jeruk", "🍊"),
            l('P', "pig", "babi", "🐷"), l('Q', "queen", "ratu", "👸"), l('R', "rabbit", "kelinci", "🐰"),
            l('S', "sun", "matahari", "☀️"), l('T', "tree", "pohon", "🌳"), l('U', "umbrella", "payung", "☂️"),
            l('V', "violin", "biola", "🎻"), l('W', "watch", "jam tangan", "⌚"), l('X', "box", "kotak", "📦"),
            l('Y', "yes", "ya", "👍"), l('Z', "zero", "nol", "0"),
        ),
        emptyList(),
        isAbc = true,
    )

    val extra: List<Topic> = listOf(
        Topic(
            "feelings", "Feelings", "Perasaan", 0xFFFFD6E7,
            listOf(
                w("happy", "senang", "😀"), w("sad", "sedih", "😢"), w("angry", "marah", "😠"),
                w("scared", "takut", "😨"), w("tired", "lelah", "😫"), w("surprised", "terkejut", "😮"),
                w("sleepy", "mengantuk", "😴"), w("sick", "sakit", "🤒"), w("shy", "malu", "😊"),
                w("love", "sayang", "😍"), w("bored", "bosan", "😑"), w("cool", "keren", "😎"),
            ),
            listOf(
                s("I am happy today.", "Aku senang hari ini."),
                s("She is sad.", "Dia sedih."),
                s("Are you tired?", "Apakah kamu lelah?"),
                s("The dog is scared.", "Anjingnya takut."),
                s("I love my mom.", "Aku sayang ibuku."),
            ),
        ),
        Topic(
            "greetings", "Greetings", "Sapaan", 0xFFD7F5E9,
            listOf(
                w("hello", "halo", "👋"), w("good morning", "selamat pagi", "🌅"),
                w("good night", "selamat malam", "🌙"), w("thank you", "terima kasih", "🙏"),
                w("sorry", "maaf", "😔"), w("please", "tolong", "🙂"),
                w("yes", "ya", "👍"), w("no", "tidak", "👎"),
                w("excuse me", "permisi", "✋"), w("goodbye", "selamat tinggal", "🚪"),
            ),
            listOf(
                s("Hello, my name is Webby.", "Halo, namaku Webby."),
                s("How are you?", "Apa kabar?"),
                s("I am fine, thank you.", "Aku baik, terima kasih."),
                s("Nice to meet you.", "Senang bertemu denganmu."),
                s("See you tomorrow.", "Sampai jumpa besok."),
            ),
        ),
        Topic(
            "time", "Days & Time", "Hari & Waktu", 0xFFE1E5FF,
            listOf(
                w("Monday", "Senin", "Mon"), w("Tuesday", "Selasa", "Tue"), w("Wednesday", "Rabu", "Wed"),
                w("Thursday", "Kamis", "Thu"), w("Friday", "Jumat", "Fri"), w("Saturday", "Sabtu", "Sat"),
                w("Sunday", "Minggu", "Sun"), w("morning", "pagi", "🌅"), w("night", "malam", "🌃"),
                w("clock", "jam", "🕒"),
            ),
            listOf(
                s("Today is Monday.", "Hari ini hari Senin."),
                s("I go to school in the morning.", "Aku pergi ke sekolah pada pagi hari."),
                s("We play on Sunday.", "Kami bermain pada hari Minggu."),
                s("It is seven o'clock.", "Sekarang jam tujuh."),
                s("Good night, see you tomorrow.", "Selamat malam, sampai jumpa besok."),
            ),
        ),
        Topic(
            "places", "Places", "Tempat", 0xFFFFE7CC,
            listOf(
                w("hospital", "rumah sakit", "🏥"), w("bank", "bank", "🏦"), w("hotel", "hotel", "🏨"),
                w("shop", "toko", "🏪"), w("beach", "pantai", "🏖️"), w("castle", "istana", "🏰"),
                w("stadium", "stadion", "🏟️"), w("factory", "pabrik", "🏭"), w("office", "kantor", "🏢"),
                w("tent", "tenda", "⛺"), w("city", "kota", "🏙️"), w("island", "pulau", "🏝️"),
            ),
            listOf(
                s("The doctor works at the hospital.", "Dokter bekerja di rumah sakit."),
                s("We swim at the beach.", "Kami berenang di pantai."),
                s("My father goes to the office.", "Ayahku pergi ke kantor."),
                s("I buy milk at the shop.", "Aku membeli susu di toko."),
                s("We sleep in a tent.", "Kami tidur di dalam tenda."),
            ),
        ),
        Topic(
            "jobs", "Jobs", "Pekerjaan", 0xFFDDEBFF,
            listOf(
                w("doctor", "dokter", "👨‍⚕️"), w("teacher", "guru", "👩‍🏫"), w("farmer", "petani", "👨‍🌾"),
                w("cook", "juru masak", "👨‍🍳"), w("police", "polisi", "👮"), w("firefighter", "pemadam kebakaran", "👨‍🚒"),
                w("pilot", "pilot", "👨‍✈️"), w("singer", "penyanyi", "👩‍🎤"), w("artist", "pelukis", "👩‍🎨"),
                w("builder", "tukang bangunan", "👷"), w("scientist", "ilmuwan", "👩‍🔬"), w("astronaut", "astronot", "👨‍🚀"),
            ),
            listOf(
                s("My mother is a teacher.", "Ibuku seorang guru."),
                s("The doctor is kind.", "Dokternya baik hati."),
                s("I want to be a pilot.", "Aku ingin menjadi pilot."),
                s("The farmer has a cow.", "Petani itu punya seekor sapi."),
                s("The cook makes soup.", "Juru masak membuat sup."),
            ),
        ),
    )
}
