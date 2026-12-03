package com.example.lemacapp.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class Usuario(
    @PrimaryKey val idUsuario: String,
    val alias: String,
    val preferencias: String? = null,
    val fechaRegistro: Long = System.currentTimeMillis(),
    val password: String,
    val consentimientoAceptado: Boolean = false,
    val versionConsentimiento: String = "v1.0",
    val fechaConsentimiento: Long? = null,
    val objetivoAdicciones: String = "Mantener racha sin impulsos",
    val contactoApoyo: String = "+56 9 0000 0000"
)