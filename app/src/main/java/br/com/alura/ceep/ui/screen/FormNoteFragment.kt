package br.com.alura.ceep.ui.screen

import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.graphics.toColorInt
import androidx.core.view.MenuProvider
import androidx.lifecycle.Lifecycle
import androidx.navigation.fragment.findNavController
import br.com.alura.ceep.R
import br.com.alura.ceep.databinding.FragmentFormNoteBinding
import br.com.alura.ceep.databinding.ItemColorBinding
import br.com.alura.ceep.model.Note
import br.com.alura.ceep.ui.MainActivity

class FormNoteFragment : BaseNotesFragment<FragmentFormNoteBinding>() {

    private enum class ColorList(val hex: String) {
        WHITE("#FFFFFF"),
        BLUE("#408EC9"),
        RED("#EC2F4B"),
        GREEN("#9ACD32"),
        YELLOW("#F9F256"),
        LILAC("#F1CBFF"),
        GREY("#D2D4DC"),
        BROWN("#A47C48"),
        PURPLE("#BE29EC")
    }

    private var updating = false

    override fun bindView(
        inflater: LayoutInflater,
        container: ViewGroup?
    ) = FragmentFormNoteBinding.inflate(inflater, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        note = getNoteFromArguments().apply {
            val actionBar = (requireActivity() as MainActivity).actionBar
            runIfValid(
                onValid = {
                    actionBar?.title = "Edit note"
                    updating = true
                    binding.run {
                        edittextTitle.setText(title)
                        edittextDescription.setText(description)
                        root.setBackgroundColor(color.toColorInt())
                    }
                },
                onInvalid = {
                    actionBar?.title = "New note"
                    updating = false
                }
            )
        }

        setupColorPalette()
    }

    override fun setupMenu() {
        val menuProvider = object : MenuProvider {
            override fun onCreateMenu(
                menu: Menu,
                menuInflater: MenuInflater
            ) = menuInflater.inflate(R.menu.menu_form_options, menu)

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return if (menuItem.itemId == R.id.item_save_note) {
                    updateNoteFromUi()

                    note.runIfValid(
                        onValid = {
                            if (updating) viewModel.update(note)
                            else viewModel.save(note)
                            findNavController().popBackStack()
                        },
                        onInvalid = {
                            Toast.makeText(
                                requireContext(),
                                "Invalid note: title or description is empty",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    )
                    true
                } else {
                    false
                }
            }
        }
        requireActivity().addMenuProvider(menuProvider, viewLifecycleOwner, Lifecycle.State.RESUMED)
    }

    private fun getNoteFromArguments(): Note =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arguments?.getParcelable("note", Note::class.java)
        } else {
            @Suppress("DEPRECATION")
            arguments?.getParcelable("note")
        } ?: Note(title = "", description = "")

    private fun updateNoteFromUi() {
        binding.run {
            note = note.copy(
                title = edittextTitle.text.toString(),
                description = edittextDescription.text.toString()
            )
        }
    }

    private fun setupColorPalette() {
        binding.linealayoutColorList.run {
            ColorList.entries.forEach { color ->
                val colorInt = color.hex.toColorInt()
                val colorButton = ItemColorBinding.inflate(
                    layoutInflater,
                    this,
                    false,
                ).apply { imageviewItemColor.drawable.setTint(colorInt) }

                colorButton.root.setOnClickListener {
                    note = note.copy(color = color.hex)
                    this@FormNoteFragment.binding.root.setBackgroundColor(colorInt)
                }

                addView(colorButton.root)
            }
        }
    }
}