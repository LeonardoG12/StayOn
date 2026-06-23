package com.example.stayon.conexion

class ApiResponse {
    var success: String? = null
    var ocupada: String? = null
    var message: String? = null
    var id_usuario: String? = null
    var tipo_usuario: String? = null
    var id_propiedad: String? = null
    var estado_cuenta: String? = null
    var propiedades_usuario: MutableList<MisPropiedades>? = null
    var propiedad: MiPropiedad? = null
    var usuario: Usuario? = null
    var propiedades: MutableList<MisPropiedades>? = null
    var favorita: String? = null
    var mensajes: MutableList<Mensaje>? = null
    var conversaciones:MutableList<Conversacion>?=null
    var ocupacion:MutableList<Ocupacion>?=null
}
