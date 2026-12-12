package cl.belmonte.traslados.service;

import cl.belmonte.traslados.repository.*;
import cl.belmonte.traslados.dao.TrasladoDao;
import cl.belmonte.traslados.client.*;
import cl.belmonte.traslados.model.*;
import cl.belmonte.traslados.dto.*;
import org.junit.jupiter.api.Test;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SolicitudServiceTest {
    @Test
    void creaSolicitudPendienteConHistorial() {
        var repo = mock(SolicitudRepository.class);
        when(repo.save(any(SolicitudTraslado.class))).thenAnswer(inv -> inv.getArgument(0));
        var historico = mock(HistorialEstadoRepository.class);
        var s = new SolicitudService(repo, mock(AsignacionRepository.class), historico, mock(TrasladoDao.class),
                mock(UsuarioClient.class), mock(QrClient.class));
        var r = s.crear(15L, new SolicitudRequest("Pasajero", LocalDate.of(2026, 11, 5), LocalTime.of(8, 0), "Santiago",
                "Aeropuerto", null));
        assertEquals(EstadoViaje.PENDIENTE, r.estado());
        assertEquals(15L, r.solicitanteId());
        verify(historico).save(any(HistorialEstado.class));
    }
}
