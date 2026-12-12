package cl.belmonte.traslados.model;

import jakarta.persistence.*;
import java.time.*;

@Entity
@Table(name = "solicitud_traslado", indexes = { @Index(name = "idx_solicitante", columnList = "solicitante_id"),
    @Index(name = "idx_conductor", columnList = "conductor_id"), @Index(name = "idx_fecha", columnList = "fecha") })
public class SolicitudTraslado {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  @Column(name = "solicitante_id", nullable = false)
  private Long solicitanteId;
  @Column(nullable = false, length = 140)
  private String pasajero;
  @Column(nullable = false)
  private LocalDate fecha;
  @Column(nullable = false)
  private LocalTime hora;
  @Column(nullable = false, length = 350)
  private String origen;
  @Column(nullable = false, length = 350)
  private String destino;
  @Column(name = "numero_vuelo", length = 40)
  private String numeroVuelo;
  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private EstadoViaje estado = EstadoViaje.PENDIENTE;
  @Column(name = "conductor_id")
  private Long conductorId;
  @Column(name = "latitud_origen")
  private Double latitudOrigen;
  @Column(name = "longitud_origen")
  private Double longitudOrigen;
  @Column(name = "latitud_destino")
  private Double latitudDestino;
  @Column(name = "longitud_destino")
  private Double longitudDestino;
  @Column(name = "codigo_qr", nullable = false, unique = true, length = 80)
  private String codigoQr;
  @Version
  private long version;

  protected SolicitudTraslado() {
  }

  public SolicitudTraslado(Long idSolicitante, String pasajero, LocalDate fecha, LocalTime hora, String origen,
      String destino, String numeroVuelo, String codigoQr) {
    this(idSolicitante, pasajero, fecha, hora, origen, destino, numeroVuelo, codigoQr, null, null, null, null);
  }

  public SolicitudTraslado(Long idSolicitante, String pasajero, LocalDate fecha, LocalTime hora, String origen,
      String destino, String numeroVuelo, String codigoQr,
      Double latitudOrigen, Double longitudOrigen, Double latitudDestino, Double longitudDestino) {
    this.solicitanteId = idSolicitante;
    this.pasajero = pasajero;
    this.fecha = fecha;
    this.hora = hora;
    this.origen = origen;
    this.destino = destino;
    this.numeroVuelo = numeroVuelo;
    this.codigoQr = codigoQr;
    this.latitudOrigen = latitudOrigen;
    this.longitudOrigen = longitudOrigen;
    this.latitudDestino = latitudDestino;
    this.longitudDestino = longitudDestino;
  }

  public Long getId() {
    return id;
  }

  public Long getSolicitanteId() {
    return solicitanteId;
  }

  public String getPasajero() {
    return pasajero;
  }

  public LocalDate getFecha() {
    return fecha;
  }

  public LocalTime getHora() {
    return hora;
  }

  public String getOrigen() {
    return origen;
  }

  public String getDestino() {
    return destino;
  }

  public String getNumeroVuelo() {
    return numeroVuelo;
  }

  public EstadoViaje getEstado() {
    return estado;
  }

  public void setEstado(EstadoViaje e) {
    estado = e;
  }

  public Long getConductorId() {
    return conductorId;
  }

  public void setConductorId(Long c) {
    conductorId = c;
  }

  public String getCodigoQr() {
    return codigoQr;
  }

  public Double getLatitudOrigen() {
    return latitudOrigen;
  }

  public Double getLongitudOrigen() {
    return longitudOrigen;
  }

  public Double getLatitudDestino() {
    return latitudDestino;
  }

  public Double getLongitudDestino() {
    return longitudDestino;
  }
}
