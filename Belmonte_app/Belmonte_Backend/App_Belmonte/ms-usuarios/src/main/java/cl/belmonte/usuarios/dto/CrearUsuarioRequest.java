package cl.belmonte.usuarios.dto;

public record CrearUsuarioRequest(@jakarta.validation.constraints.NotBlank String nombre,
                @jakarta.validation.constraints.Email @jakarta.validation.constraints.NotBlank String correo,
                @jakarta.validation.constraints.NotBlank @jakarta.validation.constraints.Size(min = 8) String password,
                @jakarta.validation.constraints.NotNull cl.belmonte.usuarios.model.Rol rol) {
}