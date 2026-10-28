package com.example.lemacapp.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "registros_adicciones",
    foreignKeys = [
        ForeignKey(
            entity = Registro::class,
            parentColumns = ["idRegistro"],
            childColumns = ["idRegistro"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class RegistroAdicciones(
    @PrimaryKey val idRegistro: Long,
    val nivelCraving: Int,             // Escala de 1 a 10
    val desencadenante: String,        // Ej. Estrés, lugar, persona, anuncio
    val accionProtectora: String,      // Ej. Pausa de respiración, distracción, llamada a contacto
    val notaOpcional: String? = null
)