package com.mascotapp.controlador;

import com.mascotapp.dao.UsuarioDAO;
import com.mascotapp.modelo.Usuario;
import com.mascotapp.seguridad.UtilidadesSeguridad;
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
import java.text.ParseException;
import java.text.SimpleDateFormat;

/*
    Aqui se maneja basicamente los mismo que ya hicimos anteriormente, de forma que el codigo se hace manera limpia y sin hacer el 
    programa tan complejo, sino que se maneja la misma logica siempre.
    Las funciones que se usan ya estan creadas en la clase "GenericoDAOImpl" simplemente se llaman para hacer el codigo mas limpio.
    Aqui ademas usamos la clase creada en "ManejoImagenes" para guardar y borrar imagenes.
    El resto del codigo es igual al servlet anterior, solo que con los metodos correspondientes a la clase usuario.
*/
@WebServlet("/panel/PerfilServlet")
@MultipartConfig(fileSizeThreshold = 1024 * 1024, maxFileSize = 1024 * 1024 * 10, maxRequestSize = 1024 * 1024 * 50)
public class PerfilServlet extends HttpServlet {

    private UsuarioDAO usuarioDAO;

    @Override
    public void init() {
        usuarioDAO = new UsuarioDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession sesion = request.getSession(false);
        Usuario usuario = (sesion != null) ? (Usuario) sesion.getAttribute("usuarioLogeado") : null;
        if (usuario == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        // Refrescar datos desde BD
        Usuario actualizado = usuarioDAO.leer(usuario.getId());
        if (actualizado != null) {
            sesion.setAttribute("usuarioLogeado", actualizado);
        }
        request.getRequestDispatcher("/panel/perfil.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        HttpSession sesion = request.getSession(false);
        Usuario usuario = (Usuario) sesion.getAttribute("usuarioLogeado");

        // Actualizar datos basicos
        usuario.setPrimerNombre(request.getParameter("primer_nombre"));
        usuario.setSegundoNombre(request.getParameter("segundo_nombre"));
        usuario.setPrimerApellido(request.getParameter("primer_apellido"));
        usuario.setSegundoApellido(request.getParameter("segundo_apellido"));
        usuario.setCorreo(request.getParameter("correo"));
        usuario.setGenero(request.getParameter("genero"));

        String fechaStr = request.getParameter("fecha_nacimiento");
        try {
            if (fechaStr != null && !fechaStr.isEmpty()) {
                usuario.setFechaNacimiento(new SimpleDateFormat("yyyy-MM-dd").parse(fechaStr));
            }
        } catch (ParseException e) {
            e.printStackTrace();
        }

        // Cambio de contrasena (opcional)
        String nuevaContrasena = request.getParameter("nueva_contrasena");
        if (nuevaContrasena != null && !nuevaContrasena.trim().isEmpty()) {
            usuario.setContrasena(UtilidadesSeguridad.hashearContrasena(nuevaContrasena));
        }

        // Cambio de foto
        Part fotoPart = request.getPart("foto");
        if (fotoPart != null && fotoPart.getSize() > 0) {
            ManejoImagenes.borrarImagen(usuario.getFotoUrl());
            usuario.setFotoUrl(ManejoImagenes.guardarImagen(fotoPart));
        }

        usuarioDAO.actualizar(usuario);
        sesion.setAttribute("usuarioLogeado", usuario);
        response.sendRedirect("PerfilServlet?mensaje=Perfil actualizado correctamente");
    }
}
