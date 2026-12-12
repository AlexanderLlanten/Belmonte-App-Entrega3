package cl.belmonte.traslados.dto;

public record HistorialResponse(Long id, cl.belmonte.traslados.model.EstadoViaje estadoAnterior,
        cl.belmonte.traslados.model.EstadoViaje estadoNuevo, Long usuarioId, java.time.Instant fechaCambio) {
    public static HistorialResponse of(cl.belmonte.traslados.model.HistorialEstado h) {
        return new HistorialResponse(h.getId(), h.getEstadoAnterior(), h.getEstadoNuevo(), h.getUsuarioId(),
                h.getFechaCambio());
    }
}