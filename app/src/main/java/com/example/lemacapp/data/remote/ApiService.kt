package com.example.lemacapp.data.remote

import com.example.lemacapp.model.Registro
import retrofit2.http.*

interface ApiService {

    @GET("registros")
    suspend fun obtenerRegistros(): List<Registro>

    @POST("registros")
    suspend fun crearRegistro(@Body registro: Registro): Registro

    @PUT("registros/{id}")
    suspend fun actualizarRegistro(
        @Path("id") idRegistro: Long,
        @Body registro: Registro
    ): Registro

    // En MockAPI usamos @PUT para actualizar el borrado lógico
    @PUT("registros/{id}")
    suspend fun eliminarRegistroLogico(
        @Path("id") idRegistro: Long,
        @Body datosBorrado: Map<String, @JvmSuppressWildcards Any>
    ): Registro
}