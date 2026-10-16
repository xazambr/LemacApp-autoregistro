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
    val nivelImpulsoCraving: Int, // Ej: escala 1 a 10
    val desencadenante: String,
    val accionProtectora: String,
    val estadoObjetivoPrueba: String
)