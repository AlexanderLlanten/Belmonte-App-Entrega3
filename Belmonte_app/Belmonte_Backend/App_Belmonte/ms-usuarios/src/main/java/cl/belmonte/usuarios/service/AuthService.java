package cl.belmonte.usuarios.service;

import cl.belmonte.usuarios.security.JwtService.TokenGenerator;
import cl.belmonte.usuarios.dto.*;
import cl.belmonte.usuarios.model.Rol;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UsuarioService usuarios;
    private final TokenGenerator tokens;

    public AuthService(UsuarioService usuarios, TokenGenerator tokens) {
        this.usuarios = usuarios;
        this.tokens = tokens;
    }

    public UsuarioResponse registrar(RegistroRequest r) {
        return usuarios.crear(r.nombre(), r.correo(), r.password(), Rol.SOLICITANTE);
    }

    public LoginResponse login(LoginRequest r) {
        var u = usuarios.autenticar(r.correo(), r.password());
        return new LoginResponse(
            tokens.generar(u), 
            "Bearer", 
            7200, 
            UsuarioResponse.of(u)); 
    }
}
