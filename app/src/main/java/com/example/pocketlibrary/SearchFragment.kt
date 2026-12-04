package com.example.pocketlibrary

import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.room.Room
import kotlinx.coroutines.*

class SearchFragment : Fragment() {

    private lateinit var viewModel: BookViewModel
    private lateinit var adapter: SearchAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, saved: Bundle?): View? {
        val views = inflater.inflate(R.layout.fragment_search, container, false)
        val input = views.findViewById<EditText>(R.id.searchInput)
        val btn = views.findViewById<Button>(R.id.searchButton)
        val recycler = views.findViewById<RecyclerView>(R.id.recyclerView)

        recycler.layoutManager = LinearLayoutManager(requireContext())
        adapter = SearchAdapter (
            onSaveClick = { book -> viewModel.addBook(book)}
        )
        recycler.adapter = adapter

        val db = Room.databaseBuilder(requireContext(), AppDatabase::class.java, "books.db").build()
        val repo = BookRepository(RetrofitInstance.api, db.bookDao())
        val factory = BookViewModelFactory(repo)
        viewModel = ViewModelProvider(this, factory)[BookViewModel::class.java]

        btn.setOnClickListener {
            val query = input.text.toString().trim()
            if (query.isNotEmpty()) {
                CoroutineScope(Dispatchers.IO).launch {
                    val res = viewModel.searchOnlineBooks(query)
                    withContext(Dispatchers.Main) { adapter.submitList(res) }
                }
            }
        }

        return views
    }
}
