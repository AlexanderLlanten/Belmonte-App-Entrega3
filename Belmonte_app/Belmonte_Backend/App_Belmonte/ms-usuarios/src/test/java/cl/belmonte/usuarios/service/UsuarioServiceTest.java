package cl.belmonte.usuarios.service;

import cl.belmonte.usuarios.repository.UsuarioRepository;
import cl.belmonte.usuarios.dao.UsuarioDao;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UsuarioServiceTest {
  @Test
  void rechazaConvertirUsuarioEnAdministrador() {
    var repo = mock(UsuarioRepository.class);
    var service = new UsuarioService(repo, mock(UsuarioDao.class), new BCryptPasswordEncoder());
    var ex = assertThrows(org.springframework.web.server.ResponseStatusException.class,
        () -> service.cambiarRol(5L, cl.belmonte.usuarios.model.Rol.ADMINISTRADOR));
    assertEquals(400, ex.getStatusCode().value());
  }

  @Test
  void noPermiteCorreoDuplicado() {
    var repo = mock(UsuarioRepository.class);
    when(repo.existsByCorreoIgnoreCase("test@belmonte.cl")).thenReturn(true);
    var service = new UsuarioService(repo, mock(UsuarioDao.class), new BCryptPasswordEncoder());
    var ex = assertThrows(org.springframework.web.server.ResponseStatusException.class,
        () -> service.crear("Test", "TEST@belmonte.cl", "Password123!", cl.belmonte.usuarios.model.Rol.SOLICITANTE));
    assertEquals(409, ex.getStatusCode().value());
    verify(repo, never()).save(any());
  }
}
