package com.example.pocketlibrary

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy

class LibraryAdapter(
    private val onEditClick: (Book) -> Unit,
    private val onDeleteClick: (Book) -> Unit,
    private val onShareClick: (Book) -> Unit
) : ListAdapter<Book, LibraryAdapter.LibraryViewHolder>(Diff()) {

    inner class LibraryViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val titleText: TextView = view.findViewById(R.id.textTitle)
        private val authorText: TextView = view.findViewById(R.id.textAuthor)
        private val yearText: TextView = view.findViewById(R.id.textYear)
        private val coverImage: ImageView = view.findViewById(R.id.imageCover)
        private val editButton: Button = view.findViewById(R.id.editButton)
        private val deleteButton: Button = view.findViewById(R.id.deleteButton)
        private val shareButton: Button = view.findViewById(R.id.shareButton)

        fun bind(book: Book) {
            titleText.text = book.title
            authorText.text = book.author ?: "Unknown"
            yearText.text = book.year?.toString() ?: "-"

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
                .into(coverImage)

            editButton.setOnClickListener { onEditClick(book) }
            deleteButton.setOnClickListener { onDeleteClick(book) }
            shareButton.setOnClickListener{ onShareClick(book) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LibraryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_book_library, parent, false)
        return LibraryViewHolder(view)
    }

    override fun onBindViewHolder(holder: LibraryViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class Diff : DiffUtil.ItemCallback<Book>() {
        override fun areItemsTheSame(oldItem: Book, newItem: Book): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: Book, newItem: Book): Boolean =
            oldItem == newItem
    }
}
