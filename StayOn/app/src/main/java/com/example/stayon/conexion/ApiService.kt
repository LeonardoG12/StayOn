package com.example.stayon.conexion

import retrofit2.Call
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST

interface ApiService {
    @FormUrlEncoded
    @POST("objetos/usuarios/crearusuario.php")
    fun crear_usuario(
        @Field("nombre") nombre: String,
        @Field("correo") correo: String,
        @Field("telefono") telefono: String,
        @Field("contrasena") contrasena: String,
        @Field("tipo_usuario") tipo_usuario: String
    ): Call<ApiResponse>

    @FormUrlEncoded
    @POST("objetos/usuarios/iniciarsesion.php")
    fun iniciar_sesion(
        @Field("correo") correo: String,
        @Field("contrasena") contrasena: String,
    ): Call<ApiResponse>

    @FormUrlEncoded
    @POST("objetos/propiedades/insertarpropiedad.php")
    fun insertar_propiedad(
        @Field("id_usuario") id_usuario: String,
        @Field("tipo_propiedad") tipo_propiedad: String,
        @Field("tipo_operacion") tipo_operacion: String,
        @Field("estado") estado: String,
        @Field("municipio") municipio: String,
        @Field("colonia_calle") colonia_calle: String,
        @Field("ubicacion") ubicacion: String,
        @Field("precio") precio: String,
        @Field("caracteristicas") caracteristicas: String
    ): Call<ApiResponse>

    @FormUrlEncoded
    @POST("objetos/propiedades/insertarimagenespropiedad.php")
    fun insertar_imagen_propiedad(
        @Field("id_propiedad") id_propiedad: String,
        @Field("imagen_base64") imagen: String,
    ): Call<ApiResponse>

    @FormUrlEncoded
    @POST("objetos/propiedades/vermispropiedades.php")
    fun mostrar_mis_propiedades(
        @Field("id_usuario") id_usuario: String,
        @Field("accion") accion: String
    ): Call<ApiResponse>

    @FormUrlEncoded
    @POST("objetos/propiedades/detallespropiedad.php")
    fun mostrar_detalles_propiedad(
        @Field("id_propiedad") id_propiedad: String
    ): Call<ApiResponse>

    @FormUrlEncoded
    @POST("objetos/propiedades/editardetallespropiedad.php")
    fun editar_detalle_propiedad(
        @Field("id_propiedad") id_propiedad: String,
        @Field("accion") accion: String,
        @Field("nuevos_datos") nuevos_datos: String
    ): Call<ApiResponse>

    @FormUrlEncoded
    @POST("objetos/propiedades/eliminarpropiedad.php")
    fun eliminarpropiedad(
        @Field("id_propiedad") id_propiedad: String
    ): Call<ApiResponse>

    @FormUrlEncoded
    @POST("objetos/usuarios/obtenerusuario.php")
    fun obtener_usuario(
        @Field("id") id_usuario: String
    ): Call<ApiResponse>

    @FormUrlEncoded
    @POST("objetos/usuarios/actualizarfotoperfil.php")
    fun actualizar_foto_usuario(
        @Field("id_usuario") id_usuario: String,
        @Field("imagen_base64") imagen: String
    ): Call<ApiResponse>

    @FormUrlEncoded
    @POST("objetos/usuarios/actualizarusuario.php")
    fun editar_datos_usuario(
        @Field("id_usuario") id_usuario: String,
        @Field("accion") accion: String,
        @Field("nuevos_datos") nuevos_datos: String
    ): Call<ApiResponse>

    @FormUrlEncoded
    @POST("objetos/propiedades/obtenerpropiedadesinquilino.php")
    fun obtener_propiedades_inicio(
        @Field("estado") estado: String,
        @Field("municipio") municipio: String,
        @Field("tipo_operacion") tipooperacion: String,
        @Field("excluir_ids") excluir_ids: String
    ): Call<ApiResponse>

