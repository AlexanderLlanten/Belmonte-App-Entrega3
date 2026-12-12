package cl.belmonte.usuarios.service;

import cl.belmonte.usuarios.dto.*;
import cl.belmonte.usuarios.model.*;
import cl.belmonte.usuarios.repository.UsuarioRepository;
import cl.belmonte.usuarios.dao.UsuarioDao;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class UsuarioService {
  private final UsuarioRepository repo;
  private final UsuarioDao dao;
  private final PasswordEncoder encoder;

  public UsuarioService(UsuarioRepository repo, UsuarioDao dao, PasswordEncoder encoder) {
    this.repo = repo;
    this.dao = dao;
    this.encoder = encoder;
  }

  @Transactional
  public UsuarioResponse crear(String nombre, String correo, String password, Rol rol) {
    String normalized = correo.trim().toLowerCase(java.util.Locale.ROOT);
    if (repo.existsByCorreoIgnoreCase(normalized))
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Correo ya registrado");
    return UsuarioResponse.of(repo.save(new Usuario(nombre.trim(), normalized, encoder.encode(password), rol)));
  }

  @Transactional(readOnly = true)
  public Usuario obtener(Long id) {
    return repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no existe"));
  }

  @Transactional(readOnly = true)
  public List<UsuarioResponse> listar() {
    return repo.findAll().stream().map(UsuarioResponse::of).toList();
  }

  @Transactional(readOnly = true)
  public List<UsuarioResponse> conductores() {
    return dao.consultarPorRol(Rol.CONDUCTOR).stream().map(UsuarioResponse::of).toList();
  }

  @Transactional
  public UsuarioResponse cambiarRol(Long id, Rol rol) {
    if (rol != Rol.CONDUCTOR && rol != Rol.SOLICITANTE)
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Solo se permite SOLICITANTE o CONDUCTOR");
    Usuario u = obtener(id);
    if (u.getRol() == Rol.ADMINISTRADOR)
      throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No se modifica una cuenta administradora");
    u.setRol(rol);
    return UsuarioResponse.of(u);
  }

  @Transactional(readOnly = true)
  public Usuario autenticar(String correo, String pass) {
    Usuario u = repo.findByCorreoIgnoreCase(correo.trim()).orElse(null);
    if (u == null || !encoder.matches(pass, u.getPasswordHash()))
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales incorrectas");
    return u;
  }
}
