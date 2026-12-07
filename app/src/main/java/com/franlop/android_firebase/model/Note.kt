package com.franlop.android_firebase.model

import com.google.firebase.firestore.Exclude

data class Note(
    @get:Exclude val id: String? = null,
    val userId: String = "",
    val title: String = "",
    val content: String = ""
)
