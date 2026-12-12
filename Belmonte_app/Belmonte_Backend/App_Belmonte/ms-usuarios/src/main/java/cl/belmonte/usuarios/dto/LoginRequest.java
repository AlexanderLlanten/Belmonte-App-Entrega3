package cl.belmonte.usuarios.dto;

public record LoginRequest(@jakarta.validation.constraints.Email @jakarta.validation.constraints.NotBlank String correo,
                @jakarta.validation.constraints.NotBlank String password) {
}