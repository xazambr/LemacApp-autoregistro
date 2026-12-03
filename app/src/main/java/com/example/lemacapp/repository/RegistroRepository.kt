package com.example.lemacapp.repository

import com.example.lemacapp.data.RegistroDAO
import com.example.lemacapp.data.remote.ApiService
import com.example.lemacapp.data.remote.RetrofitClient
import com.example.lemacapp.model.Registro
import com.example.lemacapp.model.RegistroAdicciones
import com.example.lemacapp.model.RegistroAnimo
import com.example.lemacapp.model.RegistroDBT
import com.example.lemacapp.model.RegistroNeurodesarrollo
import com.example.lemacapp.model.Usuario
import kotlinx.coroutines.flow.Flow

class RegistroRepository(
    private val registroDAO: RegistroDAO,
    private val api: ApiService = RetrofitClient.api
) {

    // 1. READ (Flujo reactivo desde Room)
    val todosLosRegistros: Flow<List<Registro>> = registroDAO.obtenerTodosLosRegistros()

    suspend fun sincronizarDesdeServidor() {
        val remotos = api.obtenerRegistros()
        remotos.forEach { remoto ->
            registroDAO.insertarRegistroBase(remoto.copy(sincronizado = true))
        }
    }

    // 2. CREATE (Cada formulario guarda en Room y sincroniza con Retrofit)
    suspend fun guardarRegistroAnimo(registro: Registro, animo: RegistroAnimo) {
        registroDAO.guardarRegistroAnimoCompleto(registro, animo)
        sincronizarCreacionRemota(registro)
    }

    suspend fun guardarRegistroAdicciones(registro: Registro, adicciones: RegistroAdicciones) {
        registroDAO.guardarRegistroAdiccionesCompleto(registro, adicciones)
        sincronizarCreacionRemota(registro)
    }

    suspend fun guardarRegistroNeurodesarrollo(registro: Registro, neurodesarrollo: RegistroNeurodesarrollo) {
        registroDAO.guardarRegistroNeurodesarrolloCompleto(registro, neurodesarrollo)
        sincronizarCreacionRemota(registro)
    }

    suspend fun guardarRegistroDBT(registro: Registro, dbt: RegistroDBT) {
        registroDAO.guardarRegistroDBTCompleto(registro, dbt)
        sincronizarCreacionRemota(registro)
    }

    // Método auxiliar para enviar el registro base por POST sin bloquear si no hay red
    private suspend fun sincronizarCreacionRemota(registro: Registro) {
        try {
            api.crearRegistro(registro)
        } catch (e: Exception) {
            // Queda guardado en Room con sincronizado = false
        }
    }

    // 3. UPDATE (Actualiza en Room con marca "editado" y envía por PUT)
    suspend fun editarRegistro(registro: Registro) {
        val registroEditado = registro.copy(
            editado = true,
            ultimaModificacion = System.currentTimeMillis(),
            sincronizado = false
        )
        registroDAO.actualizarRegistroBase(registroEditado)

        try {
            api.actualizarRegistro(registroEditado.idRegistro, registroEditado)
            registroDAO.marcarSincronizado(registroEditado.idRegistro)
        } catch (e: Exception) {
            // Se mantiene pendiente de sincronización
        }
    }

    suspend fun actualizarRegistroDBT(registro: Registro, dbt: RegistroDBT) {
        registroDAO.actualizarRegistroDBTCompleto(registro, dbt)
    }

    // 4. DELETE lógico (Oculta en Room y envía PATCH al servidor)
    suspend fun eliminarRegistro(idRegistro: Long) {
        val ahoraUtc = System.currentTimeMillis()
        registroDAO.marcarComoEliminado(idRegistro, ahoraUtc)

        try {
            api.eliminarRegistroLogico(
                idRegistro = idRegistro,
                datosBorrado = mapOf(
                    "eliminado" to true,
                    "ultimaModificacion" to ahoraUtc
                )
            )
            registroDAO.marcarSincronizado(idRegistro)
        } catch (e: Exception) {
            // Queda oculto localmente y pendiente de sincronizar borrado
        }
    }

    // Login local
    suspend fun loginUsuario(alias: String, password: String): Usuario? {
        return registroDAO.loginUsuario(alias, password)
    }
}