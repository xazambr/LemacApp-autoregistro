package com.example.lemacapp.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reminders")
data class Notificaciones(
    @PrimaryKey(autoGenerate = true) val idRecordatorio: Long = 0,
    val idUsuario: String,
    val ambito: String, // Neurodesarrollo, DBT, Animo, Adicciones
    val frecuencia: String, // Diario, Semanal, etc.
    val hora: String,
    val estadoActivo: Boolean = true
)