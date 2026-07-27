/* ***********************************************************
Adı Soyadı: Oğulcan Karataş
Öğrenci numarası: 262384025
************************************************************* */
package com.example.quizup.Activity

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.quizup.Domain.QuestionModel
import com.example.quizup.R
import com.example.quizup.databinding.ActivityMainBinding
import java.util.ArrayList

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    // avatarId sayısına göre drawable resource ID döndüren fonksiyon
    private fun getDrawableByAvatarId(avatarId: Int): Int {
        return when (avatarId) {
            1 -> R.drawable.person1_1
            2 -> R.drawable.person1_2
            3 -> R.drawable.person1_3
            4 -> R.drawable.person1_4
            5 -> R.drawable.person1_5
            6 -> R.drawable.person1_6
            7 -> R.drawable.person1_7
            8 -> R.drawable.person1_8
            9 -> R.drawable.person1_9
            10 -> R.drawable.person1_10
            else -> R.drawable.icon_account_circle
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Kenar uyumluluğu için sistem çubuklarına padding ekle
        enableEdgeToEdge()
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // SharedPreferences'ten kullanıcı bilgilerini al
        val sharedPref = getSharedPreferences("quiz_pref", MODE_PRIVATE)
        val username = sharedPref.getString("username", "Kullanıcı")
        val avatarIdNum = sharedPref.getInt("avatarId", -1)
        val score = sharedPref.getLong("score", 0L)

        // avatarId sayısal değeri drawable ID'ye çevir
        val avatarDrawableId = getDrawableByAvatarId(avatarIdNum)

        // Kullanıcı bilgilerini arayüze yerleştir
        binding.textView.text = "Merhaba, $username!"
        binding.pic.setImageResource(avatarDrawableId)
        binding.textView2.text = "$score"

        // Alt menü (bottom navigation) kontrolü
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_Home -> true // Zaten buradayız
                R.id.nav_Board -> {
                    val intent = Intent(this@MainActivity, LeaderActivity::class.java)
                    startActivity(intent)
                    true
                }
                else -> false
            }
        }

        // Oyun modları ve kategori butonlarının işlevleri
        binding.apply {
            //reklam olan buton ayarlaması
            textView12.setOnClickListener {
                val allQuestions = questionList()
                val randomQuestions = allQuestions.shuffled().take(10)
                val intent = Intent(this@MainActivity, QuestionActivity::class.java)
                intent.putParcelableArrayListExtra("list", ArrayList(randomQuestions))
                intent.putExtra("game_mode", "Single")
                intent.putExtra("show_timer", true)
                intent.putExtra("mode_name", "Tek Oyunculu Mod")
                startActivity(intent)
            }
            //serbest mod butonu ayarlaması
            SerbestBtn.setOnClickListener {
                val allQuestions = questionList()
                val randomQuestions = allQuestions.shuffled().take(10)
                val intent = Intent(this@MainActivity, QuestionActivity::class.java)
                intent.putParcelableArrayListExtra("list", ArrayList(randomQuestions))
                intent.putExtra("show_timer", false)
                intent.putExtra("is_free_mode", true)
                intent.putExtra("mode_name", "Serbest Mod")
                startActivity(intent)
            }
            //tek oyunculu mod butonu ayarlaması
            singleBtn.setOnClickListener {
                val allQuestions = questionList()
                val randomQuestions = allQuestions.shuffled().take(10)
                val intent = Intent(this@MainActivity, QuestionActivity::class.java)
                intent.putParcelableArrayListExtra("list", ArrayList(randomQuestions))
                intent.putExtra("show_timer", true)
                intent.putExtra("game_mode", "Single")
                intent.putExtra("mode_name", "Tek Oyunculu Mod")
                startActivity(intent)
            }
            //çok oyunculu buton ayarlaması
            multiplayerBtn.setOnClickListener {
                Toast.makeText(this@MainActivity, "Çok Yakında", Toast.LENGTH_SHORT).show()
            }
            //kategori-bilim butonu
            cScience.setOnClickListener {
                val filtered = questionList()
                    .filter { it.category.equals("Science", ignoreCase = true) }
                    .shuffled()
                    .take(10)
                val intent = Intent(this@MainActivity, QuestionActivity::class.java)
                intent.putParcelableArrayListExtra("list", ArrayList(filtered))
                intent.putExtra("mode_name", "Kategori / Bilim")
                startActivity(intent)
            }
            //kategori teknoloji butonu
            cTechnology.setOnClickListener {
                val filtered = questionList()
                    .filter { it.category.equals("Technology", ignoreCase = true) }
                    .shuffled()
                    .take(10)
                val intent = Intent(this@MainActivity, QuestionActivity::class.java)
                intent.putParcelableArrayListExtra("list", ArrayList(filtered))
                intent.putExtra("mode_name", "Kategori / Teknoloji")
                startActivity(intent)
            }
            //kategori tarih butonu
            cHistory.setOnClickListener {
                val filtered = questionList()
                    .filter { it.category.equals("History", ignoreCase = true) }
                    .shuffled()
                    .take(10)
                val intent = Intent(this@MainActivity, QuestionActivity::class.java)
                intent.putParcelableArrayListExtra("list", ArrayList(filtered))
                intent.putExtra("mode_name", "Kategori / Tarih")
                startActivity(intent)
            }
            //kategori spor butonu
            cSport.setOnClickListener {
                val filtered = questionList()
                    .filter { it.category.equals("Sport", ignoreCase = true) }
                    .shuffled()
                    .take(10)
                val intent = Intent(this@MainActivity, QuestionActivity::class.java)
                intent.putParcelableArrayListExtra("list", ArrayList(filtered))
                intent.putExtra("mode_name", "Kategori / Spor")
                startActivity(intent)
            }
            //kategori film ve tv butonu
            cFilmTV.setOnClickListener {
                val filtered = questionList()
                    .filter { it.category.equals("Film & TV", ignoreCase = true) }
                    .shuffled()
                    .take(10)
                val intent = Intent(this@MainActivity, QuestionActivity::class.java)
                intent.putParcelableArrayListExtra("list", ArrayList(filtered))
                intent.putExtra("mode_name", "Kategori / Film & TV")
                startActivity(intent)
            }
            //kategori sanat butonu
            cArt.setOnClickListener {
                val filtered = questionList()
                    .filter { it.category.equals("Art", ignoreCase = true) }
                    .shuffled()
                    .take(10)
                val intent = Intent(this@MainActivity, QuestionActivity::class.java)
                intent.putParcelableArrayListExtra("list", ArrayList(filtered))
                intent.putExtra("mode_name", "Kategori / Sanat")
                startActivity(intent)
            }
        }
    }
 //en üstte skoru gösteren textviewin ayarlanması
    override fun onResume() {
        super.onResume()
        val sharedPref = getSharedPreferences("quiz_pref", MODE_PRIVATE)
        val score = sharedPref.getLong("score", 0L)
        binding.textView2.text = "$score"
    }
}



