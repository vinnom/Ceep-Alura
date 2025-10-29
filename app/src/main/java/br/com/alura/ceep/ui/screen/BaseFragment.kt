package br.com.alura.ceep.ui.screen

import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.CallSuper
import androidx.fragment.app.Fragment
import androidx.viewbinding.ViewBinding
import br.com.alura.ceep.model.Note
import br.com.alura.ceep.ui.MainActivity

abstract class BaseFragment<B : ViewBinding> : Fragment() {

    protected lateinit var note: Note
    private var _binding: B? = null
    protected val binding: B get() = _binding!!
    protected val viewModel by lazy {
        val mainActivity = requireActivity() as MainActivity
        mainActivity.viewModel
    }

    abstract fun bindView(inflater: LayoutInflater, container: ViewGroup?): B

    abstract fun setupMenu()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = bindView(inflater, container)
        return binding.root
    }

    @CallSuper
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupMenu()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    protected fun getNoteFromArguments(): Note =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arguments?.getParcelable("note", Note::class.java)
        } else {
            @Suppress("DEPRECATION")
            arguments?.getParcelable("note")
        } ?: Note(title = "", description = "")
}