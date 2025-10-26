package com.example.test

import com.google.firebase.firestore.Exclude

data class Product(
    var productID: String? = null,
    var productName: String? = null,
    var productPrice: Double? = null,
    var productDescription: String? = null,
    var imageUrl: String? = null
)
