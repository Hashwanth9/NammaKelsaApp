package com.example.nammakelsa

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

@Composable
fun ProfileScreen(

    onBecomeWorkerClick: () -> Unit,

    onEditProfileClick: () -> Unit,

    onEditWorkerClick: () -> Unit,

    onLogout: () -> Unit

) {

    var currentWorker by remember {

        mutableStateOf<Worker?>(null)
    }

    LaunchedEffect(Unit) {

        WorkerRepository.startRealtimeUpdates {

            currentWorker =
                WorkerRepository.workers.find {

                    it.email.trim()
                        .lowercase() ==

                            UserSession.email.value.trim()
                                .lowercase()
                }
        }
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

    ) {

        Card(

            shape =
                RoundedCornerShape(28.dp),

            colors =
                CardDefaults.cardColors(
                    containerColor = Color(0xFF00695C)
                )

        ) {

            Column(

                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp)
            ) {

                Row(

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    if (

                        currentWorker != null &&
                        currentWorker!!.imageUris.isNotEmpty()

                    ) {

                        AsyncImage(

                            model =
                                currentWorker!!.imageUris.first(),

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
                                        UserSession.name.value
                                            .take(1)
                                            .uppercase(),

                                    fontSize = 34.sp,

                                    fontWeight =
                                        FontWeight.Bold,

                                    color =
                                        Color(0xFF00695C)
                                )
                            }
                        }
                    }

                    Spacer(
                        modifier = Modifier.width(18.dp)
                    )

                    Column(

                        modifier = Modifier.weight(1f)
                    ) {

                        Text(

                            text =
                                UserSession.name.value,

                            color = Color.White,

                            fontSize = 28.sp,

                            fontWeight = FontWeight.Bold
                        )

                        Spacer(
                            modifier = Modifier.height(6.dp)
                        )

                        Text(

                            text =
                                if (currentWorker != null)
                                    "${currentWorker!!.work} • ${currentWorker!!.location}"
                                else
                                    UserSession.location.value,

                            color =
                                Color.White.copy(
                                    alpha = 0.8f
                                ),

                            fontSize = 15.sp
                        )

                        Spacer(
                            modifier = Modifier.height(14.dp)
                        )

                        Button(

                            onClick = {

                                onEditProfileClick()
                            },

                            colors =
                                ButtonDefaults.buttonColors(

                                    containerColor =
                                        Color.White
                                )

                        ) {

                            Text(

                                text = "Edit Profile",

                                color = Color(0xFF00695C)
                            )
                        }
                    }
                }
            }
        }

        Spacer(
            modifier = Modifier.height(22.dp)
        )

        if (currentWorker != null) {

            Row(

                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                ProfileStatCard(

                    modifier =
                        Modifier.weight(1f),

                    title = "Price",

                    value =
                        "₹${currentWorker!!.price}"
                )

                ProfileStatCard(

                    modifier =
                        Modifier.weight(1f),

                    title = "Experience",

                    value =
                        "${currentWorker!!.experience} yrs"
                )

                ProfileStatCard(

                    modifier =
                        Modifier.weight(1f),

                    title = "Phone",

                    value =
                        currentWorker!!.phone
                )
            }

            Spacer(
                modifier = Modifier.height(22.dp)
            )

            Card(

                shape =
                    RoundedCornerShape(24.dp),

                colors =
                    CardDefaults.cardColors(
                        containerColor = Color.White
                    )
            ) {

                Row(

                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),

                    verticalAlignment =
                        Alignment.CenterVertically,

                    horizontalArrangement =
                        Arrangement.SpaceBetween
                ) {

                    Column {

                        Text(

                            text = "Availability",

                            fontWeight =
                                FontWeight.Bold,

                            fontSize = 20.sp
                        )

                        Spacer(
                            modifier =
                                Modifier.height(4.dp)
                        )

                        Text(

                            text =
                                if (currentWorker!!.availableToday)
                                    "Customers can find you"
                                else
                                    "Currently unavailable",

                            color = Color.Gray
                        )
                    }

                    Switch(

                        checked =
                            currentWorker!!.availableToday,

                        onCheckedChange = {

                            val updatedWorker =
                                currentWorker!!.copy(

                                    availableToday = it
                                )

                            WorkerRepository.updateWorker(
                                updatedWorker
                            )

                            currentWorker =
                                updatedWorker
                        }
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(22.dp)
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
                        .padding(20.dp)
                ) {

                    Text(

                        text = "Worker Details",

                        fontWeight =
                            FontWeight.Bold,

                        fontSize = 22.sp
                    )

                    Spacer(
                        modifier = Modifier.height(18.dp)
                    )

                    DetailRow(
                        "Work Type",
                        currentWorker!!.work
                    )

                    DetailRow(
                        "Location",
                        currentWorker!!.location
                    )

                    DetailRow(
                        "Daily Rate",
                        "₹${currentWorker!!.price}/day"
                    )

                    DetailRow(
                        "Phone",
                        currentWorker!!.phone
                    )

                    DetailRow(
                        "Email",
                        currentWorker!!.email
                    )

                    Spacer(
                        modifier = Modifier.height(20.dp)
                    )

                    Button(

                        onClick = {

                            onEditWorkerClick()
                        },

                        modifier =
                            Modifier.fillMaxWidth(),

                        shape =
                            RoundedCornerShape(18.dp),

                        colors =
                            ButtonDefaults.buttonColors(

                                containerColor =
                                    Color(0xFF00695C)
                            )
                    ) {

                        Text("Edit Worker Details")
                    }
                }
            }

        } else {

            Button(

                onClick = {

                    onBecomeWorkerClick()
                },

                modifier =
                    Modifier.fillMaxWidth(),

                shape =
                    RoundedCornerShape(18.dp),

                colors =
                    ButtonDefaults.buttonColors(

                        containerColor =
                            Color(0xFF00695C)
                    )
            ) {

                Text("Become Worker")
            }
        }

        Spacer(
            modifier = Modifier.height(24.dp)
        )

        OutlinedButton(

            onClick = {

                onLogout()
            },

            modifier =
                Modifier.fillMaxWidth(),

            shape =
                RoundedCornerShape(18.dp),

            colors =
                ButtonDefaults.outlinedButtonColors(

                    contentColor = Color.Red
                )
        ) {

            Text(

                text = "Logout",

                fontSize = 16.sp
            )
        }

        Spacer(
            modifier = Modifier.height(100.dp)
        )
    }
}

@Composable
fun ProfileStatCard(

    modifier: Modifier = Modifier,

    title: String,

    value: String
) {

    Card(

        modifier = modifier,

        shape =
            RoundedCornerShape(20.dp),

        colors =
            CardDefaults.cardColors(
                containerColor = Color.White
            )
    ) {

        Column(

            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),

            horizontalAlignment =
                Alignment.CenterHorizontally
        ) {

            Text(

                text = value,

                fontWeight = FontWeight.Bold,

                fontSize = 18.sp
            )

            Spacer(
                modifier = Modifier.height(6.dp)
            )

            Text(

                text = title,

                color = Color.Gray,

                fontSize = 13.sp
            )
        }
    }
}

@Composable
fun DetailRow(

    title: String,

    value: String
) {

    Column {

        Row(

            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),

            horizontalArrangement =
                Arrangement.SpaceBetween
        ) {

            Text(

                text = title,

                color = Color.Gray
            )

            Spacer(
                modifier = Modifier.width(20.dp)
            )

            Text(

                text = value,

                fontWeight = FontWeight.Medium
            )
        }

        HorizontalDivider()
    }
}