package cl.belmonte.traslados.repository;

import cl.belmonte.traslados.model.SolicitudTraslado;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface SolicitudRepository extends JpaRepository<SolicitudTraslado, Long> {
  List<SolicitudTraslado> findBySolicitanteIdOrderByFechaDescHoraDesc(Long solicitanteId);

  List<SolicitudTraslado> findByConductorIdOrderByFechaDescHoraDesc(Long conductorId);

  List<SolicitudTraslado> findByConductorIdAndFechaOrderByHoraAsc(Long conductorId, LocalDate fecha);

  List<SolicitudTraslado> findByFechaOrderByHoraAsc(LocalDate fecha);

  List<SolicitudTraslado> findAllByOrderByFechaDescHoraDesc();
}
