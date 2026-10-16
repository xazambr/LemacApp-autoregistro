package com.example.lemacapp.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "registros_animo",
    foreignKeys = [
        ForeignKey(
            entity = Registro::class,
            parentColumns = ["idRegistro"],
            childColumns = ["idRegistro"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class RegistroAnimo(
    @PrimaryKey val idRegistro: Long,
    val categoriaAnimo: String,
    val nivelIntensidad: Int, // Ej: escala 1 a 5
    val contexto: String,
    val notaOpcional: String? = null
)