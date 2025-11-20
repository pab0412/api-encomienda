package com.encomiendas.cl.dto

import com.encomiendas.cl.enums.EstadoEncomienda

data class ActualizarEstadoRequest(
    val nuevoEstado: EstadoEncomienda,
    val ubicacion: String?,
    val comentarios: String?
)
