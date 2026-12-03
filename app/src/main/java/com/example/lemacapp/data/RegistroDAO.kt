package com.example.lemacapp.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.lemacapp.model.Registro
import com.example.lemacapp.model.RegistroAdicciones
import com.example.lemacapp.model.RegistroAnimo
import com.example.lemacapp.model.RegistroDBT
import com.example.lemacapp.model.RegistroNeurodesarrollo
import com.example.lemacapp.model.Usuario
import kotlinx.coroutines.flow.Flow

@Dao
interface RegistroDAO {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarRegistroBase(registro: Registro): Long

    @Update
    suspend fun actualizarRegistroBase(registro: Registro)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarRegistroAnimo(registroAnimo: RegistroAnimo)

    @Transaction
    suspend fun guardarRegistroAnimoCompleto(registro: Registro, animo: RegistroAnimo) {
        val idGenerado = insertarRegistroBase(registro)
        val animoConId = animo.copy(idRegistro = idGenerado)
        insertarRegistroAnimo(animoConId)
    }

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarRegistroAdicciones(registroAdicciones: RegistroAdicciones)

    @Transaction
    suspend fun guardarRegistroAdiccionesCompleto(registro: Registro, adicciones: RegistroAdicciones) {
        val idGenerado = insertarRegistroBase(registro)
        val adiccionesConId = adicciones.copy(idRegistro = idGenerado)
        insertarRegistroAdicciones(adiccionesConId)
    }
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarRegistroNeurodesarrollo(registroNeurodesarrollo: RegistroNeurodesarrollo)

    @Transaction
    suspend fun guardarRegistroNeurodesarrolloCompleto(registro: Registro, neurodesarrollo: RegistroNeurodesarrollo) {
        val idGenerado = insertarRegistroBase(registro)
        val neurodesarrolloConId = neurodesarrollo.copy(idRegistro = idGenerado)
        insertarRegistroNeurodesarrollo(neurodesarrolloConId)
    }

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarRegistroDBT(dbt: RegistroDBT)

    @Update
    suspend fun actualizarRegistroDBT(dbt: RegistroDBT)

    @Transaction
    suspend fun guardarRegistroDBTCompleto(registro: Registro, dbt: RegistroDBT) {
        val id = insertarRegistroBase(registro)
        insertarRegistroDBT(dbt.copy(idRegistro = id))
    }

    @Transaction
    suspend fun actualizarRegistroDBTCompleto(registro: Registro, dbt: RegistroDBT) {
        actualizarRegistroBase(registro)
        actualizarRegistroDBT(dbt)
    }

    @Query("SELECT * FROM registros WHERE eliminado = 0 ORDER BY fechaHora DESC")
    fun obtenerTodosLosRegistros(): Flow<List<Registro>>
    @Query("UPDATE registros SET eliminado = 1, ultimaModificacion = :fechaModificacion, sincronizado = 0 WHERE idRegistro = :idRegistro")
    suspend fun eliminarRegistro(idRegistro: Long, fechaModificacion: Long = System.currentTimeMillis())

    @Query("SELECT * FROM users WHERE alias = :alias AND password = :password LIMIT 1")
    suspend fun loginUsuario(alias: String, password: String): Usuario?

    @Query("UPDATE registros SET eliminado = 1, ultimaModificacion = :fechaUtc, sincronizado = 0 WHERE idRegistro = :idRegistro")
    suspend fun marcarComoEliminado(idRegistro: Long, fechaUtc: Long = System.currentTimeMillis())

    @Query("UPDATE registros SET sincronizado = 1 WHERE idRegistro = :idRegistro")
    suspend fun marcarSincronizado(idRegistro: Long)
}