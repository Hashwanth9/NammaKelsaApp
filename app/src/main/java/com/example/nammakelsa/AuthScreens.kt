package com.example.nammakelsa

import android.Manifest
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.firebase.auth.FirebaseAuth
import java.util.Locale

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit
) {

    val auth = FirebaseAuth.getInstance()

    LaunchedEffect(Unit) {

        val currentUser = auth.currentUser

        if (currentUser != null) {

            UserSession.email.value =
                currentUser.email ?: ""

            UserSession.name.value =
                currentUser.displayName ?: ""

            onLoginSuccess()
        }
    }

    var email by remember {
        mutableStateOf("")
    }

    var password by remember {
        mutableStateOf("")
    }

    var errorMessage by remember {
        mutableStateOf("")
    }

    var showRegister by remember {
        mutableStateOf(false)
    }

    if (showRegister) {

        RegisterScreen(

            onRegisterSuccess = {

                showRegister = false
            },

            onBackToLogin = {

                showRegister = false
            }
        )

        return
    }

    Box(

        modifier = Modifier
            .fillMaxSize()
            .background(
                Color(0xFFF5F5F5)
            )
            .padding(20.dp),

        contentAlignment = Alignment.Center
    ) {

        Card(

            shape =
                RoundedCornerShape(30.dp),

            colors =
                CardDefaults.cardColors(
                    containerColor = Color.White
                ),

            elevation =
                CardDefaults.cardElevation(
                    defaultElevation = 10.dp
                )
        ) {

            Column(

                modifier = Modifier
                    .fillMaxWidth()
                    .padding(26.dp),

                horizontalAlignment =
                    Alignment.CenterHorizontally
            ) {

                Surface(

                    shape =
                        RoundedCornerShape(50.dp),

                    color =
                        Color(0xFFE0F2F1)
                ) {

                    Text(

                        text = "NK",

                        modifier =
                            Modifier.padding(
                                horizontal = 22.dp,
                                vertical = 14.dp
                            ),

                        fontSize = 28.sp,

                        fontWeight = FontWeight.Bold,

                        color = Color(0xFF00695C)
                    )
                }

                Spacer(
                    modifier = Modifier.height(20.dp)
                )

                Text(

                    text = "Welcome Back",

                    fontSize = 30.sp,

                    fontWeight = FontWeight.Bold,

                    color = Color.Black
                )

                Spacer(
                    modifier = Modifier.height(8.dp)
                )

                Text(

                    text =
                        "Login to continue",

                    color = Color.Gray
                )

                Spacer(
                    modifier = Modifier.height(30.dp)
                )

                OutlinedTextField(

                    value = email,

                    onValueChange = {

                        email = it
                    },

                    label = {

                        Text("Email")
                    },

                    modifier =
                        Modifier.fillMaxWidth(),

                    shape =
                        RoundedCornerShape(18.dp),

                    keyboardOptions =
                        KeyboardOptions(
                            keyboardType =
                                KeyboardType.Email
                        )
                )

                Spacer(
                    modifier = Modifier.height(18.dp)
                )

                OutlinedTextField(

                    value = password,

                    onValueChange = {

                        password = it
                    },

                    label = {

                        Text("Password")
                    },

                    visualTransformation =
                        PasswordVisualTransformation(),

                    modifier =
                        Modifier.fillMaxWidth(),

                    shape =
                        RoundedCornerShape(18.dp)
                )

                Spacer(
                    modifier = Modifier.height(28.dp)
                )

                Button(

                    onClick = {

                        auth.signInWithEmailAndPassword(
                            email,
                            password
                        )
                            .addOnCompleteListener { task ->

                                if (task.isSuccessful) {

                                    val user =
                                        auth.currentUser

                                    UserSession.email.value =
                                        email

                                    UserSession.name.value =
                                        user?.displayName ?: ""

                                    onLoginSuccess()

                                } else {

                                    errorMessage =
                                        task.exception?.message
                                            ?: "Login Failed"
                                }
                            }
                    },

                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(56.dp),

                    shape =
                        RoundedCornerShape(18.dp),

                    colors =
                        ButtonDefaults.buttonColors(

                            containerColor =
                                Color(0xFF00695C)
                        )
                ) {

                    Text(

                        text = "Login",

                        color = Color.White,

                        fontSize = 17.sp
                    )
                }

                Spacer(
                    modifier = Modifier.height(14.dp)
                )

                TextButton(

                    onClick = {

                        showRegister = true
                    }
                ) {

                    Text(

                        text =
                            "Don't have an account? Register",

                        color =
                            Color(0xFF00695C)
                    )
                }

                if (errorMessage.isNotEmpty()) {

                    Spacer(
                        modifier = Modifier.height(10.dp)
                    )

                    Text(

                        text = errorMessage,

                        color = Color.Red
                    )
                }
            }
        }
    }
}

