package com.mascotapp.e2e;

import com.mascotapp.seguridad.UtilidadesSeguridad;
import org.apache.catalina.Context;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.webresources.DirResourceSet;
import org.apache.catalina.webresources.StandardRoot;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.net.CookieManager;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

class LoginE2ETest {

    private static final int PORT = 8085;
    private static final String CONTEXT_PATH = "/MascotApp";
    private static final String DB_URL = "jdbc:h2:mem:e2edb;MODE=MySQL;DB_CLOSE_DELAY=-1";
    private static final String DB_USER = "sa";
    private static final String DB_PASSWORD = "";

    private static Tomcat tomcat;

    @BeforeAll
    static void setup() throws Exception {
        System.setProperty("DB_URL", DB_URL);
        System.setProperty("DB_USER", DB_USER);
        System.setProperty("DB_PASSWORD", DB_PASSWORD);
        setupDatabase();
        startEmbeddedTomcat();
    }

    @AfterAll
    static void cleanup() throws Exception {
        if (tomcat != null) {
            tomcat.stop();
            tomcat.destroy();
        }
        System.clearProperty("DB_URL");
        System.clearProperty("DB_USER");
        System.clearProperty("DB_PASSWORD");
    }

    private static void setupDatabase() throws SQLException {
        try (Connection connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             Statement statement = connection.createStatement()) {
            statement.execute("CREATE TABLE IF NOT EXISTS usuario ("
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

            String hashed = UtilidadesSeguridad.hashearContrasena("Password123");
            statement.execute("INSERT INTO usuario (primer_nombre, segundo_nombre, primer_apellido, segundo_apellido, fecha_nacimiento, tipo_documento, numero_documento, genero, correo, usuario, contrasena, rol, foto_url) VALUES ('E2E', 'Test', 'Usuario', 'Demo', '1990-01-01', 'CC', '1234567890', 'MASCULINO', 'e2e@test.com', 'e2euser', '" + hashed + "', 'VETERINARIO', '/images/e2e.png')");
        }
    }

    private static void startEmbeddedTomcat() throws Exception {
        tomcat = new Tomcat();
        tomcat.setPort(PORT);
        tomcat.setBaseDir("target/tomcat");

        File webappDir = new File("src/main/webapp");
        Context context = tomcat.addWebapp(CONTEXT_PATH, webappDir.getAbsolutePath());
        context.setParentClassLoader(LoginE2ETest.class.getClassLoader());

        StandardRoot resources = new StandardRoot(context);
        File classesDir = new File("target/classes");
        resources.addPreResources(new DirResourceSet(resources, "/WEB-INF/classes", classesDir.getAbsolutePath(), "/"));
        context.setResources(resources);

        tomcat.getConnector();
        tomcat.start();
        waitForServerReady();
    }

    private static void waitForServerReady() throws Exception {
        HttpClient pingClient = HttpClient.newBuilder().build();
        URI uri = URI.create("http://localhost:" + PORT + CONTEXT_PATH + "/login.jsp");
        long end = System.currentTimeMillis() + 10000;
        while (System.currentTimeMillis() < end) {
            try {
                HttpRequest ping = HttpRequest.newBuilder().uri(uri).GET().build();
                HttpResponse<Void> response = pingClient.send(ping, HttpResponse.BodyHandlers.discarding());
                if (response.statusCode() == 200) {
                    return;
                }
            } catch (Exception ignored) {
            }
            Thread.sleep(250);
        }
        throw new IllegalStateException("El servidor embebido no respondió en el tiempo esperado");
    }

    @Test
    void loginE2EDeberiaRedirigirAPanelInicio() throws Exception {
        HttpClient client = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.NORMAL)
                .cookieHandler(new CookieManager())
                .build();

        String body = "usuario=e2euser&contrasena=Password123";
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + PORT + CONTEXT_PATH + "/LoginServlet"))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

        assertEquals(200, response.statusCode(), "La respuesta final debe ser 200 OK después de seguir la redirección");
        assertTrue(response.uri().toString().contains(CONTEXT_PATH + "/panel/inicio.jsp"),
                "La aplicación debe redirigir al panel de inicio después del login");
        assertTrue(response.body().contains("Bienvenido, E2E"),
                "La página de inicio debe mostrar el nombre del usuario logueado");
    }
}
