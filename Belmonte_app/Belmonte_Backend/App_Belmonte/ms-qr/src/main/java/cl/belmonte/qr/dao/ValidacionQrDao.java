package cl.belmonte.qr.dao;

import cl.belmonte.qr.model.ValidacionQr;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;

@Repository
public class ValidacionQrDao {
  private final EntityManager em;

  public ValidacionQrDao(EntityManager em) {
    this.em = em;
  }

  public long cantidadPorConductor(Long id) {
    return em.createQuery("select count(v) from ValidacionQr v where v.conductorId=:id", Long.class)
        .setParameter("id", id).getSingleResult();
  }
}
