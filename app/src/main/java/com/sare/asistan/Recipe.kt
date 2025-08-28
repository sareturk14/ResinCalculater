package com.sare.asistan


import com.google.firebase.firestore.DocumentId

data class Recipe(
    @DocumentId
    var id: String = "",
    val recipeName: String = "",
    val baseAmount: Double = 0.0,
    val additives: List<Additive> = emptyList(),
    val timestamp: Long = System.currentTimeMillis()
)

data class Additive(
    val name: String = "",
    val percentage: Double = 0.0,
    val amount: Double = 0.0
)