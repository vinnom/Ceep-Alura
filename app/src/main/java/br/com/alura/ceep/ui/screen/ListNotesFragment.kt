package br.com.alura.ceep.ui.screen

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.core.view.MenuProvider
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import br.com.alura.ceep.R
import br.com.alura.ceep.databinding.FragmentListNotesBinding
import br.com.alura.ceep.ui.activity.FeedbackActivity
import br.com.alura.ceep.ui.dataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class ListNotesFragment : BaseFragment<FragmentListNotesBinding>() {

    enum class LayoutType {
        LIST, GRID
    }

    private lateinit var linearLayout: LinearLayoutManager
    private lateinit var gridLayout: StaggeredGridLayoutManager
    private val listaAdapter by lazy {
        ListNotesAdapter { note ->
            val action = ListNotesFragmentDirections.actionListNotesToFormNote(
                note = note
            )
            findNavController().navigate(action)
        }
    }

    override fun bindView(
        inflater: LayoutInflater,
        container: ViewGroup?
    ) = FragmentListNotesBinding.inflate(inflater, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        linearLayout = LinearLayoutManager(requireContext())
        gridLayout = StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL)

        binding.recyclerviewListNotes.run {
            adapter = listaAdapter
//            ItemTouchHelper(NotasCallback(listaAdapter)).attachToRecyclerView(this) TODO: this is broke for now
        }

        binding.textviewInsertNote.setOnClickListener {
            val action = ListNotesFragmentDirections.actionListNotesToFormNote()
            findNavController().navigate(action)
        }

        lifecycleScope.launch {
            val layout = getLayoutOrDefault()

            binding.recyclerviewListNotes.run {
                layoutManager =
                    if (layout == LayoutType.LIST.name) linearLayout
                    else gridLayout
            }
        }
        viewModel.listAll()
        viewModel.notes.observe(viewLifecycleOwner) { notes ->
            listaAdapter.submitList(notes)
        }
    }

    override fun setupMenu() {
        val menuProvider = object : MenuProvider {
            override fun onCreateMenu(
                menu: Menu,
                menuInflater: MenuInflater
            ) = menuInflater.inflate(R.menu.menu_list_options, menu)

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                val clickHandled = when (menuItem.itemId) {
                    R.id.item_layout_list -> {
                        binding.recyclerviewListNotes.layoutManager = linearLayout
                        lifecycleScope.launch { setLayout(LayoutType.LIST.name) }
                        true
                    }

                    R.id.item_layout_grid -> {
                        binding.recyclerviewListNotes.layoutManager = gridLayout
                        lifecycleScope.launch { setLayout(LayoutType.GRID.name) }
                        true
                    }

                    R.id.item_help_feedback -> {
                        startActivity(
                            Intent(requireActivity(), FeedbackActivity::class.java)
                        )
                        true
                    }

                    else -> false
                }

                if (clickHandled) requireActivity().invalidateOptionsMenu()
                return clickHandled
            }

            override fun onPrepareMenu(menu: Menu) {
                super.onPrepareMenu(menu)
                lifecycleScope.launch {
                    val listLayout = getLayoutOrDefault() == LayoutType.LIST.name
                    menu.findItem(R.id.item_layout_list).isVisible = !listLayout
                    menu.findItem(R.id.item_layout_grid).isVisible = listLayout

                }
                menu.findItem(R.id.item_help_feedback).isVisible = true
            }
        }
        requireActivity().addMenuProvider(menuProvider, viewLifecycleOwner, Lifecycle.State.RESUMED)
    }

    private suspend fun getLayoutOrDefault(): String {
        val layoutKey = stringPreferencesKey("list_layout")
        val layout =
            requireContext().dataStore.data.map { settings ->
                settings[layoutKey] ?: LayoutType.LIST.name
            }.first()

        if (layout.isEmpty()) {
            requireContext().dataStore.edit { it[layoutKey] = LayoutType.LIST.name }
        }
        return layout
    }

    private suspend fun setLayout(layoutValue: String) {
        val layoutKey = stringPreferencesKey("list_layout")
        requireContext().dataStore.edit { it[layoutKey] = layoutValue }
    }
}
