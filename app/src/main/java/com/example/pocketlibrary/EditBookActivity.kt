package com.example.pocketlibrary

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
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
import java.io.File
import java.io.FileOutputStream

class EditBookActivity : AppCompatActivity() {

    private lateinit var viewModel: BookViewModel
    private var currentBookId: Int = 0
    private var currentImagePath: String? = null

    private lateinit var titleInput: EditText
    private lateinit var authorInput: EditText
    private lateinit var yearInput: EditText
    private lateinit var coverPreview: ImageView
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
                    coverPreview.setImageBitmap(imageBitmap)
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_book)

        val db = Room.databaseBuilder(applicationContext, AppDatabase::class.java, "books.db")
            .fallbackToDestructiveMigration()
            .build()
        val repo = BookRepository(RetrofitInstance.api, db.bookDao())
        val factory = BookViewModelFactory(repo)
        viewModel = ViewModelProvider(this, factory)[BookViewModel::class.java]

        titleInput = findViewById(R.id.editBookTitle)
        authorInput = findViewById(R.id.editBookAuthor)
        yearInput = findViewById(R.id.editBookYear)
        coverPreview = findViewById(R.id.editBookCover)
        saveButton = findViewById(R.id.saveEditedBookButton)
        cameraButton = findViewById(R.id.cameraButton)

        currentBookId = intent.getIntExtra("book_id", 0)
        val title = intent.getStringExtra("title") ?: ""
        val author = intent.getStringExtra("author") ?: ""
        val year = intent.getIntExtra("year", 0)

        titleInput.setText(title)
        authorInput.setText(author)
        yearInput.setText(if (year != 0) year.toString() else "")

        cameraButton.setOnClickListener {
            val cameraIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            cameraLauncher.launch(cameraIntent)
        }

        saveButton.setOnClickListener {
            val updatedBook = Book(
                id = currentBookId,
                title = titleInput.text.toString(),
                author = authorInput.text.toString(),
                year = yearInput.text.toString().toIntOrNull(),
                imagePath = currentImagePath,
                coverId = null,
                coverUrl = null
            )

            viewModel.updateBook(updatedBook)
            Toast.makeText(this, "Book updated successfully!", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}
