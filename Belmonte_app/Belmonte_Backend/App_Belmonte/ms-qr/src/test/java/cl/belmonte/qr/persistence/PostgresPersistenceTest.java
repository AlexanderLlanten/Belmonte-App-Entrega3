package cl.belmonte.qr.persistence;
import cl.belmonte.qr.model.*;
import cl.belmonte.qr.repository.*;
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
    String url=System.getenv("BELMONTE_TEST_URL_QR");
    if(url==null || !url.endsWith("_test")) throw new IllegalStateException("Usar una base exclusiva con nombre terminado en _test");
    registry.add("spring.datasource.url",()->url);
    registry.add("spring.datasource.username",()->System.getenv("BELMONTE_TEST_USER"));
    registry.add("spring.datasource.password",()->System.getenv().getOrDefault("BELMONTE_TEST_PASSWORD",""));
  }
  @Autowired ValidacionQrRepository repository;
  @Test void conservaInstanteUtcYUnaSolaValidacionPorTraslado() {
    var validation = repository.saveAndFlush(new ValidacionQr(91L,92L,"a".repeat(64)));
    entityManager.clear();
    var read = repository.findById(validation.getId()).orElseThrow();
    assertEquals(91L,read.getSolicitudId());
    assertEquals(92L,read.getConductorId());
    assertTrue(java.time.Duration.between(validation.getFechaValidacion(),read.getFechaValidacion()).abs().toNanos()<1000);
    assertThrows(org.springframework.dao.DataIntegrityViolationException.class,
        () -> repository.saveAndFlush(new ValidacionQr(91L,92L,"b".repeat(64))));
  }
}