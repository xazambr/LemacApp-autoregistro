package com.example.lemacapp.repository

import com.example.lemacapp.data.RegistroDAO
import com.example.lemacapp.model.Registro
import com.example.lemacapp.model.RegistroAdicciones
import com.example.lemacapp.model.RegistroAnimo
import kotlinx.coroutines.flow.Flow

class RegistroRepository(private val registroDAO: RegistroDAO) {

    val todosLosRegistros: Flow<List<Registro>> = registroDAO.obtenerTodosLosRegistros()

    suspend fun guardarRegistroAnimo(registro: Registro, animo: RegistroAnimo) {
        registroDAO.guardarRegistroAnimoCompleto(registro, animo)
    }

    suspend fun guardarRegistroAdicciones(registro: Registro, adicciones: RegistroAdicciones) {
        registroDAO.guardarRegistroAdiccionesCompleto(registro, adicciones)
    }

    suspend fun eliminarRegistro(idRegistro: Long) {
        registroDAO.eliminarRegistro(idRegistro)
    }
}