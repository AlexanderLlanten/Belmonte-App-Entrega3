package cl.belmonte.usuarios.config;

import cl.belmonte.usuarios.model.Rol;
import cl.belmonte.usuarios.repository.UsuarioRepository;
import cl.belmonte.usuarios.service.UsuarioService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.DefaultApplicationArguments;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.*;

class DatosInicialesConfigTest {
  @Test
  void permiteLaClaveDeDiezDigitosParaLosTresPerfilesDemo() {
    var service = mock(UsuarioService.class);
    var repository = mock(UsuarioRepository.class);
    var runner = new DatosInicialesConfig().datosDev(service, repository, true, "0123456789");
    assertDoesNotThrow(() -> runner.run(new DefaultApplicationArguments()));
    verify(service).crear("SOLICITANTE", "solicitante@belmonte.local", "0123456789", Rol.SOLICITANTE);
    verify(service).crear("ADMINISTRADOR", "administrador@belmonte.local", "0123456789", Rol.ADMINISTRADOR);
    verify(service).crear("CONDUCTOR", "conductor@belmonte.local", "0123456789", Rol.CONDUCTOR);
    verifyNoMoreInteractions(service);
  }
}
