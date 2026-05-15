package com.example.nammakelsa

data class Review(

    val reviewerName: String = "",

    val rating: Float = 5f,

    val reviewText: String = ""
)

data class Worker(

    val id: String = "",

    val name: String = "",

    val email: String = "",

    val phone: String = "",

    val work: String = "",

    val price: String = "",

    val location: String = "",

    val experience: String = "",

    val availableToday: Boolean = true,

    val rating: Float = 4.5f,

    val imageUris: List<String> = emptyList(),

    val reviews: List<Review> = emptyList(),

    val latitude: Double = 0.0,

    val longitude: Double = 0.0) {

    fun averageRating(): Float {

        return if (reviews.isEmpty()) {

            0f

        } else {

            reviews.map {

                it.rating

            }.average().toFloat()
        }
    }
}