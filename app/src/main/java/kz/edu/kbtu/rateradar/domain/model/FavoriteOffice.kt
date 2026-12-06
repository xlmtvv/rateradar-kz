package kz.edu.kbtu.rateradar.domain.model

import com.google.firebase.firestore.DocumentId

data class FavoriteOffice(
    @DocumentId val id: String = "",
    val name: String = "",
    val city: String = "",
    val usdBuy: Double? = null,
    val usdSell: Double? = null,
    val updatedAt: String = "",
    val pinned: Boolean = false,
)
