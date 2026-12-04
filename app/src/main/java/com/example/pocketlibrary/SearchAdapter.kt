package com.example.pocketlibrary

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy

class SearchAdapter(
    private val onSaveClick: (Book) -> Unit,
) : ListAdapter<Book, SearchAdapter.Holder>(Diff()) {

    inner class Holder(v: View) : RecyclerView.ViewHolder(v) {
        private val title = v.findViewById<TextView>(R.id.textTitle)
        private val author = v.findViewById<TextView>(R.id.textAuthor)
        private val year = v.findViewById<TextView>(R.id.textYear)
        private val cover = v.findViewById<ImageView>(R.id.imageCover)
        private val saveButton =v.findViewById<Button>(R.id.saveButton)

        fun bind(book: Book) {
            title.text = book.title
            author.text = book.author ?: "Unknown"
            year.text = book.year?.toString() ?: "-"

            val imageSource = when {
                !book.imagePath.isNullOrEmpty() -> book.imagePath
                book.coverId != null -> "https://covers.openlibrary.org/b/id/${book.coverId}-M.jpg"
                !book.coverUrl.isNullOrEmpty() -> book.coverUrl
                else -> null
            }

            Glide.with(itemView.context)
                .load(imageSource ?: R.drawable.ic_book_placeholder)
                .diskCacheStrategy(DiskCacheStrategy.AUTOMATIC)
                .placeholder(R.drawable.ic_book_placeholder)
                .error(R.drawable.ic_book_placeholder)
                .into(cover)

            saveButton.setOnClickListener {
                onSaveClick(book)
                Toast.makeText(itemView.context, "Book added to Library.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_book_search, parent, false)
        return Holder(view)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        holder.bind(getItem(position))
    }

    class Diff : DiffUtil.ItemCallback<Book>() {
        override fun areItemsTheSame(old: Book, new: Book) = old.id == new.id
        override fun areContentsTheSame(old: Book, new: Book) = old == new
    }
}
