package com.example.lemacapp.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "registros")
data class Registro(
    @PrimaryKey(autoGenerate = true)
    @SerializedName("id")
    val idRegistro: Long = 0,
    val idUsuario: String = "usr_001",
    val ambito: String,
    val fechaHora: Long = System.currentTimeMillis(),
    val ultimaModificacion: Long = System.currentTimeMillis(),
    val tipoActividad: String,
    val sincronizado: Boolean = false,
    val editado: Boolean = false,
    val eliminado: Boolean = false
)