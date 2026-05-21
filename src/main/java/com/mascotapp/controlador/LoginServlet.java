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
import java.io.BufferedReader;
import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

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

        boolean apiRequest = isApiRequest(request);
        String usuarioStr = request.getParameter("usuario");
        String contrasenaStr = request.getParameter("contrasena");

        if (request.getContentType() != null && request.getContentType().contains("application/json")) {
            StringBuilder body = new StringBuilder();
            try (BufferedReader reader = request.getReader()) {
                String linea;
                while ((linea = reader.readLine()) != null) {
                    body.append(linea);
                }
            }
            String json = body.toString();
            if (usuarioStr == null || contrasenaStr == null) {
                usuarioStr = getJsonValue(json, "usuario");
                contrasenaStr = getJsonValue(json, "contrasena");
            }
        }

        // Primero buscamos si el nombre de usuario existe
        Usuario usuario = usuarioDAO.buscarPorUsuario(usuarioStr);

        // Si existe y la clave coincide (usando BCrypt para seguridad)...
        if (usuario != null && UtilidadesSeguridad.verificarContrasena(contrasenaStr, usuario.getContrasena())) {
            HttpSession sesion = request.getSession();
            sesion.setAttribute("usuarioLogeado", usuario);

            if (apiRequest) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"success\": true, \"message\": \"Login exitoso\"}");
            } else {
                response.sendRedirect(request.getContextPath() + "/panel/inicio.jsp");
            }
        } else {
            if (apiRequest) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"success\": false, \"error\": \"Usuario o contraseña incorrectos\"}");
            } else {
                response.sendRedirect("login.jsp?error=Contrasena o usuario incorrectos, intente de nuevo");
            }
        }
    }

    private boolean isApiRequest(HttpServletRequest request) {
        String accept = request.getHeader("Accept");
        String contentType = request.getContentType();
        return (accept != null && accept.contains("application/json"))
                || (contentType != null && contentType.contains("application/json"))
                || "true".equalsIgnoreCase(request.getParameter("api"));
    }

    private String getJsonValue(String json, String field) {
        if (json == null || json.isEmpty()) {
            return null;
        }
        Pattern pattern = Pattern.compile("\"" + field + "\"\\s*:\\s*\"([^\"]*)\"");
        Matcher matcher = pattern.matcher(json);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }
}
