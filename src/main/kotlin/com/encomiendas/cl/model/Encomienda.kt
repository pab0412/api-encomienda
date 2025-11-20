package com.encomiendas.cl.model

import com.encomiendas.cl.enums.EstadoEncomienda
import jakarta.persistence.*
import java.time.LocalDate
import java.time.LocalDateTime

@Entity
@Table(name = "encomiendas")
data class Encomienda(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @Column(name = "codigo_seguimiento", unique = true, nullable = false, length = 20)
    var codigoSeguimiento: String = "",

    @Column(name = "fecha_solicitud", nullable = false)
    var fechaSolicitud: LocalDateTime = LocalDateTime.now(),

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    var estado: EstadoEncomienda = EstadoEncomienda.EN_RECEPCION,

    // Información de Origen
    @Column(name = "origen_ciudad", nullable = false, length = 100)
    var origenCiudad: String = "",

    @Column(name = "origen_codigo_postal", length = 10)
    var origenCodigoPostal: String? = null,

    @Column(name = "remitente_nombre", nullable = false, length = 150)
    var remitenteNombre: String = "",

    @Column(name = "remitente_direccion", nullable = false, length = 255)
    var remitenteDireccion: String = "",

    // Información de Destino
    @Column(name = "destino_ciudad", nullable = false, length = 100)
    var destinoCiudad: String = "",

    @Column(name = "destino_codigo_postal", length = 10)
    var destinoCodigoPostal: String? = null,

    @Column(name = "destinatario_nombre", nullable = false, length = 150)
    var destinatarioNombre: String = "",

    @Column(name = "destinatario_direccion", nullable = false, length = 255)
    var destinatarioDireccion: String = "",

    // Detalles del Paquete
    @Column(name = "tipo_paquete", nullable = false, length = 50)
    var tipoPaquete: String = "",

    @Column(name = "peso", nullable = false)
    var peso: Double = 0.0,

    @Column(name = "largo", nullable = false)
    var largo: Double = 0.0,

    @Column(name = "ancho", nullable = false)
    var ancho: Double = 0.0,

    @Column(name = "alto", nullable = false)
    var alto: Double = 0.0,

    // Ubicación y Entrega
    @Column(name = "ubicacion_actual", length = 200)
    var ubicacionActual: String? = null,

    @Column(name = "fecha_entrega_estimada")
    var fechaEntregaEstimada: LocalDate? = null,

    @OneToMany(mappedBy = "encomienda", cascade = [CascadeType.ALL], orphanRemoval = true)
    var historialEventos: MutableList<HistorialEvento> = mutableListOf(),

    @Column(name = "created_at", nullable = false, updatable = false)
    var createdAt: LocalDateTime = LocalDateTime.now(),

    @Column(name = "updated_at")
    var updatedAt: LocalDateTime = LocalDateTime.now()
) {
    @PrePersist
    fun onCreate() {
        createdAt = LocalDateTime.now()
        updatedAt = LocalDateTime.now()
    }

    @PreUpdate
    fun onUpdate() {
        updatedAt = LocalDateTime.now()
    }

    fun agregarEvento(evento: HistorialEvento) {
        historialEventos.add(evento)
        evento.encomienda = this
    }
}