// Soru listesini döndüren fonksiyon
private fun questionList(): List<QuestionModel> {
    // Mutable liste tanımlanıyor
        val question = mutableListOf<QuestionModel>()
    //  Soru - Bilim kategorisi
        question.add(
            QuestionModel(
                1,           // Her soruya özel benzersiz kimlik
                "Güneş sistemindeki en büyük gezegen hangisidir?",   // Soru metni
                "Dünya",
                "Mars",                       // Şıklar
                "Neptün",
                "Jüpiter",
                "d",                  // Doğru cevabın şıkkı (küçük harf!)
                 5,                         // Bu sorudan kazanılacak puan
                 "q_1",                   // Soruya ait referans/id (örneğin görsel id’si vs.)
                null,                // İlgili görsel varsa eklenebilir, yoksa null
                 "Science"               // Soru kategorisi
            )
        )

          //Soru - Tarih  kategorisi
        question.add(
            QuestionModel(
                2,
                "Yüzölçümü bakımından dünyanın en büyük ülkesi hangisidir?",
                "Rusya",
                "Kanada",
                "Amerika Birleşik Devletleri",
                "Çin",
                "a",
                5,
                "q_2",
                null,
                "History"
            )
        )
        question.add(
            QuestionModel(
                3,
                "Aşağıdaki maddelerden hangisi tıpta kanser tedavisinde kullanılan bir maddedir?",
                "Peynir",
                "Limon Suyu",
                "Kenevir",
                "Paspalum",
                "c",
                5,
                "q_3",
                null,
                "Science"
            )
        )
        question.add(
            QuestionModel(
                4,
                "Dünya'nın Güneş Sistemi'ndeki uydularından hangisinin atmosferi vardır?",
                "Ay",
                "Phobos (Mars'ın uydusu)",
                "Venüs'ün uydusu",
                "Hiçbiri",
                "d",
                5,
                "q_4",
                null,
                "Science"
            )
        )
        question.add(
            QuestionModel(
                5,
                "Atom numarası 6 olan kimyasal elementin sembolü aşağıdakilerden hangisidir?",
                "O",
                "H",
                "C",
                "N",
                "c",
                5,
                "q_5",
                null,
                "Science"
            )
        )
        question.add(
            QuestionModel(
                6,
                "Bugünkü haliyle tiyatronun mucidi olarak kim kabul edilir?",
                "Shakespeare",
                "Arthur Miller",
                "Ashkouri",
                "Antik Yunanlılar",
                "d",
                5,
                "q_6",
                null,
                "History"
            )
        )
        question.add(
            QuestionModel(
                7,
                "Dünyanın en büyük okyanusu hangisidir?",
                "Pasifik Okyanusu",
                "Atlantik Okyanusu",
                "Hint Okyanusu",
                "Arktik Okyanusu",
                "a",
                5,
                "q_7",
                null,
                "History"
            )
        )
        question.add(
            QuestionModel(
                8,
                "Aşağıdakilerden hangileri dünyada en çok inanılan dinler arasındadır?",
                "İslam, Hristiyanlık, Yahudilik",
                "Budizm, Hinduizm, Sihizm",
                "Zerdüştlük, Brahmanizm, Yezdanizm",
                "Taoizm, Şintoizm, Konfüçyüsçülük",
                "a",
                5,
                "q_8",
                null,
                "Science"
            )
        )
        question.add(
            QuestionModel(
                9,
                "En fazla bağımsız ülkenin bulunduğu kıta hangisidir?",
                "Asya",
                "Avrupa",
                "Afrika",
                "Amerikalar",
                "c",
                5,
                "q_9",
                null,
                "History"
            )
        )
        question.add(
            QuestionModel(
                10,
                "Ortalama derinliği en fazla olan okyanus hangisidir?",
                "Pasifik Okyanusu",
                "Atlantik Okyanusu",
                "Hint Okyanusu",
                "Güney Okyanusu",
                "d",
                5,
                "q_10",
                null,
                "History"
            )
        )
    //Soru - Spor  kategorisi
        question.add(
            QuestionModel(
                11,
                "Bir beyzbol takımında kaç oyuncu bulunur ?",
                "9",
                "7",
                "6",
                "4",
                "a",
                5,
                "q_11",
                null,
                "Sport"
            )
        )
        question.add(
            QuestionModel(
                12,
                "Voleybolda her takım sahada kaç oyuncu bulundurabilir ?",
                "9",
                "6",
                "7",
                "5",
                "b",
                5,
                "q_12",
                null,
                "Sport"
            )
        )
        question.add(
            QuestionModel(
                13,
                " Türkiye'nin ilk kadın rallicisi kimdir ?",
                "Samiye Cahid Morkaya",
                "Simin Bıçakcıoğlu",
                "Burcu Çetinkaya",
                "Buse Kaya",
                "a",
                5,
                "q_13",
                null,
                "Sport"
            )
        )
        question.add(
            QuestionModel(
                14,
                "Cep Herkülü olarak da tanınan Türk haltercimizin adı nedir?",
                "Sedat Artuç",
                "Nuray Güngör",
                "Simin Bıçakcıoğlu",
                "Naim Süleymanoğlu",
                "d",
                5,
                "q_14",
                null,
                "Sport"
            )
        )
        question.add(
            QuestionModel(
                15,
                "Olimpiyat halkalarında kırmızı renk hangisini temsil eder ?",
                "Avrupa",
                "Afrika",
                "Amerika",
                "Asya",
                "c",
                5,
                "q_15",
                null,
                "Sport"
            )
        )
        question.add(
            QuestionModel(
                16,
                "Dünya Kupası'nı ilk kazanan ülke hangisidir?",
                "Arjantin",
                "Almanya",
                "Uruguay",
                "Türkiye",
                "c",
                5,
                "q_16",
                null,
                "Sport"
            )
        )
        question.add(
            QuestionModel(
                17,
                "Hentbol kaç kişiyle oynanır?",
                "11",
                "7",
                "8",
                "9",
                "b",
                5,
                "q_17",
                null,
                "Sport"
            )
        )
        question.add(
            QuestionModel(
                18,
                "Dünya Tekvando Şampiyon'luğunu iki kez kazanmış olan kadın sporcumuz kimdir?",
                "İlke Özyüksel",
                "Nur Tatar Askari",
                "İrem Yaman",
                "Berfu Yılmaz",
                "c",
                5,
                "q_18",
                null,
                "Sport"
            )
        )
        question.add(
            QuestionModel(
                20,
                "Bu vuruşlardan hangisi hem futbol hem de teniste geçerlidir?",
                "Smaç",
                "Trivela",
                "Vole",
                "Serbest atış",
                "c",
                5,
                "q_20",
                null,
                "Sport"
            )
        )
        question.add(
            QuestionModel(
                19,
                "Türk ekranlarında ilk kez yayınlanan yaz olimpiyatları hangisidir ?",
                "1976 Montreal",
                "1964 Tokyo",
                "1972 Münih",
                "1956 Çin",
                "c",
                5,
                "q_19",
                null,
                "Sport"
            )
        )

    //Soru - Sanat  kategorisi
        question.add(
            QuestionModel(
                21,
                "Belleğin Azmi tablosunu hangi ünlü ressam çizmiştir ?",
                "Pablo Picasso",
                "Salvador Dalí",
                "Vincent van Gogh",
                "Frida Kahlo",
                "b",
                5,
                "q_21",
                null,
                "Art"
            )
        )
        question.add(
            QuestionModel(
                22,
                "Gece Kuşları” adlı tablo hangi ressama aittir ?",
                "Edward Hopper",
                "Gustav Klimt",
                "Edvard Munch",
                "Caravaggio",
                "a",
                5,
                "q_22",
                null,
                "Art"
            )
        )
        question.add(
            QuestionModel(
                23,
                "Kübizm sanat akımı hangisine tepki olarak doğmuştur?",
                "Sembolizm",
                "Sürrealizm",
                "Realizm",
                "Empresyonizm",
                "d",
                5,
                "q_23",
                null,
                "Art"
            )
        )
        question.add(
            QuestionModel(
                24,
                "1973 senesinde hayatını kaybeden dünyaca ünlü ressam Picasso hangi ülkenin vatandaşıydı?",
                "İspanya",
                "Norveç",
                "Almanya",
                "Fransa",
                "a",
                5,
                "q_24",
                null,
                "Art"
            )
        )
        question.add(
            QuestionModel(
                25,
                "Venüs'ün Doğuşu adlı tablo hangi dünyaca ünlü ressama aittir?",
                "Paul Cezanne",
                "Sandro Botticelli",
                "Vincent Van Gogh",
                "Claude Monet",
                "b",
                5,
                "q_25",
                null,
                "Art"
            )
        )
        question.add(
            QuestionModel(
                26,
                "The Lovers adlı tablo hangi ressama aittir?",
                "Rembrandt van Rijn",
                "Grant Wood",
                "René Magritte",
                "Leonardo Da Vinci",
                "c",
                5,
                "q_26",
                null,
                "Art"
            )
        )
        question.add(
            QuestionModel(
                27,
                "Bedenini bilimsel araştırmalara, kafatasını ise “Hamlet” oyununda kullanılmak üzere bağışlayan besteci kimdir?",
                "Beethoven",
                "Çaykovski",
                "Bach",
                "Mozart",
                "b",
                5,
                "q_27",
                null,
                "Art"
            )
        )
        question.add(
            QuestionModel(
                28,
                "Antik ve Orta Çağ yüksek eğitiminin temeli olan 7 özgür sanattan biri hangisidir?",
                "Gökbilim",
                "Anatomi",
                "Politika",
                "Metafizik",
                "a",
                5,
                "q_28",
                null,
                "Art"
            )
        )
        question.add(
            QuestionModel(
                29,
                "James Cameron, yazdığı hangi filmin senaryosu 1 Dolar'a satmıştır?",
                "Titanic",
                "Avatar",
                "Terminatör",
                "Avengers",
                "c",
                5,
                "q_29",
                null,
                "Art"
            )
        )
        question.add(
            QuestionModel(
                30,
                "Ajda Pekkan kaç yılında Eurovision'a katılmıştır?",
                "1970",
                "1960",
                "1980",
                "1990",
                "c",
                5,
                "q_30",
                null,
                "Art"
            )
        )
        question.add(
            QuestionModel(
                31,
                "Einstein'ın özel görelilik teorisine göre, zamanın yavaşlaması hangi durumda gözlemlenir?",
                "Yüksek hızda hareket eden cisimlerde",
                "Yüksek sıcaklıktaki ortamlarda",
                "Yüksek basınç altında",
                "Yüksek manyetik alanda",
                "a",
                5,
                "q_31",
                null,
                "Science"
            )
        )

        question.add(QuestionModel(
            32,
            "DNA'nın çift sarmal yapısını ilk kez kimler önermiştir?",
            "Watson ve Crick",
            "Curie ve Einstein",
            "Newton ve Darwin",
            "Bohr ve Heisenberg",
            "a",
            5,
            "q_32",
            null,
            "Science"))

        question.add(QuestionModel(
            33,
            "Su, 0°C'de hangi hallerde bulunabilir?",
            "Sadece sıvı",
            "Sadece katı",
            "Sıvı ve katı",
            "Sadece gaz",
            "c",
            5,
            "q_33",
            null,
            "Science"))

        question.add(QuestionModel(
            34,
            "Dünya'nın manyetik alanı hangi yapının hareketiyle oluşur?",
            "Yer kabuğunun hareketi",
            "Atmosferdeki rüzgarlar",
            "Dış çekirdekteki sıvı metal hareketi",
            "Okyanus akıntıları",
            "c",
            5,
            "q_34",
            null,
            "Science"))


        question.add(QuestionModel(
            35,
            "Aşağıdakilerden hangisi temel bir parçacıktır ve daha küçük bir yapısı yoktur?",
            "Proton",
            "Elektron",
            "Nötron",
            "Atom",
            "b",
            5,
            "q_35",
            null,
            "Science"))
        question.add(QuestionModel(
            36,
            "Yaklaşık olarak 3,26 ışık yılına karşılık gelen astronomi birimi nedir ?",
            "Parsel",
            "Makrometre",
            "Arksaniye",
            "Parsek" ,
            "d" ,
            5,
            "q_36",
            null,
            "Science"))

    //Soru - Teknoloji  kategorisi
        question.add(QuestionModel(
            37,
            "İlk programlanabilir bilgisayar hangisidir?",
            "ENIAC",
            "Z3",
            "UNIVAC",
            "Apple I",
            "b",
            5,
            "q_37",
            null,
            "Technology"))
        question.add(QuestionModel(
            38,
            "Dünya'nın en büyük arama motoru hangisidir?",
            "Yahoo",
            "Bing",
            "Google",
            "Yandex",
            "c",
            5,
            "q_38",
            null,
            "Technology"))
        question.add(QuestionModel(

            39,
            "Bill Gates hangi teknoloji şirketinin kurucusudur?",
            "Apple",
            "Amazon",
            "Google",
            "Microsoft",
            "d",
            5,
            "q_39",
            null,
            "Technology"))
        question.add(QuestionModel(
            40,
            "HTML neyin kısaltmasıdır?",
            "HighText Machine Language",
            "HyperText and Markup Language",
            "HyperText Markup Language",
            "None of the above",
            "c",
            5,
            "q_40",
            null,
            "Technology"))
        question.add(QuestionModel(
            41,
            "İlk cep telefonu hangi yılda piyasaya sürülmüştür?",
            "1973",
            "1983",
            "1990",
            "2000",
            "b",
            5,
            "q_41",
            null,
            "Technology"))
        question.add(QuestionModel(
            42,
            "Linux işletim sistemi kimin tarafından geliştirilmiştir?",
            "Linus Torvalds",
            "Richard Stallman",
            "Steve Wozniak",
            "Dennis Ritchie",
            "a",
            5,
            "q_42",
            null,
            "Technology"))
        question.add(QuestionModel(

            43,
            "QR kodlar ilk olarak hangi amaçla geliştirilmiştir?",
            "Web bağlantısı sağlamak",
            "Otomotiv parçalarını takip etmek",
            "Barkod yerine geçmek",
            "Kimlik doğrulamak",
            "b",
            5,
            "q_43",
            null,
            "Technology"))
        question.add(QuestionModel(
            44,
            "RAM bilgisayarda ne işe yarar?",
            "Kalıcı depolama",
            "Grafik işleme",
            "Geçici veri saklama",
            "İnternet bağlantısı sağlama",
            "c",
            5,
            "q_44",
            null,
            "Technology"))
        question.add(QuestionModel(
            45,
            "Bluetooth teknolojisi adını nereden alır?",
            "Bir bilim insanından",
            "Bir Viking kralından",
            "Bir uydu sisteminden",
            "Kurucu şirketin isminden",
            "b",
            5,
            "q_45",
            null,
            "Technology"))
        question.add(QuestionModel(
            46,
            "Hangi şirket ilk başarılı kişisel bilgisayarı (PC) üretmiştir?",
            "IBM",
            "Apple",
            "Dell",
            "Microsoft",
            "a",
            5,
            "q_46",
            null,
            "Technology"))

        question.add(QuestionModel(
            47,
            "Python programlama dili ne zaman geliştirilmiştir?",
            "1980",
            "1989",
            "1995",
            "2000",
            "b",
            5,
            "q_47",
            null,
            "Technology"))
        question.add(QuestionModel(
            48,
            "Aşağıdakilerden hangisi açık kaynaklı bir yazılımdır?",
            "Microsoft Word",
            "Adobe Photoshop",
            "Mozilla Firefox",
            "macOS",
            "c",
            5,
            "q_48",
            null,
            "Technology"))
        question.add(QuestionModel(
            49,
            "Yapay zekâ alanında kullanılan makine öğrenimi nedir?",
            "Yazılım lisans türü",
            "Veri sıkıştırma yöntemi",
            "Bilgisayarın verilerden öğrenerek karar alması",
            "Bilgisayar donanımının adı",
            "c",
            5,
            "q_49",
            null,
            "Technology"))
        question.add(QuestionModel(
            50,
            "Wi-Fi kısaltması nedir?",
            "Wireless Fidelity",
            "Wide Frequency",
            "Wireless Fiber",
            "Wide Field",
            "a",
            5,
            "q_50",
            null,
            "Technology"))
        question.add(QuestionModel(
            51,
            "Tesla şirketi hangi alanda öncüdür?",
            "Yazılım",
            "Elektrikli araçlar",
            "Sosyal medya",
            "Telekomünikasyon",
            "b",
            5,
            "q_51",
            null,
            "Technology"))

        question.add(QuestionModel(
            52, "Osmanlı Devleti'nin ilk padişahı kimdir?",
            "Orhan Gazi", "Yavuz Sultan Selim", "Osman Gazi", "Fatih Sultan Mehmet",
            "c", 5, "q_52", null, "History"
        ))

        question.add(QuestionModel(
            53, "Fransız İhtilali hangi yılda gerçekleşmiştir?",
            "1776", "1789", "1804", "1815",
            "b", 5, "q_53", null, "History"
        ))

        question.add(QuestionModel(
            54, "Türkiye Cumhuriyeti hangi yılda ilan edilmiştir?",
            "1920", "1921", "1922", "1923",
            "d", 5, "q_54", null, "History"
        ))

        question.add(QuestionModel(
            55, "2. Dünya Savaşı ne zaman başladı?",
            "1935", "1939", "1941", "1945",
            "b", 5, "q_55", null, "History"
        ))

        question.add(QuestionModel(
            56, "Magna Carta hangi ülke tarafından yayımlanmıştır?",
            "Fransa", "Almanya", "İngiltere", "İtalya",
            "c", 5, "q_56", null, "History"
        ))

        question.add(QuestionModel(
            57, "İstanbul hangi tarihte Osmanlı tarafından fethedildi?",
            "1451", "1453", "1461", "1471",
            "b", 5, "q_57", null, "History"
        ))

        question.add(QuestionModel(
            58, "Kurtuluş Savaşı'nın ilk cephesi hangisidir?",
            "Sakarya", "İnönü", "Doğu", "Güney",
            "c", 5, "q_58", null, "History"
        ))

        question.add(QuestionModel(
            59, "Atatürk’ün Samsun’a çıktığı tarih hangisidir?",
            "19 Mayıs 1919", "23 Nisan 1920", "30 Ağustos 1922", "10 Kasım 1938",
            "a", 5, "q_59", null, "History"
        ))

        question.add(QuestionModel(
            60, "Amerika Birleşik Devletleri hangi yıl bağımsızlığını ilan etmiştir?",
            "1776", "1789", "1800", "1812",
            "a", 5, "q_60", null, "History"
        ))

        question.add(QuestionModel(
            61, "Berlin Duvarı hangi yıl yıkılmıştır?",
            "1987", "1988", "1989", "1990",
            "c", 5, "q_61", null, "History"
        ))

        question.add(QuestionModel(
            62, "Malazgirt Meydan Muharebesi hangi tarihte olmuştur?",
            "1071", "1171", "1271", "1371",
            "a", 5, "q_62", null, "History"
        ))

        question.add(QuestionModel(
            63, "Türkiye'de çok partili hayata geçiş hangi yılda olmuştur?",
            "1923", "1938", "1946", "1950",
            "c", 5, "q_63", null, "History"
        ))

        question.add(QuestionModel(
            64, "Roma İmparatorluğu ne zaman ikiye ayrıldı?",
            "273", "286", "395", "410",
            "c", 5, "q_64", null, "History"
        ))

        question.add(QuestionModel(
            65, "Mustafa Kemal Atatürk hangi savaşla 'Anafartalar Kahramanı' unvanını almıştır?",
            "Sakarya Meydan Muharebesi", "Çanakkale Savaşı", "Trablusgarp Savaşı", "Büyük Taarruz",
            "b", 5, "q_65", null, "History"
        ))

        question.add(QuestionModel(
            66, "Moğol İmparatorluğu'nun kurucusu kimdir?",
            "Attila", "Timur", "Cengiz Han", "Kubilay Han",
            "c", 5, "q_66", null, "History"
        ))

       //Soru -Film $ TV  kategorisi
        question.add(QuestionModel(
            67, "İlk Oscar ödülleri hangi yılda dağıtılmıştır?",
            "1929", "1935", "1940", "1950",
            "a", 5, "q_67", null, "Film & TV"
        ))

        question.add(QuestionModel(
            68, "‘Game of Thrones’ dizisi hangi kitap serisinden uyarlanmıştır?",
            "The Wheel of Time", "The Witcher", "A Song of Ice and Fire", "The Hunger Games",
            "c", 5, "q_68", null, "Film & TV"
        ))

        question.add(QuestionModel(
            69, "Matrix filminde başrolü kim oynamıştır?",
            "Keanu Reeves", "Tom Cruise", "Leonardo DiCaprio", "Brad Pitt",
            "a", 5, "q_69", null, "Film & TV"
        ))

        question.add(QuestionModel(
            70, "En çok Oscar kazanan film hangisidir?",
            "Titanic", "Ben-Hur", "The Lord of the Rings: The Return of the King", "Avatar",
            "c", 5, "q_70", null, "Film & TV"
        ))

        question.add(QuestionModel(
            71, "Breaking Bad dizisinde ana karakter Walter White’ın mesleği nedir?",
            "Polis", "Kimya öğretmeni", "Avukat", "Doktor",
            "b", 5, "q_71", null, "Film & TV"
        ))

        question.add(QuestionModel(
            72, "‘Friends’ dizisinde Joey’nin tam adı nedir?",
            "Joey Tribbiani", "Joey Ross", "Joey Green", "Joey Geller",
            "a", 5, "q_72", null, "Film & TV"
        ))

        question.add(QuestionModel(
            73, "Star Wars evreninde Luke Skywalker’ın babası kimdir?",
            "Obi-Wan Kenobi", "Anakin Skywalker", "Yoda", "Han Solo",
            "b", 5, "q_73", null, "Film & TV"
        ))

        question.add(QuestionModel(
            74, "Oscar Ödülleri töreni genellikle hangi şehirde düzenlenir?",
            "New York", "Los Angeles", "Chicago", "San Francisco",
            "b", 5, "q_74", null, "Film & TV"
        ))

        question.add(QuestionModel(
            75, "The Simpsons dizisinde ailenin babasının adı nedir?",
            "Peter", "Homer", "Bart", "Ned",
            "b", 5, "q_75", null, "Film & TV"
        ))

        question.add(QuestionModel(
            76, "Hangi film, ‘I'll be back’ (Geri döneceğim) repliğiyle meşhurdur?",
            "Rambo", "The Terminator", "Die Hard", "Predator",
            "b", 5, "q_76", null, "Film & TV"
        ))

        question.add(QuestionModel(
            77, "‘Breaking Bad’ dizisinin yaratıcısı kimdir?",
            "Vince Gilligan", "David Chase", "Shonda Rhimes", "J.J. Abrams",
            "a", 5, "q_77", null, "Film & TV"
        ))

        question.add(QuestionModel(
            78, "En uzun süren dizi hangisidir?",
            "The Simpsons", "Law & Order", "Gunsmoke", "Friends",
            "a", 5, "q_78", null, "Film & TV"
        ))

        question.add(QuestionModel(
            79, "Oscar ödüllerinde ‘En İyi Yönetmen’ ödülünü kazanan ilk kadın kimdir?",
            "Kathryn Bigelow", "Sofia Coppola", "Greta Gerwig", "Ava DuVernay",
            "a", 5, "q_79", null, "Film & TV"
        ))

        question.add(QuestionModel(
            80, "‘Harry Potter’ serisinde Hogwarts Cadılık ve Büyücülük Okulu’nun müdürü kimdir?",
            "Severus Snape", "Albus Dumbledore", "Minerva McGonagall", "Rubeus Hagrid",
            "b", 5, "q_80", null, "Film & TV"
        ))

        question.add(QuestionModel(
            81, "Game of Thrones dizisinde ‘Winter is Coming’ hangi ailenin mottosudur?",
            "Lannister", "Targaryen", "Stark", "Baratheon",
            "c", 5, "q_81", null, "Film & TV"
        ))

        question.add(QuestionModel(
            82, "Mona Lisa tablosunun ressamı kimdir?",
            "Vincent van Gogh", "Pablo Picasso", "Leonardo da Vinci", "Claude Monet",
            "c", 5, "q_82", null, "Art"
        ))

        question.add(QuestionModel(
            83, "Yıldızlı Gece (Starry Night) tablosu kime aittir?",
            "Edvard Munch", "Vincent van Gogh", "Henri Matisse", "Salvador Dalí",
            "b", 5, "q_83", null, "Art"
        ))

        question.add(QuestionModel(
            84, "Guernica adlı ünlü tabloyu hangi sanatçı yapmıştır?",
            "Pablo Picasso", "Joan Miró", "Diego Rivera", "Francisco Goya",
            "a", 5, "q_84", null, "Art"
        ))

        question.add(QuestionModel(
            85, "Michelangelo tarafından yapılan ünlü heykel hangisidir?",
            "Düşünen Adam", "Davut Heykeli", "Venüs de Milo", "Discobolus",
            "b", 5, "q_85", null, "Art"
        ))

        question.add(QuestionModel(
            86, "Empresyonizm (izlenimcilik) akımının öncülerinden biri olan Fransız ressam kimdir?",
            "Claude Monet", "Paul Cézanne", "Georges Seurat", "Édouard Manet",
            "a", 5, "q_86", null, "Art"
        ))

        question.add(QuestionModel(
            87, "Suyun kimyasal formülü nedir?",
            "H2O", "CO2", "O2", "NaCl",
            "a", 5, "q_87", null, "Science"
        ))

        question.add(QuestionModel(
            88, "İnsan DNA'sı kaç kromozomdan oluşur?",
            "46", "44", "48", "42",
            "a", 5, "q_88", null, "Science"
        ))

        question.add(QuestionModel(
            89, "Işığın boşluktaki hızı yaklaşık olarak kaçtır?",
            "150,000 km/s", "300,000 km/s", "1,000 km/s", "3,000 km/s",
            "b", 5, "q_89", null, "Science"
        ))

        question.add(QuestionModel(
            90, "Hücre teorisini ortaya atan bilim insanlarından biri kimdir?",
            "Isaac Newton", "Albert Einstein", "Robert Hooke", "Nikola Tesla",
            "c", 5, "q_90", null, "Science"
        ))

        question.add(QuestionModel(
            91, "Dünya'nın en içteki katmanı hangisidir?",
            "Manto", "Kabuk", "Dış çekirdek", "İç çekirdek",
            "d", 5, "q_91", null, "Science"
        ))

        question.add(QuestionModel(
            92, "Futbol maçında bir takımda sahada kaç oyuncu bulunur?",
            "10", "11", "12", "9",
            "b", 5, "q_92", null, "Sport"
        ))

        question.add(QuestionModel(
            93, "Basketbol maçında topu potaya atan oyuncuya ne denir?",
            "Forvet", "Guard", "Pivot", "Şutör",
            "a", 5, "q_93", null, "Sport"
        ))

        question.add(QuestionModel(
            94, "Dünyada en çok izlenen spor dallarından biri hangisidir?",
            "Basketbol", "Futbol", "Tenis", "Beyzbol",
            "b", 5, "q_94", null, "Sport"
        ))

        question.add(QuestionModel(
            95, "Olimpiyat oyunları kaç yılda bir düzenlenir?",
            "2", "3", "4", "5",
            "c", 5, "q_95", null, "Sport"
        ))

        question.add(QuestionModel(
            96, "Formül 1 yarışlarında en çok şampiyon olan sürücü kimdir?",
            "Lewis Hamilton", "Michael Schumacher", "Sebastian Vettel", "Ayrton Senna",
            "b", 5, "q_96", null, "Sport"
        ))




        return question
    }



