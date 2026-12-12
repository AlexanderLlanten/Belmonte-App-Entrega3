package cl.belmonte.traslados.repository;

import cl.belmonte.traslados.model.AsignacionViaje;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface AsignacionRepository extends JpaRepository<AsignacionViaje, Long> {
  Optional<AsignacionViaje> findFirstBySolicitudIdAndFechaFinIsNullOrderByIdDesc(Long solicitudId);

  List<AsignacionViaje> findBySolicitudIdOrderByIdDesc(Long solicitudId);
}
