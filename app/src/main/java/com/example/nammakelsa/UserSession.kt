package com.example.nammakelsa

import androidx.compose.runtime.mutableStateOf

object UserSession {

    var name =
        mutableStateOf("")

    var email =
        mutableStateOf("")

    var location =
        mutableStateOf("")

    var latitude =
        mutableStateOf(0.0)

    var longitude =
        mutableStateOf(0.0)
}