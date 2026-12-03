package com.example.lemacapp.data

import androidx.room.*
import com.example.lemacapp.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface RegistroDAO {

    // --- USUARIOS ---
    @Query("SELECT * FROM users WHERE alias = :alias AND password = :password LIMIT 1")
    suspend fun loginUsuario(alias: String, password: String): Usuario?

    // --- CONSULTAS PRINCIPALES (Aisladas por usuario y borrado lógico) ---
    @Query("SELECT * FROM registros WHERE idUsuario = :idUsuario AND eliminado = 0 ORDER BY fechaHora DESC")
    fun obtenerRegistrosPorUsuario(idUsuario: String): Flow<List<Registro>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarRegistroBase(registro: Registro): Long

    @Update
    suspend fun actualizarRegistroBase(registro: Registro)

    @Query("UPDATE registros SET eliminado = 1, ultimaModificacion = :fechaUtc, sincronizado = 0 WHERE idRegistro = :idRegistro")
    suspend fun marcarComoEliminado(idRegistro: Long, fechaUtc: Long = System.currentTimeMillis())

    @Query("UPDATE registros SET sincronizado = 1 WHERE idRegistro = :idRegistro")
    suspend fun marcarSincronizado(idRegistro: Long)

    @Query("DELETE FROM registros WHERE idRegistro = :id")
    suspend fun eliminarFisicoPorId(id: Long)

    // --- INSERCIÓN Y ACTUALIZACIÓN DE DETALLES POR ÁMBITO ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarAnimo(animo: RegistroAnimo)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarAdicciones(adicciones: RegistroAdicciones)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarNeuro(neuro: RegistroNeurodesarrollo)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarDBT(dbt: RegistroDBT)

    // --- TRANSACCIONES COMPLETAS (Devuelven el idRegistro generado) ---
    @Transaction
    suspend fun guardarRegistroAnimoCompleto(registro: Registro, animo: RegistroAnimo): Long {
        val idGenerado = insertarRegistroBase(registro)
        insertarAnimo(animo.copy(idRegistro = idGenerado))
        return idGenerado
    }

    @Transaction
    suspend fun guardarRegistroAdiccionesCompleto(registro: Registro, adicciones: RegistroAdicciones): Long {
        val idGenerado = insertarRegistroBase(registro)
        insertarAdicciones(adicciones.copy(idRegistro = idGenerado))
        return idGenerado
    }

    @Transaction
    suspend fun guardarRegistroNeurodesarrolloCompleto(registro: Registro, neuro: RegistroNeurodesarrollo): Long {
        val idGenerado = insertarRegistroBase(registro)
        insertarNeuro(neuro.copy(idRegistro = idGenerado))
        return idGenerado
    }

    @Transaction
    suspend fun guardarRegistroDBTCompleto(registro: Registro, dbt: RegistroDBT): Long {
        val idGenerado = insertarRegistroBase(registro)
        insertarDBT(dbt.copy(idRegistro = idGenerado))
        return idGenerado
    }

    // --- LECTURA DE DETALLES POR ID ---
    @Query("SELECT * FROM registros_animo WHERE idRegistro = :idRegistro LIMIT 1")
    suspend fun obtenerAnimoPorId(idRegistro: Long): RegistroAnimo?

    @Query("SELECT * FROM registros_dbt WHERE idRegistro = :idRegistro LIMIT 1")
    suspend fun obtenerDBTPorId(idRegistro: Long): RegistroDBT?

    @Query("SELECT * FROM registros_adicciones WHERE idRegistro = :idRegistro LIMIT 1")
    suspend fun obtenerAdiccionesPorId(idRegistro: Long): RegistroAdicciones?

    @Query("SELECT * FROM registros_neurodesarrollo WHERE idRegistro = :idRegistro LIMIT 1")
    suspend fun obtenerNeuroPorId(idRegistro: Long): RegistroNeurodesarrollo?

    // --- ACTUALIZAR DETALLE (Con REPLACE para crearlo si venía solo desde MockAPI) ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun actualizarAnimo(animo: RegistroAnimo)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun actualizarDBT(dbt: RegistroDBT)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun actualizarAdicciones(adicciones: RegistroAdicciones)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun actualizarNeuro(neuro: RegistroNeurodesarrollo)
}