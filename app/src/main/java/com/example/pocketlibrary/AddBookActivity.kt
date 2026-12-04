package com.example.pocketlibrary

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.room.Room
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream

class AddBookActivity : AppCompatActivity() {

    private lateinit var viewModel: BookViewModel
    private lateinit var imagePreview: ImageView
    private var currentImagePath: String? = null

    private lateinit var titleInput: EditText
    private lateinit var authorInput: EditText
    private lateinit var yearInput: EditText
    private lateinit var saveButton: Button
    private lateinit var cameraButton: Button

    private val cameraLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val imageBitmap = result.data?.extras?.get("data") as? Bitmap
                if (imageBitmap != null) {
                    val file = File(cacheDir, "book_${System.currentTimeMillis()}.jpg")
                    FileOutputStream(file).use { out ->
                        imageBitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
                    }
                    currentImagePath = file.absolutePath
                    imagePreview.setImageBitmap(imageBitmap)
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_book)

        val db = Room.databaseBuilder(applicationContext, AppDatabase::class.java, "books.db")
            .fallbackToDestructiveMigration()
            .build()
        val repo = BookRepository(RetrofitInstance.api, db.bookDao())
        val factory = BookViewModelFactory(repo)
        viewModel = ViewModelProvider(this, factory)[BookViewModel::class.java]

        titleInput = findViewById(R.id.titleInput)
        authorInput = findViewById(R.id.authorInput)
        yearInput = findViewById(R.id.yearInput)
        imagePreview = findViewById(R.id.imagePreview)
        saveButton = findViewById(R.id.saveButton)
        cameraButton = findViewById(R.id.cameraButton)

        cameraButton.setOnClickListener {
            val cameraIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            cameraLauncher.launch(cameraIntent)
        }

        saveButton.setOnClickListener {
            val title = titleInput.text.toString().trim()
            val author = authorInput.text.toString().trim()
            val year = yearInput.text.toString().toIntOrNull()

            if (title.isNotEmpty() && author.isNotEmpty()) {
                val book = Book(
                    title = title,
                    author = author,
                    year = year,
                    imagePath = currentImagePath,
                    coverUrl = null,
                    coverId = null
                )

                CoroutineScope(Dispatchers.IO).launch {
                    viewModel.addBook(book)
                }

                Toast.makeText(this, "Book saved successfully!", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "Please enter both title and author", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
