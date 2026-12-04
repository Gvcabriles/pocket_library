package com.example.pocketlibrary

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await

class BookRepository(
    private val api: OpenLibraryApi,
    private val bookDao: BookDao
) {
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    init {
        if (auth.currentUser == null) auth.signInAnonymously()
    }

    suspend fun searchOnlineBooks(query: String): List<Book> {
        return try {
            val res = api.searchBooks(query)

            for (doc in res.docs.take(5)) {
                Log.d("OpenLibrary", "title=${doc.title}, author=${doc.author_name}, cover_i=${doc.cover_i}")
            }

            res.docs.map {
                Book(
                    title = it.title,
                    author = if (!it.author_name.isNullOrEmpty()) {
                        it.author_name.joinToString(",")
                    } else {
                        "Unknown"
                    },
                    year = it.first_publish_year,
                    coverId = it.cover_i,
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    fun getAllBooks(): Flow<List<Book>> = bookDao.getAllBooks()
    fun searchLocalBooks(query: String): Flow<List<Book>> = bookDao.searchBooks("%$query%")

    suspend fun insertBook(book: Book) {
        bookDao.insertBook(book)
        syncBookToFirebase(book)
    }

    suspend fun deleteBook(book: Book) {
        bookDao.deleteBook(book)
        deleteBookFromFirebase(book)
    }

    private fun getUserCollection() =
        auth.currentUser?.let {
            firestore.collection("users").document(auth.uid!!).collection("books")
        }

    private suspend fun syncBookToFirebase(book: Book) {
        try {
            val userCollection = getUserCollection() ?: return
            userCollection.document(book.id.toString()).set(book).await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private suspend fun deleteBookFromFirebase(book: Book) {
        try {
            val userCollection = getUserCollection() ?: return
            userCollection.document(book.id.toString()).delete().await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun syncFromFirebaseToLocal() {
        try {
            val userCollection = getUserCollection() ?: return
            val snapshot = userCollection.get().await()
            val remoteBooks = snapshot.toObjects(Book::class.java)
            for (book in remoteBooks) {
                bookDao.insertBook(book)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun addBook(book: Book) {
        bookDao.insertBook(book)

        val userCollection = getUserCollection() ?: return
        val bookDoc = hashMapOf(
            "title" to book.title,
            "author" to book.author,
            "year" to book.year,
            "coverId" to book.coverId
        )
        userCollection.add(bookDoc)
    }

    suspend fun updateBook(book: Book) {
        try {
            bookDao.updateBook(book)

            val userCollection = getUserCollection()
            if (userCollection != null) {
                userCollection.document(book.id.toString()).set(book).await()
            } else {
                Log.w("BookRepository", "Skipped Firestore update: user not signed in")
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
