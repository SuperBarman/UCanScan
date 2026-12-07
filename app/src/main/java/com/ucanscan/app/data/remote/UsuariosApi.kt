package com.ucanscan.app.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// Los nombres de estos campos coinciden con usuarios-service.
data class LoginRequestDto(val correo: String, val contrasena: String)
data class UsuarioRespuestaDto(val id: String, val nombre: String, val correo: String, val rol: String)
data class LoginRespuestaDto(val token: String, val tipo: String, val usuario: UsuarioRespuestaDto)

data class CrearCuentaAdminDto(
    val nombre: String, val correo: String, val contrasena: String, val rol: String
)
data class CambiarRolDto(val rol: String)
data class PerfilRequestDto(val nombre: String)
data class CodigoRecuperacionDto(val codigo: String, val expiraEn: String)
data class RestablecerClaveDto(val correo: String, val codigo: String, val nuevaContrasena: String)

interface UsuariosApi {
    @POST("api/usuarios/login")
    suspend fun iniciarSesion(@Body datos: LoginRequestDto): LoginRespuestaDto

    // Todas estas operaciones requieren un token de ADMINISTRADOR.
    @POST("api/usuarios/admin/crear")
    suspend fun crearCuenta(
        @Header("Authorization") autorizacion: String,
        @Body datos: CrearCuentaAdminDto
    ): UsuarioRespuestaDto

    @GET("api/usuarios/admin/lista")
    suspend fun listarCuentas(@Header("Authorization") autorizacion: String): List<UsuarioRespuestaDto>

    @PUT("api/usuarios/admin/{id}/rol")
    suspend fun cambiarRol(
        @Header("Authorization") autorizacion: String,
        @Path("id") id: String,
        @Body datos: CambiarRolDto
    ): UsuarioRespuestaDto

    @GET("api/usuarios/perfil")
    suspend fun consultarPerfil(@Header("Authorization") autorizacion: String): UsuarioRespuestaDto

    @PUT("api/usuarios/perfil")
    suspend fun editarPerfil(
        @Header("Authorization") autorizacion: String,
        @Body datos: PerfilRequestDto
    ): UsuarioRespuestaDto

    // Hay que estar conectado para generar un codigo de respaldo.
    @POST("api/usuarios/recuperacion/generar")
    suspend fun generarCodigo(@Header("Authorization") autorizacion: String): CodigoRecuperacionDto

    // Si olvido su clave, el usuario usa el codigo que guardo antes.
    @POST("api/usuarios/recuperacion/restablecer")
    suspend fun restablecerClave(@Body datos: RestablecerClaveDto)

    @POST("api/usuarios/logout")
    suspend fun cerrarSesion(@Header("Authorization") autorizacion: String)
}
