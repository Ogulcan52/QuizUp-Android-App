/* ***********************************************************
Adı Soyadı: Oğulcan Karataş
Öğrenci numarası: 262384025
************************************************************* */
package com.example.quizup.Domain

import android.os.Parcel
import android.os.Parcelable

// QuestionModel: Soru verilerini tutan Parcelable data class
data class QuestionModel(
    val id: Int,                  // Soru ID'si
    val question: String?,        // Soru metni
    val answer_1: String?,        // Şık 1
    val answer_2: String?,        // Şık 2
    val answer_3: String?,        // Şık 3
    val answer_4: String?,        // Şık 4
    val correctAnswer: String?,   // Doğru cevabın şık harfi ("a", "b", "c", "d")
    val score: Int,               // Bu sorunun puanı
    val picPath: String?,         // Soruya ait resim yolu (varsa)
    var clickedAnswer: String?,   // Kullanıcının seçtiği cevap (varsa)
    val category: String?         // Soru kategorisi (ör: "Science", "History")
) : Parcelable {

    // Parcelable constructor: Parcel'den nesne oluşturur
    constructor(parcel: Parcel) : this(
        parcel.readInt(),           // id
        parcel.readString(),        // question
        parcel.readString(),        // answer_1
        parcel.readString(),        // answer_2
        parcel.readString(),        // answer_3
        parcel.readString(),        // answer_4
        parcel.readString(),        // correctAnswer
        parcel.readInt(),           // score
        parcel.readString(),        // picPath
        parcel.readString(),        // clickedAnswer
        parcel.readString()         // category
    )

    // Nesneyi Parcel içine yazma işlemi
    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeInt(id)
        parcel.writeString(question)
        parcel.writeString(answer_1)
        parcel.writeString(answer_2)
        parcel.writeString(answer_3)
        parcel.writeString(answer_4)
        parcel.writeString(correctAnswer)
        parcel.writeInt(score)
        parcel.writeString(picPath)
        parcel.writeString(clickedAnswer)
        parcel.writeString(category)
    }

    // İçerik tipini belirtir, genelde 0 döner
    override fun describeContents(): Int = 0

    // Parcelable.Creator: Parcel'den nesne yaratma ve array oluşturma işlemleri
    companion object CREATOR : Parcelable.Creator<QuestionModel> {
        override fun createFromParcel(parcel: Parcel): QuestionModel = QuestionModel(parcel)
        override fun newArray(size: Int): Array<QuestionModel?> = arrayOfNulls(size)
    }
}
