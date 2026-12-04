package com.example.lemacapp.repository

import com.example.lemacapp.data.RegistroDAO
import com.example.lemacapp.data.remote.ApiService
import com.example.lemacapp.data.remote.RetrofitClient
import com.example.lemacapp.model.*
import kotlinx.coroutines.flow.Flow

class RegistroRepository(
    private val registroDAO: RegistroDAO,
    private val api: ApiService = RetrofitClient.api
) {

    // 1. AUTENTICACIÓN
    suspend fun autenticarUsuario(alias: String, password: String): Usuario? {
        try {
            val usuariosRemotos = api.obtenerUsuarios()
            val usuarioRemoto = usuariosRemotos.find {
                it.alias.trim().equals(alias.trim(), ignoreCase = true) &&
                        it.password.trim() == password.trim()
            }
            if (usuarioRemoto != null) return usuarioRemoto
        } catch (_: Exception) {
        }

        val usuarioLocal = registroDAO.loginUsuario(alias.trim(), password.trim())
        if (usuarioLocal != null) return usuarioLocal

        val usuariosPrueba = listOf(
            Usuario(idUsuario = "usr_001", alias = "alex", password = "123", consentimientoAceptado = true),
            Usuario(idUsuario = "usr_002", alias = "camila", password = "123", consentimientoAceptado = false)
        )
        return usuariosPrueba.find {
            it.alias.equals(alias.trim(), ignoreCase = true) && it.password == password.trim()
        }
    }

    // 2. READ (Aislado por usuario)
    fun obtenerRegistrosDeUsuario(idUsuario: String): Flow<List<Registro>> {
        return registroDAO.obtenerRegistrosPorUsuario(idUsuario)
    }

    suspend fun sincronizarDesdeServidor(idUsuario: String) {
        val remotos = api.obtenerRegistros(idUsuario)
        remotos.forEach { remoto ->
            if (!remoto.eliminado) {
                registroDAO.insertarRegistroBase(remoto.copy(sincronizado = true))
            }
        }
    }

    // 3. CREATE (Sincroniza ID con MockAPI para evitar duplicados)
    suspend fun guardarRegistroAnimo(registro: Registro, animo: RegistroAnimo) {
        val registroConUsuario = asignarUsuarioActivo(registro)
        val idLocal = registroDAO.guardarRegistroAnimoCompleto(registroConUsuario, animo)
        sincronizarCreacionRemota(registroConUsuario, idLocal) { nuevoId ->
            registroDAO.insertarAnimo(animo.copy(idRegistro = nuevoId))
        }
    }

    suspend fun guardarRegistroAdicciones(registro: Registro, adicciones: RegistroAdicciones) {
        val registroConUsuario = asignarUsuarioActivo(registro)
        val idLocal = registroDAO.guardarRegistroAdiccionesCompleto(registroConUsuario, adicciones)
        sincronizarCreacionRemota(registroConUsuario, idLocal) { nuevoId ->
            registroDAO.insertarAdicciones(adicciones.copy(idRegistro = nuevoId))
        }
    }

    suspend fun guardarRegistroNeurodesarrollo(registro: Registro, neurodesarrollo: RegistroNeurodesarrollo) {
        val registroConUsuario = asignarUsuarioActivo(registro)
        val idLocal = registroDAO.guardarRegistroNeurodesarrolloCompleto(registroConUsuario, neurodesarrollo)
        sincronizarCreacionRemota(registroConUsuario, idLocal) { nuevoId ->
            registroDAO.insertarNeuro(neurodesarrollo.copy(idRegistro = nuevoId))
        }
    }

    suspend fun guardarRegistroDBT(registro: Registro, dbt: RegistroDBT) {
        val registroConUsuario = asignarUsuarioActivo(registro)
        val idLocal = registroDAO.guardarRegistroDBTCompleto(registroConUsuario, dbt)
        sincronizarCreacionRemota(registroConUsuario, idLocal) { nuevoId ->
            registroDAO.insertarDBT(dbt.copy(idRegistro = nuevoId))
        }
    }

    private fun asignarUsuarioActivo(registro: Registro): Registro {
        val idActivo = com.example.lemacapp.util.SessionManager.idUsuarioActual
        return if (idActivo.isNotBlank()) {
            registro.copy(idUsuario = idActivo)
        } else {
            registro
        }
    }

    private suspend fun sincronizarCreacionRemota(
        registroLocal: Registro,
        idLocal: Long,
        actualizarDetalleConNuevoId: suspend (Long) -> Unit
    ) {
        try {
            val respuestaServidor = api.crearRegistro(registroLocal)
            if (respuestaServidor.idRegistro != idLocal) {
                registroDAO.eliminarFisicoPorId(idLocal)
                registroDAO.insertarRegistroBase(respuestaServidor.copy(sincronizado = true))
                actualizarDetalleConNuevoId(respuestaServidor.idRegistro)
            } else {
                registroDAO.marcarSincronizado(idLocal)
            }
        } catch (_: Exception) {
            // Queda guardado en Room con sincronizado = false
        }
    }

    // 4. LECTURA Y EDICIÓN DE DETALLES
    suspend fun obtenerDetalleAnimo(idRegistro: Long) = registroDAO.obtenerAnimoPorId(idRegistro)
    suspend fun obtenerDetalleDBT(idRegistro: Long) = registroDAO.obtenerDBTPorId(idRegistro)
    suspend fun obtenerDetalleAdicciones(idRegistro: Long) = registroDAO.obtenerAdiccionesPorId(idRegistro)
    suspend fun obtenerDetalleNeuro(idRegistro: Long) = registroDAO.obtenerNeuroPorId(idRegistro)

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
        } catch (_: Exception) {
        }
    }

    suspend fun guardarEdicionAnimo(registro: Registro, animo: RegistroAnimo) {
        registroDAO.actualizarAnimo(animo)
        editarRegistro(
            registro.copy(
                tipoActividad = "Ánimo (Dep: ${animo.nivelDepresion}/4, Elev: ${animo.nivelElevacion}/4)"
            )
        )
    }

    suspend fun guardarEdicionDBT(registro: Registro, dbt: RegistroDBT) {
        registroDAO.actualizarDBT(dbt)
        editarRegistro(
            registro.copy(
                tipoActividad = "DBT: ${dbt.habilidadPracticada} (${dbt.nivelIntensidadEmocional}/4)"
            )
        )
    }

    suspend fun guardarEdicionAdicciones(registro: Registro, adicciones: RegistroAdicciones) {
        registroDAO.actualizarAdicciones(adicciones)
        editarRegistro(
            registro.copy(
                tipoActividad = "Impulso/Craving Nivel ${adicciones.nivelCraving}/4"
            )
        )
    }

    suspend fun guardarEdicionNeuro(registro: Registro, neuro: RegistroNeurodesarrollo) {
        registroDAO.actualizarNeuro(neuro)
        editarRegistro(
            registro.copy(
                tipoActividad = "Rutina: ${neuro.rutinaTarea}"
            )
        )
    }

    // 5. DELETE LÓGICO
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
        } catch (_: Exception) {
        }
    }
}