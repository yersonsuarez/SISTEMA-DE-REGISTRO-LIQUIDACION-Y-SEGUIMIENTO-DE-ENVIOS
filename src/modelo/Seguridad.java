package modelo;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Utilidades para guardar contraseñas con sal y PBKDF2, nunca en texto plano. */
public final class Seguridad {
    private static final int ITERACIONES = 65536;
    private static final int BITS = 256;

    private Seguridad() { }

    public static String generarSal() {
        byte[] sal = new byte[16];
        new SecureRandom().nextBytes(sal);
        return Base64.getEncoder().encodeToString(sal);
    }

    public static String hash(char[] clave, String salBase64) {
        PBEKeySpec especificacion = new PBEKeySpec(clave,
                Base64.getDecoder().decode(salBase64), ITERACIONES, BITS);
        try {
            SecretKeyFactory fabrica = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            return Base64.getEncoder().encodeToString(fabrica.generateSecret(especificacion).getEncoded());
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("El entorno Java no incluye PBKDF2WithHmacSHA256.", ex);
        } catch (InvalidKeySpecException ex) {
            throw new IllegalStateException("No fue posible procesar la contraseña.", ex);
        } finally {
            especificacion.clearPassword();
        }
    }

    public static boolean verificar(char[] clave, String sal, String hashGuardado) {
        byte[] calculado = Base64.getDecoder().decode(hash(clave, sal));
        byte[] guardado = Base64.getDecoder().decode(hashGuardado);
        return MessageDigest.isEqual(calculado, guardado);
    }
}
