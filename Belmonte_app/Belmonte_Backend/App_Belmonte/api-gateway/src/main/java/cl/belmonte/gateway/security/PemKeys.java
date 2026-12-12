package cl.belmonte.gateway.security;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyFactory;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

public final class PemKeys {

    private PemKeys() {
    }

    private static byte[] decode(String file) throws Exception {
        String s = Files.readString(Path.of(file), StandardCharsets.UTF_8)
                .replaceAll("-----BEGIN [^-]+-----", "")
                .replaceAll("-----END [^-]+-----", "")
                .replaceAll("\\s", "");
        return Base64.getDecoder().decode(s);
    }

    public static RSAPublicKey publicKey(String file) {
        try {
            return (RSAPublicKey) KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(decode(file)));
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo leer clave publica JWT: " + file, e);
        }
    }

    public static RSAPrivateKey privateKey(String file) {
        try {
            return (RSAPrivateKey) KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(decode(file)));
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo leer clave privada JWT: " + file, e);
        }
    }
}
