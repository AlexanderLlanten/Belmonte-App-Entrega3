package cl.belmonte.usuarios.dao;

import cl.belmonte.usuarios.model.Usuario;
import cl.belmonte.usuarios.model.Rol;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public class UsuarioDao {
  private final EntityManager em;

  public UsuarioDao(EntityManager em) {
    this.em = em;
  }

  public List<Usuario> consultarPorRol(Rol rol) {
    return em.createQuery("select u from Usuario u where u.rol = :rol order by u.nombre", Usuario.class)
        .setParameter("rol", rol).getResultList();
  }
}
