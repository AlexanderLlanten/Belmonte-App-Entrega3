package cl.belmonte.traslados.dto;

public record AsignacionResponse(Long id, Long conductorId, Long administradorId, java.time.Instant fechaAsignacion,
        java.time.Instant fechaFin) {
    public static AsignacionResponse of(cl.belmonte.traslados.model.AsignacionViaje a) {
        return new AsignacionResponse(a.getId(), a.getConductorId(), a.getAdministradorId(), a.getFechaAsignacion(),
                a.getFechaFin());
    }
}