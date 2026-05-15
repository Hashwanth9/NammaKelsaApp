package com.example.nammakelsa

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

@Composable
fun WorkerDetailsScreen(

    worker: Worker,

    onBackClick: () -> Unit,

    updateWorker: (Worker) -> Unit
) {

    val context = LocalContext.current

    var reviewText by remember {

        mutableStateOf("")
    }

    var rating by remember {

        mutableStateOf(5f)
    }

    Column(

        modifier = Modifier
            .fillMaxSize()
            .background(
                Color(0xFFF5F5F5)
            )
            .verticalScroll(
                rememberScrollState()
            )
            .padding(16.dp)
            .padding(bottom = 100.dp)
    ) {

        Button(

            onClick = {

                onBackClick()
            },

            colors =
                ButtonDefaults.buttonColors(

                    containerColor =
                        Color(0xFF00695C)
                ),

            shape =
                RoundedCornerShape(16.dp)
        ) {

            Text("Back")
        }

        Spacer(
            modifier = Modifier.height(20.dp)
        )

        Card(

            shape =
                RoundedCornerShape(28.dp),

            colors =
                CardDefaults.cardColors(
                    containerColor = Color.White
                )
        ) {

            Column(

                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {

                Row(

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    if (worker.imageUris.isNotEmpty()) {

                        AsyncImage(

                            model =
                                worker.imageUris.first(),

                            contentDescription = null,

                            modifier = Modifier
                                .size(90.dp)
                                .clip(
                                    RoundedCornerShape(50.dp)
                                ),

                            contentScale =
                                ContentScale.Crop
                        )

                    } else {

                        Surface(

                            modifier =
                                Modifier.size(90.dp),

                            shape =
                                RoundedCornerShape(50.dp),

                            color =
                                Color(0xFFE0F2F1)
                        ) {

                            Box(

                                contentAlignment =
                                    Alignment.Center
                            ) {

                                Text(

                                    text =
                                        worker.name
                                            .take(1)
                                            .uppercase(),

                                    fontSize = 32.sp,

                                    fontWeight =
                                        FontWeight.Bold,

                                    color =
                                        Color(0xFF00695C)
                                )
                            }
                        }
                    }

                    Spacer(
                        modifier = Modifier.width(16.dp)
                    )

                    Column(

                        modifier = Modifier.weight(1f)
                    ) {

                        Text(

                            text = worker.name,

                            fontSize = 28.sp,

                            fontWeight = FontWeight.Bold
                        )

                        Spacer(
                            modifier = Modifier.height(6.dp)
                        )

                        Text(

                            text =
                                "${worker.work} • ${worker.location}",

                            color = Color.Gray,

                            fontSize = 16.sp
                        )

                        Spacer(
                            modifier = Modifier.height(10.dp)
                        )

                        Surface(

                            shape =
                                RoundedCornerShape(50.dp),

                            color =
                                if (worker.availableToday)
                                    Color(0xFFE0F2F1)
                                else
                                    Color(0xFFFFEBEE)
                        ) {

                            Text(

                                text =
                                    if (worker.availableToday)
                                        "Available Today"
                                    else
                                        "Unavailable",

                                modifier =
                                    Modifier.padding(
                                        horizontal = 14.dp,
                                        vertical = 8.dp
                                    ),

                                color =
                                    if (worker.availableToday)
                                        Color(0xFF00695C)
                                    else
                                        Color.Red,

                                fontWeight =
                                    FontWeight.SemiBold
                            )
                        }
                    }
                }

                Spacer(
                    modifier = Modifier.height(24.dp)
                )

                Row(

                    modifier = Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        Arrangement.SpaceBetween
                ) {

                    InfoCard(
                        title = "Price",
                        value = "₹${worker.price}/day"
                    )

                    InfoCard(
                        title = "Experience",
                        value = "${worker.experience} yrs"
                    )

                    InfoCard(
                        title = "Rating",
                        value =
                            String.format(
                                "%.1f",
                                worker.averageRating()
                            )
                    )
                }

                Spacer(
                    modifier = Modifier.height(24.dp)
                )

                DetailItem(
                    title = "Phone",
                    value = worker.phone
                )

                Spacer(
                    modifier = Modifier.height(14.dp)
                )

                DetailItem(
                    title = "Location",
                    value = worker.location
                )
            }
        }

        Spacer(
            modifier = Modifier.height(24.dp)
        )

        if (worker.imageUris.isNotEmpty()) {

            Text(

                text = "Work Images",

                fontSize = 22.sp,

                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(14.dp)
            )

            LazyRow(

                horizontalArrangement =
                    Arrangement.spacedBy(14.dp)
            ) {

                items(worker.imageUris) { image ->

                    AsyncImage(

                        model = image,

                        contentDescription = null,

                        modifier = Modifier
                            .size(200.dp)
                            .clip(
                                RoundedCornerShape(22.dp)
                            ),

                        contentScale =
                            ContentScale.Crop
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(24.dp)
            )
        }

        Button(

            onClick = {

                val intent = Intent(

                    Intent.ACTION_DIAL,

                    Uri.parse(
                        "tel:${worker.phone}"
                    )
                )

                context.startActivity(intent)
            },

            modifier = Modifier.fillMaxWidth(),

            shape =
                RoundedCornerShape(18.dp),

            colors =
                ButtonDefaults.buttonColors(

                    containerColor =
                        Color(0xFF00695C)
                )
        ) {

            Text("Call Worker")
        }

        Spacer(
            modifier = Modifier.height(14.dp)
        )

        OutlinedButton(

            onClick = {

                val uri = Uri.parse(

                    "https://www.google.com/maps/search/?api=1&query=${worker.location}"
                )

                val intent = Intent(
                    Intent.ACTION_VIEW,
                    uri
                )

                context.startActivity(intent)
            },

            modifier = Modifier.fillMaxWidth(),

            shape =
                RoundedCornerShape(18.dp)
        ) {

            Text("Open Location")
        }

        Spacer(
            modifier = Modifier.height(30.dp)
        )

        Card(

            shape =
                RoundedCornerShape(24.dp),

            colors =
                CardDefaults.cardColors(
                    containerColor = Color.White
                )
        ) {

            Column(

                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {

                Text(

                    text = "Add Review",

                    fontSize = 22.sp,

                    fontWeight = FontWeight.Bold
                )

                Spacer(
                    modifier = Modifier.height(14.dp)
                )

                OutlinedTextField(

                    value = reviewText,

                    onValueChange = {

                        reviewText = it
                    },

                    label = {

                        Text("Write review")
                    },

                    modifier =
                        Modifier.fillMaxWidth()
                )

                Spacer(
                    modifier = Modifier.height(14.dp)
                )

                Text(

                    text =
                        "Rating: ${rating.toInt()}"
                )

                Slider(

                    value = rating,

                    onValueChange = {

                        rating = it
                    },

                    valueRange = 1f..5f
                )

                Spacer(
                    modifier = Modifier.height(14.dp)
                )

                Button(

                    onClick = {

                        if (reviewText.isNotEmpty()) {

                            val updatedReviews =
                                worker.reviews.toMutableList()

                            updatedReviews.add(

                                Review(

                                    reviewerName = "User",

                                    rating = rating,

                                    reviewText = reviewText
                                )
                            )

                            val updatedWorker =
                                worker.copy(

                                    reviews = updatedReviews
                                )

                            updateWorker(
                                updatedWorker
                            )

                            reviewText = ""
                        }
                    },

                    modifier =
                        Modifier.fillMaxWidth(),

                    shape =
                        RoundedCornerShape(16.dp),

                    colors =
                        ButtonDefaults.buttonColors(

                            containerColor =
                                Color(0xFF00695C)
                        )
                ) {

                    Text("Submit Review")
                }
            }
        }

        Spacer(
            modifier = Modifier.height(26.dp)
        )

        if (worker.reviews.isNotEmpty()) {

            Text(

                text = "Reviews",

                fontSize = 22.sp,

                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(14.dp)
            )

            worker.reviews.forEach { item ->

                Card(

                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp),

                    shape =
                        RoundedCornerShape(20.dp),

                    colors =
                        CardDefaults.cardColors(
                            containerColor = Color.White
                        )
                ) {

                    Column(

                        modifier = Modifier
                            .padding(18.dp)
                    ) {

                        Text(

                            text = item.reviewText,

                            fontSize = 16.sp
                        )

                        Spacer(
                            modifier = Modifier.height(10.dp)
                        )

                        Text(

                            text =
                                "⭐ ${
                                    String.format(
                                        "%.1f",
                                        item.rating
                                    )
                                }/5",

                            color =
                                Color(0xFFFF9800),

                            fontWeight =
                                FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun InfoCard(

    title: String,

    value: String
) {

    Card(

        shape =
            RoundedCornerShape(18.dp),

        colors =
            CardDefaults.cardColors(
                containerColor = Color(0xFFF5F5F5)
            )
    ) {

        Column(

            modifier = Modifier
                .padding(
                    horizontal = 18.dp,
                    vertical = 14.dp
                ),

            horizontalAlignment =
                Alignment.CenterHorizontally
        ) {

            Text(

                text = value,

                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(4.dp)
            )

            Text(

                text = title,

                color = Color.Gray,

                fontSize = 12.sp
            )
        }
    }
}

@Composable
fun DetailItem(

    title: String,

    value: String
) {

    Column {

        Text(

            text = title,

            color = Color.Gray
        )

        Spacer(
            modifier = Modifier.height(4.dp)
        )

        Text(

            text = value,

            fontWeight = FontWeight.Medium
        )
    }
}