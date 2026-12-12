package cl.belmonte.usuarios.persistence;
import cl.belmonte.usuarios.model.*;
import cl.belmonte.usuarios.repository.*;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace=AutoConfigureTestDatabase.Replace.NONE)
@EnabledIfEnvironmentVariable(named="BELMONTE_POSTGRES_IT", matches="true")
class PostgresPersistenceTest {
  @Autowired EntityManager entityManager;
  @DynamicPropertySource static void database(DynamicPropertyRegistry registry) {
    String url=System.getenv("BELMONTE_TEST_URL_USUARIOS");
    if(url==null || !url.endsWith("_test")) throw new IllegalStateException("Usar una base exclusiva con nombre terminado en _test");
    registry.add("spring.datasource.url",()->url);
    registry.add("spring.datasource.username",()->System.getenv("BELMONTE_TEST_USER"));
    registry.add("spring.datasource.password",()->System.getenv().getOrDefault("BELMONTE_TEST_PASSWORD",""));
  }
  @Autowired UsuarioRepository repository;
  @Test void conservaUtf8BcryptYRechazaCorreoDuplicadoSinDistinguirMayusculas() {
    String hash = new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder().encode("Clave de prueba aislada");
    var usuario = repository.saveAndFlush(new Usuario("José Núñez", "jose@example.test", hash, Rol.SOLICITANTE));
    entityManager.clear();
    var leido = repository.findByCorreoIgnoreCase("JOSE@example.test").orElseThrow();
    assertEquals(usuario.getId(), leido.getId());
    assertEquals("José Núñez", leido.getNombre());
    assertEquals(hash, leido.getPasswordHash());
    assertThrows(org.springframework.dao.DataIntegrityViolationException.class,
        () -> repository.saveAndFlush(new Usuario("Otro", "JOSE@example.test", hash, Rol.CONDUCTOR)));
  }
}