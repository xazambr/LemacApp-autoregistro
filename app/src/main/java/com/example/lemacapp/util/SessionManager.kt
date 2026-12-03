package com.example.lemacapp.util

import com.example.lemacapp.model.Usuario

object SessionManager {
    var usuarioActual: Usuario? = null

    val idUsuarioActual: String
        get() = usuarioActual?.idUsuario ?: ""

    fun iniciarSesion(usuario: Usuario) {
        usuarioActual = usuario
    }

    fun cerrarSesion() {
        usuarioActual = null
    }
}