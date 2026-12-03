package com.example.lemacapp.data.remote

import com.example.lemacapp.model.Registro
import com.example.lemacapp.model.Usuario
import retrofit2.http.*

interface ApiService {

    @GET("usuarios")
    suspend fun obtenerUsuarios(): List<Usuario>
    @GET("registros")
    suspend fun obtenerRegistros(
        @Query("idUsuario") idUsuario: String
    ): List<Registro>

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