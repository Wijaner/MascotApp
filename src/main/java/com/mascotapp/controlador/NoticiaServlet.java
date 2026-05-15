package com.mascotapp.controlador;

import com.mascotapp.dao.AdopcionDAO;
import com.mascotapp.modelo.Adopcion;
import com.mascotapp.modelo.Usuario;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

@WebServlet("/panel/NoticiaServlet")
public class NoticiaServlet extends HttpServlet {

    private AdopcionDAO adopcionDAO;

    @Override
    public void init() { adopcionDAO = new AdopcionDAO(); }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession sesion = request.getSession(false);
        Usuario usuario = (sesion != null) ? (Usuario) sesion.getAttribute("usuarioLogeado") : null;
        if (usuario == null) { response.sendRedirect(request.getContextPath() + "/login.jsp"); return; }

        // Las noticias son simplemente las adopciones publicadas por todos los usuarios
        List<Adopcion> adopciones = adopcionDAO.listarTodos();
        request.setAttribute("adopciones", adopciones);
        request.getRequestDispatcher("/panel/noticias.jsp").forward(request, response);
    }
}
