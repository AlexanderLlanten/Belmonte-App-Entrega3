package cl.belmonte.traslados.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "asignacion_viaje", indexes = { @Index(name = "idx_asig_sol", columnList = "solicitud_id"),
        @Index(name = "idx_asig_con", columnList = "conductor_id") })
public class AsignacionViaje {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "solicitud_id", nullable = false)
    private SolicitudTraslado solicitud;
    @Column(name = "conductor_id", nullable = false)
    private Long conductorId;
    @Column(name = "administrador_id", nullable = false)
    private Long administradorId;
    @Column(name = "fecha_asignacion", nullable = false)
    private Instant fechaAsignacion;
    @Column(name = "fecha_fin")
    private Instant fechaFin;

    protected AsignacionViaje() {
    }

    public AsignacionViaje(SolicitudTraslado s, Long conductor, Long admin) {
        solicitud = s;
        conductorId = conductor;
        administradorId = admin;
        fechaAsignacion = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public Long getConductorId() {
        return conductorId;
    }

    public Long getAdministradorId() {
        return administradorId;
    }

    public Instant getFechaAsignacion() {
        return fechaAsignacion;
    }

    public Instant getFechaFin() {
        return fechaFin;
    }

    public void cerrar() {
        fechaFin = Instant.now();
    }
}
