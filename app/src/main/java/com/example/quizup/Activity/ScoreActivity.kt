/* ***********************************************************
Adı Soyadı: Oğulcan Karataş
Öğrenci numarası: 262384025
************************************************************* */
package com.example.quizup.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.quizup.R
import com.example.quizup.databinding.ActivityScoreBinding
import com.google.firebase.firestore.FirebaseFirestore

class ScoreActivity : AppCompatActivity() {

    private lateinit var binding: ActivityScoreBinding // ViewBinding nesnesi
    private lateinit var username: String // Kullanıcı adı
    private var score: Int = 0 // Quiz skoru
    private val firestore = FirebaseFirestore.getInstance() // Firestore referansı

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityScoreBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Sistem çubukları (status bar, navigation bar) için kenar boşluklarını ayarla
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // SharedPreferences'ten kullanıcı adını al
        val sharedPref = getSharedPreferences("quiz_pref", MODE_PRIVATE)
        username = sharedPref.getString("username", "") ?: ""

        // Intent'ten gelen skor bilgisi alınır
        score = intent.getIntExtra("Score", 0)
        binding.scoreTxt.text = score.toString() // Skor ekranda gösterilir

        // Eğer kullanıcı adı boş değilse Firestore'a kaydet
        if (username.isNotEmpty()) {
            updateFirestoreScore(username, score)
        } else {
            showToast("Kullanıcı adı bulunamadı!")
        }

        // Ana menüye dön butonuna tıklanınca MainActivity'e dön
        binding.backBtn.setOnClickListener {
            val intent = Intent(this@ScoreActivity, MainActivity::class.java)
            startActivity(intent)
            finish()
        }
    }

    // Firestore veritabanında kullanıcının skorunu günceller
    private fun updateFirestoreScore(username: String, newScore: Int) {
        firestore.collection("users")
            .whereEqualTo("username", username) // Kullanıcı adına göre sorgu
            .get()
            .addOnSuccessListener { documents ->
                if (!documents.isEmpty) {
                    // Kullanıcı bulunduysa mevcut skoru al
                    val userDoc = documents.documents[0]
                    val currentScore = userDoc.getLong("score") ?: 0L
                    val updatedScore = currentScore + newScore // Yeni toplam skor hesapla

                    // Skoru güncelle
                    firestore.collection("users")
                        .document(userDoc.id)
                        .update("score", updatedScore)
                        .addOnSuccessListener {
                            Toast.makeText(this, "Skor güncellendi!", Toast.LENGTH_SHORT).show()

                            // Yeni skoru SharedPreferences'a kaydet
                            val sharedPref = getSharedPreferences("quiz_pref", MODE_PRIVATE)
                            sharedPref.edit().putLong("score", updatedScore).apply()
                        }
                        .addOnFailureListener {
                            Toast.makeText(this, "Skor güncellenemedi!", Toast.LENGTH_SHORT).show()
                        }
                } else {
                    // Kullanıcı Firestore'da bulunamadıysa
                    Toast.makeText(this, "Kullanıcı bulunamadı!", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener {
                // Firestore erişim hatası
                Toast.makeText(this, "Firestore hatası: ${it.message}", Toast.LENGTH_LONG).show()
            }
    }

    // Kısa bilgi mesajı gösteren yardımcı fonksiyon
    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
