/* ***********************************************************
Adı Soyadı: Oğulcan Karataş
Öğrenci numarası: 262384025
************************************************************* */
package com.example.quizup.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.quizup.Adapter.LeaderAdapter
import com.example.quizup.Domain.UserModel
import com.example.quizup.R
import com.example.quizup.databinding.ActivityLeaderBinding
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class LeaderActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLeaderBinding // ViewBinding ile layout öğelerine erişim
    private val leaderAdapter by lazy { LeaderAdapter() } // RecyclerView için adapter tanımı (tembel başlatma ile)

    // avatarId'ye karşılık gelen drawable kaynak ID'sini döndürür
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
            else -> R.drawable.ic_launcher_foreground // Geçersiz ID için varsayılan resim
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLeaderBinding.inflate(layoutInflater) // ViewBinding başlatılıyor
        enableEdgeToEdge() // Tam ekran destekli pencere ayarı
        setContentView(binding.root) // Layout set ediliyor

        // Sistem çubuklarına (üst ve alt) göre padding ayarlanıyor
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupRecyclerView() // RecyclerView kurulumu
        fetchUsersFromFirestore() // Firestore'dan kullanıcı verilerini al
        setupBottomNavigation() // Alt gezinme menüsünü ayarla

        // Henüz aktif olmayan butonlara tıklanınca toast mesajı göster
        binding.button.setOnClickListener {
            Toast.makeText(this@LeaderActivity, "Çok Yakında", Toast.LENGTH_SHORT).show()
        }
        binding.button2.setOnClickListener {
            Toast.makeText(this@LeaderActivity, "Çok Yakında", Toast.LENGTH_SHORT).show()
        }
    }

    // RecyclerView düzenini ve adapterini ayarlar
    private fun setupRecyclerView() {
        binding.leaderView.apply {
            layoutManager = LinearLayoutManager(this@LeaderActivity) // Dikey liste düzeni
            adapter = leaderAdapter // Adapter set edilir
        }
    }

    // Alt gezinme menüsündeki tıklamaları işler
    private fun setupBottomNavigation() {
        binding.bottomNavigation.selectedItemId = R.id.nav_Board // Varsayılan seçili item
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_Home -> { // Home seçildiğinde MainActivity'e geçiş yapılır
                    startActivity(Intent(this, MainActivity::class.java))
                    true
                }
                else -> false // Diğer durumlar için bir şey yapılmaz
            }
        }
    }

    // Firestore'dan kullanıcı verilerini alır ve sıralar
    private fun fetchUsersFromFirestore() {
        val db = FirebaseFirestore.getInstance() // Firestore örneği alınır

        db.collection("users") // "users" koleksiyonu seçilir
            .orderBy("score", Query.Direction.DESCENDING) // Skora göre azalan sıralama
            .get()
            .addOnSuccessListener { result -> // Veri çekme başarılı olursa
                val userList = mutableListOf<UserModel>() // Kullanıcı listesi oluşturulur

                for (document in result) { // Her belgeyi UserModel'e dönüştür
                    val user = UserModel(
                        username = document.getString("username") ?: "",
                        email = document.getString("email") ?: "",
                        score = document.getLong("score")?.toInt() ?: 0,
                        avatarId = document.getLong("avatarId")?.toInt() ?: 0
                    )
                    userList.add(user)
                }

                // İlk 3 kullanıcı özel olarak gösterilir
                if (userList.size >= 3) {
                    val first = userList[0]
                    val second = userList[1]
                    val third = userList[2]

                    binding.scoreTop1txt.text = first.score.toString()
                    binding.titleTop1txt.text = first.username
                    loadAvatar(first.avatarId, binding.pic1)

                    binding.scoreTop2txt.text = second.score.toString()
                    binding.titleTop2txt.text = second.username
                    loadAvatar(second.avatarId, binding.pic2)

                    binding.scoreTop3txt.text = third.score.toString()
                    binding.titleTop3txt.text = third.username
                    loadAvatar(third.avatarId, binding.pic3)
                }

                // İlk 3 dışındaki kullanıcılar listeye eklenir
                val restList = if (userList.size > 3) userList.subList(3, userList.size) else emptyList()
                leaderAdapter.differ.submitList(restList) // Adapter'e veriler set edilir
            }
            .addOnFailureListener { exception -> // Hata olursa logla ve kullanıcıya göster
                Log.e("Firestore", "Veri çekme hatası: ", exception)
                Toast.makeText(this, "Veri alınamadı: ${exception.message}", Toast.LENGTH_SHORT).show()
            }
    }

    // Glide kütüphanesi ile avatar resmini imageView'a yükler
    private fun loadAvatar(avatarId: Int, imageView: android.widget.ImageView) {
        val drawableId = getDrawableByAvatarId(avatarId) // Avatar ID'den drawable ID al
        Glide.with(this).load(drawableId).into(imageView) // Glide ile imageView'a yükle
    }
}
