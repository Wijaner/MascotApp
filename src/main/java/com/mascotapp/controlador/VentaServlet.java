package com.mascotapp.controlador;

import com.mascotapp.modelo.Usuario;
import com.mascotapp.config.ConexionBD;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/*
    Aqui se maneja basicamente los mismo que ya hicimos anteriormente, de forma que el codigo se hace manera limpia y sin hacer el 
    programa tan complejo, sino que se maneja la misma logica siempre.
    Las funciones que se usan ya estan creadas en la clase "GenericoDAOImpl" simplemente se llaman para hacer el codigo mas limpio.
    Aqui ademas usamos la clase creada en "ManejoImagenes" para guardar y borrar imagenes.
    El resto del codigo es igual al servlet anterior, solo que con los metodos correspondientes a la clase producto.
*/
@WebServlet("/panel/VentaServlet")
public class VentaServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession sesion = request.getSession(false);
        Usuario usuario = (sesion != null) ? (Usuario) sesion.getAttribute("usuarioLogeado") : null;

        if (usuario == null || !"VETERINARIO".equals(usuario.getRol())) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        List<Map<String, Object>> misVentas = new ArrayList<>();
        double totalRecaudado = 0;

        String sql = "SELECT cd.*, p.nombre as producto_nombre, p.foto_url, u_comprador.primer_nombre, u_comprador.primer_apellido, pg.fecha_pago, pg.referencia "
                +
                "FROM compra_detalle cd " +
                "JOIN producto p ON cd.id_producto = p.id " +
                "JOIN pago pg ON cd.id_pago = pg.id " +
                "JOIN usuario u_comprador ON pg.id_usuario = u_comprador.id " +
                "WHERE cd.id_vendedor = ? " +
                "ORDER BY pg.fecha_pago DESC";

        try (Connection con = ConexionBD.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, usuario.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> venta = new HashMap<>();
                    venta.put("id", rs.getInt("id"));
                    venta.put("producto", rs.getString("producto_nombre"));
                    venta.put("fotoUrl", rs.getString("foto_url"));
                    venta.put("cantidad", rs.getInt("cantidad"));
                    venta.put("precioUnitario", rs.getDouble("precio_unitario"));
                    venta.put("subtotal", rs.getDouble("subtotal"));
                    venta.put("comprador", rs.getString("primer_nombre") + " " + rs.getString("primer_apellido"));
                    venta.put("fecha", rs.getTimestamp("fecha_pago"));
                    venta.put("referencia", rs.getString("referencia"));

                    misVentas.add(venta);
                    totalRecaudado += rs.getDouble("subtotal");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        request.setAttribute("ventas", misVentas);
        request.setAttribute("totalRecaudado", totalRecaudado);
        request.getRequestDispatcher("/panel/ventas.jsp").forward(request, response);
    }
}
