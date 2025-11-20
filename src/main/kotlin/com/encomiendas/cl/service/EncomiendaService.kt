package com.encomiendas.cl.service

import com.encomiendas.cl.dto.ActualizarEstadoRequest
import com.encomiendas.cl.dto.CrearEncomiendaRequest
import com.encomiendas.cl.dto.EncomiendaDTO
import com.encomiendas.cl.enums.EstadoEncomienda
import com.encomiendas.cl.model.Encomienda
import com.encomiendas.cl.model.HistorialEvento
import com.encomiendas.cl.repository.EncomiendaRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.time.LocalDateTime
import kotlin.random.Random

@Service
class EncomiendaService(
    private val encomiendaRepository: EncomiendaRepository
) {

    @Transactional
    fun crearEncomienda(request: CrearEncomiendaRequest): EncomiendaDTO {
        validarCrearEncomienda(request)

        val encomienda = Encomienda(
            codigoSeguimiento = generarCodigoSeguimiento(),
            fechaSolicitud = LocalDateTime.now(),
            estado = EstadoEncomienda.EN_RECEPCION,

            // Origen
            origenCiudad = request.origenCiudad.trim(),
            origenCodigoPostal = request.origenCodigoPostal?.trim(),
            remitenteNombre = request.remitenteNombre.trim(),
            remitenteDireccion = request.remitenteDireccion.trim(),

            // Destino
            destinoCiudad = request.destinoCiudad.trim(),
            destinoCodigoPostal = request.destinoCodigoPostal?.trim(),
            destinatarioNombre = request.destinatarioNombre.trim(),
            destinatarioDireccion = request.destinatarioDireccion.trim(),

            // Paquete
            tipoPaquete = request.tipoPaquete.trim(),
            peso = request.peso,
            largo = request.largo,
            ancho = request.ancho,
            alto = request.alto,

            // Ubicación
            ubicacionActual = request.origenCiudad.trim(),
            fechaEntregaEstimada = LocalDate.now().plusDays(5)
        )

        // Evento inicial
        val eventoInicial = HistorialEvento(
            fechaHora = LocalDateTime.now(),
            evento = "Paquete recibido en origen",
            ubicacion = request.origenCiudad.trim(),
            comentarios = "Encomienda registrada en el sistema"
        )

        encomienda.agregarEvento(eventoInicial)

        val saved = encomiendaRepository.save(encomienda)
        return convertirADTO(saved)
    }

    @Transactional(readOnly = true)
    fun buscarPorCodigo(codigoSeguimiento: String): EncomiendaDTO {
        require(codigoSeguimiento.isNotBlank()) { "El código de seguimiento no puede estar vacío" }

        val encomienda = encomiendaRepository.findByCodigoSeguimiento(codigoSeguimiento.trim())
            .orElseThrow { RuntimeException("Encomienda no encontrada con código: $codigoSeguimiento") }
        return convertirADTO(encomienda)
    }

    @Transactional(readOnly = true)
    fun listarTodas(): List<EncomiendaDTO> {
        return encomiendaRepository.findAll().map { convertirADTO(it) }
    }

    @Transactional(readOnly = true)
    fun listarPorEstado(estado: EstadoEncomienda): List<EncomiendaDTO> {
        return encomiendaRepository.findByEstado(estado).map { convertirADTO(it) }
    }

    @Transactional
    fun actualizarEstado(codigoSeguimiento: String, request: ActualizarEstadoRequest): EncomiendaDTO {
        require(codigoSeguimiento.isNotBlank()) { "El código de seguimiento no puede estar vacío" }

        val encomienda = encomiendaRepository.findByCodigoSeguimiento(codigoSeguimiento.trim())
            .orElseThrow { RuntimeException("Encomienda no encontrada con código: $codigoSeguimiento") }

        encomienda.estado = request.nuevoEstado

        if (!request.ubicacion.isNullOrBlank()) {
            encomienda.ubicacionActual = request.ubicacion.trim()
        }

        // Crear evento de cambio de estado
        val evento = HistorialEvento(
            fechaHora = LocalDateTime.now(),
            evento = obtenerDescripcionEvento(request.nuevoEstado),
            ubicacion = request.ubicacion?.trim() ?: encomienda.ubicacionActual,
            comentarios = request.comentarios?.trim()
        )

        encomienda.agregarEvento(evento)

        val updated = encomiendaRepository.save(encomienda)
        return convertirADTO(updated)
    }

    @Transactional
    fun eliminarEncomienda(id: Long) {
        require(id > 0) { "El ID debe ser mayor a 0" }

        if (!encomiendaRepository.existsById(id)) {
            throw RuntimeException("Encomienda no encontrada con ID: $id")
        }
        encomiendaRepository.deleteById(id)
    }


    private fun validarCrearEncomienda(request: CrearEncomiendaRequest) {
        // Validar Origen
        require(request.origenCiudad.isNotBlank()) {
            "La ciudad de origen es obligatoria"
        }
        require(request.origenCiudad.length <= 100) {
            "La ciudad de origen no puede tener más de 100 caracteres"
        }

        // Validar Remitente
        require(request.remitenteNombre.isNotBlank()) {
            "El nombre del remitente es obligatorio"
        }
        require(request.remitenteNombre.length <= 150) {
            "El nombre del remitente no puede tener más de 150 caracteres"
        }
        require(request.remitenteDireccion.isNotBlank()) {
            "La dirección del remitente es obligatoria"
        }
        require(request.remitenteDireccion.length <= 255) {
            "La dirección del remitente no puede tener más de 255 caracteres"
        }

        // Validar Destino
        require(request.destinoCiudad.isNotBlank()) {
            "La ciudad de destino es obligatoria"
        }
        require(request.destinoCiudad.length <= 100) {
            "La ciudad de destino no puede tener más de 100 caracteres"
        }

        // Validar Destinatario
        require(request.destinatarioNombre.isNotBlank()) {
            "El nombre del destinatario es obligatorio"
        }
        require(request.destinatarioNombre.length <= 150) {
            "El nombre del destinatario no puede tener más de 150 caracteres"
        }
        require(request.destinatarioDireccion.isNotBlank()) {
            "La dirección del destinatario es obligatoria"
        }
        require(request.destinatarioDireccion.length <= 255) {
            "La dirección del destinatario no puede tener más de 255 caracteres"
        }

        // Validar Paquete
        require(request.tipoPaquete.isNotBlank()) {
            "El tipo de paquete es obligatorio"
        }
        require(request.tipoPaquete.length <= 50) {
            "El tipo de paquete no puede tener más de 50 caracteres"
        }

        // Validar Dimensiones y Peso
        require(request.peso > 0) {
            "El peso debe ser mayor a 0 kg"
        }
        require(request.peso <= 1000) {
            "El peso no puede exceder 1000 kg"
        }

        require(request.largo > 0) {
            "El largo debe ser mayor a 0 cm"
        }
        require(request.largo <= 500) {
            "El largo no puede exceder 500 cm"
        }

        require(request.ancho > 0) {
            "El ancho debe ser mayor a 0 cm"
        }
        require(request.ancho <= 500) {
            "El ancho no puede exceder 500 cm"
        }

        require(request.alto > 0) {
            "El alto debe ser mayor a 0 cm"
        }
        require(request.alto <= 500) {
            "El alto no puede exceder 500 cm"
        }

        // Validar códigos postales si existen
        request.origenCodigoPostal?.let { cp ->
            require(cp.length <= 10) {
                "El código postal de origen no puede tener más de 10 caracteres"
            }
        }

        request.destinoCodigoPostal?.let { cp ->
            require(cp.length <= 10) {
                "El código postal de destino no puede tener más de 10 caracteres"
            }
        }
    }

    // ========== MÉTODOS AUXILIARES ==========

    private fun generarCodigoSeguimiento(): String {
        var codigo: String
        do {
            codigo = generarCodigoAleatorio()
        } while (encomiendaRepository.existsByCodigoSeguimiento(codigo))
        return codigo
    }

    private fun generarCodigoAleatorio(): String {
        val letras = ('A'..'Z').toList()
        val prefijo = (1..3).map { letras.random() }.joinToString("")
        val numeros = (1..9).map { Random.nextInt(0, 10) }.joinToString("")
        return "$prefijo-$numeros"
    }

    private fun obtenerDescripcionEvento(estado: EstadoEncomienda): String {
        return when (estado) {
            EstadoEncomienda.EN_RECEPCION -> "Paquete en recepción"
            EstadoEncomienda.EN_DESPACHO -> "Paquete en proceso de despacho"
            EstadoEncomienda.EN_TRANSITO -> "Paquete en tránsito"
            EstadoEncomienda.ENTREGADO -> "Paquete entregado"
        }
    }

    private fun convertirADTO(encomienda: Encomienda): EncomiendaDTO {
        return EncomiendaDTO(
            id = encomienda.id,
            codigoSeguimiento = encomienda.codigoSeguimiento,
            fechaSolicitud = encomienda.fechaSolicitud,
            estado = encomienda.estado,
            origenCiudad = encomienda.origenCiudad,
            origenCodigoPostal = encomienda.origenCodigoPostal,
            remitenteNombre = encomienda.remitenteNombre,
            remitenteDireccion = encomienda.remitenteDireccion,
            destinoCiudad = encomienda.destinoCiudad,
            destinoCodigoPostal = encomienda.destinoCodigoPostal,
            destinatarioNombre = encomienda.destinatarioNombre,
            destinatarioDireccion = encomienda.destinatarioDireccion,
            tipoPaquete = encomienda.tipoPaquete,
            peso = encomienda.peso,
            largo = encomienda.largo,
            ancho = encomienda.ancho,
            alto = encomienda.alto,
            ubicacionActual = encomienda.ubicacionActual,
            fechaEntregaEstimada = encomienda.fechaEntregaEstimada
        )
    }
}