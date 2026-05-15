package com.mascotapp.controlador;

import com.mascotapp.dao.ProductoDAO;
import com.mascotapp.modelo.CarritoCompra;
import com.mascotapp.modelo.Producto;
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
import java.sql.Statement;
import java.util.UUID;

/**
 * Aqui manejamos el carrito que vive en la SESION del usuario.
 * Tambien procesamos el pago y restamos el stock de la base de datos.
 */
@WebServlet("/panel/CarritoServlet")
public class CarritoServlet extends HttpServlet {

    private ProductoDAO productoDAO;

    // metodo que inicializa el servlet
    @Override
    public void init() {
        productoDAO = new ProductoDAO();
    }

    // metodo que maneja las peticiones GET
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession sesion = request.getSession(false);
        Usuario usuario = (sesion != null) ? (Usuario) sesion.getAttribute("usuarioLogeado") : null;
        if (usuario == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }
        // metodo que obtiene la accion del carrito
        String accion = request.getParameter("accion"); // se obtiene la accion
        CarritoCompra carrito = (CarritoCompra) sesion.getAttribute("carrito"); // se obtiene el carrito
        if (carrito == null) { // si el carrito es nulo
            carrito = new CarritoCompra(); // se crea uno nuevo
            sesion.setAttribute("carrito", carrito); // se establece el carrito en la sesion
        }
        // metodo que agrega productos al carrito
        if ("agregar".equals(accion)) { // si la accion es agregar
            int idProducto = Integer.parseInt(request.getParameter("id")); // se obtiene el id del producto
            int cantidad = Integer.parseInt(request.getParameter("cantidad")); // se obtiene la cantidad

            Producto producto = productoDAO.leer(idProducto); // se obtiene el producto
            if (producto != null && producto.getStock() >= cantidad) { // si el producto existe y hay stock suficiente
                CarritoCompra.ItemCarrito item = new CarritoCompra.ItemCarrito(
                        idProducto,
                        producto.getIdVendedor(),
                        producto.getNombre(),
                        producto.getNombreVendedor(),
                        producto.getPrecio(),
                        cantidad,
                        producto.getFotoUrl());
                carrito.agregarProducto(item); // se agrega el producto al carrito
            }
            response.sendRedirect(request.getContextPath() + "/panel/CarritoServlet?accion=ver");
            return;
        }

        if ("eliminar".equals(accion)) { // si la accion es eliminar
            int idProducto = Integer.parseInt(request.getParameter("id")); // se obtiene el id del producto
            carrito.eliminarProducto(idProducto); // se elimina el producto del carrito
            response.sendRedirect(request.getContextPath() + "/panel/CarritoServlet?accion=ver");
            return;
        }

        if ("actualizar".equals(accion)) { // si la accion es actualizar
            int idProducto = Integer.parseInt(request.getParameter("id")); // se obtiene el id del producto
            int cantidad = Integer.parseInt(request.getParameter("cantidad")); // se obtiene la cantidad
            carrito.actualizarCantidad(idProducto, cantidad); // se actualiza la cantidad del producto en el carrito
            response.sendRedirect(request.getContextPath() + "/panel/CarritoServlet?accion=ver");
            return;
        }

        // Por defecto, mostrar carrito
        request.setAttribute("carrito", carrito); // se establece el carrito en la peticion
        request.getRequestDispatcher("/panel/carrito.jsp").forward(request, response); 
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8"); // se establece la codificacion de la peticion
        HttpSession sesion = request.getSession(false); // se obtiene la sesion
        Usuario usuario = (Usuario) sesion.getAttribute("usuarioLogeado"); // se obtiene el usuario de la sesion

        CarritoCompra carrito = (CarritoCompra) sesion.getAttribute("carrito"); // se obtiene el carrito
        if (carrito == null || carrito.estaVacio()) {
            response.sendRedirect(request.getContextPath() + "/panel/CarritoServlet?accion=ver&error=CarritoVacio");
            return;
        }

        String metodo = request.getParameter("metodo"); // se obtiene el metodo de pago
        double monto = carrito.getTotal(); // se obtiene el monto total del carrito
        String referencia = "REF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(); // se genera una referencia unica
        String estado = "COMPLETADO"; // se establece el estado como completado

        try (Connection con = ConexionBD.obtenerConexion()) {
            con.setAutoCommit(false);

            int idPago = -1;

            try {
                // Insertar pago principal
                String sqlPago = "INSERT INTO pago (id_usuario, monto, estado, metodo, referencia) VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement psPago = con.prepareStatement(sqlPago, Statement.RETURN_GENERATED_KEYS)) {
                    psPago.setInt(1, usuario.getId());
                    psPago.setDouble(2, monto);
                    psPago.setString(3, estado);
                    psPago.setString(4, metodo);
                    psPago.setString(5, referencia);
                    psPago.executeUpdate();

                    // Obtener el ID del pago generado
                    try (ResultSet rs = psPago.getGeneratedKeys()) {
                        if (rs.next()) {
                            idPago = rs.getInt(1); // se obtiene el id del pago
                        }
                    }
                }

                if (idPago > 0) {
                    // Esta clase hereda de GenericoDAOImpl. //
                    String sqlDetalle = "INSERT INTO compra_detalle (id_pago, id_producto, id_vendedor, cantidad, precio_unitario, subtotal) VALUES (?, ?, ?, ?, ?, ?)";
                    String sqlStock = "UPDATE producto SET stock = stock - ? WHERE id = ?";

                    try (PreparedStatement psDetalle = con.prepareStatement(sqlDetalle);
                            PreparedStatement psStock = con.prepareStatement(sqlStock)) {

                        for (CarritoCompra.ItemCarrito item : carrito.getItems()) {
                            // Agregar detalle de compra
                            psDetalle.setInt(1, idPago);
                            psDetalle.setInt(2, item.getIdProducto());
                            psDetalle.setInt(3, item.getIdVendedor());
                            psDetalle.setInt(4, item.getCantidad());
                            psDetalle.setDouble(5, item.getPrecioUnitario());
                            psDetalle.setDouble(6, item.getSubtotal());
                            psDetalle.addBatch();

                            // Actualizar stock
                            psStock.setInt(1, item.getCantidad());
                            psStock.setInt(2, item.getIdProducto());
                            psStock.addBatch();
                        }

                        psDetalle.executeBatch();
                        psStock.executeBatch();
                    }

                    con.commit(); // se confirma la transaccion

                    // Limpiar carrito
                    carrito.limpiar(); // se limpia el carrito
                    sesion.setAttribute("carrito", carrito); // se establece el carrito en la sesion

                    response.sendRedirect(request.getContextPath()
                            + "/panel/PagoServlet?accion=listar&mensaje=CompraExitosa&referencia=" + referencia);
                } else {
                    con.rollback(); // se revierte la transaccion
                    response.sendRedirect(
                            request.getContextPath() + "/panel/CarritoServlet?accion=ver&error=ErrorPago");
                }
            } catch (SQLException e) {
                con.rollback(); // se revierte la transaccion
                e.printStackTrace();
                System.err.println("Error procesando pago: " + e.getMessage());
                response.sendRedirect(request.getContextPath() + "/panel/CarritoServlet?accion=ver&error=ErrorPago");
            } finally {
                con.setAutoCommit(true); // se establece el autocommit en true
            }

        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Error de conexión: " + e.getMessage());
            response.sendRedirect(request.getContextPath() + "/panel/CarritoServlet?accion=ver&error=ErrorConexion");
        }
    }
}
