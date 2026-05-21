package com.mascotapp.dao;

import com.mascotapp.modelo.Producto;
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

class ProductoDAOTest {

    private static final String DB_URL = "jdbc:h2:mem:testdb;MODE=MySQL;DB_CLOSE_DELAY=-1";
    private static final String DB_USER = "sa";
    private static final String DB_PASSWORD = "";

    private static final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private static final ProductoDAO productoDAO = new ProductoDAO();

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

            stmt.execute("CREATE TABLE IF NOT EXISTS producto ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "id_vendedor INT,"
                    + "nombre VARCHAR(100) NOT NULL,"
                    + "descripcion TEXT,"
                    + "precio DECIMAL(10,2) NOT NULL,"
                    + "stock INT NOT NULL DEFAULT 0,"
                    + "categoria VARCHAR(50),"
                    + "foto_url VARCHAR(255),"
                    + "fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,"
                    + "FOREIGN KEY (id_vendedor) REFERENCES usuario(id) ON DELETE SET NULL"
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
    void crearYLeerProductoBasico() {
        Usuario vendedor = new Usuario();
        vendedor.setPrimerNombre("Luis");
        vendedor.setPrimerApellido("Garcia");
        vendedor.setFechaNacimiento(new Date());
        vendedor.setTipoDocumento("CC");
        vendedor.setNumeroDocumento("1010101010");
        vendedor.setGenero("MASCULINO");
        vendedor.setCorreo("luis.garcia@example.com");
        vendedor.setUsuario("luis123");
        vendedor.setContrasena("test123");
        vendedor.setRol("VETERINARIO");
        assertTrue(usuarioDAO.crear(vendedor), "Debe crear el vendedor");

        Usuario vendedorGuardado = usuarioDAO.buscarPorUsuario("luis123");
        assertNotNull(vendedorGuardado, "El vendedor debe existir después de crear");

        Producto producto = new Producto();
        producto.setIdVendedor(vendedorGuardado.getId());
        producto.setNombre("Juguete para gatos");
        producto.setDescripcion("Pelota de catnip");
        producto.setPrecio(19.90);
        producto.setStock(10);
        producto.setCategoria("Juguetes");
        producto.setFotoUrl("/images/juguete_gatos.png");

        assertTrue(productoDAO.crear(producto), "Debe crear el producto");

        Producto productoLeido = productoDAO.listarTodos().stream()
                .filter(p -> "Juguete para gatos".equals(p.getNombre()))
                .findFirst()
                .orElse(null);
        assertNotNull(productoLeido, "Debe leer el producto creado");
        assertEquals("Juguete para gatos", productoLeido.getNombre());
        assertEquals(10, productoLeido.getStock());
        assertEquals(19.90, productoLeido.getPrecio());
    }

    @Test
    void integracionProductoConUsuario() {
        Usuario vendedor = new Usuario();
        vendedor.setPrimerNombre("Mario");
        vendedor.setPrimerApellido("Pineda");
        vendedor.setFechaNacimiento(new Date());
        vendedor.setTipoDocumento("CC");
        vendedor.setNumeroDocumento("1122334455");
        vendedor.setGenero("MASCULINO");
        vendedor.setCorreo("mario.pineda@example.com");
        vendedor.setUsuario("mario123");
        vendedor.setContrasena("abc123");
        vendedor.setRol("VETERINARIO");
        assertTrue(usuarioDAO.crear(vendedor), "Debe crear el usuario vendedor");

        Usuario vendedorGuardado = usuarioDAO.buscarPorUsuario("mario123");
        assertNotNull(vendedorGuardado, "El vendedor debe existir en la base de datos");

        Producto producto = new Producto();
        producto.setIdVendedor(vendedorGuardado.getId());
        producto.setNombre("Bandeja de higiene");
        producto.setDescripcion("Bandeja para gato con borde alto");
        producto.setPrecio(29.50);
        producto.setStock(12);
        producto.setCategoria("Higiene");
        producto.setFotoUrl("/images/bandeja.png");

        assertTrue(productoDAO.crear(producto), "Debe crear el producto asociado al vendedor");

        assertEquals(1, productoDAO.listarTodos().size(), "Debe existir exactamente un producto en la lista");
        Producto productoGuardado = productoDAO.listarTodos().get(0);

        assertEquals("Bandeja de higiene", productoGuardado.getNombre());
        assertEquals(12, productoGuardado.getStock());
        assertEquals(vendedorGuardado.getId(), productoGuardado.getIdVendedor());

        productoGuardado.setStock(5);
        assertTrue(productoDAO.actualizar(productoGuardado), "Debe actualizar el stock del producto");

        Producto productoRecargado = productoDAO.leer(productoGuardado.getId());
        assertNotNull(productoRecargado);
        assertEquals(5, productoRecargado.getStock(), "La actualización debe persistir en la base de datos");
    }

    @Test
    void crearLeerActualizarEliminarProducto() {
        Usuario vendedor = new Usuario();
        vendedor.setPrimerNombre("Ana");
        vendedor.setPrimerApellido("Diaz");
        vendedor.setFechaNacimiento(new Date());
        vendedor.setTipoDocumento("CC");
        vendedor.setNumeroDocumento("987654321");
        vendedor.setGenero("FEMENINO");
        vendedor.setCorreo("ana.diaz@example.com");
        vendedor.setUsuario("ana123");
        vendedor.setContrasena("secret123");
        vendedor.setRol("VETERINARIO");
        assertTrue(usuarioDAO.crear(vendedor));

        Usuario vendedorGuardado = usuarioDAO.buscarPorUsuario("ana123");
        assertNotNull(vendedorGuardado);

        Producto producto = new Producto();
        producto.setIdVendedor(vendedorGuardado.getId());
        producto.setNombre("Alimento para perros");
        producto.setDescripcion("Bolsa 5kg para perros adultos");
        producto.setPrecio(89.99);
        producto.setStock(20);
        producto.setCategoria("Alimentos");
        producto.setFotoUrl("/images/alimento.png");

        assertTrue(productoDAO.crear(producto), "Debe crear producto correctamente");

        Producto productoGuardado = productoDAO.listarTodos().stream()
                .filter(p -> "Alimento para perros".equals(p.getNombre()))
                .findFirst()
                .orElse(null);
        assertNotNull(productoGuardado, "Debe recuperar el producto insertado");
        assertEquals(20, productoGuardado.getStock());

        productoGuardado.setStock(15);
        productoGuardado.setPrecio(79.99);
        assertTrue(productoDAO.actualizar(productoGuardado), "Debe actualizar el producto");

        Producto productoActualizado = productoDAO.leer(productoGuardado.getId());
        assertNotNull(productoActualizado);
        assertEquals(15, productoActualizado.getStock());
        assertEquals(79.99, productoActualizado.getPrecio());

        assertTrue(productoDAO.eliminar(productoActualizado.getId()), "Debe eliminar el producto");
        assertNull(productoDAO.leer(productoActualizado.getId()), "El producto eliminado no debe encontrarse");
    }
}
