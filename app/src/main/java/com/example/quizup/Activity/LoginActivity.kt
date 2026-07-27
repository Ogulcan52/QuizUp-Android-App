/* ***********************************************************
Adı Soyadı: Oğulcan Karataş
Öğrenci numarası: 262384025
************************************************************* */
package com.example.quizup.Activity

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.quizup.R
import com.example.quizup.databinding.ActivityLoginBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding // XML layout dosyasına erişim için ViewBinding
    private lateinit var auth: FirebaseAuth // Firebase Authentication nesnesi
    private val firestore = FirebaseFirestore.getInstance() // Firestore veritabanı bağlantısı

    private var loginAttempted = false // Aynı anda birden fazla giriş sorgusu yapılmaması için kontrol

    // Kullanıcı bilgilerini tutacak değişkenler
    private var currentUsername: String? = null
    private var currentAvatarId: Int = R.drawable.icon_account_circle
    private var currentScore: Long = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // ViewBinding başlatılıyor
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Firebase Auth başlatılıyor
        auth = FirebaseAuth.getInstance()

        // Kullanıcı giriş alanlarını izleyen TextWatcher
        val watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun afterTextChanged(s: Editable?) {}

            // Her yazı değiştiğinde çalışır
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val username = binding.editUsername.text.toString().trim()
                val password = binding.editPassword.text.toString().trim()

                // Eğer kullanıcı adı boş değilse ve şifre 6 karakterden uzunsa
                if (username.isNotEmpty() && password.length >= 6) {
                    if (!loginAttempted) { // Tekrar tekrar sorgulama yapmamak için
                        firestore.collection("users")
                            .whereEqualTo("username", username) // Kullanıcı adına göre arama
                            .get()
                            .addOnSuccessListener { documents ->
                                if (!documents.isEmpty) {
                                    // Kullanıcı bulunduğunda avatar ve skor bilgilerini al
                                    val document = documents.documents[0]
                                    val avatarIdNum = (document.getLong("avatarId") ?: 1L).toInt()
                                    val score = document.getLong("score") ?: 0L

                                    // Bilgileri güncelle
                                    currentUsername = username
                                    currentAvatarId = avatarIdNum
                                    currentScore = score

                                    // Avatar resmini göster
                                    val drawableId = getDrawableByAvatarId(avatarIdNum)
                                    binding.pic.setImageResource(drawableId)
                                } else {
                                    // Kullanıcı bulunamazsa varsayılan avatar göster
                                    binding.pic.setImageResource(R.drawable.icon_account_circle)
                                }
                            }
                            .addOnFailureListener {
                                // Hata durumunda varsayılan avatar
                                binding.pic.setImageResource(R.drawable.icon_account_circle)
                            }
                    }
                } else {
                    // Alanlar boşsa veya şifre kısa ise temizle
                    binding.pic.setImageResource(R.drawable.icon_account_circle)
                    currentUsername = null
                    currentAvatarId = R.drawable.icon_account_circle
                    currentScore = 0L
                }
            }
        }

        // Kullanıcı adı ve şifre alanlarına TextWatcher ekleniyor
        binding.editUsername.addTextChangedListener(watcher)
        binding.editPassword.addTextChangedListener(watcher)

        // Giriş butonuna tıklanınca
        binding.btnLogin.setOnClickListener {
            val username = binding.editUsername.text.toString().trim()
            val password = binding.editPassword.text.toString().trim()

            // Giriş bilgilerinin geçerli olup olmadığını kontrol et
            if (username.isNotEmpty() && password.length >= 6) {
                // Firestore'dan kullanıcıyı ara
                firestore.collection("users")
                    .whereEqualTo("username", username)
                    .get()
                    .addOnSuccessListener { documents ->
                        if (!documents.isEmpty) {
                            val document = documents.documents[0]
                            val email = document.getString("email")
                            val avatarIdNum = (document.getLong("avatarId") ?: 1L).toInt()
                            val score = document.getLong("score") ?: 0L

                            if (!email.isNullOrEmpty()) {
                                // Firebase Authentication ile email + şifre giriş denemesi
                                auth.signInWithEmailAndPassword(email, password)
                                    .addOnSuccessListener {
                                        Toast.makeText(this, "Giriş başarılı!", Toast.LENGTH_SHORT).show()

                                        // Kullanıcı bilgileri SharedPreferences içine kaydedilir
                                        val sharedPref = getSharedPreferences("quiz_pref", MODE_PRIVATE)
                                        with(sharedPref.edit()) {
                                            putString("username", username)
                                            putInt("avatarId", avatarIdNum)
                                            putLong("score", score)
                                            apply()
                                        }

                                        // Ana sayfaya yönlendirme
                                        val intent = Intent(this, MainActivity::class.java)
                                        startActivity(intent)
                                        finish()
                                    }
                                    .addOnFailureListener { e ->
                                        // Giriş hatası durumunda kullanıcıya mesaj göster
                                        Toast.makeText(this, "Giriş hatası: ${e.message}", Toast.LENGTH_SHORT).show()
                                    }
                            } else {
                                Toast.makeText(this, "E-posta bulunamadı.", Toast.LENGTH_SHORT).show()
                            }
                        } else {
                            Toast.makeText(this, "Kullanıcı adı bulunamadı.", Toast.LENGTH_SHORT).show()
                        }
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(this, "Veritabanı hatası: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            } else {
                // Giriş bilgileri eksikse uyarı göster
                Toast.makeText(this, "Kullanıcı adı ve 6+ karakter şifre girin", Toast.LENGTH_SHORT).show()
            }
        }

        // "Kayıt Ol" metnine tıklanınca RegisterActivity'e geçiş yapılır
        binding.registerTxt.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    // avatarId sayısını drawable resource ID'ye çevirir
    private fun getDrawableByAvatarId(id: Int): Int {
        return when(id) {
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
            else -> R.drawable.icon_account_circle // Geçersiz durumda varsayılan resim
        }
    }
}
