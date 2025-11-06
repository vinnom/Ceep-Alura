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
        val menuProvider = object : MenuProvider {
            override fun onCreateMenu(
                menu: Menu,
                menuInflater: MenuInflater
            ) = menuInflater.inflate(R.menu.menu_feedback, menu)

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                if (menuItem.itemId == R.id.item_send_feedback) {
                    if (validFeedback()) displayFeedbackDialog()
                    else displayNotValidFeedbackToast()
                    return true
                }
                return false
            }

            private fun displayFeedbackDialog() {
                binding.run {
                    AlertDialog.Builder(requireContext())
                        .setTitle("Destinatário: ${edittextEmail.text.toString().trim()}")
                        .setMessage("\"${edittextFeedback.text.toString().trim()}\"")
                        .setNegativeButton("OK") { dialog, which -> dialog.cancel() }
                        .create()
                        .show()
                }
            }

            private fun displayNotValidFeedbackToast() {
                Toast.makeText(
                    requireContext(),
                    "Não é possível enviar com e-mail e feedback vazios",
                    Toast.LENGTH_SHORT
                ).show()
            }

            private fun validFeedback() = binding.run {
                edittextEmail.text.toString().isNotBlank()
                        && edittextFeedback.text.toString().isNotBlank()
            }

        }
        requireActivity().addMenuProvider(menuProvider, viewLifecycleOwner, Lifecycle.State.RESUMED)
    }
}