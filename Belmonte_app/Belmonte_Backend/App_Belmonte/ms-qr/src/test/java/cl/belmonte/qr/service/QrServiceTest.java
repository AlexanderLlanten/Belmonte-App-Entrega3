package cl.belmonte.qr.service;
import cl.belmonte.qr.repository.ValidacionQrRepository;
import cl.belmonte.qr.dao.ValidacionQrDao;
import cl.belmonte.qr.client.TrasladoClient;
import cl.belmonte.qr.dto.ValidarQrRequest;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class QrServiceTest {
 @Test void qrIncorrectoNoSeGuarda(){
  var repo=mock(ValidacionQrRepository.class);
  var client=mock(TrasladoClient.class);
  when(client.verificar(5L,"codigo-invalido","Bearer token")).thenReturn(false);
  var service=new QrService(repo,client,mock(ValidacionQrDao.class));
  var ex=assertThrows(org.springframework.web.server.ResponseStatusException.class,
     ()->service.validar(3L,new ValidarQrRequest(5L,"codigo-invalido"),"Bearer token"));
  assertEquals(400,ex.getStatusCode().value());
  verify(repo,never()).save(any());
 }
}
