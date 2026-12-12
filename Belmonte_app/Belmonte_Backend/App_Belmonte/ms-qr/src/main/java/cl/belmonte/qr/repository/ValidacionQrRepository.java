package cl.belmonte.qr.repository;

import cl.belmonte.qr.model.ValidacionQr;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ValidacionQrRepository extends JpaRepository<ValidacionQr, Long> {
  Optional<ValidacionQr> findBySolicitudId(Long solicitudId);

  boolean existsBySolicitudIdAndConductorId(Long solicitudId, Long conductorId);
}
