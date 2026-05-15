package com.example.nammakelsa

import android.Manifest
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.nammakelsa.ui.theme.NammaKelsaTheme
import com.google.android.gms.location.LocationServices
import java.util.Locale
import androidx.compose.foundation.shape.RoundedCornerShape

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        AppCompatDelegate.setDefaultNightMode(
            AppCompatDelegate.MODE_NIGHT_NO
        )

        setContent {

            NammaKelsaTheme {

                var currentScreen by remember {

                    mutableStateOf(
                        if (UserSession.email.value.isEmpty())
                            "login"
                        else
                            "home"
                    )
                }

                when (currentScreen) {

                    "splash" -> {

                        SplashScreen(

                            onSplashFinished = {

                                currentScreen = "login"
                            }
                        )
                    }

                    "login" -> {

                        LoginScreen(

                            onLoginSuccess = {

                                currentScreen = "home"
                            }
                        )
                    }

                    "home" -> {

                        if (UserSession.email.value.isEmpty()) {

                            currentScreen = "login"

                        } else {

                            NammaKelsaUI(

                                onLogout = {

                                    com.google.firebase.auth.FirebaseAuth
                                        .getInstance()
                                        .signOut()

                                    UserSession.email.value = ""
                                    UserSession.name.value = ""
                                    UserSession.location.value = ""

                                    currentScreen = "login"
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NammaKelsaUI(

    onLogout: () -> Unit
) {

    val workers = remember {

        mutableStateListOf<Worker>()
    }

    var isLoading by remember {

        mutableStateOf(true)
    }

    var selectedWorker by remember {

        mutableStateOf<Worker?>(null)
    }

    var selectedBottomItem by remember {

        mutableStateOf("home")
    }

    var showWorkerScreen by remember {

        mutableStateOf(false)
    }

    var editingWorker by remember {

        mutableStateOf<Worker?>(null)
    }

    var showEditProfileDialog by remember {

        mutableStateOf(false)
    }

    var showFilterDialog by remember {

        mutableStateOf(false)
    }

    var searchText by remember {

        mutableStateOf("")
    }

    var selectedWorkFilter by remember {

        mutableStateOf("")
    }

    var selectedLocationFilter by remember {

        mutableStateOf("")
    }

    var availableTodayFilter by remember {

        mutableStateOf(false)
    }

    var maxDistanceKm by remember {

        mutableStateOf(0f)
    }

    LaunchedEffect(Unit) {

        WorkerRepository.startRealtimeUpdates {

            workers.clear()

            workers.addAll(
                WorkerRepository.workers
            )

            isLoading = false
        }
    }

    BackHandler(

        enabled =
            selectedWorker != null ||
                    showWorkerScreen
    ) {

        when {

            selectedWorker != null -> {

                selectedWorker = null
            }

            showWorkerScreen -> {

                showWorkerScreen = false
            }
        }
    }

    val filteredWorkers = workers.filter { worker ->

        val matchesSearch =

            worker.name.contains(
                searchText,
                true
            ) ||

                    worker.work.contains(
                        searchText,
                        true
                    ) ||

                    worker.location.contains(
                        searchText,
                        true
                    )

        val matchesWork =

            selectedWorkFilter.isEmpty() ||
                    worker.work == selectedWorkFilter

        val matchesLocation =

            selectedLocationFilter.isEmpty() ||

                    worker.location.contains(
                        selectedLocationFilter,
                        true
                    )

        val matchesAvailability =

            !availableTodayFilter ||
                    worker.availableToday

        val distance =

            calculateDistance(

                UserSession.latitude.value,
                UserSession.longitude.value,

                worker.latitude,
                worker.longitude
            )

        val matchesDistance =

            maxDistanceKm == 0f ||
                    distance <= maxDistanceKm

        matchesSearch &&
                matchesWork &&
                matchesLocation &&
                matchesAvailability &&
                matchesDistance
    }

    Scaffold(

        bottomBar = {

            NavigationBar {

                NavigationBarItem(

                    selected =
                        selectedBottomItem == "home",

                    onClick = {

                        selectedBottomItem = "home"

                        selectedWorker = null

                        searchText = ""

                        selectedWorkFilter = ""

                        selectedLocationFilter = ""

                        availableTodayFilter = false
                    },

                    icon = {

                        Icon(
                            Icons.Default.Home,
                            null
                        )
                    },

                    label = {

                        Text("Home")
                    }
                )

                NavigationBarItem(

                    selected =
                        selectedBottomItem == "profile",

                    onClick = {

                        selectedBottomItem = "profile"

                        selectedWorker = null
                    },

                    icon = {

                        Icon(
                            Icons.Default.Person,
                            null
                        )
                    },

                    label = {

                        Text("Profile")
                    }
                )
            }
        }

    ) { paddingValues ->
        if (showEditProfileDialog) {

            var editedName by remember {

                mutableStateOf(UserSession.name.value)
            }

            var editedLocation by remember {

                mutableStateOf(UserSession.location.value)
            }

            AlertDialog(

                onDismissRequest = {

                    showEditProfileDialog = false
                },

                title = {

                    Text("Edit Profile")
                },

                text = {

                    Column {

                        OutlinedTextField(

                            value = editedName,

                            onValueChange = {

                                editedName =
                                    it.filter { char ->

                                        char.isLetter() ||
                                                char.isWhitespace()
                                    }
                            },

                            label = {

                                Text("Name")
                            }
                        )

                        Spacer(
                            modifier = Modifier.height(12.dp)
                        )

                        OutlinedTextField(

                            value = editedLocation,

                            onValueChange = {

                                editedLocation = it
                            },

                            label = {

                                Text("Location")
                            }
                        )

                        Spacer(
                            modifier = Modifier.height(12.dp)
                        )

                        val context = LocalContext.current

                        val fusedLocationClient =
                            LocationServices
                                .getFusedLocationProviderClient(
                                    context
                                )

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

                                                    editedLocation =
                                                        addresses[0]
                                                            .getAddressLine(0)
                                                    UserSession.latitude.value =
                                                        currentLocation.latitude

                                                    UserSession.longitude.value =
                                                        currentLocation.longitude
                                                }
                                            }
                                        }
                                }
                            }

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

                                                    editedLocation =
                                                        addresses[0]
                                                            .getAddressLine(0)
                                                    UserSession.latitude.value =
                                                        currentLocation.latitude

                                                    UserSession.longitude.value =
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
                    }
                },

                confirmButton = {

                    Button(

                        onClick = {

                            UserSession.name.value =
                                editedName

                            UserSession.location.value =
                                editedLocation

                            showEditProfileDialog = false
                        }
                    ) {

                        Text("Save")
                    }
                },

                dismissButton = {

                    TextButton(

                        onClick = {

                            showEditProfileDialog = false
                        }
                    ) {

                        Text("Cancel")
                    }
                }
            )
        }

        if (showFilterDialog) {

            FilterDialog(

                workers = workers,

                selectedWork =
                    selectedWorkFilter,

                selectedLocation =
                    selectedLocationFilter,

                availableToday =
                    availableTodayFilter,

                maxDistanceKm =
                    maxDistanceKm,

                onDismiss = {

                    showFilterDialog = false
                },

                onApply = {

                        work,
                        location,
                        available,
                        distance ->

                    selectedWorkFilter = work

                    selectedLocationFilter = location

                    availableTodayFilter = available

                    maxDistanceKm = distance

                    showFilterDialog = false
                }
            )
        }

        if (selectedWorker != null) {

            WorkerDetailsScreen(

                worker = selectedWorker!!,

                onBackClick = {

                    selectedWorker = null
                },

                updateWorker = { updatedWorker ->

                    val index =
                        workers.indexOfFirst {

                            it.email == updatedWorker.email
                        }

                    if (index != -1) {

                        workers[index] = updatedWorker
                    }

                    WorkerRepository.updateWorker(
                        updatedWorker
                    )

                    selectedWorker = updatedWorker
                }
            )

        } else if (showWorkerScreen) {

            WorkerScreen(

                existingWorker = editingWorker,

                onSaveWorker = { worker ->

                    if (editingWorker != null) {

                        WorkerRepository.updateWorker(
                            worker
                        )

                    } else {

                        WorkerRepository.addWorker(
                            worker
                        )
                    }

                    editingWorker = null

                    showWorkerScreen = false

                    selectedBottomItem = "profile"
                }
            )

        } else if (
            selectedBottomItem == "profile"
        ) {

            ProfileScreen(

                onBecomeWorkerClick = {

                    showWorkerScreen = true
                },

                onEditProfileClick = {

                    showEditProfileDialog = true
                },

                onEditWorkerClick = {

                    editingWorker =
                        WorkerRepository.workers.find {

                            it.email ==
                                    UserSession.email.value
                        }

                    showWorkerScreen = true
                },

                onLogout = {

                    selectedWorker = null

                    showWorkerScreen = false

                    UserSession.email.value = ""
                    UserSession.name.value = ""
                    UserSession.location.value = ""

                    onLogout()
                }
            )

        } else {

            Column(

                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
            ) {

                Card(

                    modifier =
                        Modifier.fillMaxWidth(),

                    shape =
                        RoundedCornerShape(28.dp),

                    colors =
                        CardDefaults.cardColors(

                            containerColor =
                                Color(0xFF00695C)
                        )
                ) {

                    Column(

                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {

                        Text(

                            text = "Find Skilled Workers",

                            color = Color.White,

                            fontSize = 28.sp,

                            fontWeight = FontWeight.Bold
                        )

                        Spacer(
                            modifier = Modifier.height(10.dp)
                        )

                        Text(

                            text =
                                "User Lat: ${UserSession.latitude.value}",

                            color = Color.White
                        )

                        Text(

                            text =
                                "User Lon: ${UserSession.longitude.value}",

                            color = Color.White
                        )
                    }
                }

                Spacer(
                    modifier =
                        Modifier.height(16.dp)
                )

                Row(

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    OutlinedTextField(

                        value = searchText,

                        onValueChange = {

                            searchText = it
                        },

                        leadingIcon = {

                            Icon(
                                Icons.Default.Search,
                                null
                            )
                        },

                        placeholder = {

                            Text(
                                "Search workers"
                            )
                        },

                        modifier =
                            Modifier.weight(1f)
                    )

                    Spacer(
                        modifier =
                            Modifier.width(10.dp)
                    )

                    IconButton(

                        onClick = {

                            showFilterDialog = true
                        }
                    ) {

                        Icon(

                            Icons.AutoMirrored
                                .Filled.List,

                            contentDescription = null
                        )
                    }
                }

                Spacer(
                    modifier =
                        Modifier.height(20.dp)
                )

                if (filteredWorkers.isEmpty()) {

                    Box(

                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 40.dp),

                        contentAlignment =
                            Alignment.Center
                    ) {

                        Text(

                            text = "No workers found",

                            fontSize = 18.sp,

                            color = Color.Gray
                        )
                    }
                }

                if (isLoading) {

                    Box(

                        modifier = Modifier
                            .fillMaxSize(),

                        contentAlignment =
                            Alignment.Center
                    ) {

                        CircularProgressIndicator()
                    }

                } else {

                    LazyVerticalGrid(

                        modifier =
                            Modifier.weight(1f),

                        columns =
                            GridCells.Fixed(2),

                        horizontalArrangement =
                            Arrangement.spacedBy(12.dp),

                        verticalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {

                        items(filteredWorkers) { worker ->

                            WorkerCard(

                                worker = worker,

                                onClick = {

                                    selectedWorker = worker
                                }
                            )
                        }

                        item {

                            Spacer(
                                modifier =
                                    Modifier.height(100.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

fun calculateDistance(

    lat1: Double,
    lon1: Double,

    lat2: Double,
    lon2: Double

): Float {

    val results =
        FloatArray(1)

    android.location.Location.distanceBetween(

        lat1,
        lon1,

        lat2,
        lon2,

        results
    )

    return results[0] / 1000f
}