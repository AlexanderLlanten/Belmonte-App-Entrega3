package cl.belmonte.usuarios.controller;

import cl.belmonte.usuarios.service.AuthService;
import cl.belmonte.usuarios.dto.*;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

  private final AuthService service;

  public AuthController(AuthService service) {
    this.service = service;
  }

  @PostMapping("/registro")
  ResponseEntity<UsuarioResponse> registrar(@Valid @RequestBody RegistroRequest dto) {
    return ResponseEntity.status(HttpStatus.CREATED).body(service.registrar(dto));
  }

  @PostMapping("/login")
  LoginResponse login(@Valid @RequestBody LoginRequest dto) {
    return service.login(dto);
  }
}
