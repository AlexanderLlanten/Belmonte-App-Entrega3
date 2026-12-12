package cl.belmonte.qr.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;
import java.util.Map;

@Component
public class TrasladoClient {
  private final RestClient http;

  public TrasladoClient(RestClient.Builder builder, @Value("${belmonte.servicios.traslados}") String base) {
    http = builder.baseUrl(base).build();
  }

  public boolean verificar(Long id, String codigo, String bearer) {
    try {
      Verificacion r = http.post().uri("/api/traslados/{id}/verificar-qr", id)
          .header(HttpHeaders.AUTHORIZATION, bearer).contentType(MediaType.APPLICATION_JSON)
          .body(Map.of("codigo", codigo)).retrieve().body(Verificacion.class);
      return r != null && r.valido();
    } catch (RestClientResponseException ex) {
      if (ex.getStatusCode().value() == 404)
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Viaje inexistente");
      if (ex.getStatusCode().value() == 403)
        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Conductor sin acceso al viaje");
      throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "No se pudo consultar el viaje");
    }
  }

  public record Verificacion(boolean valido) {
  }
}
