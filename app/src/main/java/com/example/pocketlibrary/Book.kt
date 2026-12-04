package com.example.pocketlibrary

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.firebase.firestore.IgnoreExtraProperties

@IgnoreExtraProperties
@Entity(tableName = "books")
data class Book(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String = "",
    val author: String? = null,
    val year: Int? = null,
    val coverId: Int? = null,
    val imagePath: String? = null,
    val coverUrl: String? = null
)
