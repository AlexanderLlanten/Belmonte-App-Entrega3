package cl.belmonte.qr.dto;
public record ValidarQrRequest(@jakarta.validation.constraints.NotNull Long solicitudId,@jakarta.validation.constraints.NotBlank String codigo) {}