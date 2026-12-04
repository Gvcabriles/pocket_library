package com.example.pocketlibrary

import androidx.lifecycle.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BookViewModel(private val repo: BookRepository) : ViewModel() {
    val allBooks = repo.getAllBooks().asLiveData()
    val searchResults = MutableLiveData<List<Book>>()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            repo.syncFromFirebaseToLocal()
        }
    }

    fun searchLocalBooks(query: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repo.searchLocalBooks(query).collect {
                searchResults.postValue(it)
            }
        }
    }

    fun updateBook(book: Book) = viewModelScope.launch {
        repo.updateBook(book)
    }

    suspend fun searchOnlineBooks(query: String): List<Book> = repo.searchOnlineBooks(query)
    fun addBook(book: Book) = viewModelScope.launch(Dispatchers.IO) { repo.insertBook(book) }
    fun deleteBook(book: Book) = viewModelScope.launch(Dispatchers.IO) { repo.deleteBook(book) }
}
