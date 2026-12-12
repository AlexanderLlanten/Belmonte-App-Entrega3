package cl.belmonte.traslados.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "historial_estado", indexes = @Index(name = "idx_hist_sol", columnList = "solicitud_id"))
public class HistorialEstado {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "solicitud_id", nullable = false)
    private SolicitudTraslado solicitud;
    @Enumerated(EnumType.STRING)
    @Column(name = "estado_anterior", length = 20)
    private EstadoViaje estadoAnterior;
    @Enumerated(EnumType.STRING)
    @Column(name = "estado_nuevo", nullable = false, length = 20)
    private EstadoViaje estadoNuevo;
    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;
    @Column(name = "fecha_cambio", nullable = false)
    private Instant fechaCambio;

    protected HistorialEstado() {
    }

    public HistorialEstado(SolicitudTraslado s, EstadoViaje anterior, EstadoViaje nuevo, Long usuario) {
        solicitud = s;
        estadoAnterior = anterior;
        estadoNuevo = nuevo;
        usuarioId = usuario;
        fechaCambio = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public EstadoViaje getEstadoAnterior() {
        return estadoAnterior;
    }

    public EstadoViaje getEstadoNuevo() {
        return estadoNuevo;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public Instant getFechaCambio() {
        return fechaCambio;
    }
}
