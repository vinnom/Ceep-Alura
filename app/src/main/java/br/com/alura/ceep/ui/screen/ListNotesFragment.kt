package br.com.alura.ceep.ui.screen

import android.app.Activity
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
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import br.com.alura.ceep.R
import br.com.alura.ceep.databinding.FragmentListNotesBinding
import br.com.alura.ceep.model.Nota
import br.com.alura.ceep.ui.activity.FeedbackActivity
import br.com.alura.ceep.ui.activity.FormularioNotaActivity
import br.com.alura.ceep.ui.activity.adapter.ListaNotasAdapter
import br.com.alura.ceep.ui.activity.utilitario.NotasCallback
import br.com.alura.ceep.ui.dataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class ListNotesFragment : BaseFragment<FragmentListNotesBinding>() {

    enum class LayoutType {
        LIST, GRID
    }

    private val listaAdapter by lazy { ListaNotasAdapter(requireContext()) }
    private val linearLayout by lazy { LinearLayoutManager(requireContext()) }
    private val gridLayout by lazy {
        StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL)
    }

    override fun bindView(
        inflater: LayoutInflater,
        container: ViewGroup?
    ) = FragmentListNotesBinding.inflate(inflater, container, false)

    // TODO: all this will be replaced for better fragment safe args
    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        data?.let {
            if (it.hasExtra("nota")) {
                val nota = it.getParcelableExtra<Nota>("nota")
                if (requestCode == 1 && resultCode == Activity.RESULT_OK) {
                    listaAdapter.adiciona(nota)
                } else if (requestCode == 2 && resultCode == Activity.RESULT_OK) {
                    listaAdapter.edita(nota)
                }
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.recyclerviewListNotes.run {
            adapter = listaAdapter
            ItemTouchHelper(
                NotasCallback(listaAdapter)
            ).attachToRecyclerView(this)
            // TODO: change this in favor of fragment navigation and safe args
            listaAdapter.setOnItemClickListener { nota, posicao ->
                val formularioEditaNota = Intent(
                    requireActivity(),
                    FormularioNotaActivity::class.java
                ).apply {
                    putExtra("nota", nota)
                }
                startActivityForResult(formularioEditaNota, 2)
            }
        }

        binding.textviewInsertNote.setOnClickListener {
            // TODO: change this in favor of fragment navigation and safe args
            startActivityForResult(
                Intent(requireActivity(), FormularioNotaActivity::class.java),
                1
            )
        }

        lifecycleScope.launch {
            val layout = getLayoutOrDefault()

            binding.recyclerviewListNotes.run {
                layoutManager =
                    if (layout == LayoutType.LIST.name) linearLayout
                    else gridLayout
            }
        }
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

    override fun setupMenu() {
        val menuProvider = object : MenuProvider {
            override fun onCreateMenu(
                menu: Menu,
                menuInflater: MenuInflater
            ) = menuInflater.inflate(R.menu.lista_opcao_layout, menu)

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                val clickHandled = when (menuItem.itemId) {
                    R.id.home_layout_lista -> {
                        binding.recyclerviewListNotes.layoutManager = linearLayout
                        lifecycleScope.launch { setLayout(LayoutType.LIST.name) }
                        true
                    }

                    R.id.home_layout_grade -> {
                        binding.recyclerviewListNotes.layoutManager = gridLayout
                        lifecycleScope.launch { setLayout(LayoutType.GRID.name) }
                        true
                    }

                    R.id.home_ajuda_feedback -> {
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
                    menu.findItem(R.id.home_layout_lista).isVisible = !listLayout
                    menu.findItem(R.id.home_layout_grade).isVisible = listLayout

                }
                menu.findItem(R.id.home_ajuda_feedback).isVisible = true
            }
        }
        requireActivity().addMenuProvider(menuProvider, viewLifecycleOwner, Lifecycle.State.RESUMED)
    }
}
