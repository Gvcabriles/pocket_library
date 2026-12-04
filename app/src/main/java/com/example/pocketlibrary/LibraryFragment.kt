package com.example.pocketlibrary

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.ContactsContract
import android.view.*
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.room.Room

class LibraryFragment : Fragment() {
    private lateinit var viewModel: BookViewModel
    private lateinit var adapter: LibraryAdapter
    private var selectedBookToShare: Book? = null

    private val contactPickerLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK && result.data != null) {
                val contractUri = result.data!!.data ?: return@registerForActivityResult
                shareBookWithContact(contractUri)
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val views = inflater.inflate(R.layout.fragment_library, container, false)

        val searchInput = views.findViewById<EditText>(R.id.librarySearchInput)
        val recycler = views.findViewById<RecyclerView>(R.id.libraryRecyclerView)
        val addBookButton = views.findViewById<Button>(R.id.addBookButton)

        recycler.layoutManager = LinearLayoutManager(requireContext())

        val db = Room.databaseBuilder(requireContext(), AppDatabase::class.java, "books.db")
            .fallbackToDestructiveMigration()
            .build()
        val repo = BookRepository(RetrofitInstance.api, db.bookDao())
        val factory = BookViewModelFactory(repo)
        viewModel = ViewModelProvider(this, factory)[BookViewModel::class.java]

        adapter = LibraryAdapter(
            onEditClick = { book ->
                val intent = Intent(requireContext(), EditBookActivity::class.java)
                intent.putExtra("book_id", book.id)
                intent.putExtra("title", book.title)
                intent.putExtra("author", book.author)
                intent.putExtra("year", book.year)
                startActivity(intent)
            },
            onDeleteClick = { book ->
                viewModel.deleteBook(book)
                Toast.makeText(requireContext(), "Book Deleted", Toast.LENGTH_SHORT).show()
            },
            onShareClick = { book ->
                selectedBookToShare = book
                val contactIntent = Intent(Intent.ACTION_PICK, ContactsContract.Contacts.CONTENT_URI)
                contactPickerLauncher.launch(contactIntent)
            }
        )

        recycler.adapter = adapter

        viewModel.allBooks.observe(viewLifecycleOwner) {
            adapter.submitList(it)
        }

        searchInput.setOnEditorActionListener { _, _, _ ->
            val query = searchInput.text.toString().trim()
            if (query.isNotEmpty()) viewModel.searchLocalBooks(query)
            true
        }

        addBookButton.setOnClickListener {
            val intent = Intent(requireContext(), AddBookActivity::class.java)
            startActivity(intent)
        }

        return views
    }

    private fun shareBookWithContact(contactUri: Uri) {
        val cursor = requireContext().contentResolver.query(
            contactUri,
            arrayOf(ContactsContract.Contacts.DISPLAY_NAME),
            null,
            null,
            null
        )

        var contactName = "a friend"
        cursor?.use {
            if (it.moveToFirst()) {
                contactName =
                    it.getString(it.getColumnIndexOrThrow(ContactsContract.Contacts.DISPLAY_NAME))
            }
        }

        selectedBookToShare?.let { book ->
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(
                    Intent.EXTRA_TEXT,
                    "Hi $contactName! Check out this book I saved:\n📖 ${book.title} by ${book.author ?: "Unknown Author"}\nEnjoy the book!"
                )
            }
            startActivity(Intent.createChooser(shareIntent, "Share book details"))
        }
    }
}
