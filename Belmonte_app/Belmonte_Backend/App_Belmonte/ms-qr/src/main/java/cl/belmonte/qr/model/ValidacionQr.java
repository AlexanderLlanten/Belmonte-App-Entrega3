package cl.belmonte.qr.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "validacion_qr", uniqueConstraints = @UniqueConstraint(name = "uk_qr_solicitud", columnNames = "solicitud_id"), indexes = @Index(name = "idx_qr_conductor", columnList = "conductor_id"))
public class ValidacionQr {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "solicitud_id", nullable = false)
    private Long solicitudId;
    @Column(name = "conductor_id", nullable = false)
    private Long conductorId;
    @Column(name = "codigo_hash", nullable = false, length = 64)
    private String codigoHash;
    @Column(name = "fecha_validacion", nullable = false)
    private Instant fechaValidacion = Instant.now();

    protected ValidacionQr() {
    }

    public ValidacionQr(Long solicitudId, Long conductorId, String codigoHash) {
        this.solicitudId = solicitudId;
        this.conductorId = conductorId;
        this.codigoHash = codigoHash;
    }

    public Long getId() {
        return id;
    }

    public Long getSolicitudId() {
        return solicitudId;
    }

    public Long getConductorId() {
        return conductorId;
    }

    public String getCodigoHash() {
        return codigoHash;
    }

    public Instant getFechaValidacion() {
        return fechaValidacion;
    }
}
