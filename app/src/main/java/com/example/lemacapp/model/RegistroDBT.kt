package com.example.lemacapp.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "registros_dbt",
    foreignKeys = [
        ForeignKey(
            entity = Registro::class,
            parentColumns = ["idRegistro"],
            childColumns = ["idRegistro"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class RegistroDBT(
    @PrimaryKey val idRegistro: Long,
    val habilidadPracticada: String,
    val situacionEmocionAsociada: String,
    val nivelIntensidadEmocional: Int, // Ej: escala 1 a 10
    val utilidadPercibida: String
)