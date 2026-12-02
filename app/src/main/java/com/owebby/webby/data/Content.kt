package com.owebby.webby.data

/**
 * Seluruh materi belajar Webby (offline, tertanam di app).
 *
 * pic    = emoji atau teks pendek (angka) yang ditampilkan sebagai gambar.
 * swatch = kalau diisi, gambar ditampilkan sebagai lingkaran warna (topik Colors),
 *          karena emoji lingkaran warna belum ada di Android lama.
 * Emoji dibatasi ke Unicode ≤ 9 supaya tampil di Android 7+.
 */
data class Word(
    val en: String,
    val id: String,
    val pic: String,
    val swatch: Long? = null,
    /** Kalimat yang dibacakan di Kartu Kata (mis. "A. A is for apple."). Default: [en]. */
    val say: String? = null,
    /** Gambar petunjuk kecil di Kartu Kata (mis. 🍎 untuk huruf A). */
    val hint: String? = null,
) {
    val speech: String get() = say ?: en

    /** Kunci unik untuk statistik kata ("orange" warna ≠ "orange" buah). */
    val key: String get() = "$en|${swatch ?: pic}"
}

data class Sentence(val en: String, val id: String) {
    /** Potongan kata untuk Susun Kalimat (tanda baca akhir dibuang). */
    val tokens: List<String>
        get() = en.trimEnd('.', '!', '?').split(" ").filter { it.isNotBlank() }
}

data class Topic(
    val key: String,
    val en: String,
    val id: String,
    val color: Long,
    val words: List<Word>,
    val sentences: List<Sentence>,
    /** Topik huruf (ABC): kegiatan dibatasi ke Kartu Kata & Dengar-Pilih. */
    val isAbc: Boolean = false,
) {
    /** Kata yang cocok untuk Eja Kata: hanya huruf. */
    fun spellable(maxLen: Int): List<Word> =
        words.filter { w -> w.en.all { it.isLetter() } && w.en.length <= maxLen }
}

object Content {

    private fun w(en: String, id: String, pic: String) = Word(en, id, pic)
    private fun c(en: String, id: String, color: Long) = Word(en, id, "", color)
    private fun s(en: String, id: String) = Sentence(en, id)

    /** Urutan = urutan Peta Petualangan. */
    val topics: List<Topic> by lazy { listOf(ContentMore.abc) + core + ContentMore.extra }

