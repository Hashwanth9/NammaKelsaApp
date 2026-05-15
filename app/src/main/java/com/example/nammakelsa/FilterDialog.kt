package com.example.nammakelsa

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.ExperimentalLayoutApi

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FilterDialog(

    workers: List<Worker>,

    selectedWork: String,

    selectedLocation: String,

    availableToday: Boolean,

    maxDistanceKm: Float,

    onDismiss: () -> Unit,

    onApply: (

        String,
        String,
        Boolean,
        Float

    ) -> Unit
) {

    var workType by remember {

        mutableStateOf(selectedWork)
    }

    var location by remember {

        mutableStateOf(selectedLocation)
    }

    var available by remember {

        mutableStateOf(availableToday)
    }

    var maxDistanceState by remember {

        mutableStateOf(maxDistanceKm)
    }

    var showAllWorks by remember {

        mutableStateOf(false)
    }

    val dynamicWorks = remember(workers) {

        workers.map {

            it.work

        }.distinct()
    }

    val visibleWorks =

        if (showAllWorks)
            dynamicWorks
        else
            dynamicWorks.take(4)

    AlertDialog(

        onDismissRequest = {

            onDismiss()
        },

        confirmButton = {

            Button(

                onClick = {

                    onApply(

                        workType,
                        location,
                        available,
                        maxDistanceState
                    )
                }
            ) {

                Text("Apply")
            }
        },

        dismissButton = {

            TextButton(

                onClick = {

                    workType = ""

                    location = ""

                    available = false

                    maxDistanceState = 0f
                }
            ) {

                Text("Clear Filters")
            }

            TextButton(

                onClick = {

                    onDismiss()
                }
            ) {

                Text("Cancel")
            }
        },

        title = {

            Text("Filters")
        },

        text = {

            Column(

                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(
                        rememberScrollState()
                    )
            ) {

                Text(

                    text = "Work Type",

                    style =
                        MaterialTheme.typography.titleMedium
                )

                Spacer(
                    modifier = Modifier.height(10.dp)
                )

                FlowRow(

                    horizontalArrangement =
                        Arrangement.spacedBy(8.dp),

                    verticalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    visibleWorks.forEach { work ->

                        FilterChip(

                            selected =
                                workType == work,

                            onClick = {

                                workType = work
                            },

                            label = {

                                Text(work)
                            }
                        )
                    }
                }

                if (

                    dynamicWorks.size > 4
                ) {

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    TextButton(

                        onClick = {

                            showAllWorks =
                                !showAllWorks
                        }
                    ) {

                        Text(

                            if (showAllWorks)
                                "Show Less"
                            else
                                "+ More"
                        )
                    }
                }

                Spacer(
                    modifier = Modifier.height(20.dp)
                )

                Text(

                    text = "Location",

                    style =
                        MaterialTheme.typography.titleMedium
                )

                Spacer(
                    modifier = Modifier.height(10.dp)
                )

                OutlinedTextField(

                    value = location,

                    onValueChange = {

                        location = it
                    },

                    label = {

                        Text("Search Location")
                    },

                    modifier =
                        Modifier.fillMaxWidth()
                )

                Spacer(
                    modifier = Modifier.height(20.dp)
                )

                Text(

                    text = "Availability",

                    style =
                        MaterialTheme.typography.titleMedium
                )

                Spacer(
                    modifier = Modifier.height(10.dp)
                )

                Row {

                    Checkbox(

                        checked = available,

                        onCheckedChange = {

                            available = it
                        }
                    )

                    Text(

                        text = "Available Today",

                        modifier =
                            Modifier.padding(top = 12.dp)
                    )
                }

                Spacer(
                    modifier = Modifier.height(20.dp)
                )

                Text(

                    text = "Distance Filter",

                    style =
                        MaterialTheme.typography.titleMedium
                )

                Spacer(
                    modifier = Modifier.height(10.dp)
                )

                Row(

                    horizontalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    listOf(

                        5f,
                        10f,
                        15f

                    ).forEach { km ->

                        FilterChip(

                            selected =
                                maxDistanceState == km,

                            onClick = {

                                maxDistanceState = km
                            },

                            label = {

                                Text("${km.toInt()} km")
                            }
                        )
                    }
                }

                Spacer(
                    modifier = Modifier.height(10.dp)
                )

                Row(

                    horizontalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    listOf(

                        50f,
                        100f

                    ).forEach { km ->

                        FilterChip(

                            selected =
                                maxDistanceState == km,

                            onClick = {

                                maxDistanceState = km
                            },

                            label = {

                                Text("${km.toInt()} km")
                            }
                        )
                    }
                }

                Spacer(
                    modifier = Modifier.height(10.dp)
                )

                Row {

                    FilterChip(

                        selected =
                            maxDistanceState == 500f,

                        onClick = {

                            maxDistanceState = 500f
                        },

                        label = {

                            Text("500 km")
                        }
                    )
                }

                Spacer(
                    modifier = Modifier.height(12.dp)
                )


            }
        }
    )
}