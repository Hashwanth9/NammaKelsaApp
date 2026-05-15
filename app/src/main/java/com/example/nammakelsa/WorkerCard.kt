package com.example.nammakelsa

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

@Composable
fun WorkerCard(

    worker: Worker,

    onClick: () -> Unit
) {

    Card(

        modifier = Modifier
            .fillMaxWidth()
            .height(280.dp)
            .clickable {

                onClick()
            },

        shape = RoundedCornerShape(24.dp),

        elevation =
            CardDefaults.cardElevation(
                defaultElevation = 8.dp
            ),

        colors =
            CardDefaults.cardColors(
                containerColor = Color.White
            )

    ) {

        Column(

            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(14.dp)
        ) {

            Row(

                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.SpaceBetween,

                verticalAlignment =
                    Alignment.Top
            ) {

                if (worker.imageUris.isNotEmpty()) {

                    AsyncImage(

                        model = worker.imageUris.first(),

                        contentDescription = null,

                        modifier = Modifier
                            .size(62.dp)
                            .clip(
                                RoundedCornerShape(50.dp)
                            ),

                        contentScale =
                            ContentScale.Crop
                    )

                } else {

                    Surface(

                        modifier =
                            Modifier.size(62.dp),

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

                                fontWeight =
                                    FontWeight.Bold,

                                fontSize = 24.sp,

                                color =
                                    Color(0xFF00695C)
                            )
                        }
                    }
                }

                Surface(

                    shape =
                        RoundedCornerShape(50.dp),

                    color =
                        Color(0xFFE0F2F1)
                ) {

                    Text(

                        text =
                            if (worker.availableToday)
                                "Available"
                            else
                                "Busy",

                        modifier =
                            Modifier.padding(
                                horizontal = 10.dp,
                                vertical = 6.dp
                            ),

                        color =
                            Color(0xFF00695C),

                        fontWeight =
                            FontWeight.SemiBold,

                        fontSize = 12.sp
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(14.dp)
            )

            Text(

                text = worker.name,

                fontSize = 20.sp,

                fontWeight = FontWeight.Bold,

                color = Color.Black
            )

            Spacer(
                modifier = Modifier.height(4.dp)
            )

            Text(

                text = worker.work,

                color = Color(0xFF555555),

                fontSize = 14.sp
            )

            Spacer(
                modifier = Modifier.weight(1f)
            )

            Row(

                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.SpaceBetween,

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Column {

                    Text(

                        text =
                            "₹${worker.price}/day",

                        fontWeight = FontWeight.Bold,

                        fontSize = 16.sp,

                        color = Color(0xFF00695C)
                    )

                    Spacer(
                        modifier = Modifier.height(4.dp)
                    )

                    Text(

                        text =
                            "${worker.experience} yrs experience",

                        fontSize = 13.sp,

                        color = Color.DarkGray
                    )
                    Spacer(
                        modifier = Modifier.height(4.dp)
                    )

                    Text(

                        text =
                            "${
                                String.format(
                                    "%.1f",
                                    calculateDistance(

                                        UserSession.latitude.value,
                                        UserSession.longitude.value,

                                        worker.latitude,
                                        worker.longitude
                                    )
                                )
                            } km away",

                        fontSize = 12.sp,

                        color = Color.Gray
                    )
                }

                Text(

                    text =
                        "⭐ ${
                            String.format(
                                "%.1f",
                                worker.averageRating()
                            )
                        }",

                    fontWeight = FontWeight.Bold,

                    color = Color(0xFFFF9800)
                )
            }

            Spacer(
                modifier = Modifier.height(14.dp)
            )

            Button(

                onClick = {

                    onClick()
                },

                modifier = Modifier.fillMaxWidth(),

                shape =
                    RoundedCornerShape(16.dp),

                colors =
                    ButtonDefaults.buttonColors(

                        containerColor =
                            Color(0xFF00695C)
                    )
            ) {

                Text(

                    text = "View Details",

                    color = Color.White
                )
            }
        }
    }
}