package com.encomiendas.cl.repository

import com.encomiendas.cl.enums.EstadoEncomienda
import com.encomiendas.cl.model.Encomienda
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.*

@Repository
interface EncomiendaRepository : JpaRepository<Encomienda, Long> {
    fun findByCodigoSeguimiento(codigoSeguimiento: String): Optional<Encomienda>
    fun findByEstado(estado: EstadoEncomienda): List<Encomienda>
    fun findByRemitenteNombreContainingIgnoreCase(nombre: String): List<Encomienda>
    fun findByDestinatarioNombreContainingIgnoreCase(nombre: String): List<Encomienda>
    fun existsByCodigoSeguimiento(codigoSeguimiento: String): Boolean
}