package cl.belmonte.traslados.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

@Component
public class UsuarioClient {
   private final RestClient http;

   public UsuarioClient(RestClient.Builder builder, @Value("${belmonte.servicios.usuarios}") String base) {
      http = builder.baseUrl(base).build();
   }

   public void verificarConductor(Long id, String bearer) {
      try {
         UsuarioRemoto u = http.get().uri("/api/usuarios/{id}", id).header(HttpHeaders.AUTHORIZATION, bearer)
               .retrieve().body(UsuarioRemoto.class);
         if (u == null || !"CONDUCTOR".equals(u.rol()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El usuario seleccionado no es conductor");
      } catch (RestClientResponseException ex) {
         if (ex.getStatusCode().value() == 404)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Conductor no existe");
         throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "No se pudo validar el conductor");
      }
   }

   public record UsuarioRemoto(Long id, String nombre, String correo, String rol) {
   }
}
