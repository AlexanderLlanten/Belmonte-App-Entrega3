package cl.belmonte.usuarios.dto;

public record UsuarioResponse(Long id, String nombre, String correo, cl.belmonte.usuarios.model.Rol rol) {
    public static UsuarioResponse of(cl.belmonte.usuarios.model.Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNombre(), u.getCorreo(), u.getRol());
    }
}