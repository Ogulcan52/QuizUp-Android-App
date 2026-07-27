/* ***********************************************************
Adı Soyadı: Oğulcan Karataş
Öğrenci numarası: 262384025
************************************************************* */
package com.example.quizup.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.quizup.R
import com.example.quizup.databinding.ActivityRegisterBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var auth: FirebaseAuth
    private val firestore = FirebaseFirestore.getInstance()
    //sayılar listeye atılır
    private val avatarIds = arrayOf(
        1, 2, 3, 4, 5, 6, 7, 8, 9, 10
    )
    //listedeki sayılar uygun avatar id ile eşeştirilir
    private fun getDrawableByAvatarId(id: Int): Int {
        return when (id) {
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

    private var selectedAvatarId: Int = -1 // Başlangıçta seçim yapılmamış

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //XML dosyasıyla Kotlin kodu arasında bağlantı kurar. ViewBinding kullanılır.
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)
        //Firebase Authentication servisine bağlanır.
        auth = FirebaseAuth.getInstance()
        //Profil fotoğrafına tıklanınca kullanıcıdan avatar seçmesini isteyen bir diyalog açılır.
        binding.pic.setOnClickListener {
            showAvatarSelectionDialog()
        }


        //Kayıt butonuna basıldığında:
        //
        //Kullanıcı adı boş mu?
        //
        //Avatar seçilmiş mi?
        //
        //E-posta ve şifre geçerli mi?
        //
        //Kullanıcı adı başka biri tarafından alınmış mı?
        //
        //Eğer her şey uygunsa, Firebase Auth ile hesap oluşturulur ve Firestore'a kayıt yapılır.
        binding.btnLogin.setOnClickListener {
            val username = binding.editUsername.text.toString().trim()
            val email = binding.editEmail.text.toString().trim()
            val password = binding.editPassword.text.toString().trim()

            if (username.isEmpty()) {
                Toast.makeText(this, "Kullanıcı adı boş olamaz", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (selectedAvatarId == -1) {
                Toast.makeText(this, "Lütfen bir profil fotoğrafı seçin", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (email.isNotEmpty() && password.length >= 6) {
                firestore.collection("users")
                    .whereEqualTo("username", username)
                    .get()
                    .addOnSuccessListener { documents ->
                        if (!documents.isEmpty) {
                            Toast.makeText(this, "Bu kullanıcı adı zaten alınmış", Toast.LENGTH_SHORT).show()
                        } else {
                            auth.createUserWithEmailAndPassword(email, password)
                                .addOnCompleteListener { task ->
                                    if (task.isSuccessful) {
                                        val userId = auth.currentUser?.uid ?: return@addOnCompleteListener
                                        saveUserToFirestore(userId, username, email)
                                    } else {
                                        Toast.makeText(this, "Hata: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                                    }
                                }
                        }
                    }
                    .addOnFailureListener {
                        Toast.makeText(this, "Kullanıcı adı kontrol edilemedi", Toast.LENGTH_SHORT).show()
                    }
            } else {
                Toast.makeText(this, "Geçerli e-posta ve 6+ karakter şifre girin", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showAvatarSelectionDialog() {
        //Diyalog penceresinin başlığı ayarlanır.
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Profil Fotoğrafı Seç")

        val avatarNames = arrayOf(
            "Avatar 1", "Avatar 2", "Avatar 3", "Avatar 4",
            "Avatar 5", "Avatar 6", "Avatar 7", "Avatar 8", "Avatar 9", "Avatar 10"
        )

        //Kullanıcı bir avatar seçtiğinde, seçilen which index ile eşleşen avatarIds değeri selectedAvatarId değişkenine atanır ve resim gösterilir:
        builder.setItems(avatarNames) { _, which ->
            selectedAvatarId = avatarIds[which]
            binding.pic.setImageResource(getDrawableByAvatarId(selectedAvatarId))
        }

        builder.show()
    }
    //Kullanıcı bilgileri bir Map (anahtar-değer yapısı) içine alınır.
   // ve hata varsa hata mesajları yönlendirilir
    private fun saveUserToFirestore(userId: String, username: String, email: String) {
        val userMap = hashMapOf(
            "username" to username,
            "email" to email,
            "avatarId" to selectedAvatarId,
            "score" to 0
        )

        firestore.collection("users").document(userId).set(userMap)
            .addOnSuccessListener {
                Toast.makeText(this, "Kayıt başarılı!", Toast.LENGTH_SHORT).show()
                val intent = Intent(this, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Veritabanı hatası: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}
