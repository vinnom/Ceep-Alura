package br.com.alura.ceep.ui.screen

import androidx.viewbinding.ViewBinding
import br.com.alura.ceep.model.Note
import br.com.alura.ceep.ui.MainActivity

abstract class BaseNotesFragment<B : ViewBinding> : BaseFragment<B>() {

    protected lateinit var note: Note
    protected val viewModel by lazy {
        val mainActivity = requireActivity() as MainActivity
        mainActivity.viewModel
    }
}