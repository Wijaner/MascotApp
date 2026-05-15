package com.mascotapp.controlador;

import com.mascotapp.dao.ProductoDAO;
import com.mascotapp.modelo.Producto;
import com.mascotapp.modelo.Usuario;
import com.mascotapp.util.ManejoImagenes;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;
import java.io.IOException;
import java.util.List;

/*
    Aqui se maneja basicamente los mismo que ya hicimos anteriormente, de forma que el codigo se hace manera limpia y sin hacer el 
    programa tan complejo, sino que se maneja la misma logica siempre.
    Las funciones que se usan ya estan creadas en la clase "GenericoDAOImpl" simplemente se llaman para hacer el codigo mas limpio.
    Aqui ademas usamos la clase creada en "ManejoImagenes" para guardar y borrar imagenes.
*/
@WebServlet("/panel/ProductoServlet")
@MultipartConfig(fileSizeThreshold = 1024 * 1024, maxFileSize = 1024 * 1024 * 10, maxRequestSize = 1024 * 1024 * 50)
public class ProductoServlet extends HttpServlet {

    private ProductoDAO productoDAO;

    @Override
    public void init() {
        productoDAO = new ProductoDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession sesion = request.getSession(false);
        if (sesion == null || sesion.getAttribute("usuarioLogeado") == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        String accion = request.getParameter("accion");
        if ("eliminar".equals(accion)) {
            int id = Integer.parseInt(request.getParameter("id"));
            Producto producto = productoDAO.leer(id);
            if (producto != null) {
                ManejoImagenes.borrarImagen(producto.getFotoUrl());
                productoDAO.eliminar(id);
            }
            response.sendRedirect("ProductoServlet?accion=listar");
            return;
        }

        List<Producto> todosLosProductos = productoDAO.listarTodos();
        request.setAttribute("productos", todosLosProductos);
        request.getRequestDispatcher("/panel/productos.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        HttpSession sesion = request.getSession(false);
        Usuario usuario = (Usuario) sesion.getAttribute("usuarioLogeado");

        String accion = request.getParameter("accion");
        String nombre = request.getParameter("nombre");
        String descripcion = request.getParameter("descripcion");
        double precio = Double.parseDouble(request.getParameter("precio"));
        int stock = Integer.parseInt(request.getParameter("stock"));
        String categoria = request.getParameter("categoria");

        Part fotoPart = request.getPart("foto");

        if ("editar".equals(accion)) {
            int id = Integer.parseInt(request.getParameter("id"));
            Producto producto = productoDAO.leer(id);
            if (producto != null) {
                producto.setNombre(nombre);
                producto.setDescripcion(descripcion);
                producto.setPrecio(precio);
                producto.setStock(stock);
                producto.setCategoria(categoria);

                if (fotoPart != null && fotoPart.getSize() > 0) {
                    ManejoImagenes.borrarImagen(producto.getFotoUrl());
                    String nuevaImagen = ManejoImagenes.guardarImagen(fotoPart);
                    producto.setFotoUrl(nuevaImagen);
                }
                productoDAO.actualizar(producto);
            }
        } else {
            Producto nuevoProducto = new Producto();
            nuevoProducto.setIdVendedor(usuario.getId());
            nuevoProducto.setNombre(nombre);
            nuevoProducto.setDescripcion(descripcion);
            nuevoProducto.setPrecio(precio);
            nuevoProducto.setStock(stock);
            nuevoProducto.setCategoria(categoria);

            String nombreImagen = ManejoImagenes.guardarImagen(fotoPart);
            nuevoProducto.setFotoUrl(nombreImagen);

            productoDAO.crear(nuevoProducto);
        }

        response.sendRedirect("ProductoServlet?accion=listar");
    }
}
