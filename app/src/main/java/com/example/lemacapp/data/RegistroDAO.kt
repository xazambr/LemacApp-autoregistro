package com.example.lemacapp.data

import androidx.compose.runtime.snapshots.toInt
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.lemacapp.model.Registro
import com.example.lemacapp.model.RegistroAdicciones
import com.example.lemacapp.model.RegistroAnimo
import com.example.lemacapp.model.RegistroDBT
import com.example.lemacapp.model.RegistroNeurodesarrollo
import kotlinx.coroutines.flow.Flow

@Dao
interface RegistroDAO {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarRegistroBase(registro: Registro): Long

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

    @Insert
    suspend fun insertarRegistroDBT(dbt: RegistroDBT)

    @Transaction
    suspend fun guardarRegistroDBTCompleto(registro: Registro, dbt: RegistroDBT) {
        val id = insertarRegistroBase(registro)
        insertarRegistroDBT(dbt.copy(idRegistro = id))
    }

    @Query("SELECT * FROM registros ORDER BY fechaHora DESC")
    fun obtenerTodosLosRegistros(): Flow<List<Registro>>

    @Query("DELETE FROM registros WHERE idRegistro = :idRegistro")
    suspend fun eliminarRegistro(idRegistro: Long)
}