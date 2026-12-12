package cl.belmonte.usuarios.config;

import cl.belmonte.usuarios.model.Rol;
import cl.belmonte.usuarios.repository.UsuarioRepository;
import cl.belmonte.usuarios.service.UsuarioService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("dev")
public class DatosInicialesConfig {
  @Bean
  ApplicationRunner datosDev(UsuarioService service, UsuarioRepository repo,
      @Value("${belmonte.seed.enabled:false}") boolean enabled,
      @Value("${belmonte.seed.password:}") String password) {
    return args -> {
      if (!enabled)
        return;
      if (password.length() < 8)
        throw new IllegalStateException("BELMONTE_SEED_PASSWORD debe tener al menos 8 caracteres");
      seed(service, repo, "solicitante@belmonte.local", password, Rol.SOLICITANTE);
      seed(service, repo, "administrador@belmonte.local", password, Rol.ADMINISTRADOR);
      seed(service, repo, "conductor@belmonte.local", password, Rol.CONDUCTOR);
    };
  }

  private void seed(UsuarioService service, UsuarioRepository repo, String mail, String pass, Rol rol) {
    if (!repo.existsByCorreoIgnoreCase(mail))
      service.crear(rol.name(), mail, pass, rol);
  }
}
