package com.rayhan439.post5

import android.net.Uri

data class Post(
    val id: Int,
    var username: String,
    var caption: String,
    var imageUri: Uri
)