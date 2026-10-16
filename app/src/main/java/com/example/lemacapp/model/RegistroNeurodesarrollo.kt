package com.example.lemacapp.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "registros_neurodesarrollo",
    foreignKeys = [
        ForeignKey(
            entity = Registro::class,
            parentColumns = ["idRegistro"],
            childColumns = ["idRegistro"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class RegistroNeurodesarrollo(
    @PrimaryKey val idRegistro: Long, // Misma clave primaria que el registro base
    val rutinaTarea: String,
    val contexto: String,
    val situacionSobrecarga: String?,
    val estrategiaUtilizada: String,
    val resultadoPercibido: String
)