package cl.belmonte.qr.service;

import cl.belmonte.qr.client.TrasladoClient;
import cl.belmonte.qr.dao.ValidacionQrDao;
import cl.belmonte.qr.dto.*;
import cl.belmonte.qr.model.ValidacionQr;
import cl.belmonte.qr.repository.ValidacionQrRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;

@Service
public class QrService {
  private final ValidacionQrRepository repo;
  private final TrasladoClient client;
  private final ValidacionQrDao dao;

  public QrService(ValidacionQrRepository repo, TrasladoClient client, ValidacionQrDao dao) {
    this.repo = repo;
    this.client = client;
    this.dao = dao;
  }

  private String hash(String codigo) {
    try {
      return HexFormat.of()
          .formatHex(MessageDigest.getInstance("SHA-256").digest(codigo.getBytes(StandardCharsets.UTF_8)));
    } catch (Exception e) {
      throw new IllegalStateException("Algoritmo SHA-256 no disponible", e);
    }
  }

  @Transactional
  public ValidacionQrResponse validar(Long conductor, ValidarQrRequest r, String bearer) {
    if (!client.verificar(r.solicitudId(), r.codigo(), bearer))
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Codigo QR invalido o viaje no disponible");
    var existing = repo.findBySolicitudId(r.solicitudId());
    if (existing.isPresent()) {
      ValidacionQr previa = existing.get();
      if (!conductor.equals(previa.getConductorId()))
        throw new ResponseStatusException(HttpStatus.CONFLICT, "Este viaje ya fue validado por otro conductor");
      return ValidacionQrResponse.of(previa);
    }
    return ValidacionQrResponse.of(repo.save(new ValidacionQr(r.solicitudId(), conductor, hash(r.codigo()))));
  }

  @Transactional(readOnly = true)
  public EstadoValidacionResponse estado(Long solicitud, Long solicitante, boolean admin) {
    var registro = repo.findBySolicitudId(solicitud);
    if (registro.isEmpty())
      return new EstadoValidacionResponse(false, null);
    if (!admin && !registro.get().getConductorId().equals(solicitante))
      throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Validacion de otro conductor");
    return new EstadoValidacionResponse(true, registro.get().getConductorId());
  }

  @Transactional(readOnly = true)
  public long total(Long conductor) {
    return dao.cantidadPorConductor(conductor);
  }
}
