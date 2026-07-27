/* ***********************************************************
Adı Soyadı: Oğulcan Karataş
Öğrenci numarası: 262384025
************************************************************* */
package com.example.quizup.Adapter
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.AsyncListDiffer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.quizup.Domain.UserModel
import com.example.quizup.R
import com.example.quizup.databinding.ViewholderLeadersBinding

class LeaderAdapter : RecyclerView.Adapter<LeaderAdapter.ViewHolder>() {

    // Fark hesaplaması için kullanılan nesne (liste güncellemesini optimize eder)
    private val differCallback = object : DiffUtil.ItemCallback<UserModel>() {
        // Aynı kullanıcı mı? Genelde benzersiz bir özellik (örneğin email) ile karşılaştırılır
        override fun areItemsTheSame(oldItem: UserModel, newItem: UserModel): Boolean {
            return oldItem.email == newItem.email
        }


        // İçerikleri tamamen aynı mı? (eşitlik operatörü data class için tüm alanları kontrol eder)
        override fun areContentsTheSame(oldItem: UserModel, newItem: UserModel): Boolean {
            return oldItem == newItem
        }
    }
    // Farkları yöneten asenkron liste yöneticisi (verimli güncelleme sağlar)
    val differ = AsyncListDiffer(this, differCallback)
    // RecyclerView için ViewHolder tanımı (her bir satırı temsil eder)
    inner class ViewHolder(val binding: ViewholderLeadersBinding) :
        RecyclerView.ViewHolder(binding.root)
    // ViewHolder oluşturulduğunda çağrılır, layout bağlaması yapılır
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ViewholderLeadersBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }
    // Her bir satıra veri bağlanırken çağrılır
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val user = differ.currentList[position]
        val context = holder.binding.root.context

        // Sıralama numarası 4'ten başlıyor (ilk 3 kullanıcı özel gösteriliyor)
        holder.binding.rowtxt.text = (position + 4).toString()
        holder.binding.titletxt.text = user.username
        holder.binding.scoreTxt.text = user.score.toString()

        // avatarId sayısına göre doğru drawable seçiliyor
        val drawableId = getDrawableByAvatarId(user.avatarId)
        Glide.with(context).load(drawableId).into(holder.binding.pic)
    }

    override fun getItemCount(): Int = differ.currentList.size

    // avatarId'ye karşılık gelen drawable ID'yi döndürür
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
            else -> R.drawable.ic_launcher_foreground
        }
    }
}
