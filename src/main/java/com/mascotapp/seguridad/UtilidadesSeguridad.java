package com.mascotapp.seguridad;

import org.mindrot.jbcrypt.BCrypt;
import java.util.Base64;

// Clase de utilidades para seguridad, incluyendo hashing de contraseñas y codificación/decodificación de PID.
public class UtilidadesSeguridad {

    public static String hashearContrasena(String contrasenaPlana) {
        return BCrypt.hashpw(contrasenaPlana, BCrypt.gensalt());
    }

    public static boolean verificarContrasena(String contrasenaPlana, String hash) {
        try {
            return BCrypt.checkpw(contrasenaPlana, hash);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    public static String codificarPID(int id) {
        String data = "PID-" + id + "-SEC";
        return Base64.getUrlEncoder().encodeToString(data.getBytes());
    }

    public static int decodificarPID(String pidCodificado) {
        try {
            byte[] bytes = Base64.getUrlDecoder().decode(pidCodificado);
            String data = new String(bytes);
            String idStr = data.replace("PID-", "").replace("-SEC", "");
            return Integer.parseInt(idStr);
        } catch (Exception e) {
            return -1;
        }
    }
}
