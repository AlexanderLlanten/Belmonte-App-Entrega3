package cl.belmonte.traslados.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

@Component
public class QrClient {
  private final RestClient http;

  public QrClient(RestClient.Builder builder, @Value("${belmonte.servicios.qr}") String base) {
    http = builder.baseUrl(base).build();
  }

  public boolean estaValidado(Long solicitudId, Long conductorId, String bearer) {
    try {
      EstadoQr r = http.get().uri("/api/qr/validaciones/viaje/{id}", solicitudId)
          .header(HttpHeaders.AUTHORIZATION, bearer).retrieve().body(EstadoQr.class);
      return r != null && r.validado() && conductorId.equals(r.conductorId());
    } catch (RestClientResponseException ex) {
      throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "No se pudo consultar la validacion QR");
    }
  }

  public record EstadoQr(boolean validado, Long conductorId) {
  }
}