@Composable
fun RegisterScreen(

    onRegisterSuccess: () -> Unit,

    onBackToLogin: () -> Unit
) {

    val auth = FirebaseAuth.getInstance()

    var name by remember {
        mutableStateOf("")
    }

    var location by remember {
        mutableStateOf("")
    }

    var email by remember {
        mutableStateOf("")
    }

    var password by remember {
        mutableStateOf("")
    }

    var errorMessage by remember {
        mutableStateOf("")
    }

    var currentLatitude by remember {
        mutableDoubleStateOf(0.0)
    }

    var currentLongitude by remember {
        mutableDoubleStateOf(0.0)
    }

    val context =
        LocalContext.current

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

                                location =
                                    addresses[0]
                                        .getAddressLine(0)

                                currentLatitude =
                                    currentLocation.latitude

                                currentLongitude =
                                    currentLocation.longitude
                            }
                        }
                    }
            }
        }

    Box(

        modifier = Modifier
            .fillMaxSize()
            .background(
                Color(0xFFF5F5F5)
            )
    ) {

        Column(

            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(
                    rememberScrollState()
                )
                .padding(20.dp),

            horizontalAlignment =
                Alignment.CenterHorizontally,

            verticalArrangement =
                Arrangement.Center
        ) {

            Card(

                shape =
                    RoundedCornerShape(30.dp),

                colors =
                    CardDefaults.cardColors(
                        containerColor = Color.White
                    ),

                elevation =
                    CardDefaults.cardElevation(
                        defaultElevation = 10.dp
                    )
            ) {

                Column(

                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(26.dp),

                    horizontalAlignment =
                        Alignment.CenterHorizontally
                ) {

                    Surface(

                        shape =
                            RoundedCornerShape(50.dp),

                        color =
                            Color(0xFFE0F2F1)
                    ) {

                        Text(

                            text = "NK",

                            modifier =
                                Modifier.padding(
                                    horizontal = 22.dp,
                                    vertical = 14.dp
                                ),

                            fontSize = 28.sp,

                            fontWeight = FontWeight.Bold,

                            color = Color(0xFF00695C)
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(18.dp)
                    )

                    Text(

                        text = "Create Account",

                        fontSize = 28.sp,

                        fontWeight = FontWeight.Bold,

                        color = Color.Black
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    Text(

                        text =
                            "Register to continue",

                        color = Color.Gray
                    )

                    Spacer(
                        modifier = Modifier.height(28.dp)
                    )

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

                        modifier =
                            Modifier.fillMaxWidth(),

                        shape =
                            RoundedCornerShape(18.dp)
                    )

                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )

                    OutlinedTextField(

                        value = location,

                        onValueChange = {

                            location = it
                        },

                        label = {

                            Text("Location")
                        },

                        modifier =
                            Modifier.fillMaxWidth(),

                        shape =
                            RoundedCornerShape(18.dp)
                    )

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    OutlinedButton(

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

                                                currentLatitude =
                                                    currentLocation.latitude

                                                currentLongitude =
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

                        modifier =
                            Modifier.fillMaxWidth(),

                        shape =
                            RoundedCornerShape(16.dp)
                    ) {

                        Text(
                            "Use Current Location"
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )

                    OutlinedTextField(

                        value = email,

                        onValueChange = {

                            email = it
                        },

                        label = {

                            Text("Email")
                        },

                        keyboardOptions =
                            KeyboardOptions(
                                keyboardType =
                                    KeyboardType.Email
                            ),

                        modifier =
                            Modifier.fillMaxWidth(),

                        shape =
                            RoundedCornerShape(18.dp)
                    )

                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )

                    OutlinedTextField(

                        value = password,

                        onValueChange = {

                            password = it
                        },

                        label = {

                            Text("Password")
                        },

                        visualTransformation =
                            PasswordVisualTransformation(),

                        modifier =
                            Modifier.fillMaxWidth(),

                        shape =
                            RoundedCornerShape(18.dp)
                    )

                    Spacer(
                        modifier = Modifier.height(28.dp)
                    )

                    Button(

                        onClick = {

                            auth.createUserWithEmailAndPassword(
                                email,
                                password
                            )
                                .addOnCompleteListener { task ->

                                    if (task.isSuccessful) {

                                        val user =
                                            auth.currentUser

                                        val profileUpdates =
                                            com.google.firebase.auth
                                                .UserProfileChangeRequest
                                                .Builder()
                                                .setDisplayName(name)
                                                .build()

                                        user?.updateProfile(
                                            profileUpdates
                                        )

                                        UserSession.name.value =
                                            name

                                        UserSession.location.value =
                                            location

                                        UserSession.latitude.value =
                                            currentLatitude

                                        UserSession.longitude.value =
                                            currentLongitude

                                        UserSession.email.value =
                                            email

                                        onRegisterSuccess()

                                    } else {

                                        errorMessage =
                                            task.exception?.message
                                                ?: "Registration Failed"
                                    }
                                }
                        },

                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .height(56.dp),

                        shape =
                            RoundedCornerShape(18.dp),

                        colors =
                            ButtonDefaults.buttonColors(

                                containerColor =
                                    Color(0xFF00695C)
                            )
                    ) {

                        Text(

                            text = "Register",

                            color = Color.White,

                            fontSize = 17.sp
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(14.dp)
                    )

                    TextButton(

                        onClick = {

                            onBackToLogin()
                        }
                    ) {

                        Text(

                            text =
                                "Already have an account? Login",

                            color =
                                Color(0xFF00695C)
                        )
                    }

                    if (errorMessage.isNotEmpty()) {

                        Spacer(
                            modifier = Modifier.height(10.dp)
                        )

                        Text(

                            text = errorMessage,

                            color = Color.Red
                        )
                    }
                }
            }
        }
    }
}