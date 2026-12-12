package cl.belmonte.traslados.persistence;
import cl.belmonte.traslados.model.*;
import cl.belmonte.traslados.repository.*;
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
    String url=System.getenv("BELMONTE_TEST_URL_TRASLADOS");
    if(url==null || !url.endsWith("_test")) throw new IllegalStateException("Usar una base exclusiva con nombre terminado en _test");
    registry.add("spring.datasource.url",()->url);
    registry.add("spring.datasource.username",()->System.getenv("BELMONTE_TEST_USER"));
    registry.add("spring.datasource.password",()->System.getenv().getOrDefault("BELMONTE_TEST_PASSWORD",""));
  }
  @Autowired SolicitudRepository repository;
  @Autowired HistorialEstadoRepository history;
  @Autowired AsignacionRepository assignments;
  @Test void conservaCoordenadasHoraEstadosRelacionesYAuditoria() {
    var trip = repository.saveAndFlush(new SolicitudTraslado(91L, "José Ñandú", LocalDate.of(2026,11,30),
        LocalTime.of(12,34,56,123456000), "Ñuñoa", "Aeropuerto", null, "qr-test-"+java.util.UUID.randomUUID(), -33.45, -70.66, null, null));
    trip.setEstado(EstadoViaje.ASIGNADO); trip.setConductorId(92L);
    repository.flush();
    var assignment = assignments.saveAndFlush(new AsignacionViaje(trip,92L,93L));
    var audit = history.saveAndFlush(new HistorialEstado(trip,EstadoViaje.PENDIENTE,EstadoViaje.ASIGNADO,93L));
    entityManager.clear();
    var read = repository.findById(trip.getId()).orElseThrow();
    assertEquals(LocalTime.of(12,34,56,123456000), read.getHora());
    assertEquals(-33.45,read.getLatitudOrigen());
    assertNull(read.getLatitudDestino());
    assertEquals(EstadoViaje.ASIGNADO,read.getEstado());
    assertEquals(1,repository.findByConductorIdOrderByFechaDescHoraDesc(92L).size());
    assertNotNull(assignments.findById(assignment.getId()).orElseThrow().getFechaAsignacion());
    assertEquals(EstadoViaje.ASIGNADO,history.findById(audit.getId()).orElseThrow().getEstadoNuevo());
  }
}