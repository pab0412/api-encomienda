package com.encomiendas.cl.controller

import com.encomiendas.cl.service.EncomiendaService
import com.encomiendas.cl.enums.EstadoEncomienda
import com.encomiendas.cl.dto.EncomiendaDTO
import com.encomiendas.cl.dto.CrearEncomiendaRequest
import com.encomiendas.cl.dto.ActualizarEstadoRequest
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/encomiendas")
@CrossOrigin(origins = ["*"])
@Tag(name = "Encomiendas", description = "API para gestión de encomiendas")
class EncomiendaController(
    private val encomiendaService: EncomiendaService
) {

    @PostMapping
    @Operation(summary = "Crear nueva encomienda", description = "Registra una nueva solicitud de encomienda y genera un código de seguimiento")
    fun crearEncomienda(@Valid @RequestBody request: CrearEncomiendaRequest): ResponseEntity<EncomiendaDTO> {
        val encomienda = encomiendaService.crearEncomienda(request)
        return ResponseEntity(encomienda, HttpStatus.CREATED)
    }

    @GetMapping
    @Operation(summary = "Listar todas las encomiendas")
    fun listarTodas(): ResponseEntity<List<EncomiendaDTO>> {
        val encomiendas = encomiendaService.listarTodas()
        return ResponseEntity.ok(encomiendas)
    }

    @GetMapping("/codigo/{codigoSeguimiento}")
    @Operation(summary = "Buscar encomienda por código de seguimiento")
    fun buscarPorCodigo(@PathVariable codigoSeguimiento: String): ResponseEntity<EncomiendaDTO> {
        val encomienda = encomiendaService.buscarPorCodigo(codigoSeguimiento)
        return ResponseEntity.ok(encomienda)
    }

    @GetMapping("/estado/{estado}")
    @Operation(summary = "Listar encomiendas por estado")
    fun listarPorEstado(@PathVariable estado: EstadoEncomienda): ResponseEntity<List<EncomiendaDTO>> {
        val encomiendas = encomiendaService.listarPorEstado(estado)
        return ResponseEntity.ok(encomiendas)
    }

    @PutMapping("/codigo/{codigoSeguimiento}/estado")
    @Operation(summary = "Actualizar estado de encomienda")
    fun actualizarEstado(
        @PathVariable codigoSeguimiento: String,
        @Valid @RequestBody request: ActualizarEstadoRequest
    ): ResponseEntity<EncomiendaDTO> {
        val encomienda = encomiendaService.actualizarEstado(codigoSeguimiento, request)
        return ResponseEntity.ok(encomienda)
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar encomienda")
    fun eliminarEncomienda(@PathVariable id: Long): ResponseEntity<Void> {
        encomiendaService.eliminarEncomienda(id)
        return ResponseEntity.noContent().build()
    }
}