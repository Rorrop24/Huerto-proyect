package cl.duoc.huerto.usuarios.seguridad;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import org.springframework.stereotype.Component;

// Igual que en la app: hash PBKDF2 con sal aleatoria. La contraseña nunca se guarda en texto plano.
@Component
public class CifradorContrasenas {
    private static final String ALGORITMO = "PBKDF2WithHmacSHA256";
    private static final int ITERACIONES = 20_000;
    private static final int LARGO_BITS = 256;
    private final SecureRandom aleatorio = new SecureRandom();

    public record ContrasenaCifrada(String hash, String sal) { }

    public ContrasenaCifrada cifrar(String contrasena) {
        byte[] sal = new byte[16];
        aleatorio.nextBytes(sal);
        return new ContrasenaCifrada(calcular(contrasena, sal), Base64.getEncoder().encodeToString(sal));
    }

    public boolean verificar(String contrasena, String hashGuardado, String salGuardada) {
        String hashNuevo = calcular(contrasena, Base64.getDecoder().decode(salGuardada));
        return MessageDigest.isEqual(hashNuevo.getBytes(), hashGuardado.getBytes());
    }

    private String calcular(String contrasena, byte[] sal) {
        try {
            PBEKeySpec especificacion = new PBEKeySpec(contrasena.toCharArray(), sal, ITERACIONES, LARGO_BITS);
            byte[] hash = SecretKeyFactory.getInstance(ALGORITMO).generateSecret(especificacion).getEncoded();
            return Base64.getEncoder().encodeToString(hash);
        } catch (GeneralSecurityException error) {
            throw new IllegalStateException("No se pudo cifrar la contraseña.", error);
        }
    }
}
