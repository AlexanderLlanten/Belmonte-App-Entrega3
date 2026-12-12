package cl.belmonte.usuarios.dto;

public record RegistroRequest(@jakarta.validation.constraints.NotBlank String nombre,
                @jakarta.validation.constraints.Email @jakarta.validation.constraints.NotBlank String correo,
                @jakarta.validation.constraints.NotBlank @jakarta.validation.constraints.Size(min = 8) String password) {
}