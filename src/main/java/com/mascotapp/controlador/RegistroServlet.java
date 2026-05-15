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
import jakarta.servlet.http.Part;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Servlet para manejar el registro de nuevos usuarios.
 * Recibe los datos del formulario de registro, valida la información,
 * guarda la imagen de perfil y crea un nuevo usuario en la base de datos.
 */

@WebServlet("/RegistroServlet")
@MultipartConfig(fileSizeThreshold = 1024 * 1024, maxFileSize = 1024 * 1024 * 10, maxRequestSize = 1024 * 1024 * 50)
public class RegistroServlet extends HttpServlet {

    private UsuarioDAO usuarioDAO;

    @Override
    public void init() {
        usuarioDAO = new UsuarioDAO();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        request.setCharacterEncoding("UTF-8");
        
        String primerNombre = request.getParameter("primer_nombre");
        String segundoNombre = request.getParameter("segundo_nombre");
        String primerApellido = request.getParameter("primer_apellido");
        String segundoApellido = request.getParameter("segundo_apellido");
        String fechaNacimientoStr = request.getParameter("fecha_nacimiento");
        String tipoDocumento = request.getParameter("tipo_documento");
        String numeroDocumento = request.getParameter("numero_documento");
        String genero = request.getParameter("genero");
        String correo = request.getParameter("correo");
        String usuario = request.getParameter("usuario");
        String contrasena = request.getParameter("contrasena");
        String confirmarContrasena = request.getParameter("confirmar_contrasena");
        
        if (!contrasena.equals(confirmarContrasena)) {
            response.sendRedirect("registro.jsp?error=Las contrasenas no coinciden");
            return;
        }

        Date fechaNacimiento = null;
        try {
            if (fechaNacimientoStr != null && !fechaNacimientoStr.isEmpty()) {
                fechaNacimiento = new SimpleDateFormat("yyyy-MM-dd").parse(fechaNacimientoStr);
            }
        } catch (ParseException e) {
            e.printStackTrace();
        }

        Usuario nuevoUsuario = new Usuario();
        nuevoUsuario.setPrimerNombre(primerNombre);
        nuevoUsuario.setSegundoNombre(segundoNombre);
        nuevoUsuario.setPrimerApellido(primerApellido);
        nuevoUsuario.setSegundoApellido(segundoApellido);
        nuevoUsuario.setFechaNacimiento(fechaNacimiento);
        nuevoUsuario.setTipoDocumento(tipoDocumento);
        nuevoUsuario.setNumeroDocumento(numeroDocumento);
        nuevoUsuario.setGenero(genero);
        nuevoUsuario.setCorreo(correo);
        nuevoUsuario.setUsuario(usuario);
        // Rol elegido por el usuario (solo CLIENTE o VETERINARIO permitidos)
        String rol = request.getParameter("rol");
        if (!"CLIENTE".equals(rol) && !"VETERINARIO".equals(rol)) {
            rol = "CLIENTE";
        }
        nuevoUsuario.setRol(rol);
        
        // Manejo de la imagen
        Part fotoPart = request.getPart("foto");
        String nombreImagen = ManejoImagenes.guardarImagen(fotoPart);
        nuevoUsuario.setFotoUrl(nombreImagen);
        
        nuevoUsuario.setContrasena(UtilidadesSeguridad.hashearContrasena(contrasena));
        
        boolean exito = false;
        String errorMsg = "Error desconocido";
        try {
            exito = usuarioDAO.crear(nuevoUsuario);
            if (!exito) errorMsg = "La base de datos rechazo la insercion (posible duplicado)";
        } catch (Exception e) {
            e.printStackTrace();
            errorMsg = e.getMessage();
        }
        
        if (exito) {
            response.sendRedirect("login.jsp?mensaje=Registro exitoso");
        } else {
            if (nombreImagen != null) ManejoImagenes.borrarImagen(nombreImagen); // Rollback de la imagen
            response.sendRedirect("registro.jsp?error=" + java.net.URLEncoder.encode(errorMsg, "UTF-8"));
        }
    }
}
