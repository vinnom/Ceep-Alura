package br.com.alura.ceep.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Note(
    val id: Long = 0L,
    val title: String,
    val description: String,
    val color: String = "#FFFFFF",
    val position: Int = 0
) : Parcelable {

    companion object {
        fun fromNota(nota: Nota) = Note(
            id = nota.id,
            title = nota.titulo,
            description = nota.descricao,
            color = nota.cor,
            position = nota.posicao
        )
    }

    fun valid() = !title.isBlank() || !description.isBlank()

    inline fun runIfValid(
        crossinline onValid: () -> Unit,
        noinline onInvalid: () -> Unit = {}
    ) {
        if (valid()) onValid()
        else onInvalid
    }

    fun toNota() = Nota().apply {
        id = this@Note.id
        titulo = title
        descricao = description
        cor = color
        posicao = position
    }
}