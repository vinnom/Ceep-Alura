package br.com.alura.ceep.ui.screen

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.graphics.toColorInt
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import br.com.alura.ceep.databinding.ItemNoteBinding
import br.com.alura.ceep.model.Note
import br.com.alura.ceep.ui.screen.ListNotesAdapter.NoteViewHolder


class ListNotesAdapter(
    private val onItemCLicked: (Note) -> Unit
) : ListAdapter<Note, NoteViewHolder>(NoteDiffCallback()) {

    inner class NoteViewHolder(val binding: ItemNoteBinding) :
        RecyclerView.ViewHolder(binding.root) {
        private lateinit var noteHeld: Note

        init {
            binding.root.setOnClickListener {
                if (::noteHeld.isInitialized) onItemCLicked(noteHeld)
            }
        }

        fun bind(note: Note) {
            noteHeld = note
            binding.run {
                textviewNoteTitle.text = note.title
                textviewNoteDescription.text = note.description
                root.setCardBackgroundColor(note.color.toColorInt())
            }
        }
    }

    private class NoteDiffCallback : DiffUtil.ItemCallback<Note>() {
        override fun areItemsTheSame(
            oldItem: Note,
            newItem: Note
        ) = oldItem.id == newItem.id

        override fun areContentsTheSame(
            oldItem: Note,
            newItem: Note
        ) = oldItem == newItem
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): NoteViewHolder {
        val binding = ItemNoteBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )

        return NoteViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: NoteViewHolder,
        position: Int
    ) {
        holder.bind(note = getItem(position))
    }
}