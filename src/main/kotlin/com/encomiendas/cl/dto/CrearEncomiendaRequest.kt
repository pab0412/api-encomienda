package com.encomiendas.cl.dto

data class CrearEncomiendaRequest(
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
    val alto: Double
)
