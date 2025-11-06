package br.com.alura.ceep.ui.screen

import android.os.Build
import androidx.viewbinding.ViewBinding
import br.com.alura.ceep.model.Note
import br.com.alura.ceep.ui.MainActivity

abstract class BaseNotesFragment<B : ViewBinding> : BaseFragment<B>() {

    protected lateinit var note: Note
    protected val viewModel by lazy {
        val mainActivity = requireActivity() as MainActivity
        mainActivity.viewModel
    }

    protected fun getNoteFromArguments(): Note =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arguments?.getParcelable("note", Note::class.java)
        } else {
            @Suppress("DEPRECATION")
            arguments?.getParcelable("note")
        } ?: Note(title = "", description = "")
}