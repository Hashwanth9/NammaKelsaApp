package com.example.nammakelsa

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.android.libraries.places.api.Places
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import android.location.Geocoder
import android.location.Location
import androidx.core.content.ContextCompat
import android.Manifest
import android.content.pm.PackageManager
import com.google.android.gms.location.LocationServices
import java.util.Locale
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import android.content.Intent

@Composable
fun WorkerScreen(

    existingWorker: Worker? = null,

    onSaveWorker: (Worker) -> Unit
) {

    if (!Places.isInitialized()) {

        Places.initialize(

            LocalContext.current,
            "AIzaSyBHnsiagAKsKtLu-irxO2myZg0N70SlJK8"
        )

    }
    val context =
        LocalContext.current

    val fusedLocationClient =
        LocationServices
            .getFusedLocationProviderClient(
                context
            )


    var name by remember {
        mutableStateOf(
            existingWorker?.name ?: ""
        )
    }

    var email by remember {
        mutableStateOf(UserSession.email.value)
    }

    var phone by remember {
        mutableStateOf(
            existingWorker?.phone ?: ""
        )    }

    var work by remember {
        mutableStateOf(
            existingWorker?.work ?: ""
        )    }

    var price by remember {
        mutableStateOf(
            existingWorker?.price ?: ""
        )    }

    var experience by remember {
        mutableStateOf(
            existingWorker?.experience ?: ""
        )    }

    var location by remember {
        mutableStateOf(
            existingWorker?.location ?: ""
        )    }
    var latitude by remember {

        mutableStateOf(
            existingWorker?.latitude ?: 0.0
        )
    }

    var longitude by remember {

        mutableStateOf(
            existingWorker?.longitude ?: 0.0
        )
    }
    val permissionLauncher =
        rememberLauncherForActivityResult(

            RequestPermission()

        ) { granted ->

            if (granted) {

                fusedLocationClient
                    .lastLocation
                    .addOnSuccessListener { currentLocation: Location? ->

                        if (currentLocation != null) {

                            val geocoder =
                                Geocoder(
                                    context,
                                    Locale.getDefault()
                                )

                            val addresses =
                                geocoder.getFromLocation(

                                    currentLocation.latitude,

                                    currentLocation.longitude,

                                    1
                                )

                            if (!addresses.isNullOrEmpty()) {

                                location =
                                    addresses[0]
                                        .getAddressLine(0)
                                latitude =
                                    currentLocation.latitude

                                longitude =
                                    currentLocation.longitude
                            }
                        }
                    }
            }
        }

    var availableToday by remember {
        mutableStateOf(
            existingWorker?.availableToday ?: true
        )    }

    var imageUris by remember {

        mutableStateOf(
            existingWorker?.imageUris
                ?: listOf()
        )    }

    val launcher =
        rememberLauncherForActivityResult(
            contract =
                ActivityResultContracts.OpenMultipleDocuments()        ) { uris ->

            uris.forEach { uri ->

                context.contentResolver
                    .takePersistableUriPermission(

                        uri,

                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
            }

            imageUris =
                imageUris + uris.map {

                    it.toString()
                }
        }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
            .verticalScroll(
                rememberScrollState()
            )
    ) {

        Text(
            text = "Become Worker",

            style =
                MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = name,

            onValueChange = {

                name =
    it.filter { char ->

        char.isLetter() ||
                char.isWhitespace()
    }
            },

            label = {

                Text("Name")
            },

            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = email,

            onValueChange = {

                email = it
            },

            label = {

                Text("Email")
            },

            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = phone,

            onValueChange = {

                phone =
    it.filter { char ->

        char.isDigit()

    }.take(10)
            },

            label = {

                Text("Phone")
            },

            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = work,

            onValueChange = {

                work =
    it.filter { char ->

        char.isLetter() ||
                char.isWhitespace()
    }
            },

            label = {

                Text("Work Type")
            },

            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = price,

            onValueChange = {

                price =
    it.filter { char ->

        char.isDigit()
    }
            },

            label = {

                Text("Price")
            },

            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = experience,

            onValueChange = {

                experience =
    it.filter { char ->

        char.isDigit()
    }
            },

            label = {

                Text("Experience in years")
            },

            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = location,

            onValueChange = {

                location = it
            },

            label = {

                Text("Location (Map Search)")
            },

            placeholder = {

                Text("Search area/location")
            },

            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))
        Button(

            onClick = {

                if (

                    ContextCompat.checkSelfPermission(

                        context,

                        Manifest.permission
                            .ACCESS_FINE_LOCATION

                    ) == PackageManager.PERMISSION_GRANTED

                ) {

                    fusedLocationClient
                        .lastLocation
                        .addOnSuccessListener { currentLocation: Location? ->

                            if (currentLocation != null) {

                                val geocoder =
                                    Geocoder(
                                        context,
                                        Locale.getDefault()
                                    )

                                val addresses =
                                    geocoder.getFromLocation(

                                        currentLocation.latitude,

                                        currentLocation.longitude,

                                        1
                                    )

                                if (!addresses.isNullOrEmpty()) {

                                    location =
                                        addresses[0]
                                            .getAddressLine(0)
                                    latitude =
                                        currentLocation.latitude

                                    longitude =
                                        currentLocation.longitude
                                }
                            }
                        }

                } else {

                    permissionLauncher.launch(

                        Manifest.permission
                            .ACCESS_FINE_LOCATION
                    )
                }
            },

            modifier = Modifier.fillMaxWidth()
        ) {

            Text("Use Current Location")
        }

        Spacer(
            modifier = Modifier.height(12.dp)
        )

        Row {

            Checkbox(
                checked = availableToday,

                onCheckedChange = {

                    availableToday = it
                }
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text("Available Today")
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {

                launcher.launch(

                    arrayOf("image/*")
                )            },

            modifier = Modifier.fillMaxWidth()
        ) {

            Text("Upload Work Images")
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (imageUris.isNotEmpty()) {

            Text(

                text = "Selected Images"
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            LazyRow(

                horizontalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                items(imageUris) { image ->

                    Column {

                        AsyncImage(

                            model = image,

                            contentDescription = null,

                            modifier = Modifier
                                .size(140.dp)
                                .clip(
                                    RoundedCornerShape(16.dp)
                                ),

                            contentScale =
                                ContentScale.Crop
                        )

                        Spacer(
                            modifier =
                                Modifier.height(6.dp)
                        )

                        Button(

                            onClick = {

                                imageUris =
                                    imageUris.filter {

                                        it != image
                                    }
                            }

                        ) {

                            Text("Remove")
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {

                val worker = Worker(

                    name = name,

                    email = email,

                    phone = phone,

                    work = work,

                    price = price,

                    location = location,

                    experience = experience,

                    availableToday = availableToday,

                    imageUris = imageUris,

                    latitude = latitude,

                    longitude = longitude


                )

                onSaveWorker(worker)
            },

            modifier = Modifier.fillMaxWidth()
        ) {

            Text("Save Worker")
        }

        Spacer(modifier = Modifier.height(100.dp))
    }
}