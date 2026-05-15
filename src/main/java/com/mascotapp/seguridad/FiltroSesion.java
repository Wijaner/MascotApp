package com.mascotapp.seguridad;

import com.mascotapp.modelo.Usuario;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Filtro de Seguridad - El Portero del Sistema
 */
@WebFilter(urlPatterns = {"/panel/*", "/panel"}) 
public class FiltroSesion implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        System.out.println(">>> [Seguridad] Filtro de Sesion inicializado correctamente.");
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        HttpSession sesion = req.getSession(false);
        
        String path = req.getRequestURI().substring(req.getContextPath().length());
        System.out.println(">>> [Seguridad] Verificando acceso a: " + path);

        // Cabeceras anti-cache (para que no puedan volver atras despues del logout)
        res.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        res.setHeader("Pragma", "no-cache");
        res.setDateHeader("Expires", 0);

        Usuario usuario = (sesion != null) ? (Usuario) sesion.getAttribute("usuarioLogeado") : null;

        // Si NO hay usuario y quiere entrar a cualquier cosa del panel
        if (usuario == null) {
            System.out.println(">>> [Seguridad] ¡ACCESO DENEGADO! No hay sesion activa en: " + path);
            res.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }

        // Si hay usuario, pero intenta entrar a /admin/ sin ser admin
        if (path.startsWith("/panel/admin/") && !"ADMINISTRADOR".equals(usuario.getRol())) {
            System.out.println(">>> [Seguridad] ¡ACCESO PROHIBIDO! El usuario " + usuario.getUsuario() + " no es administrador.");
            res.sendRedirect(req.getContextPath() + "/panel/inicio.jsp");
            return;
        }

        // Si paso todas las pruebas, puede seguir
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {}
}
