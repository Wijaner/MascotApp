package com.mascotapp.controlador;

import com.mascotapp.modelo.Pago;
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
import java.util.List;
import java.util.UUID;

/*
    Aqui se maneja basicamente los mismo que ya hicimos anteriormente, de forma que el codigo se hace manera limpia y sin hacer el 
    programa tan complejo, sino que se maneja la misma logica siempre.
*/
@WebServlet("/panel/PagoServlet")
public class PagoServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession sesion = request.getSession(false);
        Usuario usuario = (sesion != null) ? (Usuario) sesion.getAttribute("usuarioLogeado") : null;

        if (usuario == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        List<Pago> misPagos = new ArrayList<>();
        java.util.Map<Integer, List<java.util.Map<String, Object>>> detallesCompras = new java.util.HashMap<>();

        try (Connection con = ConexionBD.obtenerConexion()) {
            // 1. Obtener pagos
            String sqlPagos = "SELECT * FROM pago WHERE id_usuario = ? ORDER BY fecha_pago DESC";
            try (PreparedStatement psPagos = con.prepareStatement(sqlPagos)) {
                psPagos.setInt(1, usuario.getId());
                try (ResultSet rs = psPagos.executeQuery()) {
                    while (rs.next()) {
                        Pago p = new Pago();
                        p.setId(rs.getInt("id"));
                        p.setIdUsuario(rs.getInt("id_usuario"));
                        p.setMonto(rs.getDouble("monto"));
                        p.setEstado(rs.getString("estado"));
                        p.setMetodo(rs.getString("metodo"));
                        p.setReferencia(rs.getString("referencia"));
                        p.setFechaPago(rs.getTimestamp("fecha_pago"));
                        misPagos.add(p);
                    }
                }
            }

            // 2. Obtener detalles si hay pagos
            if (!misPagos.isEmpty()) {
                String sqlDetalles = "SELECT cd.*, p.nombre as producto_nombre, p.foto_url, u.primer_nombre, u.primer_apellido "
                        +
                        "FROM compra_detalle cd " +
                        "JOIN producto p ON cd.id_producto = p.id " +
                        "JOIN usuario u ON cd.id_vendedor = u.id " +
                        "WHERE cd.id_pago IN (SELECT id FROM pago WHERE id_usuario = ?) " +
                        "ORDER BY cd.id_pago DESC";
                try (PreparedStatement psDetalles = con.prepareStatement(sqlDetalles)) {
                    psDetalles.setInt(1, usuario.getId());
                    try (ResultSet rs = psDetalles.executeQuery()) {
                        while (rs.next()) {
                            int idPago = rs.getInt("id_pago");
                            java.util.Map<String, Object> detalle = new java.util.HashMap<>();
                            detalle.put("id", rs.getInt("id"));
                            detalle.put("producto", rs.getString("producto_nombre"));
                            detalle.put("cantidad", rs.getInt("cantidad"));
                            detalle.put("precioUnitario", rs.getDouble("precio_unitario"));
                            detalle.put("subtotal", rs.getDouble("subtotal"));
                            detalle.put("vendedor",
                                    rs.getString("primer_nombre") + " " + rs.getString("primer_apellido"));
                            detalle.put("fotoUrl", rs.getString("foto_url"));

                            detallesCompras.computeIfAbsent(idPago, k -> new ArrayList<>()).add(detalle);
                        }
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        request.setAttribute("pagos", misPagos);
        request.setAttribute("detallesCompras", detallesCompras);
        request.getRequestDispatcher("/panel/pagos.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        HttpSession sesion = request.getSession(false);
        Usuario usuario = (Usuario) sesion.getAttribute("usuarioLogeado");

        double monto = Double.parseDouble(request.getParameter("monto"));
        String metodo = request.getParameter("metodo");
        String referencia = "REF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String estado = "COMPLETADO";

        String sql = "INSERT INTO pago (id_usuario, monto, estado, metodo, referencia) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, usuario.getId());
            ps.setDouble(2, monto);
            ps.setString(3, estado);
            ps.setString(4, metodo);
            ps.setString(5, referencia);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }

        response.sendRedirect("PagoServlet?accion=listar&mensaje=PagoSimuladoExitoso");
    }
}
