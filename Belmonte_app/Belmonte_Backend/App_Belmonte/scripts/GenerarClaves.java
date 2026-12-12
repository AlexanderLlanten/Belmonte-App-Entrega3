import java.nio.file.*;
import java.security.*;
import java.util.Base64;

public class GenerarClaves {

  public static void main(String[] args) throws Exception {
    Path dir=Path.of(".secrets");Files.createDirectories(dir);
    Path priv=dir.resolve("jwt-private.pem"), pub=dir.resolve("jwt-public.pem");
    if(Files.exists(priv)||Files.exists(pub)) throw new IllegalStateException("Claves ya existentes: no se sobrescriben");
    KeyPairGenerator generator=KeyPairGenerator.getInstance("RSA");generator.initialize(3072);
    KeyPair pair=generator.generateKeyPair();
    Files.writeString(priv,pem("PRIVATE KEY",pair.getPrivate().getEncoded()));
    Files.writeString(pub,pem("PUBLIC KEY",pair.getPublic().getEncoded()));
    System.out.println("Se crearon .secrets/jwt-private.pem y .secrets/jwt-public.pem");
  }

  private static String pem(String tipo,byte[] contenido) {
    String b64=Base64.getMimeEncoder(64,new byte[]{'\n'}).encodeToString(contenido);
    return "-----BEGIN "+tipo+"-----\n"+b64+"\n-----END "+tipo+"-----\n";
  }
}