    private val core: List<Topic> = listOf(
        Topic(
            "animals", "Animals", "Hewan", 0xFFFFE0B2,
            listOf(
                w("cat", "kucing", "🐱"), w("dog", "anjing", "🐶"), w("bird", "burung", "🐦"),
                w("fish", "ikan", "🐟"), w("rabbit", "kelinci", "🐰"), w("cow", "sapi", "🐮"),
                w("horse", "kuda", "🐴"), w("monkey", "monyet", "🐵"), w("elephant", "gajah", "🐘"),
                w("lion", "singa", "🦁"), w("duck", "bebek", "🦆"), w("frog", "katak", "🐸"),
            ),
            listOf(
                s("The cat is sleeping.", "Kucingnya sedang tidur."),
                s("I have a dog.", "Aku punya seekor anjing."),
                s("The bird can fly.", "Burung itu bisa terbang."),
                s("Fish live in water.", "Ikan hidup di air."),
                s("The elephant is big.", "Gajah itu besar."),
            ),
        ),
        Topic(
            "colors", "Colors", "Warna", 0xFFF8BBD0,
            listOf(
                c("red", "merah", 0xFFE53935), c("blue", "biru", 0xFF1E88E5),
                c("yellow", "kuning", 0xFFFDD835), c("green", "hijau", 0xFF43A047),
                c("orange", "oranye", 0xFFFB8C00), c("purple", "ungu", 0xFF8E24AA),
                c("pink", "merah muda", 0xFFF06292), c("black", "hitam", 0xFF212121),
                c("white", "putih", 0xFFFFFFFF), c("brown", "cokelat", 0xFF795548),
                c("gray", "abu-abu", 0xFF9E9E9E),
            ),
            listOf(
                s("The sky is blue.", "Langitnya biru."),
                s("I like the color red.", "Aku suka warna merah."),
                s("The grass is green.", "Rumputnya hijau."),
                s("My bag is pink.", "Tasku merah muda."),
                s("The banana is yellow.", "Pisangnya kuning."),
            ),
        ),
        Topic(
            "numbers", "Numbers", "Angka", 0xFFC5CAE9,
            listOf(
                w("one", "satu", "1"), w("two", "dua", "2"), w("three", "tiga", "3"),
                w("four", "empat", "4"), w("five", "lima", "5"), w("six", "enam", "6"),
                w("seven", "tujuh", "7"), w("eight", "delapan", "8"), w("nine", "sembilan", "9"),
                w("ten", "sepuluh", "10"), w("eleven", "sebelas", "11"), w("twelve", "dua belas", "12"),
            ),
            listOf(
                s("I have two hands.", "Aku punya dua tangan."),
                s("She is seven years old.", "Dia berumur tujuh tahun."),
                s("There are three cats.", "Ada tiga ekor kucing."),
                s("I can count to ten.", "Aku bisa berhitung sampai sepuluh."),
                s("We have one sun.", "Kita punya satu matahari."),
            ),
        ),
        Topic(
            "fruits", "Fruits", "Buah", 0xFFFFCDD2,
            listOf(
                w("apple", "apel", "🍎"), w("banana", "pisang", "🍌"), w("orange", "jeruk", "🍊"),
                w("grapes", "anggur", "🍇"), w("strawberry", "stroberi", "🍓"), w("watermelon", "semangka", "🍉"),
                w("pineapple", "nanas", "🍍"), w("lemon", "lemon", "🍋"), w("cherry", "ceri", "🍒"),
                w("pear", "pir", "🍐"), w("peach", "persik", "🍑"), w("melon", "melon", "🍈"),
            ),
            listOf(
                s("I like apples.", "Aku suka apel."),
                s("The banana is sweet.", "Pisangnya manis."),
                s("Lemons are sour.", "Lemon itu asam."),
                s("I eat an orange.", "Aku makan sebuah jeruk."),
                s("Grapes are small.", "Anggur itu kecil."),
            ),
        ),
        Topic(
            "food", "Food & Drinks", "Makanan & Minuman", 0xFFFFF9C4,
            listOf(
                w("bread", "roti", "🍞"), w("rice", "nasi", "🍚"), w("egg", "telur", "🥚"),
                w("milk", "susu", "🥛"), w("water", "air", "💧"), w("cake", "kue", "🍰"),
                w("cookie", "biskuit", "🍪"), w("pizza", "pizza", "🍕"), w("candy", "permen", "🍬"),
                w("soup", "sup", "🍲"), w("tea", "teh", "🍵"), w("chocolate", "cokelat", "🍫"),
            ),
            listOf(
                s("I drink milk every day.", "Aku minum susu setiap hari."),
                s("The cake is delicious.", "Kuenya enak."),
                s("I eat rice for lunch.", "Aku makan nasi untuk makan siang."),
                s("The soup is hot.", "Supnya panas."),
                s("Can I have some water?", "Boleh aku minta air?"),
            ),
        ),
        Topic(
            "body", "My Body", "Tubuhku", 0xFFFFE0E0,
            listOf(
                w("face", "wajah", "😀"), w("eye", "mata", "👁️"), w("ear", "telinga", "👂"),
                w("nose", "hidung", "👃"), w("mouth", "mulut", "👄"), w("tongue", "lidah", "👅"),
                w("hand", "tangan", "✋"), w("finger", "jari", "👆"), w("arm", "lengan", "💪"),
                w("heart", "jantung", "❤️"), w("feet", "kaki", "👣"),
            ),
            listOf(
                s("I have two eyes.", "Aku punya dua mata."),
                s("I wash my hands.", "Aku mencuci tanganku."),
                s("I listen with my ears.", "Aku mendengar dengan telingaku."),
                s("My nose is small.", "Hidungku kecil."),
                s("I brush my teeth.", "Aku menggosok gigiku."),
            ),
        ),
        Topic(
            "family", "Family", "Keluarga", 0xFFD1C4E9,
            listOf(
                w("mother", "ibu", "👩"), w("father", "ayah", "👨"), w("baby", "bayi", "👶"),
                w("brother", "saudara laki-laki", "👦"), w("sister", "saudara perempuan", "👧"),
                w("grandma", "nenek", "👵"), w("grandpa", "kakek", "👴"), w("family", "keluarga", "👪"),
            ),
            listOf(
                s("This is my mother.", "Ini ibuku."),
                s("My father is tall.", "Ayahku tinggi."),
                s("I love my family.", "Aku sayang keluargaku."),
                s("The baby is sleeping.", "Bayinya sedang tidur."),
                s("My grandma tells stories.", "Nenekku suka bercerita."),
            ),
        ),
        Topic(
            "home", "My Home", "Rumahku", 0xFFDCEDC8,
            listOf(
                w("house", "rumah", "🏠"), w("door", "pintu", "🚪"), w("bed", "tempat tidur", "🛏️"),
                w("key", "kunci", "🔑"), w("light", "lampu", "💡"), w("bath", "bak mandi", "🛁"),
                w("toilet", "toilet", "🚽"), w("clock", "jam", "⏰"), w("television", "televisi", "📺"),
                w("phone", "telepon", "📱"), w("sofa", "sofa", "🛋️"), w("umbrella", "payung", "☂️"),
            ),
            listOf(
                s("I sleep in my bed.", "Aku tidur di tempat tidurku."),
                s("Please open the door.", "Tolong buka pintunya."),
                s("The clock is on the wall.", "Jamnya ada di dinding."),
                s("I watch TV at home.", "Aku menonton TV di rumah."),
                s("Turn on the light.", "Nyalakan lampunya."),
            ),
        ),
        Topic(
            "school", "School", "Sekolah", 0xFFB3E5FC,
            listOf(
                w("book", "buku", "📚"), w("pencil", "pensil", "✏️"), w("pen", "pulpen", "🖊️"),
                w("bag", "tas", "🎒"), w("scissors", "gunting", "✂️"), w("ruler", "penggaris", "📏"),
                w("school", "sekolah", "🏫"), w("paint", "cat", "🎨"), w("computer", "komputer", "💻"),
                w("paper", "kertas", "📄"), w("crayon", "krayon", "🖍️"),
            ),
            listOf(
                s("I go to school.", "Aku pergi ke sekolah."),
                s("I write with a pencil.", "Aku menulis dengan pensil."),
                s("Open your book.", "Buka bukumu."),
                s("My bag is heavy.", "Tasku berat."),
                s("I like to paint.", "Aku suka melukis."),
            ),
        ),
        Topic(
            "clothes", "Clothes", "Pakaian", 0xFFB2DFDB,
            listOf(
                w("shirt", "kemeja", "👕"), w("pants", "celana", "👖"), w("dress", "gaun", "👗"),
                w("hat", "topi", "👒"), w("shoe", "sepatu", "👟"), w("boot", "sepatu bot", "👢"),
                w("sandal", "sandal", "👡"), w("glasses", "kacamata", "👓"), w("tie", "dasi", "👔"),
                w("crown", "mahkota", "👑"), w("ring", "cincin", "💍"),
            ),
            listOf(
                s("I wear a hat.", "Aku memakai topi."),
                s("My shoes are new.", "Sepatuku baru."),
                s("She has a red dress.", "Dia punya gaun merah."),
                s("Put on your shirt.", "Pakai kemejamu."),
                s("He wears glasses.", "Dia memakai kacamata."),
            ),
        ),
        Topic(
            "transport", "Transport", "Kendaraan", 0xFFBBDEFB,
            listOf(
                w("car", "mobil", "🚗"), w("bus", "bus", "🚌"), w("train", "kereta", "🚆"),
                w("plane", "pesawat", "✈️"), w("boat", "perahu", "⛵"), w("bike", "sepeda", "🚲"),
                w("truck", "truk", "🚚"), w("ship", "kapal", "🚢"), w("rocket", "roket", "🚀"),
                w("taxi", "taksi", "🚕"), w("motorcycle", "motor", "🏍️"), w("helicopter", "helikopter", "🚁"),
            ),
            listOf(
                s("I go to school by bus.", "Aku pergi ke sekolah naik bus."),
                s("The plane is in the sky.", "Pesawatnya ada di langit."),
                s("I ride my bike.", "Aku naik sepedaku."),
                s("The train is fast.", "Keretanya cepat."),
                s("The boat is on the sea.", "Perahunya ada di laut."),
            ),
        ),
        Topic(
            "actions", "Actions", "Kegiatan", 0xFFFFECB3,
            listOf(
                w("run", "berlari", "🏃"), w("walk", "berjalan", "🚶"), w("swim", "berenang", "🏊"),
                w("eat", "makan", "🍽️"), w("drink", "minum", "🥛"), w("sleep", "tidur", "😴"),
                w("read", "membaca", "📖"), w("write", "menulis", "✍️"), w("sing", "bernyanyi", "🎤"),
                w("dance", "menari", "💃"), w("cry", "menangis", "😢"), w("laugh", "tertawa", "😂"),
            ),
            listOf(
                s("I can swim.", "Aku bisa berenang."),
                s("We sing a song.", "Kami menyanyikan sebuah lagu."),
                s("The baby is crying.", "Bayinya sedang menangis."),
                s("I read a book.", "Aku membaca buku."),
                s("Let's dance together.", "Ayo menari bersama."),
            ),
        ),
        Topic(
            "nature", "Nature", "Alam", 0xFFC8E6C9,
            listOf(
                w("sun", "matahari", "☀️"), w("moon", "bulan", "🌙"), w("star", "bintang", "⭐"),
                w("cloud", "awan", "☁️"), w("rain", "hujan", "🌧️"), w("snow", "salju", "❄️"),
                w("rainbow", "pelangi", "🌈"), w("tree", "pohon", "🌳"), w("flower", "bunga", "🌸"),
                w("leaf", "daun", "🍃"), w("mountain", "gunung", "⛰️"), w("sea", "laut", "🌊"),
            ),
            listOf(
                s("The sun is hot.", "Mataharinya panas."),
                s("I see a rainbow.", "Aku melihat pelangi."),
                s("The flower is beautiful.", "Bunganya cantik."),
                s("It is raining today.", "Hari ini hujan."),
                s("The moon is bright.", "Bulannya terang."),
            ),
        ),
    )

    fun topic(key: String): Topic = topics.first { it.key == key }

    private val byKey: Map<String, Word> by lazy { topics.flatMap { it.words }.associateBy { it.key } }
    fun wordByKey(key: String): Word? = byKey[key]

    /** Hadiah stiker: 1 stiker tiap [STARS_PER_STICKER] bintang (gambar stiker ada di ui/WebbyIcons.kt). */
    const val STARS_PER_STICKER = 5
    const val STICKER_COUNT = 30

    /** Avatar anak: emoji hewan lucu (pilihan Noisy). */
    val avatars: List<String> = listOf("🦊", "🐼", "🐯", "🐰", "🐨", "🦁", "🐸", "🐵", "🦄", "🐧")

    /** Profil yang dibuat di build #3 menyimpan indeks warna ("0".."7") -> dipetakan ke hewan. */
    fun avatarOf(stored: String): String = stored.toIntOrNull()?.let { avatars[it % avatars.size] } ?: stored

    val praise = listOf("Great job!", "Well done!", "Awesome!", "You got it!", "Super!", "Excellent!")
    val tryAgain = listOf("Try again!", "Oops, try again!", "Almost! Try again!")
}
