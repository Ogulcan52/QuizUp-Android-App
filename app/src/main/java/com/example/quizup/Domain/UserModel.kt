/* ***********************************************************
Adı Soyadı: Oğulcan Karataş
Öğrenci numarası: 262384025
************************************************************* */

package com.example.quizup.Domain

// UserModel: Kullanıcı bilgilerini tutan data class
data class UserModel(
    val email: String,      // Kullanıcının benzersiz e-posta adresi
    val username: String,   // Kullanıcı adı
    val avatarId: Int,      // Kullanıcının avatarının resim kaynağı ID'si (drawable)
    var score: Int          // Kullanıcının puanı (değişebilir)
)
