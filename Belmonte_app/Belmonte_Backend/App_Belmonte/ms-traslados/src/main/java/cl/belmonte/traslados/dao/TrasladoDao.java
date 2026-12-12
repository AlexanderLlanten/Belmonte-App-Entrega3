package cl.belmonte.traslados.dao;

import cl.belmonte.traslados.model.SolicitudTraslado;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public class TrasladoDao {
  private final EntityManager em;

  public TrasladoDao(EntityManager em) {
    this.em = em;
  }

  public List<SolicitudTraslado> pendientes() {
    return em
        .createQuery("select s from SolicitudTraslado s where s.estado = :estado order by s.fecha, s.hora",
            SolicitudTraslado.class)
        .setParameter("estado", cl.belmonte.traslados.model.EstadoViaje.PENDIENTE).getResultList();
  }
}
