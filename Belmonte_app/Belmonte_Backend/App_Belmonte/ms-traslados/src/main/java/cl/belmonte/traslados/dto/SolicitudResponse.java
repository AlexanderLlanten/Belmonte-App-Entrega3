package cl.belmonte.traslados.dto;

public record SolicitudResponse(
        Long id, Long solicitanteId, String pasajero, java.time.LocalDate fecha, java.time.LocalTime hora,
        String origen, String destino, String numeroVuelo, cl.belmonte.traslados.model.EstadoViaje estado,
        Long conductorId,
        Double latitudOrigen, Double longitudOrigen, Double latitudDestino, Double longitudDestino) {
    public static SolicitudResponse of(cl.belmonte.traslados.model.SolicitudTraslado s) {
        return new SolicitudResponse(s.getId(), s.getSolicitanteId(), s.getPasajero(), s.getFecha(), s.getHora(),
                s.getOrigen(), s.getDestino(), s.getNumeroVuelo(), s.getEstado(), s.getConductorId(),
                s.getLatitudOrigen(), s.getLongitudOrigen(), s.getLatitudDestino(), s.getLongitudDestino());
    }
}
