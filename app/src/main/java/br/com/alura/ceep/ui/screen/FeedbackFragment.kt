package br.com.alura.ceep.ui.screen

import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.view.MenuProvider
import androidx.lifecycle.Lifecycle
import br.com.alura.ceep.R
import br.com.alura.ceep.databinding.FragmentFeedbackBinding

class FeedbackFragment : BaseFragment<FragmentFeedbackBinding>() {
    override fun bindView(
        inflater: LayoutInflater,
        container: ViewGroup?
    ) = FragmentFeedbackBinding.inflate(inflater, container, false)

    override fun setupMenu() {
        requireActivity().addMenuProvider(
            createMenuProvider(),
            viewLifecycleOwner,
            Lifecycle.State.RESUMED
        )
    }

    private fun createMenuProvider(): MenuProvider {
        return object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) =
                menuInflater.inflate(R.menu.menu_feedback, menu)

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return when (menuItem.itemId) {
                    R.id.item_send_feedback -> {
                        if (isFeedbackValid()) showFeedbackDialog()
                        else showInvalidFeedbackToast()
                        true
                    }

                    else -> false
                }
            }
        }
    }

    private fun showFeedbackDialog() {
        binding.run {
            AlertDialog.Builder(requireContext())
                .setTitle("Destinatário: ${edittextEmail.text.toString().trim()}")
                .setMessage("\"${edittextFeedback.text.toString().trim()}\"")
                .setNegativeButton("OK", null)
                .show()
        }
    }

    private fun showInvalidFeedbackToast() {
        Toast.makeText(
            requireContext(),
            "Preencha todos os campos",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun isFeedbackValid() = binding.run {
        edittextEmail.text.toString().isNotBlank()
                && edittextFeedback.text.toString().isNotBlank()
    }
}