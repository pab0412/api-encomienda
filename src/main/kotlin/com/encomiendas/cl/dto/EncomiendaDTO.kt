package com.encomiendas.cl.dto

import com.encomiendas.cl.enums.EstadoEncomienda
import java.time.LocalDate
import java.time.LocalDateTime

data class EncomiendaDTO(
    val id: Long?,
    val codigoSeguimiento: String,
    val fechaSolicitud: LocalDateTime,
    val estado: EstadoEncomienda,
    val origenCiudad: String,
    val origenCodigoPostal: String?,
    val remitenteNombre: String,
    val remitenteDireccion: String,
    val destinoCiudad: String,
    val destinoCodigoPostal: String?,
    val destinatarioNombre: String,
    val destinatarioDireccion: String,
    val tipoPaquete: String,
    val peso: Double,
    val largo: Double,
    val ancho: Double,
    val alto: Double,
    val ubicacionActual: String?,
    val fechaEntregaEstimada: LocalDate?
)
