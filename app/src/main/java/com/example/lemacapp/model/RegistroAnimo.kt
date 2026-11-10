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
    val nivelDepresion: Int, // Escala 0 a 4 (0: Sin síntomas, 4: Severa)
    val nivelElevacion: Int, // Escala 0 a 4 (0: Sin síntomas, 4: Severa)
    val horasSueno: Float,    // Criterio de alerta si es < 3 hrs
    val contexto: String,
    val notaOpcional: String? = null
)