package cl.belmonte.traslados.dto;

public record SolicitudRequest(
        @jakarta.validation.constraints.NotBlank String pasajero,
        @jakarta.validation.constraints.NotNull java.time.LocalDate fecha,
        @jakarta.validation.constraints.NotNull java.time.LocalTime hora,
        @jakarta.validation.constraints.NotBlank String origen,
        @jakarta.validation.constraints.NotBlank String destino,
        String numeroVuelo,
        @jakarta.validation.constraints.NotNull @jakarta.validation.constraints.DecimalMin("-90") @jakarta.validation.constraints.DecimalMax("90") Double latitudOrigen,
        @jakarta.validation.constraints.NotNull @jakarta.validation.constraints.DecimalMin("-180") @jakarta.validation.constraints.DecimalMax("180") Double longitudOrigen,
        @jakarta.validation.constraints.NotNull @jakarta.validation.constraints.DecimalMin("-90") @jakarta.validation.constraints.DecimalMax("90") Double latitudDestino,
        @jakarta.validation.constraints.NotNull @jakarta.validation.constraints.DecimalMin("-180") @jakarta.validation.constraints.DecimalMax("180") Double longitudDestino) {
    // Compatibilidad con pruebas del servicio anteriores (las peticiones REST sí
    // exigen coordenadas).
    public SolicitudRequest(String pasajero, java.time.LocalDate fecha, java.time.LocalTime hora, String origen,
            String destino, String numeroVuelo) {
        this(pasajero, fecha, hora, origen, destino, numeroVuelo, null, null, null, null);
    }
}
