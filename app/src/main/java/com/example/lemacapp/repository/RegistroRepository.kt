package com.example.lemacapp.repository

import com.example.lemacapp.data.RegistroDAO
import com.example.lemacapp.model.Registro
import com.example.lemacapp.model.RegistroAdicciones
import com.example.lemacapp.model.RegistroAnimo
import com.example.lemacapp.model.RegistroDBT
import com.example.lemacapp.model.RegistroNeurodesarrollo
import com.example.lemacapp.model.Usuario
import kotlinx.coroutines.flow.Flow

class RegistroRepository(private val registroDAO: RegistroDAO) {

    val todosLosRegistros: Flow<List<Registro>> = registroDAO.obtenerTodosLosRegistros()

    suspend fun guardarRegistroAnimo(registro: Registro, animo: RegistroAnimo) {
        registroDAO.guardarRegistroAnimoCompleto(registro, animo)
    }

    suspend fun guardarRegistroAdicciones(registro: Registro, adicciones: RegistroAdicciones) {
        registroDAO.guardarRegistroAdiccionesCompleto(registro, adicciones)
    }

    suspend fun actualizarRegistroDBT(registro: Registro, dbt: RegistroDBT) {
        registroDAO.actualizarRegistroDBTCompleto(registro, dbt)
    }

    suspend fun eliminarRegistro(idRegistro: Long) {
        registroDAO.eliminarRegistro(idRegistro)
    }

    suspend fun guardarRegistroNeurodesarrollo(registro: Registro, neurodesarrollo: RegistroNeurodesarrollo) {
        registroDAO.guardarRegistroNeurodesarrolloCompleto(registro, neurodesarrollo)
    }

    suspend fun guardarRegistroDBT(registro: Registro, dbt: RegistroDBT) {
        registroDAO.guardarRegistroDBTCompleto(registro, dbt)
    }

    suspend fun loginUsuario(alias: String, password: String): Usuario? {
        return registroDAO.loginUsuario(alias, password)
    }
}