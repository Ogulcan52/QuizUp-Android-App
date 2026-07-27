/* ***********************************************************
Adı Soyadı: Oğulcan Karataş
Öğrenci numarası: 262384025
************************************************************* */
package com.example.quizup.Adapter
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.AsyncListDiffer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.example.quizup.R
import com.example.quizup.databinding.ViewholderQuestionBinding

// Adapter: Sorunun şıklarını listeleyen RecyclerView adaptörü
class QuestionAdapter(
    private val correctAnswer: String,           // Doğru cevabın "a", "b", "c" veya "d" olarak geldiği parametre
    private val users: MutableList<String> = mutableListOf(), // Kullanıcının seçtiği cevaplar (varsayılan boş liste)
    private val returnScore: Score                 // Skor sonucu için callback arayüzü
) : RecyclerView.Adapter<QuestionAdapter.Viewholder>() {

    // Skorları döndürmek için callback arayüzü
    interface Score {
        fun amount(number: Int, clickedAnswer: String)
    }

    private lateinit var binding: ViewholderQuestionBinding

    // ViewHolder oluşturma: XML layout'u bağlar
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Viewholder {
        val inflater = LayoutInflater.from(parent.context)
        binding = ViewholderQuestionBinding.inflate(inflater, parent, false)
        return Viewholder()
    }

    // Veriyi ViewHolder'a bağlama işlemi
    override fun onBindViewHolder(holder: Viewholder, position: Int) {
        val binding = ViewholderQuestionBinding.bind(holder.itemView)

        // Mevcut pozisyondaki cevabı göster
        binding.answerTxt.text = differ.currentList[position]

        // Doğru cevabın pozisyonunu belirle (0: a, 1: b, 2: c, 3: d)
        val correctPos = when (correctAnswer) {
            "a" -> 0
            "b" -> 1
            "c" -> 2
            "d" -> 3
            else -> -1
        }

        // Eğer cevap sayısı 5 ise ve pozisyon doğru cevaba eşitse
        if (differ.currentList.size == 5 && correctPos == position) {
            // Yeşil arka plan ve tik işareti göster
            binding.answerTxt.setBackgroundResource(R.drawable.green_background)
            binding.answerTxt.setTextColor(ContextCompat.getColor(binding.root.context, R.color.white))
            val drawable = ContextCompat.getDrawable(binding.root.context, R.drawable.tick)
            binding.answerTxt.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null, drawable, null)
        }

        // Eğer cevap sayısı 5 ise, kullanıcı yanlış cevap seçtiyse
        if (differ.currentList.size == 5) {
            // Kullanıcının tıkladığı cevabın pozisyonunu al (sondaki 4. eleman kullanıcı cevabı)
            val clickedAnswer = differ.currentList[4]
            val clickedPos = when (clickedAnswer) {
                "a" -> 0
                "b" -> 1
                "c" -> 2
                "d" -> 3
                else -> -1
            }

            // Eğer kullanıcı yanlış cevabı seçtiyse (tik ile gösterilen pozisyon doğru değilse)
            if (clickedPos == position && clickedPos != correctPos) {
                // Kırmızı arka plan ve çarpı işareti göster
                binding.answerTxt.setBackgroundResource(R.drawable.red_background)
                binding.answerTxt.setTextColor(ContextCompat.getColor(binding.root.context, R.color.white))
                val drawable = ContextCompat.getDrawable(binding.root.context, R.drawable.thieves)
                binding.answerTxt.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null, drawable, null)
            }
        }

        // 5. eleman görünmez (kullanıcı cevabı tutmak için kullanılıyor)
        if (position == 4) {
            binding.root.visibility = View.GONE
        }

        // Kullanıcı cevap seçtiğinde yapılacaklar
        holder.itemView.setOnClickListener {
            val selectedAnswer = when (position) {
                0 -> "a"
                1 -> "b"
                2 -> "c"
                3 -> "d"
                else -> ""
            }

            // Kullanıcının cevabını listeye ekle (4. pozisyona ekleniyor)
            if (users.size > 4) {
                users[4] = selectedAnswer
            } else {
                users.add(4, selectedAnswer)
            }

            // Listeyi yenile
            notifyDataSetChanged()

            // Doğru cevabı seçtiyse yeşil ve tik göster, skor callback'ini çağır
            if (correctPos == position) {
                binding.answerTxt.setBackgroundResource(R.drawable.green_background)
                binding.answerTxt.setTextColor(ContextCompat.getColor(binding.root.context, R.color.white))
                val drawable = ContextCompat.getDrawable(binding.root.context, R.drawable.tick)
                binding.answerTxt.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null, drawable, null)
                returnScore.amount(5, selectedAnswer)
            } else { // Yanlış cevapsa kırmızı ve çarpı göster, skor callback'ini çağır
                binding.answerTxt.setBackgroundResource(R.drawable.red_background)
                binding.answerTxt.setTextColor(ContextCompat.getColor(binding.root.context, R.color.white))
                val drawable = ContextCompat.getDrawable(binding.root.context, R.drawable.thieves)
                binding.answerTxt.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null, drawable, null)
                returnScore.amount(0, selectedAnswer)
            }
        }

        // Eğer cevap sayısı 5 ise tıklamayı devre dışı bırak (kullanıcı zaten cevap vermiş)
        if (differ.currentList.size == 5) {
            holder.itemView.setOnClickListener(null)
        }
    }

    // Liste eleman sayısı
    override fun getItemCount() = differ.currentList.size

    // ViewHolder sınıfı, itemView ile bağlanır
    inner class Viewholder : RecyclerView.ViewHolder(binding.root)

    // DiffUtil, liste farklarını hesaplar
    private val differCallback = object : DiffUtil.ItemCallback<String>() {
        override fun areItemsTheSame(oldItem: String, newItem: String): Boolean = oldItem == newItem
        override fun areContentsTheSame(oldItem: String, newItem: String): Boolean = oldItem == newItem
    }

    // AsyncListDiffer ile listeyi optimize ederek günceller
    val differ = AsyncListDiffer(this, differCallback)
}
