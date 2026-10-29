package com.example.lemacapp.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "registros")
data class Registro(
    @PrimaryKey(autoGenerate = true) val idRegistro: Long = 0,
    val idUsuario: String = "usuario_demo",
    val ambito: String, // "NEURODESARROLLO", "DBT", "ANIMO", "ADICCIONES"
    val fechaHora: Long = System.currentTimeMillis(),
    val tipoActividad: String,
    val sincronizado: Boolean = false
)