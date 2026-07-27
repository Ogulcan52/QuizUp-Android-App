/* ***********************************************************
Adı Soyadı: Oğulcan Karataş
Öğrenci numarası: 262384025
************************************************************* */
package com.example.quizup.Activity
import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.RequestOptions
import com.example.quizup.Adapter.QuestionAdapter
import com.example.quizup.Domain.QuestionModel
import com.example.quizup.R
import com.example.quizup.databinding.ActivityQuestionBinding
// QuestionAdapter.Score arayüzünü uygulayarak adaptörden gelen puan hesaplamalarını alır.
class QuestionActivity : AppCompatActivity(), QuestionAdapter.Score {
    //ViewBinding kullanılıyor, activity_question.xml ile bağlantı kurar.
    private lateinit var binding: ActivityQuestionBinding
    //Zamanlayıcı nesnesi ve 10 dakikalık süreyi milisaniye cinsinden tanımlar.
    private lateinit var countDownTimer: CountDownTimer
    private val totalTimeInMillis: Long = 10 * 60 * 1000 // 10 dakika
    //Sorularla ilgili verileri, mevcut pozisyonu, skor ve oyun modunu saklayan parametrelerin tanımlanması.
    private var position: Int = 0
    private var receivedList: MutableList<QuestionModel> = mutableListOf()
    private var allScore = 0
    private var showTimer: Boolean = false
    private var isFreeMode: Boolean = false
    private var gameMode: String = ""
    private lateinit var username: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityQuestionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        //Mod adı alınır ve ilgili TextView’a yazılır.
        val modeName = intent.getStringExtra("mode_name") ?: "Mod Bilinmiyor"
        binding.textView14.text = modeName


        // Kullanıcı adı alınıyor
        val sharedPref = getSharedPreferences("quiz_pref", MODE_PRIVATE)
        username = sharedPref.getString("username", "") ?: ""

        enableEdgeToEdge()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Intent verilerini al
        //Soruların ve oyun modunun alınması
        receivedList = intent.getParcelableArrayListExtra<QuestionModel>("list")?.toMutableList() ?: mutableListOf()
        showTimer = intent.getBooleanExtra("show_timer", true)
        isFreeMode = intent.getBooleanExtra("is_free_mode", false)
        gameMode = intent.getStringExtra("game_mode") ?: ""

        // Sayaç varsa başlat
        if (showTimer) {
            binding.sayac.visibility = View.VISIBLE
            startTimer()
        } else {
            binding.sayac.visibility = View.GONE
        }

        binding.apply {
            //İlk soru yüklenir, geri butonu ayarlanır.
            backBtn.setOnClickListener { finish() }
            progressBar.progress = 1
            questionTxt.text = receivedList[position].question
            loadQuestionImage()
            loadAnswer()
            //İleri butonu ayarlanır
            //Son soruya gelinmişse skor ekranına geçilir. Aksi halde sonraki soruya geçilir.
            rightArrow.setOnClickListener {
                if (progressBar.progress == 10) {
                    stopTimer()
                    goToScoreActivity()
                    return@setOnClickListener
                }

                position++
                progressBar.progress += 1
                questionNumberTxt.text = "Soru ${progressBar.progress}/10"
                questionTxt.text = receivedList[position].question
                loadQuestionImage()
                loadAnswer()
            }

            leftArrow.setOnClickListener {
                if (progressBar.progress == 1) return@setOnClickListener

                position--
                progressBar.progress -= 1
                questionNumberTxt.text = "Soru ${progressBar.progress}/10"
                questionTxt.text = receivedList[position].question
                loadQuestionImage()
                loadAnswer()
            }
        }
    }
  //Skor ekranına geçiş fonksiyonu.
    private fun goToScoreActivity() {
        val intent = Intent(this@QuestionActivity, ScoreActivity::class.java)
        intent.putExtra("Score", allScore)
        intent.putExtra("is_free_mode", isFreeMode)
        startActivity(intent)
        finish()
    }

    //Quiz Resimlerini Glide ile yükler ve yuvarlatılmış köşeler uygular.
    private fun loadQuestionImage() {
        val drawableResourceId: Int = binding.root.resources.getIdentifier(
            receivedList[position].picPath,
            "drawable", binding.root.context.packageName
        )
        Glide.with(this@QuestionActivity)
            .load(drawableResourceId)
            .centerCrop()
            .apply(RequestOptions.bitmapTransform(RoundedCorners(60)))
            .into(binding.picusa)
    }

    //Soruya ait cevapları adapter ile yükler.
    private fun loadAnswer() {
        val users: MutableList<String> = mutableListOf(
            receivedList[position].answer_1.orEmpty(),
            receivedList[position].answer_2.orEmpty(),
            receivedList[position].answer_3.orEmpty(),
            receivedList[position].answer_4.orEmpty()
        )

        if (receivedList[position].clickedAnswer != null)
            users.add(receivedList[position].clickedAnswer.toString())

        val questionAdapter by lazy {
            QuestionAdapter(
                receivedList[position].correctAnswer.toString(), users, this
            )
        }

        questionAdapter.differ.submitList(users)
        binding.questionList.apply {
            layoutManager = LinearLayoutManager(this@QuestionActivity)
            adapter = questionAdapter
        }
    }

    //kullanıcı hanhi kategoriyi çözerken cevaplama yaparsa kaç puan alacağı ve nereye yönlendirileceği burda belirlenir
    override fun amount(number: Int, clickedAnswer: String) {
        val correctAnswer = receivedList[position].correctAnswer.toString()
        if (clickedAnswer == correctAnswer) {
            allScore += if (gameMode == "Single") 10 else 5
        }
        receivedList[position].clickedAnswer = clickedAnswer

        // Eğer son sorudaysa otomatik olarak skor ekranına yönlendir
        if (position == receivedList.size - 1) {
            stopTimer()
            goToScoreActivity()
        }
    }
    //Süreli olan modlardaki sayaçın düzenlenmesi gösterilmesi ve en sonunda süre dolarsa ekrana gelecek yazının düzenlemesi
    private fun startTimer() {
        countDownTimer = object : CountDownTimer(totalTimeInMillis, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val minutes = (millisUntilFinished / 1000) / 60
                val seconds = (millisUntilFinished / 1000) % 60
                binding.sayac.text = String.format(" %02d:%02d", minutes, seconds)
            }

            override fun onFinish() {
                binding.sayac.text = "Süre doldu!"
                goToScoreActivity()
            }
        }
        countDownTimer.start()
    }

    private fun stopTimer() {
        if (::countDownTimer.isInitialized) {
            countDownTimer.cancel()
        }
    }
}
