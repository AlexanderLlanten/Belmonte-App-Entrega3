package cl.belmonte.qr.dto;
public record ValidacionQrResponse(Long id,Long solicitudId,Long conductorId,java.time.Instant fechaValidacion) {
public static ValidacionQrResponse of(cl.belmonte.qr.model.ValidacionQr v){return new ValidacionQrResponse(v.getId(),v.getSolicitudId(),v.getConductorId(),v.getFechaValidacion());}
}