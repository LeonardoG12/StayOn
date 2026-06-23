package com.example.stayon.conexion

class MisPropiedades {
    var id: String? = null
    var tipo_propiedad: String? = null
    var tipo_operacion: String? = null
    var estado: String? = null
    var municipio: String? = null
    var precio: String? = null
    var visible: String? = null
    var ruta_imagen: String? = null
    var colonia_calle: String? = null
}

class MiPropiedad {
    var id: String? = null
    var id_usuario: String? = null
    var tipo_propiedad: String? = null
    var tipo_operacion: String? = null
    var estado: String? = null
    var municipio: String? = null
    var ubicacion: String? = null
    var colonia_calle: String? = null
    var precio: String? = null
    var caracteristicas: String? = null
    var visible: String? = null
    var nombre_propietario: String? = null
    var foto_perfil: String? = null
    var telefono: String? = null
    var imagenes: MutableList<imagenes>? = null
}

class imagenes {
    var id: String? = null
    var ruta: String? = null
}

class Usuario {
    var id: String? = null
    var nombre: String? = null
    var estado: String? = null
    var municipio: String? = null
    var correo: String? = null
    var telefono: String? = null
    var foto_perfil: String? = null
}

class Mensaje {
    var emisor_id: String? = null
    var receptor_id: String? = null
    var mensaje: String? = null
}

class Conversacion {
    var usuario_id: String? = null
    var nombre: String? = null
    var foto_perfil: String? = null
    var mensaje: String? = null
    var fecha_envio: String? = null
}

class Ocupacion {
    var id: String? = null
    var fecha_inicio: String? = null
    var dia_pago: String? = null
    var nombre_usuario: String? = null
}