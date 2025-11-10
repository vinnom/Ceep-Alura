package br.com.alura.ceep.model

import android.os.Parcelable
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(tableName = "note")
data class Note(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    @ColumnInfo(name = "title") val title: String,
    @ColumnInfo(name = "description") val description: String,
    @ColumnInfo(name = "color") val color: String = "#FFFFFF",
    @ColumnInfo(name = "position") val position: Int = 0
) : Parcelable {

    fun valid() = !title.isBlank() || !description.isBlank()

    inline fun runIfValid(
        crossinline onValid: () -> Unit,
        noinline onInvalid: () -> Unit = {}
    ) {
        if (valid()) onValid()
        else onInvalid
    }
}