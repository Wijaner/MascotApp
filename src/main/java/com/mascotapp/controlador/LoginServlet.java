package com.mascotapp.controlador;

import com.mascotapp.dao.UsuarioDAO;
import com.mascotapp.modelo.Usuario;
import com.mascotapp.seguridad.UtilidadesSeguridad;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Este es el controlador del Login.
 * Aqui se revisa si alguien puede entrar o no.
 */
@WebServlet("/LoginServlet")
public class LoginServlet extends HttpServlet {

    private UsuarioDAO usuarioDAO;

    @Override
    public void init() {
        // Inicializamos el DAO para poder buscar en la base de datos
        usuarioDAO = new UsuarioDAO();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Atrapamos lo que el usuario escribio en el formulario (login.jsp)
        String usuarioStr = request.getParameter("usuario");
        String contrasenaStr = request.getParameter("contrasena");

        // Primero buscamos si el nombre de usuario existe
        Usuario usuario = usuarioDAO.buscarPorUsuario(usuarioStr);

        // Si existe y la clave coincide (usando BCrypt para seguridad)...
        if (usuario != null && UtilidadesSeguridad.verificarContrasena(contrasenaStr, usuario.getContrasena())) {
            // Guardamos el usuario en la SESION para que el servidor lo recuerde
            HttpSession sesion = request.getSession();
            sesion.setAttribute("usuarioLogeado", usuario);

            // Si todo bien, lo mandamos al panel de inicio
            response.sendRedirect(request.getContextPath() + "/panel/inicio.jsp");
        } else {
            // Si falló, lo mandamos de vuelta al login con un mensaje de error
            response.sendRedirect("login.jsp?error=Contrasena o usuario incorrectos, intente de nuevo");
        }
    }
}
