package cl.belmonte.usuarios.security;
import cl.belmonte.usuarios.model.Usuario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jwt.*;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import java.time.Instant;
import java.util.List;
@Configuration
public class JwtService {
 @Bean JwtEncoder jwtEncoder(@Value("${belmonte.jwt.public-key-path}") String pub,
                             @Value("${belmonte.jwt.private-key-path}") String priv) {
   RSAKey key=new RSAKey.Builder(PemKeys.publicKey(pub)).privateKey(PemKeys.privateKey(priv)).keyID("belmonte-v1").build();
   return new NimbusJwtEncoder(new ImmutableJWKSet<>(new JWKSet(key)));
 }
 @Bean TokenGenerator tokenGenerator(JwtEncoder encoder,@Value("${belmonte.jwt.issuer}") String issuer) {return new TokenGenerator(encoder,issuer);}
 public record TokenGenerator(JwtEncoder encoder,String issuer) {
   public String generar(Usuario usuario) {
     Instant ahora=Instant.now();
     JwtClaimsSet claims=JwtClaimsSet.builder().issuer(issuer).issuedAt(ahora).expiresAt(ahora.plusSeconds(7200))
        .subject(usuario.getId().toString()).claim("roles",List.of(usuario.getRol().name())).claim("nombre",usuario.getNombre()).build();
     JwsHeader header=JwsHeader.with(SignatureAlgorithm.RS256).keyId("belmonte-v1").build();
     return encoder.encode(JwtEncoderParameters.from(header,claims)).getTokenValue();
   }
 }
}
