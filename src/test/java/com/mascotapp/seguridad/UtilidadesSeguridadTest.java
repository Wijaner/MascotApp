package com.mascotapp.seguridad;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UtilidadesSeguridadTest {

    @Test
    void hashearYVerificarContrasenaValida() {
        String raw = "Admin1234!";
        String hash = UtilidadesSeguridad.hashearContrasena(raw);

        assertNotNull(hash, "El hash no debe ser null");
        assertTrue(hash.startsWith("$2"), "El hash debe usar el prefijo bcrypt");
        assertTrue(UtilidadesSeguridad.verificarContrasena(raw, hash), "La contraseña debe verificarse con el hash correcto");
        assertFalse(UtilidadesSeguridad.verificarContrasena("wrongpass", hash), "Una contraseña incorrecta no debe pasar la verificación");
    }

    @Test
    void verificarHashInvalidoDevuelveFalse() {
        String hashInvalido = "$2a$12$abcdefghijklmnopqrstuvwxyzABCDEFGHIJKL";
        assertFalse(UtilidadesSeguridad.verificarContrasena("cualquier", hashInvalido), "Un hash inválido no debe lanzar excepción y debe devolver false");
    }
}
