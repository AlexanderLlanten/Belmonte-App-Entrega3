package cl.belmonte.usuarios.repository;

import cl.belmonte.usuarios.model.Usuario;
import cl.belmonte.usuarios.model.Rol;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByCorreoIgnoreCase(String correo);

    boolean existsByCorreoIgnoreCase(String correo);

    List<Usuario> findByRolOrderByNombreAsc(Rol rol);
}
