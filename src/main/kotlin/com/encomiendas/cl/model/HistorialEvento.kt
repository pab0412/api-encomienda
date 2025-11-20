package com.encomiendas.cl.model

import com.fasterxml.jackson.annotation.JsonIgnore
import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "historial_eventos")
data class HistorialEvento(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "encomienda_id", nullable = false)
    @JsonIgnore
    var encomienda: Encomienda? = null,

    @Column(name = "fecha_hora", nullable = false)
    var fechaHora: LocalDateTime = LocalDateTime.now(),

    @Column(name = "evento", nullable = false, length = 200)
    var evento: String = "",

    @Column(name = "ubicacion", length = 150)
    var ubicacion: String? = null,

    @Column(name = "comentarios", length = 500)
    var comentarios: String? = null
) {
    @PrePersist
    fun onCreate() {
        if (fechaHora == null) {
            fechaHora = LocalDateTime.now()
        }
    }
}
