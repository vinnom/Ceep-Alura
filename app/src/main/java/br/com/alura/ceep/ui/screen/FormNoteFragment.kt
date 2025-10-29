package br.com.alura.ceep.ui.screen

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
import br.com.alura.ceep.ui.MainActivity
import br.com.alura.ceep.ui.activity.adapter.PaletaCoresAdapter

class FormNoteFragment : BaseFragment<FragmentFormNoteBinding>() {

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
                    binding.run {
                        edittextTitle.setText(title)
                        edittextDescription.setText(description)
                        root.setBackgroundColor(color.toColorInt())
                    }
                },
                onInvalid = { actionBar?.title = "New note" }
            )
        }

        binding.recyclerviewColorList.run {
            val paletaCoresAdapter = PaletaCoresAdapter(requireContext())
            adapter = paletaCoresAdapter
            paletaCoresAdapter.setOnCorClickListener { color ->
                binding.root.setBackgroundColor(color.toColorInt())
                note = note.copy(color = color)
            }
        }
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
                            viewModel.save(note)
                            findNavController().navigateUp()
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

    private fun updateNoteFromUi() {
        binding.run {
            note = note.copy(
                title = edittextTitle.text.toString(),
                description = edittextDescription.text.toString()
            )
        }
    }
}