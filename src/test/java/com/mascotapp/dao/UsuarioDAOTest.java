package com.mascotapp.dao;

import com.mascotapp.modelo.Usuario;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class UsuarioDAOTest {

    private static final String DB_URL = "jdbc:h2:mem:testdb;MODE=MySQL;DB_CLOSE_DELAY=-1";
    private static final String DB_USER = "sa";
    private static final String DB_PASSWORD = "";

    private static final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @BeforeAll
    static void setupDatabase() throws SQLException {
        System.setProperty("DB_URL", DB_URL);
        System.setProperty("DB_USER", DB_USER);
        System.setProperty("DB_PASSWORD", DB_PASSWORD);

        try (Connection con = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             Statement stmt = con.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS usuario ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "primer_nombre VARCHAR(50) NOT NULL,"
                    + "segundo_nombre VARCHAR(50),"
                    + "primer_apellido VARCHAR(50) NOT NULL,"
                    + "segundo_apellido VARCHAR(50),"
                    + "fecha_nacimiento DATE NOT NULL,"
                    + "tipo_documento VARCHAR(20) NOT NULL,"
                    + "numero_documento VARCHAR(50) NOT NULL,"
                    + "genero VARCHAR(20) NOT NULL,"
                    + "correo VARCHAR(100) NOT NULL UNIQUE,"
                    + "usuario VARCHAR(50) NOT NULL UNIQUE,"
                    + "contrasena VARCHAR(255) NOT NULL,"
                    + "rol VARCHAR(50) NOT NULL DEFAULT 'CLIENTE',"
                    + "foto_url VARCHAR(255),"
                    + "fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                    + ")");
        }
    }

    @AfterAll
    static void cleanup() {
        System.clearProperty("DB_URL");
        System.clearProperty("DB_USER");
        System.clearProperty("DB_PASSWORD");
    }

    @Test
    void crearLeerActualizarEliminarUsuario() {
        Usuario usuario = new Usuario();
        usuario.setPrimerNombre("Pedro");
        usuario.setSegundoNombre("Alberto");
        usuario.setPrimerApellido("Lopez");
        usuario.setSegundoApellido("Martinez");
        usuario.setFechaNacimiento(new Date());
        usuario.setTipoDocumento("CC");
        usuario.setNumeroDocumento("123456789");
        usuario.setGenero("MASCULINO");
        usuario.setCorreo("pedro.lopez@example.com");
        usuario.setUsuario("pedro123");
        usuario.setContrasena("password123");
        usuario.setRol("CLIENTE");
        usuario.setFotoUrl("/images/pedro.png");

        assertTrue(usuarioDAO.crear(usuario), "Debe crear usuario correctamente");

        Usuario usuarioGuardado = usuarioDAO.buscarPorUsuario("pedro123");
        assertNotNull(usuarioGuardado, "Debe recuperar el usuario creado por nombre de usuario");
        assertEquals("Pedro", usuarioGuardado.getPrimerNombre());
        assertEquals("pedro123", usuarioGuardado.getUsuario());

        usuarioGuardado.setPrimerNombre("Pedro Carlos");
        usuarioGuardado.setCorreo("pedro.carlos@example.com");
        assertTrue(usuarioDAO.actualizar(usuarioGuardado), "Debe actualizar el usuario existente");

        Usuario usuarioActualizado = usuarioDAO.leer(usuarioGuardado.getId());
        assertNotNull(usuarioActualizado);
        assertEquals("Pedro Carlos", usuarioActualizado.getPrimerNombre());
        assertEquals("pedro.carlos@example.com", usuarioActualizado.getCorreo());

        assertTrue(usuarioDAO.eliminar(usuarioActualizado.getId()), "Debe eliminar el usuario");
        assertNull(usuarioDAO.leer(usuarioActualizado.getId()), "El usuario eliminado no debe encontrarse");
    }

    @Test
    void buscarPorUsuarioNoPermiteSQLInjection() {
        Usuario usuario = new Usuario();
        usuario.setPrimerNombre("María");
        usuario.setPrimerApellido("Ruiz");
        usuario.setFechaNacimiento(new Date());
        usuario.setTipoDocumento("CC");
        usuario.setNumeroDocumento("555444333");
        usuario.setGenero("FEMENINO");
        usuario.setCorreo("maria.ruiz@example.com");
        usuario.setUsuario("maria123");
        usuario.setContrasena("segura123");
        usuario.setRol("CLIENTE");
        usuarioDAO.crear(usuario);

        Usuario resultadoInyeccion = usuarioDAO.buscarPorUsuario("' OR '1'='1");
        assertNull(resultadoInyeccion, "La consulta no debe retornar resultados con una cadena de inyección SQL");
    }
}