    @FormUrlEncoded
    @POST("objetos/propiedades/verificarfavorito.php")
    fun verificar_favorito(
        @Field("id_usuario") id_usuario: String,
        @Field("id_propiedad") id_propiedad: String
    ): Call<ApiResponse>

    @FormUrlEncoded
    @POST("objetos/propiedades/agregarfavorito.php")
    fun agregar_favorito(
        @Field("id_usuario") id_usuario: String,
        @Field("id_propiedad") id_propiedad: String
    ): Call<ApiResponse>

    @FormUrlEncoded
    @POST("objetos/propiedades/eliminarfavorito.php")
    fun eliminar_favorito(
        @Field("id_usuario") id_usuario: String,
        @Field("id_propiedad") id_propiedad: String
    ): Call<ApiResponse>

    @FormUrlEncoded
    @POST("objetos/propiedades/obtenerfavoritasusuarios.php")
    fun obtener_favoritos(
        @Field("id_usuario") id_usuario: String
    ): Call<ApiResponse>

    @FormUrlEncoded
    @POST("objetos/propiedades/insertarreporte.php")
    fun enviar_reporte(
        @Field("id_usuario") id_usuario: String,
        @Field("id_propiedad") id_propiedad: String,
        @Field("motivo") motivo: String,
    ): Call<ApiResponse>

    @FormUrlEncoded
    @POST("objetos/usuarios/obtener_mensajes.php")
    fun obtener_mensajes(
        @Field("id_remitente") id_remitente: String,
        @Field("id_receptor") id_receptor: String
    ): Call<ApiResponse>

    @FormUrlEncoded
    @POST("objetos/usuarios/enviarmensaje.php")
    fun enviar_mensaje(
        @Field("id_remitente") id_remitente: String,
        @Field("id_receptor") id_receptor: String,
        @Field("mensaje") mensaje: String
    ): Call<ApiResponse>

    @FormUrlEncoded
    @POST("objetos/usuarios/obtenerconversaciones.php")
    fun obtener_conversaciones(
        @Field("id_remitente") id_remitente: String
    ): Call<ApiResponse>

    @FormUrlEncoded
    @POST("objetos/usuarios/reportarusuario.php")
    fun enviar_reporte_usuario(
        @Field("id_reportante") id_reportante: String,
        @Field("id_reportado") id_reportado: String,
        @Field("motivo") motivo: String,
    ): Call<ApiResponse>

    @FormUrlEncoded
    @POST("objetos/usuarios/verificarcuenta.php")
    fun verificar_cuenta(
        @Field("id_usuario") id_usuario: String,
    ): Call<ApiResponse>

    @FormUrlEncoded
    @POST("objetos/propiedades/insertarocupacion.php")
    fun insertar_ocupacion(
        @Field("id_propiedad") id_propiedad: String,
        @Field("id_usuario") id_usuario: String,
        @Field("dia_pago") dia_pago: String
    ): Call<ApiResponse>


    @FormUrlEncoded
    @POST("objetos/propiedades/verificarocupacion.php")
    fun verificar_ocupacion(
        @Field("id_propiedad") id_propiedad: String,
    ): Call<ApiResponse>

    @FormUrlEncoded
    @POST("objetos/propiedades/obtenerocupacion.php")
    fun obtener_ocupacion(
        @Field("id_propiedad") id_propiedad: String,
    ): Call<ApiResponse>

    @FormUrlEncoded
    @POST("objetos/propiedades/eliminarocupacion.php")
    fun eliminar_ocupacion(
        @Field("id_propiedad") id_propiedad: String,
    ): Call<ApiResponse>

    @FormUrlEncoded
    @POST("objetos/propiedades/obtenerbusqueda.php")
    fun obtener_busqueda(
        @Field("tipo_propiedad") tipopr:String,
        @Field("tipo_operacion") tipoop:String,
        @Field("estado") estado:String,
        @Field("municipio") municipio:String,
        @Field("precio_desde") desde:String,
        @Field("precio_hasta") hasta:String
    ): Call<ApiResponse>
}